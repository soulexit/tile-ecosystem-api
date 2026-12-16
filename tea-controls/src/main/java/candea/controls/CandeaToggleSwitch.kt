package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaToggleSwitch.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import candea.core.CandeaTheme
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CandeaToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbOffset by animateDpAsState(if (checked) 34.dp else 0.dp, tween(150), label = "thumb")
    // The accent (or the gradient accent) fades in as it turns on.
    val on by androidx.compose.animation.core.animateFloatAsState(if (checked) 1f else 0f, tween(150), label = "fill")

    Box(
        modifier = modifier
            .size(width = 48.dp, height = 22.dp)
            .clickable { onCheckedChange(!checked) },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(2.dp, CandeaTheme.colors.textPrimary)
                .padding(4.dp)
                .graphicsLayer { alpha = on }
                .background(CandeaTheme.colors.accentAcross),
        )
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(width = 14.dp, height = 22.dp)
                .background(CandeaTheme.colors.textPrimary),
        )
    }
}
