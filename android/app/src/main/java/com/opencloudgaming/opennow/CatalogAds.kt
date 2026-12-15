package com.opencloudgaming.opennow

import androidx.activity.ComponentActivity
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/*
 * Ad-free fork.
 *
 * The upstream Android client ships AdMob native catalog ads, a queue banner, and a
 * rewarded ad used to unlock appearance customization. This fork intentionally keeps
 * the composable call sites API-compatible but never requests or renders an ad.
 */

internal class AdConsent {
    val showPrivacyChoices: Boolean = false
    val canRequestAds: Boolean = false
    val refreshing: Boolean = false
    val showingForm: Boolean = false

    fun refresh(activity: ComponentActivity) = Unit
}

internal class CatalogAdAccess(
    val activity: ComponentActivity,
    val consent: AdConsent = AdConsent(),
) {
    val canShowAds: Boolean = false
}

internal class CatalogAdSlots(
    val gameCount: Int = 0,
    val interval: Int = 0,
)

internal const val CATALOG_AD_CONTENT_TYPE = "catalog-native-ad"

internal fun catalogGameGridIndex(gameIndex: Int, adInterval: Int?, headerCount: Int): Int =
    headerCount + gameIndex

internal fun canShowCatalogAds(state: OpenNowUiState): Boolean = false

@Composable
internal fun rememberCatalogAdAccess(enabled: Boolean, topPage: AppPage?): CatalogAdAccess? = null

@Composable
internal fun CatalogAdPrivacyOptions(access: CatalogAdAccess?) = Unit

@Composable
internal fun rememberCatalogNativeAds(
    access: CatalogAdAccess?,
    gameCount: Int,
    grid: androidx.compose.foundation.lazy.grid.LazyGridState,
): CatalogAdSlots? = null

internal fun LazyGridScope.catalogTopAdItem(access: CatalogAdAccess?, page: AppPage) = Unit

@Composable
internal fun CatalogTopAdRow(access: CatalogAdAccess?, page: AppPage, modifier: Modifier = Modifier) = Unit

internal fun LazyGridScope.catalogGameItems(
    games: List<GameInfo>,
    ads: CatalogAdSlots?,
    gameContentType: String,
    gameContent: @Composable LazyGridItemScope.(GameInfo) -> Unit,
) {
    items(games, key = { it.id }, contentType = { gameContentType }, itemContent = gameContent)
}

@Composable
internal fun CatalogAdRow(ad: Any?, compact: Boolean, modifier: Modifier = Modifier) = Unit
