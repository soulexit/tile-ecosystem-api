package candea.core

// Synced from Candea (candea-core/src/main/java/candea/core/CandeaSlidingText.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.ui.Modifier

/**
 * Text too long for its place slides slowly sideways instead of being cut off (a Wi-Fi network's
 * or a headset's name on a quick action). Short text stays still. Use it on a one-line [Text].
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.candeaSlidingText(): Modifier = basicMarquee(
    iterations = Int.MAX_VALUE,
    initialDelayMillis = 1_500,
    delayMillis = 1_500,
)
