package com.ankul.clearnotes.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ankul.clearnotes.io.PdfHelper
import com.ankul.clearnotes.io.PdfPageMeta
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.Executors
import kotlin.math.max

class NotesRepository(
    private val context: Context,
    private val folderDao: FolderDao,
    private val notebookDao: NotebookDao,
    private val pageDao: NotePageDao
) {

    private val ioScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val mainScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val dbDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    private val dbScope = CoroutineScope(dbDispatcher + SupervisorJob())

    val rootDir: File = File(context.filesDir, "clearnotes").apply { mkdirs() }
    private val notebooksDir: File get() = File(rootDir, "notebooks").apply { mkdirs() }
    private val lock = Any()

    fun notebookDir(notebookId: String): File = File(notebooksDir, notebookId)
    fun pagesDir(notebookId: String): File = File(notebookDir(notebookId), "pages")
    fun imagesDir(notebookId: String): File = File(notebookDir(notebookId), "images")
    fun pdfFile(notebookId: String): File = File(notebookDir(notebookId), "source.pdf")
    private fun pageFile(notebookId: String, pageId: String): File = File(pagesDir(notebookId), "$pageId.json")

    // Reactive UI state
    private val _libraryState = MutableStateFlow(LibraryState())
    val libraryState: MutableStateFlow<LibraryState> = _libraryState

    // Initialize and observe database
    init {
        observeDatabase()
    }

    private fun observeDatabase() {
        val foldersFlow = folderDao.observeAllFolders()
        val notebooksFlow = notebookDao.observeAllNotebooks()

        mainScope.launch {
            combine(foldersFlow, notebooksFlow) { folders, notebooks ->
                LibraryState(folders = folders, notebooks = notebooks)
            }
                .distinctUntilChanged()
                .collect { state ->
                    _libraryState.value = state
                }
        }
    }

    // Synchronous access for existing code
    fun getLibrarySync(): LibraryState = _libraryState.value

    // Folder operations
    suspend fun createFolder(name: String): Folder {
        val folder = Folder(name = name)
        dbScope.launch { folderDao.insert(folder) }
        return folder
    }

    suspend fun deleteFolder(folderId: String) {
        dbScope.launch {
            folderDao.deleteById(folderId)
            notebookDao.deleteByFolder(folderId)
        }
    }

    suspend fun renameFolder(folderId: String, newName: String) {
        dbScope.launch {
            folderDao.getFolder(folderId)?.let { folder ->
                folderDao.update(folder.copy(name = newName))
            }
        }
    }

    // Notebook operations
    suspend fun createNotebook(
        title: String,
        folderId: String?,
        colorHex: Long,
        template: PaperTemplate
    ): Notebook {
        val nbId = UUID.randomUUID().toString()
        val firstPid = UUID.randomUUID().toString()

        val page = NotePage(
            id = firstPid,
            notebookId = nbId,
            template = template
        )

        val notebook = Notebook(
            id = nbId,
            title = title,
            folderId = folderId,
            coverColorHex = colorHex,
            defaultTemplate = template,
            pageIds = listOf(firstPid)
        )

        dbScope.launch {
            pageDao.insert(page)
            notebookDao.insert(notebook)
        }

        return notebook
    }

    /**
     * Creates a notebook with pre-existing page IDs (for PDF import)
     */
    suspend fun createNotebookWithPages(
        title: String,
        folderId: String?,
        colorHex: Long,
        template: PaperTemplate,
        pageIds: List<String>
    ): Notebook {
        val nbId = UUID.randomUUID().toString()

        val notebook = Notebook(
            id = nbId,
            title = title,
            folderId = folderId,
            coverColorHex = colorHex,
            defaultTemplate = template,
            pageIds = pageIds,
            hasPdfSource = template == PaperTemplate.PDF
        )

        dbScope.launch {
            notebookDao.insert(notebook)
        }

        return notebook
    }

    suspend fun updateNotebook(notebook: Notebook) {
        dbScope.launch { notebookDao.update(notebook) }
    }

    suspend fun deleteNotebook(notebookId: String) {
        dbScope.launch {
            notebookDao.deleteById(notebookId)
            pageDao.deleteAllForNotebook(notebookId)
            deleteNotebookFiles(notebookId)
        }
    }

    suspend fun moveNotebook(notebookId: String, newFolderId: String?) {
        dbScope.launch {
            notebookDao.getNotebook(notebookId)?.let { nb ->
                notebookDao.update(nb.copy(folderId = newFolderId, updatedAt = System.currentTimeMillis()))
            }
        }
    }

    suspend fun duplicateNotebook(notebookId: String): Notebook? {
        return withContext(dbDispatcher) {
            val original = notebookDao.getNotebook(notebookId) ?: return@withContext null
            val newId = UUID.randomUUID().toString()
            val newPageIds = mutableListOf<String>()

            // Copy pages
            original.pageIds.forEach { pid ->
                val page = pageDao.getPage(pid)
                val newPid = UUID.randomUUID().toString()
                page?.let { p ->
                    val newPage = p.copy(id = newPid, notebookId = newId)
                    pageDao.insert(newPage)
                    newPageIds.add(newPid)
                }
            }

            val duplicated = original.copy(
                id = newId,
                title = "${original.title} (Copy)",
                pageIds = newPageIds,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            notebookDao.insert(duplicated)
            duplicated
        }
    }

    // Page operations
    suspend fun loadPage(notebookId: String, pageId: String, fallbackTemplate: PaperTemplate = PaperTemplate.LINED): NotePage {
        return withContext(Dispatchers.IO) {
            pageDao.getPage(pageId) ?: NotePage(
                id = pageId,
                notebookId = notebookId,
                template = fallbackTemplate
            )
        }
    }

    suspend fun savePage(notebookId: String, page: NotePage) {
        dbScope.launch {
            val pageWithNotebook = page.copy(notebookId = notebookId)
            pageDao.insert(pageWithNotebook)
            // Update notebook's updatedAt
            notebookDao.getNotebook(notebookId)?.let { nb ->
                notebookDao.update(nb.copy(updatedAt = System.currentTimeMillis()))
            }
        }
    }

    suspend fun deletePage(notebookId: String, pageId: String) {
        dbScope.launch {
            pageDao.getPage(pageId)?.let { page ->
                pageDao.delete(page)
            }
            notebookDao.getNotebook(notebookId)?.let { nb ->
                val newPageIds = nb.pageIds.filterNot { it == pageId }
                if (newPageIds.isNotEmpty()) {
                    notebookDao.update(nb.copy(pageIds = newPageIds, updatedAt = System.currentTimeMillis()))
                }
            }
        }
    }

    suspend fun insertPage(notebookId: String, afterIndex: Int, template: PaperTemplate): String {
        val newPid = UUID.randomUUID().toString()
        val page = NotePage(id = newPid, notebookId = notebookId, template = template)

        dbScope.launch {
            pageDao.insert(page)
            notebookDao.getNotebook(notebookId)?.let { nb ->
                val newIds = nb.pageIds.toMutableList()
                val insertAt = (afterIndex + 1).coerceAtMost(newIds.size)
                newIds.add(insertAt, newPid)
                notebookDao.update(nb.copy(pageIds = newIds, updatedAt = System.currentTimeMillis()))
            }
        }

        return newPid
    }

    suspend fun reorderPages(notebookId: String, pageIds: List<String>) {
        dbScope.launch {
            notebookDao.getNotebook(notebookId)?.let { nb ->
                notebookDao.update(nb.copy(pageIds = pageIds, updatedAt = System.currentTimeMillis()))
            }
        }
    }

    // PDF import
    fun copyPdfToNotebook(notebookId: String, uri: Uri): File? {
        return runCatching {
            val dst = pdfFile(notebookId)
            dst.parentFile?.mkdirs()
            val input = context.contentResolver.openInputStream(uri) ?: return null
            input.use { src ->
                FileOutputStream(dst).use { out ->
                    src.copyTo(out)
                }
            }
            dst
        }.getOrNull()
    }

    suspend fun inspectPdf(pdfFile: File): List<PdfPageMeta> = withContext(Dispatchers.IO) {
        PdfHelper.inspectPdf(pdfFile)
    }

    suspend fun extractPageText(pdfFile: File, pageIndex: Int): String = withContext(Dispatchers.IO) {
        PdfHelper.extractPageText(context, pdfFile, pageIndex)
    }

    // Image handling
    suspend fun importImage(notebookId: String, uri: Uri): ImageBlock? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = imagesDir(notebookId).apply { mkdirs() }
            val input = context.contentResolver.openInputStream(uri) ?: return@withContext null
            val bytes = input.use { it.readBytes() }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            val maxDim = 1600
            var sample = 1
            while (max(bounds.outWidth, bounds.outHeight) / sample > maxDim) sample *= 2
            val decoded = BitmapFactory.decodeByteArray(
                bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample }
            ) ?: return@withContext null

            val fileName = "${UUID.randomUUID()}.jpg"
            val outFile = File(dir, fileName)
            FileOutputStream(outFile).use { fos ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 88, fos)
            }
            val aspect = if (decoded.height > 0) decoded.width.toFloat() / decoded.height.toFloat() else 1f
            val targetW = 520f
            val targetH = targetW / aspect
            decoded.recycle()

            ImageBlock(
                fileName = fileName,
                x = (NotePage.DEFAULT_PAGE_WIDTH - targetW) / 2f,
                y = 220f,
                width = targetW,
                height = targetH
            )
        }.getOrNull()
    }

    fun loadImageFile(notebookId: String, fileName: String): File = File(imagesDir(notebookId), fileName)

    // Export
    fun exportDirectory(): File = File(context.cacheDir, "exports").apply { mkdirs() }

    // Backup/Restore (legacy JSON-based, kept for compatibility)
    suspend fun saveLibrary(state: LibraryState) = withContext(Dispatchers.IO) {
        // Not needed with Room - kept for backup compatibility
    }

    suspend fun loadLibrary(): LibraryState = withContext(Dispatchers.IO) {
        LibraryState(
            folders = folderDao.getAllFolders(),
            notebooks = notebookDao.getAllNotebooks()
        )
    }

    suspend fun deleteNotebookFiles(notebookId: String) = withContext(Dispatchers.IO) {
        synchronized(lock) {
            notebookDir(notebookId).deleteRecursively()
        }
    }

    // Migration from old JSON format
    suspend fun migrateFromJsonIfNeeded() = withContext(Dispatchers.IO) {
        val libraryFile = File(rootDir, "library.json")
        if (libraryFile.isFile && folderDao.getAllFolders().isEmpty()) {
            // Migrate existing JSON data
            runCatching {
                val json = libraryFile.readText()
                // TODO: Parse JSON and insert into Room
                // This is a placeholder - implement if needed
            }
        }
    }
}