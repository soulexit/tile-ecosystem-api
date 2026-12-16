package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaMessageBox.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height as heightOf
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import candea.core.CandeaTheme
import candea.core.CandeaFontFamily

/**
 * Windows Phone's message box: a panel across the top of the screen with a title, a message
 * and two buttons (three with [otherLabel], between them), over a dimmed page. Tapping outside
 * or pressing back cancels. Draw it last in a `Box` so it covers the page. [content] goes under
 * the message, e.g. a text field for a new name.
 */
@Composable
fun CandeaMessageBox(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    cancelLabel: String = stringResource(R.string.candea_cancel),
    otherLabel: String? = null,
    onOther: () -> Unit = {},
    content: (@Composable () -> Unit)? = null,
) {
    BackHandler { onCancel() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CandeaTheme.colors.scrim)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onCancel() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CandeaTheme.colors.chrome)
                // Swallows taps so they don't reach the dimmed area behind and cancel.
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .statusBarsPadding()
                // Clear of a navigation bar or notch at the side (landscape).
                .windowInsetsPadding(
                    WindowInsets.navigationBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal),
                )
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Text(
                text = title,
                fontFamily = CandeaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                color = CandeaTheme.colors.textPrimary,
            )
            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = message,
                    fontFamily = CandeaFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    color = CandeaTheme.colors.textPrimary,
                )
            }
            if (content != null) {
                Spacer(modifier = Modifier.height(14.dp))
                content()
            }
            Spacer(modifier = Modifier.height(20.dp))
            // Side by side, no wider than a phone's row even on a wide screen.
            Row(
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().heightOf(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CandeaButton(confirmLabel, onConfirm, Modifier.weight(1f).fillMaxHeight(), compact = true)
                if (otherLabel != null) CandeaButton(otherLabel, onOther, Modifier.weight(1f).fillMaxHeight(), compact = true)
                CandeaButton(cancelLabel, onCancel, Modifier.weight(1f).fillMaxHeight(), compact = true)
            }
        }
    }
}
