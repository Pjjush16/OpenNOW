package com.opencloudgaming.opennow

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

private val qtHomeRailItems = listOf(
    QtNavItem("store", "Store", "desktop-nav-store.svg"),
    QtNavItem("library", "Library", "desktop-nav-library.svg"),
    QtNavItem("settings", "Settings", "desktop-nav-settings.svg"),
)

/**
 * First real Qt desktop surface. The old catalog page is not reused here: the
 * backdrop, rail, header, hero and shelves all follow the QML metrics so a
 * landscape tablet/TV opens straight into a desktop-looking home.
 */
@Composable
internal fun QtDesktopHomeScreen(
    state: OpenNowUiState,
    onNavigate: (AppPage) -> Unit,
    onSelectGame: (GameInfo) -> Unit,
    onPlayGame: (GameInfo) -> Unit,
    onSearchChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var railExpanded by remember { mutableStateOf(false) }
    val query = state.catalogSearch.trim()
    val allGames = remember(state.games, state.catalogResult.games, query) {
        (state.games + state.catalogResult.games)
            .distinctBy { it.id }
            .filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }
    }
    val hero = allGames.firstOrNull()
    val heroArt = remember(context, hero?.id) { gameTvBannerImageUrl(context, hero) }
    val jumpGames = allGames.take(10)
    val favouriteGames = (state.libraryGames.ifEmpty { allGames }).take(10)
    val libraryGames = state.libraryGames.ifEmpty { allGames }.take(10)

    Box(modifier.fillMaxSize()) {
        DesktopBackdrop(artworkUrl = heroArt)

        Column(Modifier.fillMaxSize().padding(start = DesktopDesign.railCollapsedWidth)) {
                QtDesktopTopBar(
                    title = "Home",
                    subtitle = "Your library",
                    searchPlaceholder = "Search your library",
                    searchQuery = state.catalogSearch,
                    onSearchQueryChange = onSearchChange,
                    onSearchSubmit = {},
                )
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    QtHomeHero(
                        game = hero,
                        artwork = heroArt,
                        onPlay = { hero?.let(onPlayGame) },
                        onDetails = { hero?.let(onSelectGame) },
                    )
                    if (state.loadingGames && allGames.isEmpty()) {
                        QtHomeShelf(title = "Jump back in", games = emptyList(), loading = true, onSelectGame = onSelectGame)
                        QtHomeShelf(title = "Favourites", games = emptyList(), loading = true, onSelectGame = onSelectGame)
                    } else {
                        QtHomeShelf(title = "Jump back in", games = jumpGames, onSelectGame = onSelectGame)
                        QtHomeShelf(title = "Favourites", games = favouriteGames, onSelectGame = onSelectGame)
                        QtHomeShelf(title = "Your library", games = libraryGames, onSelectGame = onSelectGame)
                    }
                }
        }

        QtDesktopNavigationRail(
                expanded = railExpanded,
                selectedRoute = when (state.page) {
                    AppPage.Library -> "library"
                    AppPage.Settings -> "settings"
                    else -> "store"
                },
                onToggleExpanded = { railExpanded = !railExpanded },
                onNavigate = { route ->
                    railExpanded = false
                    onNavigate(
                        when (route) {
                            "library" -> AppPage.Library
                            "settings" -> AppPage.Settings
                            else -> AppPage.Home
                        },
                    )
                },
                consoleModeOn = false,
                onConsoleMode = {},
                onProfile = { onNavigate(AppPage.Settings) },
                items = qtHomeRailItems,
                modifier = Modifier.align(Alignment.CenterStart),
            )
    }
}

@Composable
private fun QtHomeHero(
    game: GameInfo?,
    artwork: String?,
    onPlay: () -> Unit,
    onDetails: () -> Unit,
) {
    BoxWithConstraints(
        Modifier
            .fillMaxWidth(0.80f)
            .heightIn(max = 344.dp)
            .aspectRatio(16f / 5f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1A2030)),
    ) {
        if (artwork != null) {
            AsyncImage(
                model = artwork,
                contentDescription = game?.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            AsyncImage(
                model = DesktopResources.desktopBackdrop,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.45f to Color(0x44101624),
                    1f to Color(0xE60B0F1A),
                ),
            ),
        )
        Column(
            Modifier.align(Alignment.BottomStart).padding(start = 24.dp, bottom = 16.dp, end = 24.dp),
        ) {
            Text(
                text = if (game == null) "LOADING YOUR LIBRARY" else "PLAY ON GEFORCE NOW",
                color = DesktopDesign.focus,
                fontFamily = DesktopDesign.mono,
                fontWeight = FontWeight.SemiBold,
                fontSize = DesktopDesign.microSize,
                letterSpacing = 0.7.sp,
            )
            Text(
                text = game?.title ?: "Your library is ready",
                color = DesktopDesign.text,
                fontFamily = DesktopDesign.display,
                fontWeight = FontWeight.Black,
                fontSize = 30.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 5.dp),
            )
            Text(
                text = game?.description?.takeIf { it.isNotBlank() }
                    ?: "Pick a game from your library and start streaming.",
                color = DesktopDesign.textMuted,
                fontFamily = DesktopDesign.body,
                fontSize = DesktopDesign.captionSize,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp).fillMaxWidth(0.62f),
            )
            Row(
                Modifier.padding(top = 14.dp).height(DesktopDesign.controlHeight),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QtHomeButton("Resume", primary = true, onClick = onPlay)
                QtHomeButton("Details", primary = false, onClick = onDetails)
            }
        }
    }
}

@Composable
private fun QtHomeButton(label: String, primary: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .height(38.dp)
            .width(if (primary) 110.dp else 88.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(if (primary) DesktopDesign.focus else Color(0x14FFFFFF))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (primary) Color(0xFF08111C) else DesktopDesign.text,
            fontFamily = DesktopDesign.body,
            fontWeight = FontWeight.Bold,
            fontSize = DesktopDesign.captionSize,
        )
    }
}

@Composable
private fun QtHomeShelf(
    title: String,
    games: List<GameInfo>,
    onSelectGame: (GameInfo) -> Unit,
    loading: Boolean = false,
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                color = DesktopDesign.text,
                fontFamily = DesktopDesign.display,
                fontWeight = FontWeight.Black,
                fontSize = DesktopDesign.headingSize,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "See all  ›",
                color = DesktopDesign.textMuted,
                fontFamily = DesktopDesign.body,
                fontWeight = FontWeight.Bold,
                fontSize = DesktopDesign.smallSize,
            )
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val gap = 14.dp
            val count = if (games.isEmpty() && loading) 8 else games.size.coerceAtMost(10)
            if (count > 0) {
                val cardWidth = (maxWidth - gap * (count - 1)) / count
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    repeat(count) { index ->
                        val game = games.getOrNull(index)
                        val cardModifier = Modifier
                            .width(cardWidth)
                            .aspectRatio(112f / 168f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DesktopDesign.panel.copy(alpha = 0.86f))
                        if (game != null) {
                            val image = remember(context, game.id) {
                                catalogCardImageUrl(game, tvProfile = false, requestWidth = 512)
                            }
                            Box(cardModifier.clickable { onSelectGame(game) }) {
                                if (image != null) {
                                    AsyncImage(
                                        model = image,
                                        contentDescription = game.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Box(
                                    Modifier.fillMaxSize().background(
                                        Brush.verticalGradient(
                                            0.5f to Color.Transparent,
                                            1f to Color(0x99000000),
                                        ),
                                    ),
                                )
                                Text(
                                    text = game.title,
                                    color = DesktopDesign.text,
                                    fontFamily = DesktopDesign.body,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = DesktopDesign.smallSize,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(8.dp),
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "No games yet. Sign in or refresh your library.",
                    color = DesktopDesign.textMuted,
                    fontFamily = DesktopDesign.body,
                    fontSize = DesktopDesign.bodySize,
                )
            }
        }
    }
}
