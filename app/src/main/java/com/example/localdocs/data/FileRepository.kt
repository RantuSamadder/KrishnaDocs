package com.example.localdocs.data

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/** A word already measured for the current style, used to lay out and align wrapped lines. */
private data class LaidOutWord(val word: StyledWord, val paint: Paint, val width: Float)

class FileRepository(private val context: Context) {

    private val dao = AppDatabase.getInstance(context).fileDao()
    private val groupDao = AppDatabase.getInstance(context).groupDao()

    private val documentsDir: File by lazy {
        File(context.filesDir, "documents").apply { mkdirs() }
    }

    fun search(query: String): Flow<List<FileEntity>> = dao.search(query.trim())
    fun groups(): Flow<List<GroupEntity>> = groupDao.getAll()

    suspend fun getById(id: Long): FileEntity? = withContext(Dispatchers.IO) { dao.getById(id) }

    /**
     * Copies the content behind [uri] into the app's private storage and
     * records it in the database. Returns the new [FileEntity], or null if
     * the file type isn't supported (only .pdf and plain text are allowed).
     */
    suspend fun importFile(uri: Uri): FileEntity? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val originalName = queryDisplayName(uri) ?: "untitled"
        val extension = originalName.substringAfterLast('.', "").lowercase()

        val type = when {
            extension == "pdf" -> "pdf"
            extension == "txt" || extension == "md" || extension == "text" -> "text"
            else -> return@withContext null
        }

        val storedName = "${UUID.randomUUID()}.$extension"
        val destination = File(documentsDir, storedName)

        resolver.openInputStream(uri)?.use { input ->
            destination.outputStream().use { output -> input.copyTo(output) }
        } ?: return@withContext null

        val title = originalName.substringBeforeLast('.', originalName)

        val entity = FileEntity(
            title = title,
            fileName = storedName,
            filePath = destination.absolutePath,
            type = type,
            sizeBytes = destination.length(),
            dateAdded = System.currentTimeMillis()
        )
        val id = dao.insert(entity)
        entity.copy(id = id)
    }

    /**
     * Renders [heading]/[body] (with lightweight **bold** / *italic* /
     * _underline_ / "- " bullet / "[c]"·"[r]" line-alignment markup) to a PDF.
     *
     * If [existingId] is null a new document is created. If it points at an
     * existing in-app-written document, that document's PDF is regenerated
     * in place (same database row, same list position) so "Write new
     * document" doubles as an editor for anything created that way.
     */
    suspend fun saveTextDocument(
        existingId: Long?,
        heading: String,
        body: String
    ): FileEntity = withContext(Dispatchers.IO) {
        val trimmedHeading = heading.ifBlank { "Untitled" }
        val existing = existingId?.let { dao.getById(it) }

        // Reuse the same file name on edit so nothing else about the row changes.
        val storedName = existing?.fileName ?: "${UUID.randomUUID()}.pdf"
        val destination = File(documentsDir, storedName)
        renderTextToPdf(trimmedHeading, body, destination)

        val entity = FileEntity(
            id = existing?.id ?: 0,
            title = trimmedHeading,
            fileName = storedName,
            filePath = destination.absolutePath,
            type = "pdf",
            sizeBytes = destination.length(),
            dateAdded = existing?.dateAdded ?: System.currentTimeMillis(),
            sourceHeading = trimmedHeading,
            sourceBody = body,
            groupId = existing?.groupId
        )

        if (existing != null) {
            dao.update(entity)
            entity
        } else {
            val id = dao.insert(entity)
            entity.copy(id = id)
        }
    }

    private fun renderTextToPdf(heading: String, body: String, destination: File) {
        val pageWidth = 595   // A4 at 72dpi
        val pageHeight = 842
        val margin = 48f

        val headingPaint = Paint().apply {
            textSize = 22f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            textSize = 14f
            isAntiAlias = true
        }
        val lineHeight = bodyPaint.textSize * 1.4f

        val pdfDocument = PdfDocument()
        var pageNumber = 1
        var page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = margin + headingPaint.textSize

        canvas.drawText(heading, margin, y, headingPaint)
        y += lineHeight * 1.6f

        fun newPage() {
            pdfDocument.finishPage(page)
            pageNumber++
            page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            canvas = page.canvas
            y = margin + bodyPaint.textSize
        }

        fun stylePaint(bold: Boolean, italic: Boolean, underline: Boolean): Paint =
            Paint(bodyPaint).apply {
                isFakeBoldText = bold
                textSkewX = if (italic) -0.25f else 0f
                isUnderlineText = underline
            }

        body.split("\n").forEach { rawLine ->
            if (rawLine.isBlank()) {
                y += lineHeight
                if (y > pageHeight - margin) newPage()
                return@forEach
            }

            val alignment = lineAlignment(rawLine)
            val withoutAlign = stripAlignmentMarker(rawLine)
            val bullet = isBulletLine(withoutAlign)
            val content = if (bullet) bulletLineContent(withoutAlign) else withoutAlign
            val words = parseLineToWords(content)

            val indent = if (bullet) 18f else 0f
            val contentStartX = margin + indent
            val availableWidth = pageWidth - margin - contentStartX

            // Greedily wrap the logical line into sub-lines first, so each
            // sub-line's total width is known before it's drawn — needed to
            // position center/right-aligned text correctly.
            val laidOutWords = words.map { w ->
                val wordPaint = stylePaint(w.bold, w.italic, w.underline)
                LaidOutWord(w, wordPaint, wordPaint.measureText(w.text))
            }
            val spaceWidth = bodyPaint.measureText(" ")

            val subLines = mutableListOf<List<LaidOutWord>>()
            var current = mutableListOf<LaidOutWord>()
            var currentWidth = 0f
            laidOutWords.forEach { lw ->
                val addedWidth = (if (current.isEmpty()) 0f else spaceWidth) + lw.width
                if (current.isNotEmpty() && currentWidth + addedWidth > availableWidth) {
                    subLines.add(current)
                    current = mutableListOf()
                    currentWidth = 0f
                }
                current.add(lw)
                currentWidth += (if (current.size == 1) 0f else spaceWidth) + lw.width
            }
            if (current.isNotEmpty()) subLines.add(current)
            if (subLines.isEmpty()) subLines.add(emptyList())

            subLines.forEachIndexed { subIndex, subLine ->
                val subLineWidth = subLine.sumOf { it.width.toDouble() }.toFloat() +
                    spaceWidth * (subLine.size - 1).coerceAtLeast(0)

                var x = when (alignment) {
                    LineAlignment.LEFT -> contentStartX
                    LineAlignment.CENTER -> contentStartX + (availableWidth - subLineWidth) / 2f
                    LineAlignment.RIGHT -> contentStartX + (availableWidth - subLineWidth)
                }.coerceAtLeast(contentStartX)

                if (bullet && subIndex == 0) {
                    canvas.drawText("\u2022", margin, y, bodyPaint)
                }

                subLine.forEach { lw ->
                    canvas.drawText(lw.word.text, x, y, lw.paint)
                    x += lw.width + spaceWidth
                }
                y += lineHeight
                if (y > pageHeight - margin) newPage()
            }
        }
        pdfDocument.finishPage(page)

        FileOutputStream(destination).use { pdfDocument.writeTo(it) }
        pdfDocument.close()
    }

    suspend fun deleteFile(entity: FileEntity) = withContext(Dispatchers.IO) {
        File(entity.filePath).delete()
        dao.delete(entity)
    }

    /** Creates a new group with [name] and assigns [fileIds] to it. */
    suspend fun createGroup(name: String, fileIds: List<Long>) = withContext(Dispatchers.IO) {
        val groupId = groupDao.insert(GroupEntity(name = name, createdAt = System.currentTimeMillis()))
        dao.assignGroup(fileIds, groupId)
    }

    private fun queryDisplayName(uri: Uri): String? {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor.use {
            if (it != null && it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) return it.getString(index)
            }
        }
        return null
    }
}
