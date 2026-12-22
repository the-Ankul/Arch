package com.ankul.clearnotes

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ankul.clearnotes.data.BotProfile
import com.ankul.clearnotes.data.BotRepository
import com.ankul.clearnotes.data.ClearNotesDatabase
import com.ankul.clearnotes.data.Folder
import com.ankul.clearnotes.data.LibraryState
import com.ankul.clearnotes.data.NotePage
import com.ankul.clearnotes.data.Notebook
import com.ankul.clearnotes.data.NotesRepository
import com.ankul.clearnotes.data.PaperTemplate
import com.ankul.clearnotes.data.TextBlock
import com.ankul.clearnotes.io.BackupHelper
import com.ankul.clearnotes.io.PdfHelper
import com.ankul.clearnotes.ui.BotManagerScreen
import com.ankul.clearnotes.ui.EditorScreen
import com.ankul.clearnotes.ui.LibraryScreen
import com.ankul.clearnotes.ui.theme.ClearNotesTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainActivity : ComponentActivity() {

    private val repo: NotesRepository by lazy {
        val db = ClearNotesDatabase.getDatabase(applicationContext)
        NotesRepository(applicationContext, db.folderDao(), db.notebookDao(), db.notePageDao())
    }

    private val botRepo: BotRepository by lazy {
        val db = ClearNotesDatabase.getDatabase(applicationContext)
        BotRepository(db.botDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                display?.let { d ->
                    val cur = d.mode
                    val best = d.supportedModes
                        .filter { it.physicalWidth == cur.physicalWidth && it.physicalHeight == cur.physicalHeight }
                        .maxByOrNull { it.refreshRate }
                    if (best != null && best.modeId != cur.modeId) {
                        window.attributes = window.attributes.apply { preferredDisplayModeId = best.modeId }
                    }
                }
            }
        }

        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkTheme by remember { mutableStateOf(systemDark) }
            val scope = rememberCoroutineScope()

            val library by repo.libraryState.collectAsStateWithLifecycle(initialValue = LibraryState())
            val bots by botRepo.botsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
            var showBots by remember { mutableStateOf(false) }
            var activeNotebookId by remember { mutableStateOf<String?>(null) }
            var activePageIndex by remember { mutableIntStateOf(0) }
            var activePage by remember { mutableStateOf<NotePage?>(null) }
            var pendingPdfFolderId by remember { mutableStateOf<String?>(null) }
            var saveJob by remember { mutableStateOf<Job?>(null) }

            val activeNotebook = remember(library, activeNotebookId) {
                library.notebooks.find { it.id == activeNotebookId }
            }

            LaunchedEffect(activeNotebookId, activePageIndex) {
                val nb = library.notebooks.find { it.id == activeNotebookId }
                if (nb != null && nb.pageIds.isNotEmpty()) {
                    val idx = activePageIndex.coerceIn(0, nb.pageIds.lastIndex)
                    activePageIndex = idx
                    scope.launch {
                        activePage = repo.loadPage(nb.id, nb.pageIds[idx], nb.defaultTemplate)
                    }
                } else {
                    activePage = null
                }
            }

            fun toast(msg: String) = Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()

            fun shareFile(file: File, mime: String, title: String) {
                val uri = FileProvider.getUriForFile(
                    this@MainActivity,
                    "${packageName}.fileprovider",
                    file
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = mime
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(intent, title))
            }

            fun getDisplayName(uri: Uri): String? {
                return contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                }
            }

            fun flushPageSave(nbId: String, p: NotePage) {
                saveJob?.cancel()
                scope.launch {
                    repo.savePage(nbId, p)
                }
            }

            fun schedulePageSave(nbId: String, p: NotePage) {
                saveJob?.cancel()
                saveJob = scope.launch {
                    delay(350)
                    repo.savePage(nbId, p)
                }
            }

            val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri == null) return@rememberLauncherForActivityResult
                scope.launch {
                    val nbId = UUID.randomUUID().toString()
                    val copied = repo.copyPdfToNotebook(nbId, uri)
                    if (copied == null) {
                        toast("Couldn't read PDF")
                        return@launch
                    }
                    val meta = PdfHelper.inspectPdf(copied)
                    if (meta.isEmpty()) {
                        repo.deleteNotebookFiles(nbId)
                        toast("PDF appears empty or unsupported")
                        return@launch
                    }
                    val title = (getDisplayName(uri) ?: "PDF Notes").removeSuffix(".pdf")
                    val pageIds = meta.map { m ->
                        val pid = UUID.randomUUID().toString()
                        repo.savePage(
                            nbId,
                            NotePage(
                                id = pid,
                                notebookId = nbId,
                                template = PaperTemplate.PDF,
                                width = m.width,
                                height = m.height,
                                pdfPageIndex = m.index,
                                backgroundArgb = 0xFFFFFFFFL
                            )
                        )
                        pid
                    }
                    val created = repo.createNotebookWithPages(
                        title = title,
                        folderId = pendingPdfFolderId,
                        colorHex = 0xFF2B5876L,
                        template = PaperTemplate.PDF,
                        pageIds = pageIds
                    )
                    activePageIndex = 0
                    activeNotebookId = created.id
                    toast("Imported ${meta.size} PDF pages")
                }
            }

            val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                val nb = activeNotebook ?: return@rememberLauncherForActivityResult
                val p = activePage ?: return@rememberLauncherForActivityResult
                if (uri == null) return@rememberLauncherForActivityResult
                val activeLayer = p.activeLayer()
                if (!activeLayer.visible || activeLayer.locked) {
                    toast(if (activeLayer.locked) "Active layer \"${activeLayer.name}\" is locked" else "Active layer \"${activeLayer.name}\" is hidden")
                    return@rememberLauncherForActivityResult
                }
                scope.launch {
                    val img = repo.importImage(nb.id, uri)
                    if (img != null) {
                        val taggedImg = img.copy(layerId = activeLayer.id)
                        val updated = p.copy(images = p.images + taggedImg)
                        activePage = updated
                        flushPageSave(nb.id, updated)
                    } else {
                        toast("Couldn't load image")
                    }
                }
            }

            val backupExportLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.CreateDocument("application/zip")
            ) { uri ->
                if (uri == null) return@rememberLauncherForActivityResult
                scope.launch {
                    val res = runCatching {
                        contentResolver.openOutputStream(uri)?.use { out ->
                            BackupHelper.exportBackup(repo, out).getOrThrow()
                        } ?: error("Unable to open destination")
                    }
                    res.onSuccess { n -> toast("Backup saved ($n files)") }
                        .onFailure { toast("Backup failed: ${it.message}") }
                }
            }

            val backupImportLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri == null) return@rememberLauncherForActivityResult
                scope.launch {
                    val res = runCatching {
                        contentResolver.openInputStream(uri)?.use { input ->
                            BackupHelper.importBackup(repo, input).getOrThrow()
                        } ?: error("Unable to open backup")
                    }
                    res.onSuccess { n ->
                        toast("Restored $n files")
                    }.onFailure { toast("Restore failed: ${it.message}") }
                }
            }

            BackHandler(enabled = showBots && activeNotebook == null) {
                showBots = false
            }

            BackHandler(enabled = activeNotebook != null) {
                val nb = activeNotebook
                val p = activePage
                if (nb != null && p != null) flushPageSave(nb.id, p)
                activeNotebookId = null
            }

            ClearNotesTheme(darkTheme = darkTheme) {
                val nb = activeNotebook
                val p = activePage
                if (nb != null && p != null) {
                    EditorScreen(
                        repo = repo,
                        notebook = nb,
                        page = p,
                        pageIndex = activePageIndex,
                        pageCount = nb.pageIds.size,
                        onBack = {
                            flushPageSave(nb.id, p)
                            activeNotebookId = null
                        },
                        onPageChanged = { updated ->
                            activePage = updated
                            schedulePageSave(nb.id, updated)
                        },
                        onSwitchPage = { targetIdx ->
                            flushPageSave(nb.id, p)
                            activePageIndex = targetIdx.coerceIn(0, nb.pageIds.lastIndex)
                        },
                        onAddPage = {
                            scope.launch {
                                repo.savePage(nb.id, p)
                                val newPid = repo.insertPage(nb.id, activePageIndex, if (nb.defaultTemplate == PaperTemplate.PDF) PaperTemplate.LINED else nb.defaultTemplate)
                                activePageIndex = nb.pageIds.indexOf(newPid)
                            }
                        },
                        onDuplicatePage = {
                            scope.launch {
                                repo.savePage(nb.id, p)
                                val newPid = repo.insertPage(nb.id, activePageIndex, p.template)
                                activePageIndex = nb.pageIds.indexOf(newPid)
                            }
                        },
                        onDeletePage = {
                            if (nb.pageIds.size <= 1) return@EditorScreen
                            val delId = nb.pageIds[activePageIndex]
                            val newIds = nb.pageIds.toMutableList().apply { removeAt(activePageIndex) }
                            val nextIdx = activePageIndex.coerceAtMost(newIds.lastIndex)
                            scope.launch {
                                repo.deletePage(nb.id, delId)
                                activePageIndex = nextIdx
                                activePage = repo.loadPage(nb.id, newIds[nextIdx], nb.defaultTemplate)
                            }
                        },
                        onPickImage = {
                            val layer = p.activeLayer()
                            if (!layer.visible || layer.locked) {
                                toast(if (layer.locked) "Unlock \"${layer.name}\" to insert image" else "Unhide \"${layer.name}\" to insert image")
                            } else {
                                imagePicker.launch("image/*")
                            }
                        },
                        onExportPng = {
                            scope.launch {
                                repo.savePage(nb.id, p)
                                val out = PdfHelper.exportPagePng(repo, nb, p)
                                if (out != null) shareFile(out, "image/png", "Share page PNG")
                                else toast("PNG export failed")
                            }
                        },
                        onExportPdf = {
                            scope.launch {
                                repo.savePage(nb.id, p)
                                toast("Exporting PDF...")
                                val out = PdfHelper.exportNotebookPdf(repo, nb)
                                if (out != null) shareFile(out, "application/pdf", "Share notebook PDF")
                                else toast("PDF export failed")
                            }
                        }
                    )
                } else if (showBots) {
                    BotManagerScreen(
                        bots = bots,
                        onSaveBots = { updated ->
                            scope.launch { botRepo.saveBots(updated) }
                        },
                        onSaveToNotebook = { title, content ->
                            scope.launch {
                                val nbId = UUID.randomUUID().toString()
                                val pid = UUID.randomUUID().toString()
                                val wrapped = content.lines().flatMap { line ->
                                    if (line.length <= 52) listOf(line)
                                    else line.chunked(52)
                                }.take(34).joinToString("\n")
                                val pageObj = NotePage(
                                    id = pid,
                                    notebookId = nbId,
                                    template = PaperTemplate.LINED,
                                    texts = listOf(
                                        TextBlock(
                                            text = wrapped,
                                            x = 76f,
                                            y = 126f,
                                            fontSize = 28f
                                        )
                                    )
                                )
                                repo.savePage(nbId, pageObj)
                                val created = repo.createNotebook(
                                    title = title.take(60),
                                    folderId = null,
                                    colorHex = 0xFF2B5876L,
                                    template = PaperTemplate.LINED
                                )
                                showBots = false
                                activePageIndex = 0
                                activeNotebookId = created.id
                                toast("Saved to Middle")
                            }
                        },
                        onBack = { showBots = false }
                    )
                } else {
                    LibraryScreen(
                        library = library,
                        darkTheme = darkTheme,
                        onToggleTheme = { darkTheme = !darkTheme },
                        onOpenNotebook = { target ->
                            activePageIndex = 0
                            activeNotebookId = target.id
                        },
                        onCreateNotebook = { title, folderId, colorHex, template ->
                            scope.launch {
                                val created = repo.createNotebook(title, folderId, colorHex, template)
                                activePageIndex = 0
                                activeNotebookId = created.id
                            }
                        },
                        onRenameNotebook = { target, newTitle ->
                            scope.launch { repo.updateNotebook(target.copy(title = newTitle, updatedAt = System.currentTimeMillis())) }
                        },
                        onDeleteNotebook = { target ->
                            scope.launch {
                                repo.deleteNotebook(target.id)
                            }
                        },
                        onMoveNotebook = { target, newFolderId ->
                            scope.launch { repo.moveNotebook(target.id, newFolderId) }
                        },
                        onCreateFolder = { name ->
                            scope.launch { repo.createFolder(name) }
                        },
                        onDeleteFolder = { folder ->
                            scope.launch { repo.deleteFolder(folder.id) }
                        },
                        onImportPdf = { folderId ->
                            pendingPdfFolderId = folderId
                            pdfPicker.launch(arrayOf("application/pdf"))
                        },
                        onOpenBots = { showBots = true },
                        onExportBackup = {
                            val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                            backupExportLauncher.launch("Middle_backup_$stamp.zip")
                        },
                        onImportBackup = {
                            backupImportLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
                        }
                    )
                }
            }
        }
    }
}
