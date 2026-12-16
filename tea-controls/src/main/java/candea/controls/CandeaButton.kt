package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaButton.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import candea.core.CandeaFontFamily
import candea.core.CandeaTheme

/**
 * Windows Phone's button: a square-cornered outline with a lowercase label; it fills with the
 * accent colour while pressed. Give it a width (e.g. `Modifier.weight(1f)`) to fill a row.
 */
@Composable
fun CandeaButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** Smaller, for buttons beside other content (message boxes, a progress panel). */
    compact: Boolean = false,
) {
    val colors = CandeaTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val content = if (enabled) colors.textPrimary else colors.textTertiary
    Box(
        modifier = modifier
            .heightIn(min = if (compact) 40.dp else 56.dp)
            .then(
                if (pressed) Modifier.background(colors.accentBrush).border(if (compact) 2.dp else 3.dp, colors.accentBrush, androidx.compose.ui.graphics.RectangleShape)
                else Modifier.background(if (compact) androidx.compose.ui.graphics.Color.Transparent else colors.background).border(if (compact) 2.dp else 3.dp, content),
            )
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = if (compact) 6.dp else 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = CandeaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (compact) 16.sp else 18.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = if (pressed) colors.textOnAccent else content,
        )
    }
}
