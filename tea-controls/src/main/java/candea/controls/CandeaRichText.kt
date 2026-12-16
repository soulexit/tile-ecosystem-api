package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaRichText.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration

/** A style [CandeaRichTextField] can put on text. */
enum class RichFormat { Bold, Italic, Bullets, Numbers }

/**
 * The text behind [CandeaRichTextField], kept as plain text with a little markdown, as chat apps do:
 * `**bold**`, `*italic*`, "• " bullets and "1. " numbered lines. The markers are hidden on screen.
 * Pure functions, so they can be tested without a screen.
 */
object CandeaRichText {
    const val BULLET = "• "
    /** A check box in a list, open or ticked: in to-dos, list items can be ticked off one by one. */
    const val BOX = "☐ "
    const val BOX_DONE = "☑ "
    private val NUMBERED = Regex("""^(\d{1,3})\. """)
    // What people type to start a list, as in chat apps: "*", "-", "1-", "1)" then a space.
    private val NUMBER_START = Regex("""^(\d{1,3})[-.)]$""")

    /** Where the styles fall in a text: content ranges, and the marker characters that are hidden. */
    class Parsed(val bold: List<IntRange>, val italic: List<IntRange>, val markers: BooleanArray)

    fun parse(text: String): Parsed {
        val markers = BooleanArray(text.length)
        val bold = mutableListOf<IntRange>()
        val italic = mutableListOf<IntRange>()
        var lineStart = 0
        while (lineStart <= text.length) {
            val lineEnd = text.indexOf('\n', lineStart).let { if (it < 0) text.length else it }
            // **bold**: any non-blank text between two pairs on one line.
            var i = lineStart
            while (i < lineEnd - 1) {
                if (text[i] == '*' && text[i + 1] == '*') {
                    val close = text.indexOf("**", i + 2)
                    if (close in (i + 3)..(lineEnd - 2) && text.substring(i + 2, close).isNotBlank()) {
                        markers[i] = true; markers[i + 1] = true; markers[close] = true; markers[close + 1] = true
                        bold += (i + 2) until close
                        i = close + 2
                        continue
                    }
                }
                i++
            }
            // *italic*: a single star not inside a word and not before a space ("5 * 3" stays as it is).
            var open = -1
            i = lineStart
            while (i < lineEnd) {
                if (text[i] == '*' && !markers[i]) {
                    if (open >= 0 && i > open + 1 && text.substring(open + 1, i).isNotBlank()) {
                        markers[open] = true; markers[i] = true
                        italic += (open + 1) until i
                        open = -1
                    } else if (i + 1 < lineEnd && !text[i + 1].isWhitespace() && (i == lineStart || !text[i - 1].isLetterOrDigit())) {
                        open = i
                    }
                }
                i++
            }
            lineStart = lineEnd + 1
        }
        return Parsed(bold, italic, markers)
    }

    /** [text] as it's shown: markers gone, styles on. */
    class Rendered(val text: AnnotatedString, val mapping: OffsetMapping)

    fun render(text: String): Rendered {
        val parsed = parse(text)
        val toShown = IntArray(text.length + 1)
        var shown = 0
        for (i in text.indices) {
            toShown[i] = shown
            if (!parsed.markers[i]) shown++
        }
        toShown[text.length] = shown
        // Back to the text: the first position showing there, so typing at the end of a styled
        // word continues its style and typing at its start doesn't, like a word processor.
        val toText = IntArray(shown + 1) { -1 }
        for (i in text.length downTo 0) toText[toShown[i]] = i
        val annotated = buildAnnotatedString {
            for (i in text.indices) if (!parsed.markers[i]) append(text[i])
            parsed.bold.forEach { addStyle(SpanStyle(fontWeight = FontWeight.Bold), toShown[it.first], toShown[it.last + 1]) }
            parsed.italic.forEach { addStyle(SpanStyle(fontStyle = FontStyle.Italic), toShown[it.first], toShown[it.last + 1]) }
            // Ticked items are struck through, like a done to-do.
            var lineStart = 0
            for (line in text.split('\n')) {
                val box = boxAt(line)
                if (box >= 0 && line.startsWith(BOX_DONE, box)) {
                    addStyle(SpanStyle(textDecoration = TextDecoration.LineThrough), toShown[lineStart + box + BOX_DONE.length], toShown[lineStart + line.length])
                }
                lineStart += line.length + 1
            }
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = toShown[offset.coerceIn(0, text.length)]
            override fun transformedToOriginal(offset: Int) = toText[offset.coerceIn(0, shown)]
        }
        return Rendered(annotated, mapping)
    }

    /** How [text] looks, for showing it outside the field (lists, previews). */
    fun annotated(text: String): AnnotatedString = render(text).text

    /** [text] without its markers, for notifications and tiles. */
    fun plain(text: String): String = render(text).text.text

    /** The formats at the cursor (or the whole selection), to light up the format buttons. */
    fun formatsAt(value: TextFieldValue): Set<RichFormat> {
        val parsed = parse(value.text)
        val sel = value.selection
        fun inside(ranges: List<IntRange>) = ranges.any { r ->
            if (sel.collapsed) sel.start in (r.first + 1)..(r.last + 1) else sel.min >= r.first && sel.max <= r.last + 1
        }
        val line = lineAt(value.text, sel.min)
        return buildSet {
            if (inside(parsed.bold)) add(RichFormat.Bold)
            if (inside(parsed.italic)) add(RichFormat.Italic)
            if (isBulletLine(line)) add(RichFormat.Bullets)
            if (NUMBERED.containsMatchIn(line)) add(RichFormat.Numbers)
        }
    }

    private fun lineAt(text: String, offset: Int): String {
        val start = text.lastIndexOf('\n', (offset - 1).coerceAtLeast(0)).let { if (offset == 0 || it < 0) 0 else it + 1 }
        val end = text.indexOf('\n', offset).let { if (it < 0) text.length else it }
        return text.substring(start, end)
    }

    /** Where a line's check box is ("☐ milk", "2. ☐ milk"), or -1 without one. */
    private fun boxAt(line: String): Int {
        val start = NUMBERED.find(line)?.value?.length ?: 0
        return if (line.startsWith(BOX, start) || line.startsWith(BOX_DONE, start)) start else -1
    }

    private fun isBulletLine(line: String) = line.startsWith(BULLET) || boxAt(line) == 0

    /** A list item with a check box: its line in the text, its own text (still with styles), and whether it's ticked. */
    class CheckItem(val line: Int, val text: String, val done: Boolean)

    /** The check box items in [text], in order. */
    fun checkItems(text: String): List<CheckItem> = text.split('\n').mapIndexedNotNull { i, line ->
        val box = boxAt(line)
        if (box < 0) null else CheckItem(i, line.substring(box + BOX.length), line.startsWith(BOX_DONE, box))
    }

    /** [text] without its check box items: what's left to show as a to-do's title. */
    fun withoutCheckItems(text: String): String = text.split('\n').filter { boxAt(it) < 0 }.joinToString("\n").trim()

    /** Ticks or unticks the check box on [line] of [text]. */
    fun toggleCheck(text: String, line: Int): String = text.split('\n').mapIndexed { i, l ->
        val box = boxAt(l)
        if (i != line || box < 0) l
        else l.substring(0, box) + (if (l.startsWith(BOX_DONE, box)) BOX else BOX_DONE) + l.substring(box + BOX.length)
    }.joinToString("\n")

    private fun marker(format: RichFormat) = if (format == RichFormat.Bold) "**" else "*"

    /**
     * Applies a format button to [value]. Bold and italic wrap (or unwrap) the selection; with no
     * selection, a cursor inside styled text steps out of it, and otherwise the next typing gets
     * the style: the answer's `pending` is true then, and [typed] does the wrapping.
     */
    fun toggle(value: TextFieldValue, format: RichFormat, checklists: Boolean = false): Pair<TextFieldValue, Boolean> = when (format) {
        RichFormat.Bullets, RichFormat.Numbers -> toggleList(value, format, checklists) to false
        else -> toggleStyle(value, format)
    }

    private fun toggleStyle(value: TextFieldValue, format: RichFormat): Pair<TextFieldValue, Boolean> {
        val text = value.text
        val m = marker(format)
        val parsed = parse(text)
        val ranges = if (format == RichFormat.Bold) parsed.bold else parsed.italic
        val sel = value.selection
        if (sel.collapsed) {
            val c = sel.start
            val span = ranges.firstOrNull { c in it.first..(it.last + 1) } ?: return value to true
            return when (c) {
                span.last + 1 -> value.copy(selection = TextRange(c + m.length)) to false
                span.first -> value.copy(selection = TextRange(c - m.length)) to false
                // In the middle: end the style here and start it again after.
                else -> TextFieldValue(text.substring(0, c) + m + m + text.substring(c), TextRange(c + m.length)) to false
            }
        }
        // The selection is exactly a styled run: take the style off.
        ranges.firstOrNull { it.first == sel.min && it.last + 1 == sel.max }?.let { r ->
            val unwrapped = text.substring(0, r.first - m.length) + text.substring(r.first, r.last + 1) + text.substring(r.last + 1 + m.length)
            return TextFieldValue(unwrapped, TextRange(sel.min - m.length, sel.max - m.length)) to false
        }
        // Wrap each line of the selection on its own, since styles stop at line ends.
        val builder = StringBuilder()
        var pos = sel.min
        builder.append(text, 0, sel.min)
        var added = 0
        while (pos < sel.max) {
            val lineEnd = text.indexOf('\n', pos).let { if (it < 0 || it > sel.max) sel.max else it }
            val part = text.substring(pos, lineEnd)
            if (part.isNotBlank()) {
                val lead = part.length - part.trimStart().length
                val trail = part.length - part.trimEnd().length
                builder.append(part, 0, lead).append(m).append(part.trim()).append(m).append(part, part.length - trail, part.length)
                added += 2 * m.length
            } else {
                builder.append(part)
            }
            if (lineEnd < sel.max) builder.append('\n')
            pos = lineEnd + 1
        }
        builder.append(text, sel.max, text.length)
        // One run: keep its text selected, inside the markers, so the next button press undoes it.
        val selection = if (added == 2 * m.length && text.substring(sel.min, sel.max).let { it == it.trim() && '\n' !in it }) {
            TextRange(sel.min + m.length, sel.max + m.length)
        } else {
            TextRange(sel.min, sel.max + added)
        }
        return TextFieldValue(builder.toString(), selection) to false
    }

    private fun toggleList(value: TextFieldValue, format: RichFormat, checklists: Boolean): TextFieldValue {
        val text = value.text
        val sel = value.selection
        val first = text.lastIndexOf('\n', (sel.min - 1).coerceAtLeast(0)).let { if (sel.min == 0 || it < 0) 0 else it + 1 }
        val last = text.indexOf('\n', sel.max).let { if (it < 0) text.length else it }
        val lines = text.substring(first, last).split('\n')
        val bare = lines.map { stripList(it) }
        val all = lines.all { if (format == RichFormat.Bullets) isBulletLine(it) else NUMBERED.containsMatchIn(it) }
        val box = if (checklists) BOX else ""
        val changed = bare.mapIndexed { i, line ->
            when {
                all -> line
                format == RichFormat.Bullets -> (if (checklists) BOX else BULLET) + line
                else -> "${i + 1}. $box$line"
            }
        }.joinToString("\n")
        val newText = text.substring(0, first) + changed + text.substring(last)
        // The cursor keeps its place in the line's own text.
        val cursor = if (sel.collapsed) {
            val oldLine = lines.first()
            val inLine = sel.start - first - (oldLine.length - bare.first().length)
            val newLine = changed.substringBefore('\n')
            first + (newLine.length - bare.first().length) + inLine.coerceAtLeast(0)
        } else {
            -1
        }
        val selection = if (cursor >= 0) TextRange(cursor) else TextRange(first, first + changed.length)
        return renumber(TextFieldValue(newText, selection))
    }

    private fun stripList(line: String): String {
        val rest = NUMBERED.find(line)?.let { line.substring(it.value.length) } ?: line
        return when {
            rest.startsWith(BULLET) -> rest.removePrefix(BULLET)
            rest.startsWith(BOX) || rest.startsWith(BOX_DONE) -> rest.substring(BOX.length)
            else -> rest
        }
    }

    /**
     * Tidies what was just typed into [old] to make [new]: "* " or "- " at a line's start becomes a
     * bullet and "1- " a numbered line; Enter in a list starts the next item, and Enter on an empty
     * item ends the list. With [pending] formats, the typed text gets them. With [checklists], lists
     * get check boxes, and putting the cursor on one (a tap) ticks it.
     */
    fun typed(old: TextFieldValue, new: TextFieldValue, pending: Set<RichFormat> = emptySet(), checklists: Boolean = false): TextFieldValue {
        val text = new.text
        val c = new.selection.start
        if (checklists && text == old.text && new.selection.collapsed && new.selection != old.selection) {
            val lineStart = text.lastIndexOf('\n', (c - 1).coerceAtLeast(0)).let { if (c == 0 || it < 0) 0 else it + 1 }
            val box = boxAt(lineAt(text, c))
            if (box >= 0 && c - lineStart in box..box + 1) {
                val line = text.substring(0, lineStart).count { it == '\n' }
                // The cursor goes after the box, so the next tap there ticks it again.
                return TextFieldValue(toggleCheck(text, line), TextRange(lineStart + box + BOX.length))
            }
        }
        val inserted = text.length - old.text.length
        val isInsert = new.selection.collapsed && inserted > 0 && c >= inserted &&
            text.removeRange(c - inserted, c) == old.text
        if (!isInsert) {
            if (inserted < 0) return renumber(dropEmptyStyle(new))
            return renumber(new)
        }
        val added = text.substring(c - inserted, c)
        if (pending.isNotEmpty() && '\n' !in added && added.isNotBlank()) {
            val open = (if (RichFormat.Bold in pending) "**" else "") + (if (RichFormat.Italic in pending) "*" else "")
            val close = open.reversed()
            val wrapped = text.substring(0, c - inserted) + open + added + close + text.substring(c)
            return TextFieldValue(wrapped, TextRange(c + open.length))
        }
        if (added == " ") {
            val lineStart = text.lastIndexOf('\n', c - 2).let { if (it < 0) 0 else it + 1 }
            val start = text.substring(lineStart, c - 1)
            if (start == "*" || start == "-") {
                val bullet = if (checklists) BOX else BULLET
                return TextFieldValue(text.substring(0, lineStart) + bullet + text.substring(c), TextRange(lineStart + bullet.length))
            }
            NUMBER_START.find(start)?.let { match ->
                val label = "${match.groupValues[1]}. " + (if (checklists) BOX else "")
                return renumber(TextFieldValue(text.substring(0, lineStart) + label + text.substring(c), TextRange(lineStart + label.length)))
            }
        }
        if (added == "\n") {
            val lineStart = text.lastIndexOf('\n', c - 2).let { if (it < 0) 0 else it + 1 }
            val line = text.substring(lineStart, c - 1)
            val number = NUMBERED.find(line)
            val hasBox = boxAt(line) >= 0
            val label = when {
                line.startsWith(BULLET) -> BULLET
                hasBox && number == null -> BOX
                number != null -> "${number.groupValues[1].toInt() + 1}. " + (if (hasBox) BOX else "")
                else -> null
            }
            if (label != null) {
                return if (stripList(line).isBlank()) {
                    // Enter on an empty item: the list ends, and the line is plain again.
                    renumber(TextFieldValue(text.substring(0, lineStart) + text.substring(c), TextRange(lineStart)))
                } else {
                    renumber(TextFieldValue(text.substring(0, c) + label + text.substring(c), TextRange(c + label.length)))
                }
            }
        }
        return renumber(new)
    }

    // Backspacing the last letter of a styled word leaves its markers with nothing inside: drop them.
    private fun dropEmptyStyle(value: TextFieldValue): TextFieldValue {
        val text = value.text
        val c = value.selection.start
        if (!value.selection.collapsed) return value
        for (m in listOf("**", "*")) {
            if (c >= m.length && c + m.length <= text.length &&
                text.regionMatches(c - m.length, m, 0, m.length) && text.regionMatches(c, m, 0, m.length) &&
                !parse(text).markers[c]
            ) {
                return TextFieldValue(text.removeRange(c - m.length, c + m.length), TextRange(c - m.length))
            }
        }
        return value
    }

    /** Numbers each run of numbered lines in order from its first number, keeping the cursor in place. */
    fun renumber(value: TextFieldValue): TextFieldValue {
        val lines = value.text.split('\n')
        var expected = -1
        val out = StringBuilder()
        var start = value.selection.start
        var end = value.selection.end
        var pos = 0
        var changed = false
        lines.forEachIndexed { i, line ->
            val match = NUMBERED.find(line)
            var newLine = line
            if (match == null) {
                expected = -1
            } else {
                val n = match.groupValues[1].toInt()
                if (expected < 0) expected = n
                if (n != expected) {
                    newLine = "$expected. " + line.substring(match.value.length)
                    val delta = newLine.length - line.length
                    if (start > pos) start += delta
                    if (end > pos) end += delta
                    changed = true
                }
                expected++
            }
            out.append(newLine)
            if (i < lines.lastIndex) out.append('\n')
            pos += newLine.length + 1
        }
        return if (changed) TextFieldValue(out.toString(), TextRange(start, end)) else value
    }
}
