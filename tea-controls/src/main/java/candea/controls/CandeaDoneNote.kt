package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaDoneNote.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import candea.core.CandeaFontFamily
import candea.core.CandeaIcons
import candea.core.CandeaTheme

/**
 * "✓ alarm set for 7 hours from now": what an action just did, said right where it was done
 * (under the row, beside the button) instead of in a toast elsewhere on screen. It opens out
 * smoothly and folds away again; show it for a few seconds with [rememberDoneNote].
 */
@Composable
fun CandeaDoneNote(text: String?, modifier: Modifier = Modifier) {
    // Kept while folding away, so the text doesn't vanish before the line does.
    val last = remember { mutableStateOf("") }
    if (text != null) last.value = text
    AnimatedVisibility(
        visible = text != null,
        enter = expandVertically(tween(200, easing = FastOutSlowInEasing)) + fadeIn(tween(200)),
        exit = shrinkVertically(tween(250, easing = FastOutSlowInEasing)) + fadeOut(tween(200)),
        modifier = modifier,
    ) {
        Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(CandeaIcons.Check), contentDescription = null, tint = CandeaTheme.colors.accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(last.value, fontFamily = CandeaFontFamily, fontSize = 15.sp, color = CandeaTheme.colors.textPrimary)
        }
    }
}

/**
 * A note for [CandeaDoneNote] that clears itself after [showMs]: `note.value = key to "saved"`,
 * then `CandeaDoneNote(note.value?.takeIf { it.first == myKey }?.second)` where it belongs.
 */
@Composable
fun <K> rememberDoneNote(showMs: Long = 4000): MutableState<Pair<K, String>?> {
    val note = remember { mutableStateOf<Pair<K, String>?>(null) }
    LaunchedEffect(note.value) {
        if (note.value != null) {
            delay(showMs)
            note.value = null
        }
    }
    return note
}
