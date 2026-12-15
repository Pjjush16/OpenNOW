package com.opencloudgaming.opennow

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

/**
 * Ad-free fork: appearance customization is free. If a legacy call site still reaches
 * this offer, grant the unlock immediately instead of loading a rewarded ad.
 */
@Composable
internal fun AppearanceUnlockOffer(
    onEarned: () -> Unit,
    isCurrentDestination: () -> Boolean = { true },
) {
    LaunchedEffect(Unit) {
        if (isCurrentDestination()) onEarned()
    }
}
