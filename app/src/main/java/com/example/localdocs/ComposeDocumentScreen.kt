package com.example.localdocs

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignLeft
import androidx.compose.material.icons.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatClear
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.localdocs.data.LineAlignment
import com.example.localdocs.data.bulletLineContent
import com.example.localdocs.data.isBulletLine
import com.example.localdocs.data.isExactlyWrapped
import com.example.localdocs.data.lineAlignment
import com.example.localdocs.data.parseLineToWords
import com.example.localdocs.data.stripAlignmentMarker
import com.example.localdocs.data.styleStateBeforeIndex
import com.example.localdocs.data.withAlignmentMarker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeDocumentScreen(viewModel: FileViewModel, editId: Long?, onDone: () -> Unit) {
    var heading by remember { mutableStateOf("") }
    var body by remember { mutableStateOf(TextFieldValue("")) }
    var saving by remember { mutableStateOf(false) }
    var showPreview by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(editId == null) }

    LaunchedEffect(editId) {
        if (editId != null) {
            val doc = viewModel.getDocument(editId)
            heading = doc?.sourceHeading ?: doc?.title.orEmpty()
            body = TextFieldValue(doc?.sourceBody.orEmpty())
            loaded = true
        }
    }

    // --- Formatting helpers -------------------------------------------------
    //
    // Bold/Italic/Underline:
    //   - Select text first, then tap a style -> wraps the selection
    //     (tapping again removes it). A selection spanning multiple lines
    //     wraps *each line's* portion independently, since the preview and
    //     PDF renderer both parse styles one line at a time — a marker
    //     opened on one line and closed on another would silently break
    //     everything in between.
    //   - No selection: tap a style -> drops an empty marker pair at the
    //     cursor and places the cursor between them, so whatever you type
    //     next comes out in that style.
    //   - Buttons light up to match the true state: with a selection, only
    //     when every non-blank line in it is fully wrapped; with just a
    //     cursor, based on what style is "on" right at that position.
    // Bullet / alignment are paragraph-level: with a selection they apply to
    // every line the selection touches (turning a whole block into a list,
    // or aligning a whole paragraph); with just a cursor, to that one line.
    // Clear formatting strips bold/italic/underline markers from a
    // selection, leaving bullets/alignment untouched.

    /** Expands [selection] out to the full line(s) it touches, as [start, end) text indices. */
    fun lineRangeFor(selection: TextRange): IntRange {
        val text = body.text
        val from = selection.min
        val to = selection.max
        val lineStart = text.lastIndexOf('\n', (from - 1).coerceAtLeast(0)).let { if (it == -1) 0 else it + 1 }
        val searchFrom = if (to > from) to - 1 else from
        val lineEnd = text.indexOf('\n', searchFrom).let { if (it == -1) text.length else it }
        return lineStart..lineEnd
    }

    fun applyMarker(marker: String) {
        val text = body.text
        val sel = body.selection

        if (sel.collapsed) {
            // Nothing selected: start a new styled run right at the cursor.
            val cursor = sel.start
            val newText = text.substring(0, cursor) + marker + marker + text.substring(cursor)
            body = TextFieldValue(newText, selection = TextRange(cursor + marker.length))
            return
        }

        val start = sel.min
        val end = sel.max
        val selectedText = text.substring(start, end)

        val newSelected = if (!selectedText.contains('\n')) {
            if (isExactlyWrapped(selectedText, marker)) {
                selectedText.removePrefix(marker).removeSuffix(marker)
            } else {
                "$marker$selectedText$marker"
            }
        } else {
            val lines = selectedText.split("\n")
            val nonBlank = lines.filter { it.isNotBlank() }
            val allWrapped = nonBlank.isNotEmpty() && nonBlank.all { isExactlyWrapped(it, marker) }
            lines.joinToString("\n") { line ->
                when {
                    line.isBlank() -> line
                    allWrapped -> line.removePrefix(marker).removeSuffix(marker)
                    isExactlyWrapped(line, marker) -> line // leave already-styled lines alone
                    else -> "$marker$line$marker"
                }
            }
        }

        val newText = text.substring(0, start) + newSelected + text.substring(end)
        body = TextFieldValue(newText, selection = TextRange(start, start + newSelected.length))
    }

    /** Whether [marker] is "active" right now — fully wrapping the selection, or on at the cursor. */
    fun isMarkerActive(marker: String): Boolean {
        val sel = body.selection
        val text = body.text
        if (sel.collapsed) {
            val cursor = sel.start
            val lineStart = text.lastIndexOf('\n', (cursor - 1).coerceAtLeast(0)).let { if (it == -1) 0 else it + 1 }
            val state = styleStateBeforeIndex(text.substring(lineStart), cursor - lineStart)
            return when (marker) {
                "**" -> state.bold
                "*" -> state.italic
                "_" -> state.underline
                else -> false
            }
        }
        val lines = text.substring(sel.min, sel.max).split("\n").filter { it.isNotBlank() }
        return lines.isNotEmpty() && lines.all { isExactlyWrapped(it, marker) }
    }

    fun clearInlineFormatting() {
        val sel = body.selection
        if (sel.collapsed) return // needs a selection so it's unambiguous what to strip
        val text = body.text
        val start = sel.min
        val end = sel.max
        val cleared = text.substring(start, end).replace("**", "").replace("*", "").replace("_", "")
        val newText = text.substring(0, start) + cleared + text.substring(end)
        body = TextFieldValue(newText, selection = TextRange(start, start + cleared.length))
    }

    fun toggleBullet() {
        val text = body.text
        val sel = body.selection
        val range = lineRangeFor(sel)
        val block = text.substring(range.first, range.last)
        val lines = block.split("\n")
        val nonBlank = lines.filter { it.isNotBlank() }
        val allBulleted = nonBlank.isNotEmpty() && nonBlank.all { isBulletLine(stripAlignmentMarker(it)) }

        val newBlock = lines.joinToString("\n") { line ->
            if (line.isBlank()) {
                line
            } else {
                val alignment = lineAlignment(line)
                val withoutAlign = stripAlignmentMarker(line)
                val newWithoutAlign = when {
                    allBulleted -> if (isBulletLine(withoutAlign)) bulletLineContent(withoutAlign) else withoutAlign
                    isBulletLine(withoutAlign) -> withoutAlign
                    else -> "- $withoutAlign"
                }
                withAlignmentMarker(newWithoutAlign, alignment)
            }
        }

        val newText = text.substring(0, range.first) + newBlock + text.substring(range.last)
        val newSelection = if (sel.collapsed) {
            val delta = newBlock.length - block.length
            TextRange((sel.start + delta).coerceIn(range.first, range.first + newBlock.length))
        } else {
            TextRange(range.first, range.first + newBlock.length)
        }
        body = TextFieldValue(newText, selection = newSelection)
    }

    fun isBulletActive(): Boolean {
        val range = lineRangeFor(body.selection)
        val lines = body.text.substring(range.first, range.last).split("\n").filter { it.isNotBlank() }
        return lines.isNotEmpty() && lines.all { isBulletLine(stripAlignmentMarker(it)) }
    }

    fun toggleAlignment(target: LineAlignment) {
        val text = body.text
        val sel = body.selection
        val range = lineRangeFor(sel)
        val block = text.substring(range.first, range.last)
        val lines = block.split("\n")
        val nonBlank = lines.filter { it.isNotBlank() }
        val allTarget = nonBlank.isNotEmpty() && nonBlank.all { lineAlignment(it) == target }
        val newAlignment = if (allTarget) LineAlignment.LEFT else target

        val newBlock = lines.joinToString("\n") { line ->
            if (line.isBlank()) line else withAlignmentMarker(line, newAlignment)
        }

        val newText = text.substring(0, range.first) + newBlock + text.substring(range.last)
        val newSelection = if (sel.collapsed) {
            val delta = newBlock.length - block.length
            TextRange((sel.start + delta).coerceIn(range.first, range.first + newBlock.length))
        } else {
            TextRange(range.first, range.first + newBlock.length)
        }
        body = TextFieldValue(newText, selection = newSelection)
    }

    fun isAlignmentActive(target: LineAlignment): Boolean {
        val range = lineRangeFor(body.selection)
        val lines = body.text.substring(range.first, range.last).split("\n").filter { it.isNotBlank() }
        return lines.isNotEmpty() && lines.all { lineAlignment(it) == target }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editId == null) "New Document" else "Edit Document") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Cancel")
                    }
                },
                actions = {
                    IconButton(onClick = { showPreview = !showPreview }) {
                        Icon(Icons.Default.RemoveRedEye, contentDescription = "Toggle preview")
                    }
                    IconButton(
                        enabled = !saving && loaded && (heading.isNotBlank() || body.text.isNotBlank()),
                        onClick = {
                            saving = true
                            viewModel.saveTextDocument(editId, heading, body.text) { onDone() }
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Save as PDF")
                    }
                }
            )
        }
    ) { padding ->
        if (!loaded) {
            Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = heading,
                onValueChange = { heading = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Heading") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Formatting toolbar.
            // - Bold/Italic/Underline: select text first to wrap it (works
            //   across multiple lines), or with no selection just tap the
            //   style and start typing — the button lights up to match the
            //   real state either way.
            // - Clear: strips bold/italic/underline from the selection.
            // - Bullet / align left/center/right: apply to every line your
            //   selection touches, or just the current line with no
            //   selection — no need to select text first.
            val boldActive = isMarkerActive("**")
            val italicActive = isMarkerActive("*")
            val underlineActive = isMarkerActive("_")
            val bulletActive = isBulletActive()
            val alignLeftActive = isAlignmentActive(LineAlignment.LEFT)
            val alignCenterActive = isAlignmentActive(LineAlignment.CENTER)
            val alignRightActive = isAlignmentActive(LineAlignment.RIGHT)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToolbarToggleButton(
                    icon = Icons.Default.FormatBold,
                    contentDescription = "Bold",
                    active = boldActive,
                    onClick = { applyMarker("**") }
                )
                ToolbarToggleButton(
                    icon = Icons.Default.FormatItalic,
                    contentDescription = "Italic",
                    active = italicActive,
                    onClick = { applyMarker("*") }
                )
                ToolbarToggleButton(
                    icon = Icons.Default.FormatUnderlined,
                    contentDescription = "Underline",
                    active = underlineActive,
                    onClick = { applyMarker("_") }
                )
                ToolbarToggleButton(
                    icon = Icons.Default.FormatClear,
                    contentDescription = "Clear formatting",
                    active = false,
                    enabled = !body.selection.collapsed,
                    onClick = { clearInlineFormatting() }
                )
                ToolbarDivider()
                ToolbarToggleButton(
                    icon = Icons.Default.FormatListBulleted,
                    contentDescription = "Bullet list",
                    active = bulletActive,
                    onClick = { toggleBullet() }
                )
                ToolbarDivider()
                ToolbarToggleButton(
                    icon = Icons.Default.FormatAlignLeft,
                    contentDescription = "Align left",
                    active = alignLeftActive,
                    onClick = { toggleAlignment(LineAlignment.LEFT) }
                )
                ToolbarToggleButton(
                    icon = Icons.Default.FormatAlignCenter,
                    contentDescription = "Align center",
                    active = alignCenterActive,
                    onClick = { toggleAlignment(LineAlignment.CENTER) }
                )
                ToolbarToggleButton(
                    icon = Icons.Default.FormatAlignRight,
                    contentDescription = "Align right",
                    active = alignRightActive,
                    onClick = { toggleAlignment(LineAlignment.RIGHT) }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))

            if (showPreview) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    tonalElevation = 1.dp
                ) {
                    Text(
                        text = buildPreviewAnnotatedString(body.text),
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxSize()
                    )
                }
            } else {
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    label = { Text("Body — select text to style it, or tap a toolbar button to type in that style") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    saving = true
                    viewModel.saveTextDocument(editId, heading, body.text) { onDone() }
                },
                enabled = !saving && (heading.isNotBlank() || body.text.isNotBlank()),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (saving) "Saving…" else if (editId == null) "Save as PDF" else "Save changes")
            }
        }
    }
}

/** A small icon button that visually lights up when [active] is true, for toolbar toggle state. */
@Composable
private fun ToolbarToggleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val background = if (active) MaterialTheme.colorScheme.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent
    val tint = when {
        active -> MaterialTheme.colorScheme.onSecondaryContainer
        !enabled -> LocalContentColor.current.copy(alpha = 0.38f)
        else -> LocalContentColor.current
    }
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .padding(2.dp)
            .background(background, RoundedCornerShape(8.dp))
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint)
    }
}

/** A thin vertical separator between toolbar button groups. */
@Composable
private fun ToolbarDivider() {
    Spacer(modifier = Modifier.width(8.dp))
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
    Spacer(modifier = Modifier.width(8.dp))
}

private fun textAlignFor(alignment: LineAlignment): TextAlign = when (alignment) {
    LineAlignment.LEFT -> TextAlign.Left
    LineAlignment.CENTER -> TextAlign.Center
    LineAlignment.RIGHT -> TextAlign.Right
}

/** Renders the lightweight markdown into a styled AnnotatedString for the preview. */
private fun buildPreviewAnnotatedString(markdown: String): AnnotatedString = buildAnnotatedString {
    val lines = markdown.split("\n")
    lines.forEachIndexed { index, rawLine ->
        val alignment = lineAlignment(rawLine)
        val withoutAlign = stripAlignmentMarker(rawLine)
        val bullet = isBulletLine(withoutAlign)
        val content = if (bullet) bulletLineContent(withoutAlign) else withoutAlign

        withStyle(ParagraphStyle(textAlign = textAlignFor(alignment))) {
            if (bullet) append("\u2022 ")
            val words = parseLineToWords(content)
            words.forEachIndexed { wordIndex, word ->
                if (wordIndex > 0) append(" ")
                withStyle(
                    SpanStyle(
                        fontWeight = if (word.bold) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = if (word.italic) FontStyle.Italic else FontStyle.Normal,
                        textDecoration = if (word.underline) TextDecoration.Underline else TextDecoration.None
                    )
                ) {
                    append(word.text)
                }
            }
            // Paragraph boundaries are "\n" or the string's start/end, so a
            // trailing newline is only needed between lines, not after the
            // last one.
            if (index < lines.lastIndex) append("\n")
        }
    }
}
