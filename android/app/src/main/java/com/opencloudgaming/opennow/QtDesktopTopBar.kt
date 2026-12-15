package com.opencloudgaming.opennow

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 64dp desktop top bar from `DesktopShell.qml`.
 * The caller already owns the 72dp content inset; this composable starts at
 * x=0 of the content column, so the title lands 96dp from the window edge.
 */
@Composable
internal fun QtDesktopTopBar(
    title: String,
    subtitle: String? = null,
    searchPlaceholder: String? = null,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onSearchSubmit: () -> Unit = {},
    modifier: Modifier = Modifier,
    barHeight: androidx.compose.ui.unit.Dp = DesktopDesign.topBarHeight,
    titleSize: androidx.compose.ui.unit.TextUnit = DesktopDesign.titleSize,
    trailing: @Composable (() -> Unit)? = null,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(barHeight)
            .background(DesktopDesign.shell.copy(alpha = 0.66f)),
    ) {
        Row(
            Modifier.fillMaxWidth().height(barHeight).padding(start = 24.dp, end = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = DesktopDesign.text,
                    fontFamily = DesktopDesign.display,
                    fontWeight = FontWeight.Black,
                    fontSize = titleSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle.uppercase(),
                        color = DesktopDesign.textMuted,
                        fontFamily = DesktopDesign.mono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = DesktopDesign.captionSize,
                        letterSpacing = 0.45.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 10.dp),
                    )
                }
            }

            if (searchPlaceholder != null) {
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = DesktopDesign.textMuted,
                        fontFamily = DesktopDesign.body,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = DesktopDesign.bodySize,
                    ),
                    cursorBrush = SolidColor(DesktopDesign.focus),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                    modifier = Modifier.width(300.dp).height(DesktopDesign.controlHeight),
                    decorationBox = { inner ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(DesktopDesign.controlHeight)
                                .background(Color(0x59000000), androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                .border(1.dp, DesktopDesign.seam, androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                .padding(start = 11.dp, end = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DesktopSvg(
                                path = DesktopResources.icon("desktop-search.svg"),
                                tint = DesktopDesign.textMuted,
                                modifier = Modifier.size(14.dp),
                            )
                            Box(Modifier.width(9.dp))
                            Box(Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = searchPlaceholder,
                                        color = DesktopDesign.textMuted,
                                        fontFamily = DesktopDesign.body,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = DesktopDesign.bodySize,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                inner()
                            }
                        }
                    },
                )
            }

            trailing?.invoke()
        }

        // 1dp seam under the header.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(DesktopDesign.seam),
        )
    }
}
