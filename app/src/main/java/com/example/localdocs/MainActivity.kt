package com.example.localdocs

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.localdocs.data.FileEntity
import com.example.localdocs.data.GroupEntity
import com.example.localdocs.ui.theme.LocalDocsTheme
import java.io.File
import java.net.URLDecoder
import java.net.URLEncoder
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LocalDocsTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LocalDocsApp()
                }
            }
        }
    }
}

@Composable
fun LocalDocsApp() {
    val navController = rememberNavController()
    // AndroidViewModel is created automatically here: ComponentActivity supplies
    // the Application instance the default factory needs, no extra wiring required.
    val viewModel: FileViewModel = viewModel()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onFinished = {
                navController.navigate("list") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("list") {
            FileListScreen(viewModel = viewModel, navController = navController)
        }
        composable("textViewer/{path}") { backStackEntry ->
            val encoded = backStackEntry.arguments?.getString("path") ?: ""
            val path = URLDecoder.decode(encoded, "UTF-8")
            TextViewerScreen(path = path, onBack = { navController.popBackStack() })
        }
        composable(
            "compose?editId={editId}",
            arguments = listOf(navArgument("editId") { type = NavType.LongType; defaultValue = -1L })
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getLong("editId") ?: -1L
            val editId = if (rawId == -1L) null else rawId
            ComposeDocumentScreen(viewModel = viewModel, editId = editId, onDone = { navController.popBackStack() })
        }
        composable("about") {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FileListScreen(viewModel: FileViewModel, navController: NavController) {
    val context = LocalContext.current
    val files by viewModel.files.collectAsState()
    val groups by viewModel.groups.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val message by viewModel.message.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()

    val selectionMode = selectedIds.isNotEmpty()
    var showGroupDialog by remember { mutableStateOf(false) }

    LaunchedEffect(message) {
        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeMessage()
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) viewModel.importFiles(uris)
    }

    var showAddMenu by remember { mutableStateOf(false) }

    if (showGroupDialog) {
        CreateGroupDialog(
            onDismiss = { showGroupDialog = false },
            onConfirm = { name ->
                viewModel.createGroupFromSelection(name)
                showGroupDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (selectionMode) "${selectedIds.size} selected" else "KrishnaDocs") },
                navigationIcon = {
                    if (selectionMode) {
                        IconButton(onClick = { viewModel.clearSelection() }) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel selection")
                        }
                    }
                },
                actions = {
                    if (selectionMode) {
                        IconButton(onClick = { showGroupDialog = true }) {
                            Icon(Icons.Default.CreateNewFolder, contentDescription = "Create group")
                        }
                    } else {
                        IconButton(onClick = { navController.navigate("about") }) {
                            Icon(Icons.Default.Info, contentDescription = "About")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (!selectionMode) {
                Box {
                    FloatingActionButton(onClick = { showAddMenu = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                    DropdownMenu(expanded = showAddMenu, onDismissRequest = { showAddMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Import PDF or text file") },
                            leadingIcon = { Icon(Icons.Default.FileUpload, contentDescription = null) },
                            onClick = {
                                showAddMenu = false
                                importLauncher.launch(arrayOf("application/pdf", "text/plain"))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Write new document") },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = {
                                showAddMenu = false
                                navController.navigate("compose")
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search by title") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            if (files.isEmpty()) {
                EmptyState(hasQuery = query.isNotBlank())
            } else {
                val groupNameById = remember(groups) { groups.associateBy({ it.id }, { it.name }) }
                // Only bucket into named groups while not searching; search results stay a flat, ranked list.
                val sections: List<Pair<String?, List<FileEntity>>> = if (query.isNotBlank()) {
                    listOf(null to files)
                } else {
                    val grouped = files.groupBy { it.groupId }
                    val ordered = mutableListOf<Pair<String?, List<FileEntity>>>()
                    grouped[null]?.let { ordered.add(null to it) }
                    grouped.filterKeys { it != null }.forEach { (gid, list) ->
                        ordered.add((groupNameById[gid] ?: "Group") to list)
                    }
                    ordered
                }

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    sections.forEach { (sectionTitle, sectionFiles) ->
                        if (sectionTitle != null) {
                            item {
                                Text(
                                    text = sectionTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                        items(sectionFiles, key = { it.id }) { file ->
                            FileRow(
                                file = file,
                                selectionMode = selectionMode,
                                selected = selectedIds.contains(file.id),
                                onClick = {
                                    if (selectionMode) {
                                        viewModel.toggleSelected(file.id)
                                    } else {
                                        openFile(context, navController, file)
                                    }
                                },
                                onLongClick = { viewModel.toggleSelected(file.id) },
                                onEdit = { navController.navigate("compose?editId=${file.id}") },
                                onDelete = { viewModel.deleteFile(file) }
                            )
                            Divider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateGroupDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New group") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Group name") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onConfirm(name) }, enabled = name.isNotBlank()) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EmptyState(hasQuery: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (hasQuery) "No documents match your search" else "No documents yet",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (!hasQuery) {
            Text(
                text = "Tap + to import a PDF/text file, or write a new document that gets saved as a PDF. Long-press documents to select and group them. Everything stays on this device.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileRow(
    file: FileEntity,
    selectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val canEdit = file.sourceBody != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selectionMode) {
            Checkbox(checked = selected, onCheckedChange = { onClick() })
            Spacer(modifier = Modifier.width(8.dp))
        } else {
            Icon(
                imageVector = if (file.type == "pdf") Icons.Default.PictureAsPdf else Icons.Default.Description,
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = file.title, fontWeight = FontWeight.Medium, maxLines = 1)
            Text(
                text = "${formatSize(file.sizeBytes)} • ${formatDate(file.dateAdded)}",
                style = MaterialTheme.typography.bodySmall
            )
        }
        if (!selectionMode) {
            if (canEdit) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextViewerScreen(path: String, onBack: () -> Unit) {
    val content = remember(path) {
        runCatching { File(path).readText() }.getOrDefault("Could not read this file.")
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(File(path).name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Text(
            text = content,
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        )
    }
}

private fun openFile(context: android.content.Context, navController: NavController, file: FileEntity) {
    if (file.type == "text") {
        val encoded = URLEncoder.encode(file.filePath, "UTF-8")
        navController.navigate("textViewer/$encoded")
    } else {
        // PDFs are opened with whatever PDF viewer the user has installed,
        // since this app stays lightweight and doesn't render PDFs itself.
        val uri = FileProvider.getUriForFile(
            context,
            "com.example.localdocs.fileprovider",
            File(file.filePath)
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure {
                Toast.makeText(context, "No app found to open PDF files", Toast.LENGTH_SHORT).show()
            }
    }
}

private fun formatSize(bytes: Long): String {
    val kb = bytes / 1024.0
    return if (kb < 1024) "%.0f KB".format(kb) else "%.1f MB".format(kb / 1024.0)
}

private fun formatDate(millis: Long): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(millis))
