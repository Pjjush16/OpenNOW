import QtQuick
import QtQuick.Controls
import OpenNOW

Menu {
    id: root
    property string preference: "queue"
    signal selected(string value)

    function labelFor(value) {
        switch (String(value)) {
        case "latency": return qsTr("Latency first")
        case "balanced": return qsTr("Balanced")
        default: return qsTr("Queue first")
        }
    }

    width: DesktopTokens.px(250)
    padding: DesktopTokens.px(6)
    closePolicy: Popup.CloseOnEscape | Popup.CloseOnPressOutside
    background: Rectangle {
        implicitWidth: root.width
        implicitHeight: root.contentHeight + root.topPadding + root.bottomPadding
        radius: DesktopTokens.px(12)
        color: Theme.shell
        border.width: 1
        border.color: Theme.seam
    }

    MenuItem {
        id: queueItem
        text: (root.preference === "queue" ? "✓  " : "    ") + qsTr("Queue first")
        implicitHeight: DesktopTokens.px(40)
        contentItem: Text {
            leftPadding: DesktopTokens.px(8); rightPadding: DesktopTokens.px(8)
            text: queueItem.text
            color: queueItem.highlighted ? Theme.focusText : Theme.label
            font.family: DesktopTokens.bodyFont
            font.pixelSize: DesktopTokens.px(13)
            font.weight: Font.DemiBold
            verticalAlignment: Text.AlignVCenter
        }
        background: Rectangle {
            radius: DesktopTokens.px(8)
            color: queueItem.highlighted ? Theme.focus : "transparent"
        }
        onTriggered: root.selected("queue")
    }
    MenuItem {
        id: latencyItem
        text: (root.preference === "latency" ? "✓  " : "    ") + qsTr("Latency first")
        implicitHeight: DesktopTokens.px(40)
        contentItem: Text {
            leftPadding: DesktopTokens.px(8); rightPadding: DesktopTokens.px(8)
            text: latencyItem.text
            color: latencyItem.highlighted ? Theme.focusText : Theme.label
            font.family: DesktopTokens.bodyFont
            font.pixelSize: DesktopTokens.px(13)
            font.weight: Font.DemiBold
            verticalAlignment: Text.AlignVCenter
        }
        background: Rectangle {
            radius: DesktopTokens.px(8)
            color: latencyItem.highlighted ? Theme.focus : "transparent"
        }
        onTriggered: root.selected("latency")
    }
    MenuItem {
        id: balancedItem
        text: (root.preference === "balanced" ? "✓  " : "    ") + qsTr("Balanced")
        implicitHeight: DesktopTokens.px(40)
        contentItem: Text {
            leftPadding: DesktopTokens.px(8); rightPadding: DesktopTokens.px(8)
            text: balancedItem.text
            color: balancedItem.highlighted ? Theme.focusText : Theme.label
            font.family: DesktopTokens.bodyFont
            font.pixelSize: DesktopTokens.px(13)
            font.weight: Font.DemiBold
            verticalAlignment: Text.AlignVCenter
        }
        background: Rectangle {
            radius: DesktopTokens.px(8)
            color: balancedItem.highlighted ? Theme.focus : "transparent"
        }
        onTriggered: root.selected("balanced")
    }
}
