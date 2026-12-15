package com.opencloudgaming.opennow

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

/**
 * 1:1 port of `DesktopBackdrop.qml`.
 *
 * Order matters: shell fill, artwork, optional custom image, sign-in scrims,
 * accent wash, horizontal glass mask, bottom shade. Compose has no
 * `Qt.rgba` shorthand, so alpha is written directly into ARGB.
 */
@Composable
internal fun DesktopBackdrop(
    modifier: Modifier = Modifier,
    artworkUrl: String? = null,
    signIn: Boolean = false,
    backgroundMode: String = "art",
    customImage: String? = null,
    customOpacity: Float = 0.30f,
) {
    val context = LocalContext.current
    var artworkFailed by remember(artworkUrl) { mutableStateOf(false) }
    val fallback = if (signIn) DesktopResources.signInBackdrop else DesktopResources.desktopBackdrop
    val resolvedArtwork = artworkUrl?.takeIf { it.isNotBlank() && !artworkFailed } ?: fallback
    val custom = !signIn && backgroundMode == "custom" && !customImage.isNullOrBlank()

    Box(modifier.fillMaxSize().background(DesktopDesign.shell)) {
        if (!custom && (signIn || backgroundMode == "art")) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val artworkHeight = if (signIn) maxHeight * 1.18f else maxHeight
                val artworkOffset = if (signIn) -maxHeight * 0.12f else 0.dp
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(resolvedArtwork)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(artworkHeight)
                        .offset(y = artworkOffset),
                    onError = { artworkFailed = true },
                )
            }
        }

        if (custom) {
            AsyncImage(
                model = customImage,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = customOpacity.coerceIn(0f, 1f),
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (signIn) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color(0xB80B0F1A),
                        0.4f to Color(0x990B0F1A),
                        1f to Color(0xD60B0F1A),
                    ),
                ),
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.horizontalGradient(
                        0f to Color(0xF2070A11),
                        0.5f to Color(0x00000000),
                        1f to Color(0xF2070A11),
                    ),
                ),
            )
        }

        if (!signIn && !custom && backgroundMode != "solid") {
            val accentAlpha = if (backgroundMode == "gradient") 0.22f else 0.07f
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to DesktopDesign.focus.copy(alpha = accentAlpha),
                        0.4f to Color.Transparent,
                        1f to Color.Transparent,
                    ),
                ),
            )
        }

        if (!signIn) {
            val shell = DesktopDesign.shell
            Box(
                Modifier.fillMaxSize().background(
                    Brush.horizontalGradient(
                        0f to shell.copy(alpha = if (custom) 0.82f else 0.92f),
                        0.34f to shell.copy(alpha = if (custom) 0.12f else 0.78f),
                        1f to shell.copy(alpha = if (custom) 0.24f else 0.94f),
                    ),
                ),
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        1f to shell.copy(alpha = if (custom) 0.18f else 0.55f),
                    ),
                ),
            )
        }
    }
}
