package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaScrollWheel.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import candea.core.CandeaFontFamily
import candea.core.CandeaIcons
import candea.core.CandeaTheme
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

private val WHEEL_ITEM_HEIGHT = 84.dp
private const val WHEEL_VISIBLE_ITEMS = 5
private val WHEEL_COMPACT_ITEM_HEIGHT = 60.dp
private const val WHEEL_COMPACT_VISIBLE_ITEMS = 3
private const val LOOP_ROUNDS = 400

/**
 * A Windows Phone scroll wheel: a column of square cells that snaps so one sits in the middle.
 * [onSelected] reports the centred index as it changes. Draw each cell with [cell], usually
 * [CandeaWheelCell]. Put several side by side (each with `Modifier.weight(1f)`) for a picker.
 * A [looping] wheel goes round and round (after 23 comes 00); [onSelected] then gets how far it
 * has turned from index 0 of where it started, so it can go below 0 or past [count] (24 = the
 * next day's 00): take `Math.floorMod(it, count)` for the cell.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CandeaScrollWheel(
    count: Int,
    initialIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    /** Smaller cells, three in view, for pickers with more than one row of wheels. */
    compact: Boolean = false,
    looping: Boolean = false,
    cell: @Composable (index: Int, selected: Boolean) -> Unit,
) {
    // A looping wheel is many rounds long, starting in the middle one: too many to reach the end.
    val base = if (looping) count * (LOOP_ROUNDS / 2) else 0
    val itemHeight = if (compact) WHEEL_COMPACT_ITEM_HEIGHT else WHEEL_ITEM_HEIGHT
    val visible = if (compact) WHEEL_COMPACT_VISIBLE_ITEMS else WHEEL_VISIBLE_ITEMS
    val state = rememberLazyListState(initialFirstVisibleItemIndex = base + initialIndex)
    val currentOnSelected by rememberUpdatedState(onSelected)
    val centerIndex by remember {
        derivedStateOf {
            val info = state.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - center) }?.index ?: (base + initialIndex)
        }
    }

    LaunchedEffect(centerIndex) { currentOnSelected(centerIndex - base) }

    LazyColumn(
        state = state,
        flingBehavior = rememberSnapFlingBehavior(state),
        contentPadding = PaddingValues(vertical = itemHeight * (visible / 2)),
        modifier = modifier.height(itemHeight * visible),
    ) {
        items(if (looping) count * LOOP_ROUNDS else count) { item ->
            val index = item % count
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .padding(vertical = 3.dp),
            ) {
                cell(index, item == centerIndex)
            }
        }
    }
}

/** A wheel cell: big [primary] text top-left, optional small [secondary] text bottom-left; accent when selected. */
@Composable
fun CandeaWheelCell(primary: String, secondary: String?, selected: Boolean, compact: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(if (selected) Modifier.background(CandeaTheme.colors.accentBrush) else Modifier.background(CandeaTheme.colors.control))
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Text(
            text = primary,
            fontFamily = CandeaFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (compact) 20.sp else 28.sp,
            color = if (selected) CandeaTheme.colors.textOnAccent else CandeaTheme.colors.textSecondary,
            modifier = Modifier.align(Alignment.TopStart),
        )
        if (secondary != null) {
            Text(
                text = secondary,
                fontFamily = CandeaFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = if (compact) 11.sp else 13.sp,
                lineHeight = if (compact) 12.sp else 16.sp,
                color = if (selected) CandeaTheme.colors.textOnAccent else CandeaTheme.colors.textSecondary,
                maxLines = 1,
                modifier = Modifier.align(Alignment.BottomStart),
            )
        }
    }
}

/** Full-screen date picker: day, month and year wheels, with done and cancel in the app bar. */
@Composable
fun CandeaDatePickerPage(
    appTitle: String,
    initial: LocalDate,
    onDone: (LocalDate) -> Unit,
    onCancel: () -> Unit,
    title: String = stringResource(R.string.candea_choose_date),
) {
    val years = remember { (minOf(initial.year, LocalDate.now().year) - 1..LocalDate.now().year + 10).toList() }
    var year by remember { mutableStateOf(initial.year) }
    var month by remember { mutableStateOf(initial.monthValue) }
    var day by remember { mutableStateOf(initial.dayOfMonth) }
    val daysInMonth = YearMonth.of(year, month).lengthOfMonth()
    val safeDay = day.coerceAtMost(daysInMonth)

    CandeaPage(
        appTitle = appTitle,
        title = title,
        appBar = {
            CandeaAppBarButton(CandeaIcons.Check, stringResource(R.string.candea_done)) { onDone(LocalDate.of(year, month, safeDay)) }
            CandeaAppBarButton(CandeaIcons.Close, stringResource(R.string.candea_cancel)) { onCancel() }
        },
    ) {
        WheelRow {
            // Re-created when the month length changes so the selection stays valid.
            key(daysInMonth) {
                CandeaScrollWheel(
                    count = daysInMonth,
                    initialIndex = safeDay - 1,
                    onSelected = { day = it + 1 },
                    modifier = Modifier.weight(1f),
                ) { index, selected ->
                    val weekday = LocalDate.of(year, month, index + 1).dayOfWeek
                        .getDisplayName(TextStyle.SHORT, Locale.getDefault()).lowercase()
                    CandeaWheelCell((index + 1).toString(), weekday, selected)
                }
            }
            CandeaScrollWheel(
                count = 12,
                initialIndex = month - 1,
                onSelected = { month = it + 1 },
                modifier = Modifier.weight(1f),
            ) { index, selected ->
                val name = Month.of(index + 1).getDisplayName(TextStyle.FULL, Locale.getDefault()).lowercase()
                CandeaWheelCell("%02d".format(index + 1), name, selected)
            }
            CandeaScrollWheel(
                count = years.size,
                initialIndex = years.indexOf(initial.year).coerceAtLeast(0),
                onSelected = { year = years[it] },
                modifier = Modifier.weight(1f),
            ) { index, selected ->
                CandeaWheelCell(years[index].toString(), null, selected)
            }
        }
    }
}

/** Full-screen time picker: hour and minute wheels (plus am/pm unless [use24Hour]). */
@Composable
fun CandeaTimePickerPage(
    appTitle: String,
    initial: LocalTime,
    use24Hour: Boolean,
    onDone: (LocalTime) -> Unit,
    onCancel: () -> Unit,
    title: String = stringResource(R.string.candea_choose_time),
) {
    var hour by remember { mutableStateOf(initial.hour) }
    var minute by remember { mutableStateOf(initial.minute) }

    CandeaPage(
        appTitle = appTitle,
        title = title,
        appBar = {
            CandeaAppBarButton(CandeaIcons.Check, stringResource(R.string.candea_done)) { onDone(LocalTime.of(hour, minute)) }
            CandeaAppBarButton(CandeaIcons.Close, stringResource(R.string.candea_cancel)) { onCancel() }
        },
    ) {
        WheelRow {
            if (use24Hour) {
                CandeaScrollWheel(
                    count = 24,
                    initialIndex = initial.hour,
                    onSelected = { hour = it },
                    modifier = Modifier.weight(1f),
                ) { index, selected -> CandeaWheelCell("%02d".format(index), null, selected) }
            } else {
                // Index 0..11 maps to 12, 1, 2 ... 11.
                CandeaScrollWheel(
                    count = 12,
                    initialIndex = initial.hour % 12,
                    onSelected = { hour = (if (hour >= 12) 12 else 0) + it },
                    modifier = Modifier.weight(1f),
                ) { index, selected -> CandeaWheelCell(if (index == 0) "12" else index.toString(), null, selected) }
            }
            CandeaScrollWheel(
                count = 60,
                initialIndex = initial.minute,
                onSelected = { minute = it },
                modifier = Modifier.weight(1f),
            ) { index, selected -> CandeaWheelCell("%02d".format(index), null, selected) }
            if (!use24Hour) {
                CandeaScrollWheel(
                    count = 2,
                    initialIndex = if (initial.hour >= 12) 1 else 0,
                    onSelected = { hour = hour % 12 + if (it == 1) 12 else 0 },
                    modifier = Modifier.weight(1f),
                ) { index, selected -> CandeaWheelCell(stringResource(if (index == 0) R.string.candea_am else R.string.candea_pm), null, selected) }
            }
        }
    }
}

/**
 * Date and time on one page: day, month and year wheels in one row, hour and minute (plus am/pm
 * unless [use24Hour]) in the row under it, smaller than the date or time pickers' own.
 */
@Composable
fun CandeaDateTimePickerPage(
    appTitle: String,
    initial: LocalDateTime,
    use24Hour: Boolean,
    onDone: (LocalDateTime) -> Unit,
    onCancel: () -> Unit,
    title: String = stringResource(R.string.candea_choose_date_time),
) {
    val years = remember { (minOf(initial.year, LocalDate.now().year)..LocalDate.now().year + 10).toList() }
    var year by remember { mutableStateOf(initial.year) }
    var month by remember { mutableStateOf(initial.monthValue) }
    var day by remember { mutableStateOf(initial.dayOfMonth) }
    var hour by remember { mutableStateOf(initial.hour) }
    var minute by remember { mutableStateOf(initial.minute) }
    val daysInMonth = YearMonth.of(year, month).lengthOfMonth()
    val safeDay = day.coerceAtMost(daysInMonth)
    val locale = Locale.getDefault()

    CandeaPage(
        appTitle = appTitle,
        title = title,
        appBar = {
            CandeaAppBarButton(CandeaIcons.Check, stringResource(R.string.candea_done)) { onDone(LocalDateTime.of(year, month, safeDay, hour, minute)) }
            CandeaAppBarButton(CandeaIcons.Close, stringResource(R.string.candea_cancel)) { onCancel() }
        },
    ) {
        Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.Center) {
            WheelLabel(stringResource(R.string.candea_date))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                key(daysInMonth) {
                    CandeaScrollWheel(daysInMonth, safeDay - 1, { day = it + 1 }, Modifier.weight(1f), compact = true) { index, selected ->
                        val weekday = LocalDate.of(year, month, index + 1).dayOfWeek.getDisplayName(TextStyle.SHORT, locale).lowercase(locale)
                        CandeaWheelCell((index + 1).toString(), weekday, selected, compact = true)
                    }
                }
                CandeaScrollWheel(12, month - 1, { month = it + 1 }, Modifier.weight(1f), compact = true) { index, selected ->
                    val name = Month.of(index + 1).getDisplayName(TextStyle.FULL, locale).lowercase(locale)
                    CandeaWheelCell("%02d".format(index + 1), name, selected, compact = true)
                }
                CandeaScrollWheel(years.size, years.indexOf(initial.year).coerceAtLeast(0), { year = years[it] }, Modifier.weight(1f), compact = true) { index, selected ->
                    CandeaWheelCell(years[index].toString(), null, selected, compact = true)
                }
            }
            Spacer(Modifier.height(20.dp))
            WheelLabel(stringResource(R.string.candea_time))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (use24Hour) {
                    CandeaScrollWheel(24, initial.hour, { hour = it }, Modifier.weight(1f), compact = true) { index, selected ->
                        CandeaWheelCell("%02d".format(index), null, selected, compact = true)
                    }
                } else {
                    CandeaScrollWheel(12, initial.hour % 12, { hour = (if (hour >= 12) 12 else 0) + it }, Modifier.weight(1f), compact = true) { index, selected ->
                        CandeaWheelCell(if (index == 0) "12" else index.toString(), null, selected, compact = true)
                    }
                }
                CandeaScrollWheel(60, initial.minute, { minute = it }, Modifier.weight(1f), compact = true) { index, selected ->
                    CandeaWheelCell("%02d".format(index), null, selected, compact = true)
                }
                if (use24Hour) {
                    // Keeps the hour and minute under the day and month.
                    Spacer(Modifier.weight(1f))
                } else {
                    CandeaScrollWheel(2, if (initial.hour >= 12) 1 else 0, { hour = hour % 12 + if (it == 1) 12 else 0 }, Modifier.weight(1f), compact = true) { index, selected ->
                        CandeaWheelCell(stringResource(if (index == 0) R.string.candea_am else R.string.candea_pm), null, selected, compact = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun WheelLabel(text: String) {
    Text(
        text,
        fontFamily = CandeaFontFamily, fontSize = 15.sp, color = CandeaTheme.colors.textSecondary,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@Composable
private fun androidx.compose.foundation.layout.ColumnScope.WheelRow(
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    Row(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
