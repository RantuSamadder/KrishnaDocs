package com.example.localdocs.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row per document the user has imported or written.
 * `filePath` points at the private copy of the file living inside the app's
 * own storage, so it keeps working even if the original file is moved,
 * renamed, or deleted, and it never needs any storage permission.
 *
 * `sourceHeading`/`sourceBody` are only set for documents created with the
 * in-app editor ("Write new document"). They hold the raw, still-editable
 * text (with lightweight **bold** / *italic* / _underline_ / "- " bullet /
 * "[c]"·"[r]" line-alignment markup) that the PDF was generated from, so the
 * document can be reopened for editing later. Imported PDFs/text files leave
 * these null since there's no editable source for them.
 */
@Entity(tableName = "files")
data class FileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,          // shown in the list, used for search
    val fileName: String,       // the stored file's name on disk
    val filePath: String,       // absolute path inside app storage
    val type: String,           // "pdf" or "text"
    val sizeBytes: Long,
    val dateAdded: Long,        // System.currentTimeMillis()
    val sourceHeading: String? = null,
    val sourceBody: String? = null,
    val groupId: Long? = null   // null = ungrouped
)
