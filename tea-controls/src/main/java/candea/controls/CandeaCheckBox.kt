package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaCheckBox.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import candea.core.CandeaIcons
import candea.core.CandeaTheme

/**
 * Windows Phone's check box: a square outline, filled with the accent and ticked when checked.
 * The tap area is 48dp around the 26dp box, so it's easy to hit beside a list item's text.
 */
@Composable
fun CandeaCheckBox(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val colors = CandeaTheme.colors
    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Checkbox,
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .then(if (checked) Modifier.background(colors.accentBrush).border(2.dp, colors.accentBrush, androidx.compose.ui.graphics.RectangleShape) else Modifier.background(colors.background).border(2.dp, colors.textPrimary)),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) Icon(painterResource(CandeaIcons.Check), null, tint = colors.textOnAccent, modifier = Modifier.size(18.dp))
        }
    }
}
