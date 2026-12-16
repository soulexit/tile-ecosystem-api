package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaFields.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import candea.core.CandeaFontFamily
import candea.core.CandeaTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CandeaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    /** The keyboard's action key (send, search…); [onImeAction] runs when it's pressed. */
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: (() -> Unit)? = null,
    /** Dimmed text shown while the field is empty: an example, or what goes in it. */
    placeholder: String? = null,
    minLines: Int = 1,
) {
    val accent = CandeaTheme.colors.accent
    var focused by remember { mutableStateOf(false) }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = maxLines == 1,
        maxLines = maxLines,
        minLines = minLines,
        textStyle = candeaFieldTextStyle(),
        cursorBrush = SolidColor(accent),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        keyboardActions = if (onImeAction == null) KeyboardActions.Default else KeyboardActions(onAny = { onImeAction() }),
        decorationBox = { inner -> CandeaFieldPlaceholder(placeholder, value.isEmpty(), inner, singleLine = maxLines == 1) },
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .candeaFieldFrame(focused),
    )
}

/** The text style inside Candea's text fields. */
@Composable
internal fun candeaFieldTextStyle() = TextStyle(
    fontFamily = CandeaFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 18.sp,
    color = CandeaTheme.colors.fieldText,
)

/** A text field's box: light when idle, with an accent border when focused, as in the classic design. */
@Composable
internal fun Modifier.candeaFieldFrame(focused: Boolean): Modifier = this
    .background(if (focused) CandeaTheme.colors.fieldBackgroundFocused else CandeaTheme.colors.fieldBackground)
    .border(2.dp, if (focused) CandeaTheme.colors.accent else Color.Transparent)
    .padding(horizontal = 10.dp, vertical = 10.dp)

/** The field's text, with [placeholder] dimmed behind it while [empty]. */
@Composable
internal fun CandeaFieldPlaceholder(placeholder: String?, empty: Boolean, inner: @Composable () -> Unit, singleLine: Boolean = false) {
    Box {
        if (empty && placeholder != null) {
            Text(
                text = placeholder,
                style = candeaFieldTextStyle().copy(color = CandeaTheme.colors.fieldText.copy(alpha = 0.45f)),
                maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
        }
        inner()
    }
}

@Composable
fun CandeaPickerField(
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, CandeaTheme.colors.textSecondary)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(
            text = value,
            fontFamily = CandeaFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            color = CandeaTheme.colors.textPrimary,
            maxLines = 1,
        )
    }
}
