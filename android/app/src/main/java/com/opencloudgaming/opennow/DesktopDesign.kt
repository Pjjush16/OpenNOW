package com.opencloudgaming.opennow

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit

/**
 * Kotlin mirror of the Qt desktop design system.
 *
 * Values are copied from `qml/desktop/components/DesktopTokens.qml` and
 * `qml/theme/Theme.qml`. Keep this file as the single source of truth; do not
 * introduce ad-hoc dp/sp literals in the desktop or console shell.
 */
internal object DesktopDesign {
    // Geometry, default Nocturne pack at 1600x900 (uiScale 1.0).
    val railWidth: Dp = 232.dp
    val railCollapsedWidth: Dp = 72.dp
    val topBarHeight: Dp = 64.dp
    val statusBarHeight: Dp = 52.dp
    val rowHeight: Dp = 60.dp
    val controlHeight: Dp = 38.dp
    val settingsInset: Dp = 20.dp
    val settingsLabelInset: Dp = 76.dp
    val settingsControlWidth: Dp = 300.dp
    val settingsCompactWidth: Dp = 760.dp
    val posterWidth: Dp = 112.dp
    val posterHeight: Dp = 168.dp
    val libraryCellWidth: Dp = 146.dp
    val libraryCellHeight: Dp = 214.dp
    val libraryArtWidth: Dp = 132.dp
    val libraryArtHeight: Dp = 198.dp

    // Console chrome.
    val consoleStatusHeight: Dp = 60.dp
    val consoleNavHeight: Dp = 52.dp
    val consoleNavItemWidth: Dp = 64.dp
    val consoleNavGap: Dp = 4.dp
    val consoleNavIconSize: Dp = 30.dp
    val consoleNavInkSize: Dp = 26.dp
    val consoleBottomInset: Dp = 60.dp
    val consoleHintInset: Dp = 64.dp
    val consoleHintGlyph: Dp = 30.dp
    val consoleHintLabel: TextUnit = 17.sp

    /** Console is authored on a fixed 1920x1080 canvas and uniformly scaled. */
    const val consoleDesignWidth = 1920f
    const val consoleDesignHeight = 1080f

    // Type ramp.
    val titleSize: TextUnit = 26.sp
    val headingSize: TextUnit = 17.sp
    val bodySize: TextUnit = 15.sp
    val captionSize: TextUnit = 13.sp
    val monoSize: TextUnit = 12.sp
    val smallSize: TextUnit = 11.sp
    val microSize: TextUnit = 10.sp
    val tinySize: TextUnit = 9.sp

    // Nocturne / dark defaults.
    val shell = Color(0xFF0B0F1A)
    val panel = Color(0xFF151B27)
    val raised = Color(0x14FFFFFF)
    val raisedStrong = Color(0x1FFFFFFF)
    val seam = Color(0x24FFFFFF)
    val seamSoft = Color(0x0FFFFFFF)
    val text = Color(0xFFFFFFFF)
    val textMuted = Color(0xA3FFFFFF)
    val textFaint = Color(0x52FFFFFF)
    val focus = Color(0xFF7FD4FF)
    val mint = Color(0xFF56E6A5)
    val green = Color(0xFF1DB954)
    val amber = Color(0xFFFFD166)
    val ledAmber = Color(0xFFF5A623)
    val danger = Color(0xFFFF8A80)

    // Theme packs from Theme.qml, useful for the Appearance page.
    data class ThemePack(
        val id: String,
        val name: String,
        val category: String,
        val background: Color,
        val accent: Color,
        val lightBackground: Color,
    )

    val themePacks: List<ThemePack> = listOf(
        ThemePack("nocturne", "Nocturne", "Dark", Color(0xFF0B0F1A), Color(0xFF7FD4FF), Color(0xFFEEF3FA)),
        ThemePack("aurora", "Aurora", "Dark", Color(0xFF071A20), Color(0xFF6EE7B7), Color(0xFFEAF5F2)),
        ThemePack("kraft", "Kraft", "Dark", Color(0xFF211D17), Color(0xFFD3A85C), Color(0xFFF4ECDD)),
        ThemePack("phosphor", "Phosphor", "High contrast", Color(0xFF07120B), Color(0xFF6BFF8A), Color(0xFFEDF8EA)),
        ThemePack("bone", "Bone", "Light", Color(0xFF201D18), Color(0xFFD3BA91), Color(0xFFEEE7DB)),
        ThemePack("cobalt", "Cobalt", "Light", Color(0xFF0E1730), Color(0xFF93B5FF), Color(0xFFF7F9FF)),
        ThemePack("hibiscus", "Hibiscus", "Dark", Color(0xFF1F0C18), Color(0xFFFF6F9F), Color(0xFFFAEDF3)),
        ThemePack("chapel", "Chapel", "Dark", Color(0xFF151225), Color(0xFFFFD166), Color(0xFFF3EFF9)),
    )

    // Fonts bundled from the Qt app. Visual weight relies on Android's variable-font
    // synthesis; layout metrics use the same family, so text widths stay close.
    val display: FontFamily = FontFamily(
        Font(R.font.nunito_variable, weight = FontWeight.Normal),
        Font(R.font.nunito_variable, weight = FontWeight.Medium),
        Font(R.font.nunito_variable, weight = FontWeight.SemiBold),
        Font(R.font.nunito_variable, weight = FontWeight.Bold),
        Font(R.font.nunito_variable, weight = FontWeight.ExtraBold),
    )
    val body: FontFamily = display
    val mono: FontFamily = FontFamily(
        Font(R.font.ibm_plex_mono_regular, weight = FontWeight.Normal),
        Font(R.font.ibm_plex_mono_medium, weight = FontWeight.Medium),
        Font(R.font.ibm_plex_mono_bold, weight = FontWeight.Bold),
    )

    /** Same curve as `DesktopTokens.scaleForWindow`: 0.95..1.15, anchored at 1440x900. */
    fun scaleForWindow(widthDp: Float, heightDp: Float): Float =
        (minOf(widthDp / 1440f, heightDp / 900f)).coerceIn(0.95f, 1.15f)

    fun px(value: Int, scale: Float): Dp = (value * scale).toInt().coerceAtLeast(1).dp
}
