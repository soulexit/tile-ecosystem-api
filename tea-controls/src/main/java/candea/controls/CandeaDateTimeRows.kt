package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaDateTimeRows.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import candea.core.CandeaFontFamily
import candea.core.CandeaIcons
import candea.core.CandeaTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

/**
 * When something happens, as two rows: "date: tomorrow" and "time: 07:30", each with its glyph.
 * Tapping a row slides its wheels open under it (the other closes); tapping it again closes them.
 * Values change as the wheels turn. Leave [date] or [time] null to show only the other row.
 * The date reads "today" or "tomorrow" when it is, else the full date. The time wheels go round,
 * and turning the hours past midnight moves the date too.
 */
@Composable
fun CandeaDateTimeRows(
    date: LocalDate?,
    time: LocalTime?,
    use24Hour: Boolean,
    onDate: (LocalDate) -> Unit,
    onTime: (LocalTime) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
    /** The earliest day the wheels offer (e.g. today for an alarm). */
    earliest: LocalDate? = null,
) {
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val locale = LocalConfiguration.current.locales[0]
    Column(modifier) {
        if (date != null) {
            val text = when (date) {
                today -> stringResource(R.string.candea_today)
                today.plusDays(1) -> stringResource(R.string.candea_tomorrow)
                else -> date.format(DateTimeFormatter.ofPattern(if (date.year == today.year) "EEEE, d MMMM" else "d MMMM yyyy, EEE", locale)).lowercase(locale)
            }
            ValueRow(stringResource(R.string.candea_date_label), text, CandeaIcons.Calendar, open == DATE) { open = if (open == DATE) null else DATE }
            AnimatedVisibility(open == DATE, enter = expandVertically(tween(200)) + fadeIn(tween(150)), exit = shrinkVertically(tween(160)) + fadeOut(tween(100))) {
                DateWheels(date, earliest, onDate)
            }
        }
        if (time != null) {
            val text = time.format(DateTimeFormatter.ofPattern(if (use24Hour) "HH:mm" else "h:mm a", locale)).lowercase(locale)
            ValueRow(stringResource(R.string.candea_time_label), text, CandeaIcons.Clock, open == TIME) { open = if (open == TIME) null else TIME }
            AnimatedVisibility(open == TIME, enter = expandVertically(tween(200)) + fadeIn(tween(150)), exit = shrinkVertically(tween(160)) + fadeOut(tween(100))) {
                TimeWheels(time, date, earliest, use24Hour, onTime, onDate)
            }
        }
    }
}

private const val DATE = "date"
private const val TIME = "time"

@Composable
private fun ValueRow(label: String, value: String, icon: Int, open: Boolean, onClick: () -> Unit) {
    val colors = CandeaTheme.colors
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontFamily = CandeaFontFamily, fontSize = 24.sp, fontWeight = FontWeight.Light, style = colors.gradientText(colors.accent))
        Spacer(Modifier.width(8.dp))
        Text(value, fontFamily = CandeaFontFamily, fontSize = 24.sp, fontWeight = FontWeight.Light, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Icon(painterResource(icon), null, tint = if (open) colors.accent else colors.textSecondary, modifier = Modifier.padding(start = 8.dp).size(24.dp))
    }
}

@Composable
private fun DateWheels(date: LocalDate, earliest: LocalDate?, onDate: (LocalDate) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val first = minOf(earliest?.year ?: (LocalDate.now().year - 1), date.year)
    val years = (first..LocalDate.now().year + 10).toList()
    val daysInMonth = YearMonth.of(date.year, date.month).lengthOfMonth()
    fun set(year: Int = date.year, month: Int = date.monthValue, day: Int = date.dayOfMonth) {
        val safe = LocalDate.of(year, month, day.coerceAtMost(YearMonth.of(year, month).lengthOfMonth()))
        val chosen = if (earliest != null && safe.isBefore(earliest)) earliest else safe
        if (chosen != date) onDate(chosen)
    }
    Row(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        key(daysInMonth, date.year, date.monthValue) {
            CandeaScrollWheel(daysInMonth, date.dayOfMonth - 1, { set(day = it + 1) }, Modifier.weight(1f), compact = true) { index, selected ->
                val weekday = LocalDate.of(date.year, date.month, index + 1).dayOfWeek.getDisplayName(TextStyle.SHORT, locale).lowercase(locale)
                CandeaWheelCell((index + 1).toString(), weekday, selected, compact = true)
            }
        }
        key(date.year) {
            CandeaScrollWheel(12, date.monthValue - 1, { set(month = it + 1) }, Modifier.weight(1f), compact = true) { index, selected ->
                CandeaWheelCell("%02d".format(index + 1), Month.of(index + 1).getDisplayName(TextStyle.FULL, locale).lowercase(locale), selected, compact = true)
            }
        }
        CandeaScrollWheel(years.size, years.indexOf(date.year).coerceAtLeast(0), { set(year = years[it]) }, Modifier.weight(1f), compact = true) { index, selected ->
            CandeaWheelCell(years[index].toString(), null, selected, compact = true)
        }
    }
}

/**
 * Hour and minute wheels (and am/pm). Both go round; turning the hours past midnight moves [date]
 * to the next day (or back to the day before, not before [earliest]), as a clock's hands would.
 */
@Composable
private fun TimeWheels(time: LocalTime, date: LocalDate?, earliest: LocalDate?, use24Hour: Boolean, onTime: (LocalTime) -> Unit, onDate: (LocalDate) -> Unit) {
    // Where the wheels started: hours are counted from that day's midnight, so 24 is the next day's 00.
    val startDate = remember { date }
    val startHour = remember { time.hour }
    var turned by remember { mutableIntStateOf(startHour) }
    var shift by remember { mutableIntStateOf(0) }
    fun set(total: Int = turned + shift, minute: Int = time.minute) {
        val hour = Math.floorMod(total, 24)
        val chosen = LocalTime.of(hour, minute)
        if (startDate != null) {
            val day = startDate.plusDays(Math.floorDiv(total, 24).toLong()).let { if (earliest != null && it.isBefore(earliest)) earliest else it }
            if (day != date) onDate(day)
        }
        if (chosen != time) onTime(chosen)
    }
    Row(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CandeaScrollWheel(24, startHour, { turned = it; set() }, Modifier.weight(1f), compact = true, looping = true) { index, selected ->
            val label = if (use24Hour) "%02d".format(index) else (if (index % 12 == 0) 12 else index % 12).toString()
            CandeaWheelCell(label, null, selected, compact = true)
        }
        CandeaScrollWheel(60, time.minute, { set(minute = Math.floorMod(it, 60)) }, Modifier.weight(1f), compact = true, looping = true) { index, selected ->
            CandeaWheelCell("%02d".format(index), null, selected, compact = true)
        }
        if (use24Hour) {
            Spacer(Modifier.weight(1f))
        } else {
            // Re-made when the hours pass noon or midnight, so it shows the right half of the day.
            key(time.hour >= 12) {
                CandeaScrollWheel(2, if (time.hour >= 12) 1 else 0, { pm ->
                    val hour = Math.floorMod(turned + shift, 24)
                    if (pm == 1 && hour < 12) shift += 12
                    if (pm == 0 && hour >= 12) shift -= 12
                    set()
                }, Modifier.weight(1f), compact = true) { index, selected ->
                    CandeaWheelCell(stringResource(if (index == 0) R.string.candea_am else R.string.candea_pm), null, selected, compact = true)
                }
            }
        }
    }
}
