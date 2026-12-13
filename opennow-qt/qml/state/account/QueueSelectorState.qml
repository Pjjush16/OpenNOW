import QtQuick

QtObject {
    id: root
    required property var coreClient
    required property bool eligible
    required property bool launchValid
    required property var authSession
    required property var subscription
    readonly property bool freeTier: {
        const provider = authSession && authSession.provider
        if (!provider || String(provider.code).toUpperCase() !== "NVIDIA") return false
        const tier = subscription && subscription.membershipTier
            ? subscription.membershipTier : authSession.user && authSession.user.membershipTier
        return String(tier || "").trim().toUpperCase() === "FREE"
    }
    property bool opened: false
    property string gameTitle: ""
    property string requestId: ""
    property var locations: []
    property string recommendedZoneId: ""
    property string preference: "queue"
    property string error: ""

    function numeric(value, fallback) {
        const parsed = Number(value)
        return Number.isFinite(parsed) ? parsed : fallback
    }

    readonly property var orderedLocations: {
        const source = locations || []
        if (!source.length) return []
        const items = source.slice()
        const queues = items.map(item => numeric(item.queuePosition, NaN)).filter(Number.isFinite)
        const pings = items.map(item => item.pingMs === null || item.pingMs === undefined ? NaN : Number(item.pingMs)).filter(Number.isFinite)
        const queueMin = queues.length ? Math.min.apply(null, queues) : 0
        const queueMax = queues.length ? Math.max.apply(null, queues) : 0
        const pingMin = pings.length ? Math.min.apply(null, pings) : 0
        const pingMax = pings.length ? Math.max.apply(null, pings) : 0
        function queueOf(item) { return numeric(item.queuePosition, Number.MAX_SAFE_INTEGER) }
        function pingOf(item) {
            return item.pingMs === null || item.pingMs === undefined
                ? Number.MAX_SAFE_INTEGER : numeric(item.pingMs, Number.MAX_SAFE_INTEGER)
        }
        function balancedScore(item) {
            const queue = numeric(item.queuePosition, NaN)
            const ping = item.pingMs === null || item.pingMs === undefined ? NaN : Number(item.pingMs)
            const queueScore = Number.isFinite(queue)
                ? (queueMax === queueMin ? 0 : (queue - queueMin) / (queueMax - queueMin)) : 1
            const pingScore = Number.isFinite(ping)
                ? (pingMax === pingMin ? 0 : (ping - pingMin) / (pingMax - pingMin)) : 1
            return queueScore * 0.55 + pingScore * 0.45
        }
        items.sort((left, right) => {
            if (root.preference === "latency") {
                if (pingOf(left) !== pingOf(right)) return pingOf(left) - pingOf(right)
                return queueOf(left) - queueOf(right)
            }
            if (root.preference === "balanced") {
                const leftScore = balancedScore(left)
                const rightScore = balancedScore(right)
                if (leftScore !== rightScore) return leftScore - rightScore
                if (queueOf(left) !== queueOf(right)) return queueOf(left) - queueOf(right)
                return pingOf(left) - pingOf(right)
            }
            if (queueOf(left) !== queueOf(right)) return queueOf(left) - queueOf(right)
            return pingOf(left) - pingOf(right)
        })
        return items
    }

    readonly property string preferredZoneId: orderedLocations.length
        ? String(orderedLocations[0].zoneId || "") : ""
    readonly property bool loading: requestId !== ""
    signal selected(var location)
    signal dismissed()

    onEligibleChanged: if (!eligible && opened) dismiss()
    onFreeTierChanged: if (!freeTier && opened) dismiss()
    onLaunchValidChanged: if (!launchValid && opened) dismiss()

    function begin(title) {
        if (!eligible || !freeTier || !launchValid) return false
        gameTitle = title
        opened = true
        refresh()
        return true
    }

    function cancelRequest() {
        const id = requestId
        requestId = ""
        if (id !== "") coreClient.cancel(id)
    }

    function refresh() {
        if (!opened || loading) return
        locations = []
        recommendedZoneId = ""
        error = ""
        requestId = coreClient.request("queue.servers.list", {}, 30000)
        if (requestId === "") error = qsTr("Queue information could not be loaded. You can still use your default region.")
    }

    function dismiss() {
        opened = false
        cancelRequest()
        locations = []
        dismissed()
    }

    function choose(zoneId) {
        if (!opened || !eligible || !freeTier || !launchValid) return
        const location = zoneId === "" ? null : locations.find(item => item.zoneId === zoneId)
        if (zoneId !== "" && (!location || loading)) return
        opened = false
        cancelRequest()
        selected(location)
    }

    property Connections responses: Connections {
        target: root.coreClient
        function onResponseReceived(id, result) {
            if (id === "" || id !== root.requestId) return
            root.requestId = ""
            if (!root.opened || !root.eligible || !root.launchValid) return
            root.locations = result.locations || []
            root.recommendedZoneId = String(result.recommendedZoneId || "")
            if (!root.locations.length)
                root.error = qsTr("No queue information is available. You can still use your default region.")
        }
        function onRequestFailed(id, code, message) {
            if (id === "" || id !== root.requestId) return
            root.requestId = ""
            root.error = qsTr("Queue information could not be loaded. You can still use your default region.")
        }
    }
}
