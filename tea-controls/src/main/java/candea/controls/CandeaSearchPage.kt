package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaSearchPage.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import candea.core.CandeaFontFamily
import candea.core.CandeaTheme

/**
 * A list's search (the app bar's search button): a page with a field, the keyboard up, and what
 * matches under it as it's typed. [results] draws the matches (use [candea.core.CandeaSearch.find]);
 * with [nothingFound], "nothing found" shows instead.
 */
@Composable
fun CandeaSearchPage(
    appTitle: String,
    title: String,
    query: String,
    onQuery: (String) -> Unit,
    onClose: () -> Unit,
    placeholder: String? = null,
    nothingFound: Boolean = false,
    /** Off in renders, where no keyboard comes up. */
    focusField: Boolean = true,
    results: @Composable ColumnScope.() -> Unit,
) {
    BackHandler { onClose() }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (focusField) runCatching { focus.requestFocus() } }
    CandeaPage(appTitle = appTitle, title = title) {
        CandeaTextField(
            query, onQuery, Modifier.padding(horizontal = 16.dp).focusRequester(focus),
            placeholder = placeholder,
            imeAction = ImeAction.Search,
        )
        Box(Modifier.weight(1f).padding(top = 8.dp)) {
            if (nothingFound) {
                Text(
                    stringResource(R.string.candea_search_none),
                    fontFamily = CandeaFontFamily, fontSize = 18.sp, color = CandeaTheme.colors.textTertiary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            } else {
                androidx.compose.foundation.layout.Column { results() }
            }
        }
    }
}
