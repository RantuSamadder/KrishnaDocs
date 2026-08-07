package com.example.localdocs.data

/**
 * A single word plus which styles are active for it. Splitting all the way
 * down to word level (rather than stopping at "runs") keeps both the
 * on-screen preview and the PDF word-wrapping logic simple and consistent.
 *
 * Supported markup, same idea as most note apps but text-based so it can be
 * typed on any keyboard:
 *   **bold**      *italic*      _underline_      "- " at line start = bullet
 *   "[c]" at line start = center-aligned line      "[r]" = right-aligned
 *   (no marker = left-aligned, the default)
 */
data class StyledWord(
    val text: String,
    val bold: Boolean,
    val italic: Boolean,
    val underline: Boolean
)

/** Paragraph-level (whole line) alignment. Left is the implicit default. */
enum class LineAlignment { LEFT, CENTER, RIGHT }

private const val ALIGN_CENTER_MARKER = "[c]"
private const val ALIGN_RIGHT_MARKER = "[r]"

fun isBulletLine(line: String): Boolean = line.trimStart().startsWith("- ")

fun bulletLineContent(line: String): String = line.trimStart().removePrefix("- ")

/** Reads the alignment marker (if any) at the start of [line]. */
fun lineAlignment(line: String): LineAlignment {
    val trimmed = line.trimStart()
    return when {
        trimmed.startsWith(ALIGN_CENTER_MARKER) -> LineAlignment.CENTER
        trimmed.startsWith(ALIGN_RIGHT_MARKER) -> LineAlignment.RIGHT
        else -> LineAlignment.LEFT
    }
}

/** Returns [line] with any leading alignment marker removed. */
fun stripAlignmentMarker(line: String): String {
    val trimmed = line.trimStart()
    return when {
        trimmed.startsWith(ALIGN_CENTER_MARKER) -> trimmed.removePrefix(ALIGN_CENTER_MARKER)
        trimmed.startsWith(ALIGN_RIGHT_MARKER) -> trimmed.removePrefix(ALIGN_RIGHT_MARKER)
        else -> line
    }
}

/** Returns [line] re-marked with [alignment] (replacing any marker it already had). */
fun withAlignmentMarker(line: String, alignment: LineAlignment): String {
    val stripped = stripAlignmentMarker(line)
    return when (alignment) {
        LineAlignment.LEFT -> stripped
        LineAlignment.CENTER -> "$ALIGN_CENTER_MARKER$stripped"
        LineAlignment.RIGHT -> "$ALIGN_RIGHT_MARKER$stripped"
    }
}

fun parseLineToWords(line: String): List<StyledWord> {
    var bold = false
    var italic = false
    var underline = false
    val words = mutableListOf<StyledWord>()
    val current = StringBuilder()

    fun flushWord() {
        if (current.isNotEmpty()) {
            words.add(StyledWord(current.toString(), bold, italic, underline))
            current.clear()
        }
    }

    var i = 0
    while (i < line.length) {
        when {
            line.startsWith("**", i) -> {
                bold = !bold
                i += 2
            }
            line[i] == '*' -> {
                italic = !italic
                i += 1
            }
            line[i] == '_' -> {
                underline = !underline
                i += 1
            }
            line[i] == ' ' -> {
                flushWord()
                i += 1
            }
            else -> {
                current.append(line[i])
                i += 1
            }
        }
    }
    flushWord()
    return words
}

/** Which inline styles are "on" at some point in a line — used to show accurate toolbar state. */
data class StyleState(val bold: Boolean, val italic: Boolean, val underline: Boolean)

/**
 * Replays the exact same toggle rules as [parseLineToWords], but only up to
 * [index] within [line], to report which inline styles would apply to text
 * typed right there. Lets the toolbar reflect the true state at the cursor
 * even with nothing selected, instead of always showing "off".
 */
fun styleStateBeforeIndex(line: String, index: Int): StyleState {
    var bold = false
    var italic = false
    var underline = false
    var i = 0
    val end = index.coerceIn(0, line.length)
    while (i < end) {
        when {
            line.startsWith("**", i) -> {
                bold = !bold
                i += 2
            }
            line[i] == '*' -> {
                italic = !italic
                i += 1
            }
            line[i] == '_' -> {
                underline = !underline
                i += 1
            }
            else -> i += 1
        }
    }
    return StyleState(bold, italic, underline)
}

/**
 * Precise marker-boundary checks for the inline style markers ("**", "*",
 * "_"). A naive `text.startsWith("*")` would also match text wrapped in
 * "**" — since "*" is a literal prefix of "**" — which used to make the
 * Bold/Italic buttons cross-trigger on each other's markup. These treat
 * "*" and "**" as distinct so each marker only ever matches its own kind.
 */
fun startsWithExactMarker(text: String, marker: String): Boolean {
    if (!text.startsWith(marker)) return false
    if (marker == "*") return !text.startsWith("**")
    return true
}

fun endsWithExactMarker(text: String, marker: String): Boolean {
    if (!text.endsWith(marker)) return false
    if (marker == "*") return !text.endsWith("**")
    return true
}

/** Whether [text] is wrapped in exactly one pair of [marker], front and back, with no cross-match. */
fun isExactlyWrapped(text: String, marker: String): Boolean =
    startsWithExactMarker(text, marker) && endsWithExactMarker(text, marker) && text.length >= marker.length * 2
