// The pager is still experimental in this Compose version.

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaPivot.kt) by tools/sync_from_candea.py. Change it in Candea, not here.
@file:OptIn(ExperimentalFoundationApi::class)

package candea.controls

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import candea.core.CandeaFontFamily
import candea.core.CandeaTheme

// Enough laps that nobody swipes to the end: the pivot appears to wrap around forever.
private const val PIVOT_LAPS = 1000

/** Which pivot page is showing; use [rememberCandeaPivotState]. */
@Stable
class CandeaPivotState internal constructor(
    val pageCount: Int,
    internal val pager: PagerState,
) {
    /** The current page, 0 until [pageCount]. */
    val currentPage: Int get() = pager.currentPage % pageCount

    /** Swipes forward to [page], wrapping around like the classic design. */
    suspend fun animateToPage(page: Int) {
        val steps = (page - currentPage + pageCount) % pageCount
        pager.animateScrollToPage(pager.currentPage + steps)
    }

    /** Swipes to [page] the short way round, back or forward. */
    suspend fun animateToNearest(page: Int) {
        var steps = (page - currentPage + pageCount) % pageCount
        if (steps > pageCount / 2) steps -= pageCount
        if (steps != 0) pager.animateScrollToPage(pager.currentPage + steps)
    }
}

@Composable
fun rememberCandeaPivotState(pageCount: Int, initialPage: Int = 0): CandeaPivotState {
    val pager = rememberPagerState(initialPage = PIVOT_LAPS / 2 * pageCount + initialPage) { PIVOT_LAPS * pageCount }
    return remember(pager, pageCount) { CandeaPivotState(pageCount, pager) }
}

/**
 * A classic pivot: small uppercase [appTitle], a row of large page [titles] with the
 * current one first and the rest trailing off-screen, and swipeable pages that wrap around.
 * [page] draws page `index`; tapping a title jumps to it. An optional [header] sits between the
 * app title and the page titles (e.g. a big clock), and an optional [appBar] stays put while swiping.
 */
@Composable
fun CandeaPivot(
    appTitle: String,
    titles: List<String>,
    modifier: Modifier = Modifier,
    state: CandeaPivotState = rememberCandeaPivotState(titles.size),
    appBar: (@Composable RowScope.() -> Unit)? = null,
    /** Items under the app bar's buttons when it's expanded. */
    appBarMenu: List<CandeaMenuItem> = emptyList(),
    header: (@Composable ColumnScope.() -> Unit)? = null,
    page: @Composable (index: Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CandeaTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Text(
            text = appTitle,
            fontFamily = CandeaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = CandeaTheme.colors.textPrimary,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp),
        )
        if (header != null) Column(Modifier.padding(horizontal = 16.dp), content = header)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState(), enabled = false)
                .padding(start = 12.dp, top = 4.dp, bottom = 8.dp),
        ) {
            for (offset in titles.indices) {
                val index = (state.currentPage + offset) % titles.size
                Text(
                    text = titles[index],
                    fontFamily = CandeaFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = 44.sp,
                    style = if (offset == 0) CandeaTheme.colors.gradientText(CandeaTheme.colors.textPrimary) else androidx.compose.ui.text.TextStyle(color = CandeaTheme.colors.textTertiary),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .clickable { scope.launch { state.animateToPage(index) } }
                        .padding(horizontal = 4.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
            }
        }
        SidewaysOnly {
            HorizontalPager(
                state = state.pager,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                // Pages start at the top, as in the classic design (the pager centres them by default).
                verticalAlignment = Alignment.Top,
            ) { pagerPage ->
                ContentSlop { page(pagerPage % state.pageCount) }
            }
        }
        if (appBar != null || appBarMenu.isNotEmpty()) CandeaAppBar(appBar ?: {}, appBarMenu)
    }
}

/**
 * The pager takes a swipe only once it has gone clearly sideways ([PAGER_SLOP] times the usual
 * distance), so a slightly slanted swipe scrolls the list on the page straight away instead of
 * turning the page first. The pages themselves keep the usual distance ([ContentSlop]).
 */
@Composable
internal fun SidewaysOnly(content: @Composable () -> Unit) {
    val usual = LocalViewConfiguration.current
    CompositionLocalProvider(LocalUsualViewConfiguration provides usual, LocalViewConfiguration provides SlopTimes(usual, PAGER_SLOP), content = content)
}

/** Inside a [SidewaysOnly] pager: the usual touch distances again for the page's own lists and taps. */
@Composable
internal fun ContentSlop(content: @Composable () -> Unit) {
    val usual = LocalUsualViewConfiguration.current ?: LocalViewConfiguration.current
    CompositionLocalProvider(LocalViewConfiguration provides usual, content = content)
}

private const val PAGER_SLOP = 3f

private val LocalUsualViewConfiguration = staticCompositionLocalOf<ViewConfiguration?> { null }

private class SlopTimes(private val base: ViewConfiguration, factor: Float) : ViewConfiguration by base {
    override val touchSlop: Float = base.touchSlop * factor
}
