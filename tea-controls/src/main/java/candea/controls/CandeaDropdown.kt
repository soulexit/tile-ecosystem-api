package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaDropdown.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import candea.core.CandeaFontFamily
import candea.core.CandeaTheme

/**
 * Windows Phone's list picker for a short list: a box showing the choice; a tap opens it in place,
 * listing every option with the chosen one in the accent colour, and a tap on one picks it and
 * closes the box again. For long lists use [CandeaPickerField] and [CandeaListPickerPage].
 */
@Composable
fun <T> CandeaDropdown(
    options: List<CandeaOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    /** Starts open (renders). */
    startOpen: Boolean = false,
) {
    var open by rememberSaveable { mutableStateOf(startOpen) }
    val colors = CandeaTheme.colors
    Column(
        modifier
            .padding(vertical = 6.dp)
            .fillMaxWidth()
            .animateContentSize(tween(180))
            .border(2.dp, if (open) colors.textPrimary else colors.textSecondary),
    ) {
        if (!open) {
            Row(options.firstOrNull { it.value == selected }?.label.orEmpty(), color = colors.textPrimary) { open = true }
        } else {
            options.forEach { option ->
                val chosen = option.value == selected
                Row(option.label, color = if (chosen) colors.accent else colors.textPrimary) {
                    open = false
                    if (!chosen) onSelect(option.value)
                }
            }
        }
    }
}

@Composable
private fun Row(text: String, color: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Text(
        text = text,
        fontFamily = CandeaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        color = color,
        maxLines = 1,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    )
}
