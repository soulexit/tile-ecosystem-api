// The pager is still experimental in this Compose version.

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaPanorama.kt) by tools/sync_from_candea.py. Change it in Candea, not here.
@file:OptIn(ExperimentalFoundationApi::class)

package candea.controls

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.floor
import candea.core.CandeaFontFamily
import candea.core.CandeaTheme

/** At most, how far the big title moves for each section the content moves: slower, for depth. */
private const val TITLE_RATE = 0.4f

/** How much of the screen one section takes; the rest shows the next section peeking in. */
private const val SECTION_WIDTH = 0.86f

/**
 * A Windows Phone panorama: one wide page with a huge [title] that slides slower than the
 * content, and [sections] side by side, each with its own heading, the next one peeking in from
 * the right. It wraps around like a pivot, and the title glides back as the last section gives way
 * to the first. [section] draws section `index` below its heading. Shares [CandeaPivotState]
 * with the pivot (use [rememberCandeaPivotState]). [backdrop] puts the app's own pictures behind
 * it all, sliding slowly as the sections do. [footer] runs full width above the app bar (a
 * player's now playing strip).
 */
@Composable
fun CandeaPanorama(
    title: String,
    sections: List<String>,
    modifier: Modifier = Modifier,
    state: CandeaPivotState = rememberCandeaPivotState(sections.size),
    appBar: (@Composable RowScope.() -> Unit)? = null,
    backdrop: PanoramaBackdrop? = null,
    footer: (@Composable () -> Unit)? = null,
    section: @Composable ColumnScope.(index: Int) -> Unit,
) {
    Box(modifier.fillMaxSize().background(CandeaTheme.colors.background)) {
        if (backdrop != null) {
            PanoramaBackdropLayer(backdrop, { state.pager.currentPage + state.pager.currentPageOffsetFraction }, sections.size)
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                // Landscape (a short, wide screen): smaller titles, and two sections side by side.
                val compact = maxHeight < 480.dp && maxWidth > maxHeight
                val sectionWidth = if (compact) maxWidth * 0.48f else maxWidth * SECTION_WIDTH
                val sectionPx = with(LocalDensity.current) { sectionWidth.toPx() }
                val count = sections.size
                // A short title moves less, so it never slides out of view; a long one up to TITLE_RATE.
                var titleWidth by remember { mutableIntStateOf(0) }
                val titleStep = if (count > 1) {
                    ((titleWidth - sectionPx * 0.6f) / (count - 1)).coerceIn(sectionPx * 0.08f, sectionPx * TITLE_RATE)
                        // Never so far that the title leaves the screen: a third of it stays in view.
                        .coerceAtMost(titleWidth * 0.66f / (count - 1))
                } else {
                    0f
                }

                // The title, read late: it moves every frame while swiping.
                Box(Modifier.fillMaxWidth().clipToBounds()) {
                    Text(
                        text = title,
                        fontFamily = CandeaFontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = if (compact) 40.sp else 72.sp,
                        lineHeight = if (compact) 44.sp else 80.sp,
                        style = CandeaTheme.colors.gradientText(CandeaTheme.colors.textPrimary),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .wrapContentWidth(Alignment.Start, unbounded = true)
                            .padding(start = 10.dp)
                            .onSizeChanged { titleWidth = it.width }
                            .graphicsLayer {
                                val position = state.pager.currentPage + state.pager.currentPageOffsetFraction
                                val inLap = position - floor(position / count) * count
                                // Along the sections the title trails behind; past the last one it
                                // glides back to the start as the first section comes round again.
                                val steps = if (inLap <= count - 1) inLap else (count - 1) * (count - inLap)
                                translationX = -steps * titleStep
                            },
                    )
                }

                SidewaysOnly {
                HorizontalPager(
                    state = state.pager,
                    pageSize = PageSize.Fixed(sectionWidth),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = if (compact) 48.dp else 92.dp),
                    // Sections start at the top, as on Windows Phone.
                    verticalAlignment = Alignment.Top,
                ) { pagerPage ->
                    val index = pagerPage % count
                    ContentSlop { Column(Modifier.fillMaxSize()) {
                        Text(
                            text = sections[index],
                            fontFamily = CandeaFontFamily,
                            fontWeight = FontWeight.Light,
                            fontSize = if (compact) 26.sp else 36.sp,
                            lineHeight = if (compact) 30.sp else 42.sp,
                            style = CandeaTheme.colors.gradientText(CandeaTheme.colors.textPrimary),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(start = 16.dp, bottom = if (compact) 2.dp else 8.dp),
                        )
                        section(index)
                    } }
                }
                }
            }
            footer?.invoke()
            if (appBar != null) CandeaAppBar(appBar)
        }
    }
}
