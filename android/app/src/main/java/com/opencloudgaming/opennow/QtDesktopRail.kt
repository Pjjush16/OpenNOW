package com.opencloudgaming.opennow

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

internal data class QtNavItem(
    val route: String,
    val label: String,
    val icon: String,
    val friendsDot: Boolean = false,
)

internal val qtNavItems = listOf(
    QtNavItem("home", "Home", "desktop-nav-home.svg"),
    QtNavItem("library", "Library", "desktop-nav-library.svg"),
    QtNavItem("store", "Store", "desktop-nav-store.svg"),
    QtNavItem("friends", "Friends", "desktop-nav-friends.svg", friendsDot = true),
    QtNavItem("settings", "Settings", "desktop-nav-settings.svg"),
)

/**
 * 1:1 Qt sidebar.
 *
 * At rest it is a 72dp icon rail; expanding is an overlay to 232dp, exactly like
 * `DesktopSidebar.qml`. The content column must keep a 72dp leading inset while
 * this expands, otherwise the desktop layout jumps.
 */
@Composable
internal fun QtDesktopNavigationRail(
    expanded: Boolean,
    selectedRoute: String,
    onToggleExpanded: () -> Unit,
    onNavigate: (String) -> Unit,
    consoleModeOn: Boolean,
    onConsoleMode: () -> Unit,
    onProfile: () -> Unit,
    modifier: Modifier = Modifier,
    items: List<QtNavItem> = qtNavItems,
) {
    val width by animateDpAsState(
        targetValue = if (expanded) DesktopDesign.railWidth else DesktopDesign.railCollapsedWidth,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "qt-rail-width",
    )
    val context = LocalContext.current

    Box(
        modifier
            .width(width)
            .fillMaxHeight()
            .clipToBounds()
            .background(DesktopDesign.shell)
            .border(
                width = 1.dp,
                color = if (expanded) Color(0x29FFFFFF) else DesktopDesign.seamSoft,
            ),
    ) {
        Column(
            Modifier
                .fillMaxHeight()
                .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Brand row: 28dp high, 22dp mark, wordmark only when revealed.
            Row(
                Modifier.height(28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = DesktopResources.brandMark,
                    contentDescription = "OpenNOW",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(22.dp).width(39.dp),
                )
                if (expanded) {
                    Text(
                        text = "OpenNOW",
                        color = DesktopDesign.text,
                        fontFamily = DesktopDesign.display,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        letterSpacing = (-0.34).sp,
                        modifier = Modifier.padding(start = 10.dp),
                    )
                }
            }

            // Dedicated expand/collapse affordance, 40x28 like the QML button.
            Box(
                Modifier
                    .width(40.dp)
                    .height(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0x0FFFFFFF))
                    .border(1.dp, Color(0x17FFFFFF), RoundedCornerShape(9.dp))
                    .clickable(onClick = onToggleExpanded),
            ) {
                DesktopSvg(
                    path = DesktopResources.icon(
                        if (expanded) "desktop-collapse.svg" else "desktop-expand.svg",
                    ),
                    modifier = Modifier.size(13.dp).align(Alignment.Center),
                )
            }

            Box(Modifier.height(1.dp).width(28.dp).background(DesktopDesign.seamSoft))

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                items.forEach { item ->
                    QtRailItem(
                        item = item,
                        selected = item.route == selectedRoute,
                        expanded = expanded,
                        onClick = { onNavigate(item.route) },
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Box(Modifier.height(1.dp).fillMaxWidth().background(DesktopDesign.seamSoft))

            Row(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .clickable(onClick = onConsoleMode),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DesktopSvg(
                    path = DesktopResources.icon("desktop-gamepad.svg"),
                    modifier = Modifier.padding(start = 13.5.dp).size(17.dp),
                )
                if (expanded) {
                    Column(Modifier.padding(start = 17.5.dp).weight(1f)) {
                        Text(
                            text = "Console mode",
                            color = DesktopDesign.text,
                            fontFamily = DesktopDesign.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                        )
                        Text(
                            text = if (consoleModeOn) "CONSOLE ON" else "GAMEPAD READY",
                            color = DesktopDesign.textMuted,
                            fontFamily = DesktopDesign.mono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.sp,
                            letterSpacing = 0.36.sp,
                            maxLines = 1,
                        )
                    }
                    QtSwitchDot(on = consoleModeOn, modifier = Modifier.padding(end = 10.dp))
                } else {
                    Box(
                        Modifier
                            .padding(start = 7.dp)
                            .size(5.dp)
                            .background(DesktopDesign.ledAmber, CircleShape),
                    )
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .clickable(onClick = onProfile),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .padding(start = 6.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(DesktopDesign.raisedStrong)
                        .border(1.dp, DesktopDesign.seam, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    DesktopSvg(
                        path = DesktopResources.icon(
                            if (expanded) "desktop-user-plus.svg" else "desktop-info.svg",
                        ),
                        modifier = Modifier.size(15.dp),
                    )
                }
                if (expanded) {
                    Column(Modifier.padding(start = 10.dp)) {
                        Text(
                            text = "Guest",
                            color = DesktopDesign.text,
                            fontFamily = DesktopDesign.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                        Text(
                            text = "NOT SIGNED IN",
                            color = DesktopDesign.textMuted,
                            fontFamily = DesktopDesign.mono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QtRailItem(
    item: QtNavItem,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Row(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    selected -> DesktopDesign.raisedStrong
                    hovered -> DesktopDesign.raised
                    else -> Color.Transparent
                },
            )
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DesktopSvg(
            path = DesktopResources.icon(
                item.icon.removeSuffix(".svg") + if (selected) "-active.svg" else ".svg",
            ),
            tint = if (selected) null else DesktopDesign.textMuted,
            modifier = Modifier.padding(start = 13.dp).size(18.dp),
        )
        if (expanded) {
            Text(
                text = item.label,
                color = if (selected) DesktopDesign.text else DesktopDesign.textMuted,
                fontFamily = DesktopDesign.body,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 17.dp).weight(1f),
            )
            if (item.friendsDot) {
                Box(
                    Modifier
                        .padding(end = 10.dp)
                        .size(6.dp)
                        .background(DesktopDesign.textFaint, CircleShape),
                )
            } else if (selected) {
                Box(
                    Modifier
                        .padding(end = 10.dp)
                        .width(4.dp)
                        .height(16.dp)
                        .background(DesktopDesign.focus, RoundedCornerShape(999.dp)),
                )
            }
        } else if (item.friendsDot) {
            Box(
                Modifier
                    .padding(start = 4.dp)
                    .size(6.dp)
                    .background(DesktopDesign.textFaint, CircleShape),
            )
        }
    }
}

@Composable
private fun QtSwitchDot(on: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .width(32.dp)
            .height(19.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (on) Color(0x2E6EE7B7) else Color(0x1FFFFFFF))
            .border(
                1.dp,
                if (on) Color(0x526EE7B7) else Color(0x1AFFFFFF),
                RoundedCornerShape(999.dp),
            ),
    ) {
        Box(
            Modifier
                .padding(start = if (on) 17.dp else 2.dp, top = 2.dp)
                .size(13.dp)
                .background(
                    if (on) DesktopDesign.focus else Color(0xCCFFFFFF),
                    CircleShape,
                ),
        )
    }
}
