package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaLetters.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import candea.core.CandeaFontFamily
import candea.core.CandeaTheme
import java.util.Locale

/** "#" (for numbers and symbols) followed by A–Z. */
val CandeaLatinLetters: List<String> = listOf("#") + ('A'..'Z').map { it.toString() }

/**
 * The accent-outlined square that starts each letter group in an alphabetical list.
 * Tapping it should open [CandeaLetterPicker]. Pass the user's [locale] for names
 * (so Turkish "I" shows as "ı"); keep [Locale.ROOT] for app names.
 */
@Composable
fun CandeaLetterHeader(
    letter: String,
    onClick: () -> Unit,
    locale: Locale = Locale.ROOT,
    /** The square's side; the letter grows with it. */
    size: Dp = 40.dp,
    startPadding: Dp = 16.dp,
) {
    val accent = CandeaTheme.colors.accent
    Box(
        modifier = Modifier
            .padding(start = startPadding, top = 16.dp, bottom = 4.dp)
            .size(size)
            .border(2.dp, CandeaTheme.colors.accentBrush, RectangleShape)
            .clickable { onClick() },
            contentAlignment = Alignment.BottomStart,
            ) {
            Text(
            text = letter.lowercase(locale),
            fontFamily = CandeaFontFamily,
            fontWeight = FontWeight.Light,
            fontSize = (size.value * 0.65f).sp,
            style = CandeaTheme.colors.gradientText(accent),
            modifier = Modifier.padding(start = size * 0.2f, bottom = size * 0.1f),
        )
    }
}

/**
 * A group header showing an icon instead of a letter, e.g. a history icon over recently used items.
 * Same accent-outlined square as [CandeaLetterHeader]; [description] is for accessibility only.
 */
@Composable
fun CandeaIconHeader(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    size: Dp = 40.dp,
    startPadding: Dp = 16.dp,
) {
    val accent = CandeaTheme.colors.accent
    Box(
        modifier = Modifier
            .padding(start = startPadding, top = 16.dp, bottom = 4.dp)
            .size(size)
            .border(2.dp, CandeaTheme.colors.accentBrush, RectangleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.BottomStart,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = description,
            tint = accent,
            modifier = Modifier
                .padding(start = size * 0.175f, bottom = size * 0.175f)
                .size(size / 2),
        )
    }
}

/**
 * Full-screen grid of letters for jumping through an alphabetical list. Letters in
 * [activeLetters] are accent-coloured and tappable; the rest are greyed out.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CandeaLetterPicker(
    activeLetters: Set<String>,
    onLetterSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    letters: List<String> = CandeaLatinLetters,
    locale: Locale = Locale.ROOT,
) {
    val colors = CandeaTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .clickable { onDismiss() }
            .statusBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            for (letter in letters) {
                val displayLetter = if (letter == "#") "0-9" else letter.lowercase(locale)
                val active = letter in activeLetters

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .then(if (active) Modifier.background(colors.accentBrush) else Modifier.background(colors.control))
                        .clickable { if (active) onLetterSelected(letter) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = displayLetter,
                        fontFamily = CandeaFontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = if (letter == "#") 14.sp else 22.sp,
                        color = if (active) colors.textOnAccent else colors.textTertiary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
