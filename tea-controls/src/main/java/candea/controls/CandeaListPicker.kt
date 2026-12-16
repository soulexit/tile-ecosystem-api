package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaListPicker.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import candea.core.CandeaFontFamily
import candea.core.CandeaTheme

/** One choice in a [CandeaListPickerPage]: what the user reads, and the value it stands for. */
data class CandeaOption<T>(val label: String, val value: T)

/**
 * Windows Phone's full-screen list picker: large lowercase choices, the selected one in the
 * accent colour. Tapping a choice calls [onSelect] straight away (there's no done button).
 * Open it from a [CandeaPickerField] and handle back to close it.
 */
@Composable
fun <T> CandeaListPickerPage(
    appTitle: String,
    title: String,
    options: List<CandeaOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val accent = CandeaTheme.colors.accent
    CandeaPage(appTitle = appTitle, title = title) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            items(options) { option ->
                Text(
                    text = option.label,
                    fontFamily = CandeaFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = 28.sp,
                    style = if (option.value == selected) CandeaTheme.colors.gradientText(accent) else androidx.compose.ui.text.TextStyle(color = CandeaTheme.colors.textPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(option.value) }
                        .padding(vertical = 10.dp),
                )
            }
        }
    }
}
