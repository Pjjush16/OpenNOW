package com.opencloudgaming.opennow

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import coil3.compose.rememberAsyncImagePainter
import coil3.svg.SvgDecoder
import coil3.request.ImageRequest

/**
 * Qt resource paths, kept 1:1 with the desktop source tree.
 *
 * The files live under `assets/opennow/` exactly as they do under
 * `opennow-qt/res/`. SVG is decoded at runtime so no density-specific PNG
 * copies are needed and the original vector geometry is preserved.
 */
internal object DesktopResources {
    private const val ROOT = "file:///android_asset/opennow"

    const val brandMark = "$ROOT/brand/opennow-mark.png"
    const val desktopBackdrop = "$ROOT/brand/desktop-renew.jpg"
    const val signInBackdrop = "$ROOT/brand/signin-hero.jpg"
    const val consolePreview = "$ROOT/onboarding/console-preview.png"
    const val desktopPreview = "$ROOT/onboarding/desktop-preview.png"

    fun icon(name: String): String = "$ROOT/icons/$name"
    fun prompt(name: String): String = "$ROOT/input-prompts/$name"
    fun sound(name: String): String = "$ROOT/sounds/$name"

    fun storeIcon(store: String): String? {
        val normalized = store.trim().lowercase()
        val key = when {
            normalized == "steam" || normalized.startsWith("steam ") -> "steam"
            normalized.startsWith("epic") -> "epic"
            normalized.startsWith("ubisoft") || normalized.startsWith("uplay") -> "ubisoft"
            normalized.startsWith("battle") || normalized.startsWith("blizzard") -> "battlenet"
            normalized.startsWith("xbox") || normalized.startsWith("microsoft") -> "xbox"
            normalized.startsWith("gog") -> "gog"
            normalized.startsWith("gaijin") -> "gaijin"
            normalized == "ea" || normalized.startsWith("ea ") || normalized.startsWith("origin") -> "ea"
            normalized.startsWith("nvidia") || normalized.startsWith("geforce") -> "nvidia"
            else -> null
        }
        return key?.let { icon("store-$it.svg") }
    }

    fun featureIcon(feature: String): String? =
        if (feature in listOf("rtx", "hdr", "reflex", "dlss")) icon("desktop-$feature.svg") else null
}

@Composable
internal fun DesktopSvg(
    path: String,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    contentDescription: String? = null,
) {
    val context = LocalContext.current
    val painter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(context)
            .data(path)
            .decoderFactory(SvgDecoder.Factory())
            .build(),
    )
    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter = tint?.let { ColorFilter.tint(it) },
    )
}
