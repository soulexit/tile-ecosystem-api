package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaRichTextField.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import candea.core.CandeaIcons
import candea.core.CandeaTheme

/**
 * A multi-line text box with bold, italic, bullets and numbered lists, picked from the buttons above
 * it or typed as in chat apps: "* " or "- " starts a bullet, "1- " a numbered list, `**bold**` and
 * `*italic*` style a word. With `checklists`, list items get check boxes. The text stays plain with those markers ([CandeaRichText]), hidden on screen.
 */
@Composable
fun CandeaRichTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
    placeholder: String? = null,
    minLines: Int = 4,
    /** Lists get check boxes, ticked with a tap (a to-do's steps). */
    checklists: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    // Bold or italic picked with nothing selected: the next letters typed get it.
    var pending by remember { mutableStateOf(emptySet<RichFormat>()) }
    val active = CandeaRichText.formatsAt(value) + pending

    Column(modifier) {
        Row(Modifier.padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                Triple(RichFormat.Bold, CandeaIcons.TextBold, R.string.candea_format_bold),
                Triple(RichFormat.Italic, CandeaIcons.TextItalic, R.string.candea_format_italic),
                Triple(RichFormat.Bullets, CandeaIcons.BulletList, R.string.candea_format_bullets),
                Triple(RichFormat.Numbers, CandeaIcons.NumberList, R.string.candea_format_numbers),
            ).forEach { (format, icon, label) ->
                FormatButton(icon, stringResource(label), format in active) {
                    if (format in pending) {
                        pending = pending - format
                    } else {
                        val (changed, wantsPending) = CandeaRichText.toggle(value, format, checklists)
                        if (wantsPending) pending = pending + format
                        if (changed != value) onValueChange(changed)
                    }
                }
            }
        }
        BasicTextField(
            value = value,
            onValueChange = { new ->
                val tidied = CandeaRichText.typed(value, new, pending, checklists)
                // The style applies to what's typed next only; moving the cursor drops it.
                if (new.text != value.text || new.selection != value.selection) pending = emptySet()
                onValueChange(if (tidied.text != new.text) tidied.copy(composition = null) else tidied)
            },
            minLines = minLines,
            textStyle = candeaFieldTextStyle(),
            cursorBrush = SolidColor(CandeaTheme.colors.accent),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            visualTransformation = RichTransformation,
            decorationBox = { inner -> CandeaFieldPlaceholder(placeholder, value.text.isEmpty(), inner) },
            modifier = fieldModifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused }
                .candeaFieldFrame(focused),
        )
    }
}

private object RichTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val rendered = CandeaRichText.render(text.text)
        return TransformedText(rendered.text, rendered.mapping)
    }
}

/** A square format button: outlined, filled with the accent while its format is on. */
@Composable
private fun FormatButton(@DrawableRes icon: Int, label: String, on: Boolean, onClick: () -> Unit) {
    val colors = CandeaTheme.colors
    Box(
        Modifier
            .size(44.dp)
            .background(if (on) colors.accent else colors.background)
            .border(2.dp, if (on) colors.accent else colors.textSecondary)
            // Not focusable, so the text box keeps the keyboard.
            .clickable(role = Role.Button, onClickLabel = label) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), label, tint = if (on) colors.textOnAccent else colors.textPrimary, modifier = Modifier.size(20.dp))
    }
}
