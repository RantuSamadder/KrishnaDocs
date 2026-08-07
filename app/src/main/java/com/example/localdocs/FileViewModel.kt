package com.example.localdocs

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localdocs.data.FileEntity
import com.example.localdocs.data.FileRepository
import com.example.localdocs.data.GroupEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FileRepository(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // A message the UI can show once, e.g. "Unsupported file type".
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    // Which document ids are currently checked for grouping.
    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedIds: StateFlow<Set<Long>> = _selectedIds

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val files: StateFlow<List<FileEntity>> = _searchQuery
        .flatMapLatest { query -> repository.search(query) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groups: StateFlow<List<GroupEntity>> = repository.groups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun importFiles(uris: List<Uri>) {
        viewModelScope.launch {
            var anyUnsupported = false
            uris.forEach { uri ->
                val result = repository.importFile(uri)
                if (result == null) anyUnsupported = true
            }
            if (anyUnsupported) {
                _message.value = "Some files were skipped (only PDF and text files are supported)"
            }
        }
    }

    /**
     * Renders [heading]/[body] into a PDF and saves it. Pass [existingId] to
     * update a document that was written in-app rather than create a new
     * one. Runs [onSaved] afterwards (e.g. to navigate back).
     */
    fun saveTextDocument(existingId: Long?, heading: String, body: String, onSaved: () -> Unit) {
        viewModelScope.launch {
            repository.saveTextDocument(existingId, heading, body)
            onSaved()
        }
    }

    /** Loads a document for editing. Suspends, so call from a LaunchedEffect/coroutine. */
    suspend fun getDocument(id: Long): FileEntity? = repository.getById(id)

    fun deleteFile(entity: FileEntity) {
        viewModelScope.launch {
            repository.deleteFile(entity)
        }
    }

    fun toggleSelected(id: Long) {
        _selectedIds.value = _selectedIds.value.toMutableSet().apply {
            if (!add(id)) remove(id)
        }
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
    }

    fun createGroupFromSelection(name: String) {
        val ids = _selectedIds.value.toList()
        if (ids.isEmpty() || name.isBlank()) return
        viewModelScope.launch {
            repository.createGroup(name.trim(), ids)
            clearSelection()
        }
    }

    fun consumeMessage() {
        _message.value = null
    }
}
