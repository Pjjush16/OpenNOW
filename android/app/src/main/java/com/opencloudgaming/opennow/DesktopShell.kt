package com.opencloudgaming.opennow

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip

/**
 * Desktop-style large-screen shell.
 *
 * The streaming surface, catalog state, settings and every launch path stay owned by the
 * existing Compose screen. This only adds the left navigation rail that makes a TV or a
 * tablet-on-a-stand read like the desktop app instead of a stretched phone.
 *
 * Below 720 dp the rail would crowd the content, so the original Space UI is returned
 * unchanged. That keeps small tablets and handhelds on their existing layout.
 */
@Composable
internal fun DesktopShellFrame(
    enabled: Boolean,
    state: OpenNowUiState,
    safeAreaPadding: Dp,
    onNavigate: (AppPage) -> Unit,
    content: @Composable () -> Unit,
) {
    if (!enabled) {
        content()
        return
    }
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth < 720.dp) {
            content()
            return@BoxWithConstraints
        }
        Row(Modifier.fillMaxSize().background(SpaceInk)) {
            DesktopNavigationRail(
                state = state,
                safeAreaPadding = safeAreaPadding,
                onNavigate = onNavigate,
                modifier = Modifier.width(248.dp).fillMaxHeight(),
            )
            Box(Modifier.weight(1f).fillMaxHeight()) {
                content()
            }
        }
    }
}

/**
 * Desktop rail for the classic catalog. It replaces the narrow floating rail but keeps the
 * original page, header and shelves untouched, so wide-screen parity is not traded away.
 */
@Composable
internal fun DesktopClassicNavigationRail(
    state: OpenNowUiState,
    onNavigate: (AppPage) -> Unit,
    onSearch: () -> Unit,
    onSettingsBack: () -> Unit,
    showSettingsBack: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .width(248.dp)
            .fillMaxHeight()
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0B1422), SpaceInk),
                ),
            )
            .padding(horizontal = 18.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DesktopBrand()
        Spacer(Modifier.height(30.dp))
        DesktopRailLabel(stringResource(R.string.desktop_shell_browse))
        DesktopRailItem(
            label = stringResource(R.string.nav_store),
            icon = Icons.Outlined.Explore,
            selected = state.page == AppPage.Home,
            onClick = { onNavigate(AppPage.Home) },
        )
        DesktopRailItem(
            label = stringResource(R.string.nav_search),
            icon = Icons.Outlined.Search,
            selected = false,
            onClick = onSearch,
        )
        DesktopRailItem(
            label = stringResource(R.string.nav_library),
            icon = Icons.Outlined.VideoLibrary,
            selected = state.page == AppPage.Library,
            onClick = { onNavigate(AppPage.Library) },
        )
        Spacer(Modifier.weight(1f))
        if (state.activeSession != null) {
            DesktopSessionCard(state)
            Spacer(Modifier.height(16.dp))
        }
        DesktopRailLabel(stringResource(R.string.desktop_shell_system))
        DesktopRailItem(
            label = stringResource(R.string.nav_settings),
            icon = Icons.Outlined.Settings,
            selected = state.page == AppPage.Settings,
            onClick = { onNavigate(AppPage.Settings) },
        )
        if (showSettingsBack) {
            DesktopRailItem(
                label = stringResource(R.string.action_back),
                icon = Icons.Outlined.ArrowBack,
                selected = false,
                onClick = onSettingsBack,
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.desktop_shell_badge),
            color = SpaceMuted.copy(alpha = .72f),
            fontSize = 10.sp,
            letterSpacing = 1.4.sp,
        )
        Text(
            text = stringResource(R.string.desktop_shell_hint),
            color = SpaceMuted.copy(alpha = .52f),
            fontSize = 10.sp,
            lineHeight = 14.sp,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun DesktopNavigationRail(
    state: OpenNowUiState,
    safeAreaPadding: Dp,
    onNavigate: (AppPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0B1422), SpaceInk),
                ),
            )
            .padding(top = safeAreaPadding, bottom = safeAreaPadding)
            .padding(horizontal = 18.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DesktopBrand()
        Spacer(Modifier.height(30.dp))
        DesktopRailLabel(stringResource(R.string.desktop_shell_browse))
        DesktopRailItem(
            label = stringResource(R.string.nav_store),
            icon = Icons.Outlined.Explore,
            selected = state.page == AppPage.Home,
            onClick = { onNavigate(AppPage.Home) },
        )
        DesktopRailItem(
            label = stringResource(R.string.nav_library),
            icon = Icons.Outlined.VideoLibrary,
            selected = state.page == AppPage.Library,
            onClick = { onNavigate(AppPage.Library) },
        )
        Spacer(Modifier.weight(1f))
        if (state.activeSession != null) {
            DesktopSessionCard(state)
            Spacer(Modifier.height(16.dp))
        }
        DesktopRailLabel(stringResource(R.string.desktop_shell_system))
        DesktopRailItem(
            label = stringResource(R.string.nav_settings),
            icon = Icons.Outlined.Settings,
            selected = state.page == AppPage.Settings,
            onClick = { onNavigate(AppPage.Settings) },
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.desktop_shell_badge),
            color = SpaceMuted.copy(alpha = .72f),
            fontSize = 10.sp,
            letterSpacing = 1.4.sp,
        )
        Text(
            text = stringResource(R.string.desktop_shell_hint),
            color = SpaceMuted.copy(alpha = .52f),
            fontSize = 10.sp,
            lineHeight = 14.sp,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun DesktopBrand() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(SpaceIce.copy(alpha = .14f))
                .border(1.dp, SpaceIce.copy(alpha = .42f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "O",
                color = SpaceIce,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.width(11.dp))
        Column {
            Text(
                text = "OpenNOW",
                color = SpaceWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = .4.sp,
            )
            Text(
                text = "DESKTOP",
                color = SpaceIce.copy(alpha = .8f),
                fontSize = 9.sp,
                letterSpacing = 2.4.sp,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun DesktopRailLabel(text: String) {
    Text(
        text = text,
        color = SpaceMuted.copy(alpha = .66f),
        fontSize = 10.sp,
        letterSpacing = 1.8.sp,
        modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 8.dp),
    )
}

@Composable
private fun DesktopRailItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val focusManager: FocusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(12.dp)
    val active = selected || focused || hovered

    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("desktop-nav-$label")
            .onFocusChanged { focused = it.isFocused }
            .hoverable(interaction)
            .onPreviewKeyEvent { event -> handleDpadFocusMove(event, focusManager) }
            .focusProperties { canFocus = true }
            .focusable()
            .clip(shape)
            .background(
                when {
                    selected -> SpaceIce.copy(alpha = .13f)
                    active -> SpaceWhite.copy(alpha = .06f)
                    else -> Color.Transparent
                },
            )
            .border(
                width = if (focused) 1.dp else 0.dp,
                color = if (focused) SpaceIce.copy(alpha = .55f) else Color.Transparent,
                shape = shape,
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .semantics {
                contentDescription = label
                this.selected = selected
            }
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) SpaceIce else Color.Transparent),
        )
        Spacer(Modifier.width(11.dp))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) SpaceWhite else SpaceMuted.copy(alpha = .78f),
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(11.dp))
        Text(
            text = label,
            color = if (active) SpaceWhite else SpaceMuted.copy(alpha = .82f),
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DesktopSessionCard(state: OpenNowUiState) {
    val status = state.activeSession?.status ?: 0
    val label = when {
        state.queuePosition != null -> stringResource(R.string.desktop_shell_in_queue)
        status > 0 -> stringResource(R.string.desktop_shell_session_active)
        else -> stringResource(R.string.desktop_shell_session_active)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SpaceWhite.copy(alpha = .05f))
            .border(1.dp, SpaceWhite.copy(alpha = .1f), RoundedCornerShape(14.dp))
            .padding(14.dp),
    ) {
        Text(
            text = stringResource(R.string.desktop_shell_now_playing),
            color = SpaceIce.copy(alpha = .8f),
            fontSize = 9.sp,
            letterSpacing = 2.sp,
        )
        Text(
            text = label,
            color = SpaceWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
        if (state.activeSession?.resolution != null || state.activeSession?.fps != null) {
            Text(
                text = listOfNotNull(state.activeSession?.resolution, state.activeSession?.fps?.let { "${it} FPS" })
                    .joinToString(" · "),
                color = SpaceMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
    }
}
