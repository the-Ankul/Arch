package com.ankul.clearnotes.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ankul.clearnotes.data.HIGHLIGHTER_COLORS
import com.ankul.clearnotes.data.INK_COLORS
import com.ankul.clearnotes.data.InkKind
import com.ankul.clearnotes.data.NoteLayer
import com.ankul.clearnotes.data.NotePage
import com.ankul.clearnotes.data.Notebook
import com.ankul.clearnotes.data.NotesRepository
import com.ankul.clearnotes.data.PaperTemplate
import com.ankul.clearnotes.data.Stroke
import com.ankul.clearnotes.data.StrokePoint
import com.ankul.clearnotes.data.TextBlock
import com.ankul.clearnotes.data.ToolType
import com.ankul.clearnotes.io.PdfHelper
import com.ankul.clearnotes.io.StrokeBeautifier
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun EditorScreen(
    repo: NotesRepository,
    notebook: Notebook,
    page: NotePage,
    pageIndex: Int,
    pageCount: Int,
    onBack: () -> Unit,
    onPageChanged: (NotePage) -> Unit,
    onSwitchPage: (Int) -> Unit,
    onAddPage: () -> Unit,
    onDuplicatePage: () -> Unit,
    onDeletePage: () -> Unit,
    onPickImage: () -> Unit,
    onExportPng: () -> Unit,
    onExportPdf: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeTool by remember { mutableStateOf(ToolType.PEN) }
    var penColor by remember { mutableStateOf(INK_COLORS.first()) }
    var penWidth by remember { mutableFloatStateOf(5f) }
    var highlighterColor by remember { mutableStateOf(HIGHLIGHTER_COLORS.first()) }
    var highlighterWidth by remember { mutableFloatStateOf(10f) }
    var beautifyEnabled by remember { mutableStateOf(true) }
    var shapeSnapEnabled by remember { mutableStateOf(true) }
    var showStylePanel by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showTemplateDialog by remember { mutableStateOf(false) }
    var showLayersSheet by remember { mutableStateOf(false) }
    var showPdfTextSheet by remember(page.id) { mutableStateOf(false) }
    var pdfExtractedText by remember(page.id) { mutableStateOf<String?>(null) }
    var pdfTextLoading by remember(page.id) { mutableStateOf(false) }
    var renamingLayer by remember { mutableStateOf<NoteLayer?>(null) }
    var deletingLayer by remember { mutableStateOf<NoteLayer?>(null) }
    var isTransformingSelection by remember { mutableStateOf(false) }
    var lastLayerToastMs by remember { mutableStateOf(0L) }

    fun toastLayerBlocked(layer: NoteLayer) {
        val now = System.currentTimeMillis()
        if (now - lastLayerToastMs < 1500L) return
        lastLayerToastMs = now
        val msg = if (layer.locked) "Layer \"${layer.name}\" is locked" else "Layer \"${layer.name}\" is hidden"
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    var editingText by remember { mutableStateOf<TextBlock?>(null) }
    var pendingNewTextPos by remember { mutableStateOf<Offset?>(null) }

    // Selection state (works for single inserted image/text OR full lasso selection)
    var selStrokes by remember(page.id) { mutableStateOf<Set<String>>(emptySet()) }
    var selTexts by remember(page.id) { mutableStateOf<Set<String>>(emptySet()) }
    var selImages by remember(page.id) { mutableStateOf<Set<String>>(emptySet()) }
    val hasSelection = selStrokes.isNotEmpty() || selTexts.isNotEmpty() || selImages.isNotEmpty()

    // Live draw-only ink & lasso buffers (avoid full-screen recomposition on every touch sample)
    val livePoints = remember(page.id) { mutableListOf<StrokePoint>() }
    var liveStrokeTemplate by remember(page.id) { mutableStateOf<Stroke?>(null) }
    var strokeTick by remember(page.id) { mutableIntStateOf(0) }
    val liveLassoPoints = remember(page.id) { mutableListOf<StrokePoint>() }
    var lassoTick by remember(page.id) { mutableIntStateOf(0) }

    // Track newly inserted images so they auto-select & switch to move/resize/rotate mode
    var seenImageIds by remember(page.id) { mutableStateOf(page.images.map { it.id }.toSet()) }
    LaunchedEffect(page.id, page.images) {
        val currentIds = page.images.map { it.id }.toSet()
        val added = currentIds - seenImageIds
        if (added.isNotEmpty()) {
            selStrokes = emptySet()
            selTexts = emptySet()
            selImages = setOf(added.last())
            activeTool = ToolType.PAN
            showStylePanel = false
        }
        seenImageIds = currentIds
    }

    // Per-page zoom/pan
    var zoom by remember(page.id) { mutableFloatStateOf(1f) }
    var panX by remember(page.id) { mutableFloatStateOf(0f) }
    var panY by remember(page.id) { mutableFloatStateOf(0f) }

    // Undo / redo stacks per page
    val undoStack = remember(page.id) { mutableStateListOf<NotePage>() }
    val redoStack = remember(page.id) { mutableStateListOf<NotePage>() }

    var pdfBitmap by remember(page.id, page.pdfPageIndex) { mutableStateOf<ImageBitmap?>(null) }

    // Cache decoded image bitmaps by (id, fileName) so drag/resize/rotate never hits disk
    val imageBitmaps = remember(page.id) { mutableStateMapOf<String, ImageBitmap>() }
    val imageFilesKey = remember(page.images) { page.images.map { it.id to it.fileName } }
    LaunchedEffect(page.id, imageFilesKey) {
        val validIds = imageFilesKey.map { it.first }.toSet()
        imageBitmaps.keys.toList().filterNot { it in validIds }.forEach { imageBitmaps.remove(it) }
        imageFilesKey.forEach { (id, fileName) ->
            if (id !in imageBitmaps) {
                val f = repo.loadImageFile(notebook.id, fileName)
                if (f.isFile) {
                    BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap()?.let { imageBitmaps[id] = it }
                }
            }
        }
    }

    LaunchedEffect(page.id, page.pdfPageIndex, notebook.hasPdfSource) {
        pdfBitmap = if (page.pdfPageIndex != null && notebook.hasPdfSource) {
            PdfHelper.renderPdfPageBitmap(repo.pdfFile(notebook.id), page.pdfPageIndex, 1400)?.asImageBitmap()
        } else null
    }

    val currentPage by rememberUpdatedState(page)
    val currentTool by rememberUpdatedState(activeTool)
    val currentPenColor by rememberUpdatedState(penColor)
    val currentPenWidth by rememberUpdatedState(penWidth)
    val currentHlColor by rememberUpdatedState(highlighterColor)
    val currentHlWidth by rememberUpdatedState(highlighterWidth)
    val currentBeautify by rememberUpdatedState(beautifyEnabled)
    val currentShapeSnap by rememberUpdatedState(shapeSnapEnabled)
    val curSelStrokes by rememberUpdatedState(selStrokes)
    val curSelTexts by rememberUpdatedState(selTexts)
    val curSelImages by rememberUpdatedState(selImages)

    fun clearSelection() {
        selStrokes = emptySet()
        selTexts = emptySet()
        selImages = emptySet()
        liveLassoPoints.clear()
        lassoTick++
    }

    fun pushUndoSnapshot(snapshot: NotePage) {
        undoStack.add(snapshot)
        if (undoStack.size > 40) undoStack.removeAt(0)
        redoStack.clear()
    }

    fun itemBelongsToLayer(p: NotePage, itemLayerId: String, targetLayerId: String): Boolean {
        val layers = p.effectiveLayers()
        if (itemLayerId == targetLayerId) return true
        val known = layers.map { it.id }.toSet()
        return targetLayerId == layers.first().id && itemLayerId !in known
    }

    fun isItemEditable(p: NotePage, itemLayerId: String): Boolean {
        val layers = p.effectiveLayers()
        val owner = layers.find { it.id == itemLayerId } ?: layers.first()
        return owner.visible && !owner.locked
    }

    fun clearSelectionForLayer(p: NotePage, layerId: String) {
        selStrokes = selStrokes.filterNot { id ->
            val st = p.strokes.find { it.id == id }
            st != null && itemBelongsToLayer(p, st.layerId, layerId)
        }.toSet()
        selTexts = selTexts.filterNot { id ->
            val tb = p.texts.find { it.id == id }
            tb != null && itemBelongsToLayer(p, tb.layerId, layerId)
        }.toSet()
        selImages = selImages.filterNot { id ->
            val im = p.images.find { it.id == id }
            im != null && itemBelongsToLayer(p, im.layerId, layerId)
        }.toSet()
    }

    fun commitPage(newPage: NotePage, pushUndo: Boolean = true) {
        if (pushUndo) pushUndoSnapshot(currentPage)
        onPageChanged(newPage)
    }

    fun addLayer() {
        val existing = currentPage.effectiveLayers()
        val nextNum = existing.size + 1
        var candidate = "Layer $nextNum"
        val names = existing.map { it.name }.toSet()
        var k = nextNum
        while (candidate in names) {
            k++
            candidate = "Layer $k"
        }
        val layer = NoteLayer(name = candidate)
        commitPage(currentPage.copy(layers = existing + layer, activeLayerId = layer.id))
    }

    fun moveLayer(layerId: String, moveUpInVisualStack: Boolean) {
        val list = currentPage.effectiveLayers().toMutableList()
        val idx = list.indexOfFirst { it.id == layerId }
        if (idx < 0) return
        val newIdx = if (moveUpInVisualStack) idx + 1 else idx - 1
        if (newIdx !in list.indices) return
        val item = list.removeAt(idx)
        list.add(newIdx, item)
        commitPage(currentPage.copy(layers = list))
    }

    fun performDeleteLayer(layer: NoteLayer) {
        val list = currentPage.effectiveLayers()
        if (list.size <= 1) return
        clearSelectionForLayer(currentPage, layer.id)
        val remaining = list.filterNot { it.id == layer.id }
        val nextActive = if (currentPage.activeLayerId == layer.id) remaining.last().id else currentPage.activeLayerId
        commitPage(
            currentPage.copy(
                layers = remaining,
                activeLayerId = nextActive,
                strokes = currentPage.strokes.filterNot { itemBelongsToLayer(currentPage, it.layerId, layer.id) },
                texts = currentPage.texts.filterNot { itemBelongsToLayer(currentPage, it.layerId, layer.id) },
                images = currentPage.images.filterNot { itemBelongsToLayer(currentPage, it.layerId, layer.id) }
            )
        )
    }

    fun duplicateSelection() {
        if (!hasSelection) return
        val newStrokeIds = mutableSetOf<String>()
        val newTextIds = mutableSetOf<String>()
        val newImageIds = mutableSetOf<String>()
        val addedStrokes = currentPage.strokes.filter { it.id in selStrokes }.map { s ->
            val id = UUID.randomUUID().toString()
            newStrokeIds.add(id)
            s.copy(id = id, points = s.points.map { p -> p.copy(x = p.x + 28f, y = p.y + 28f) })
        }
        val addedTexts = currentPage.texts.filter { it.id in selTexts }.map { t ->
            val id = UUID.randomUUID().toString()
            newTextIds.add(id)
            t.copy(id = id, x = t.x + 28f, y = t.y + 28f)
        }
        val addedImages = currentPage.images.filter { it.id in selImages }.map { im ->
            val id = UUID.randomUUID().toString()
            newImageIds.add(id)
            im.copy(id = id, x = im.x + 28f, y = im.y + 28f)
        }
        // Prevent auto-select effect from overriding multi-selection
        seenImageIds = seenImageIds + newImageIds
        commitPage(
            currentPage.copy(
                strokes = currentPage.strokes + addedStrokes,
                texts = currentPage.texts + addedTexts,
                images = currentPage.images + addedImages
            )
        )
        selStrokes = newStrokeIds
        selTexts = newTextIds
        selImages = newImageIds
    }

    fun deleteSelection() {
        if (!hasSelection) return
        commitPage(
            currentPage.copy(
                strokes = currentPage.strokes.filterNot { it.id in selStrokes },
                texts = currentPage.texts.filterNot { it.id in selTexts },
                images = currentPage.images.filterNot { it.id in selImages }
            )
        )
        clearSelection()
    }

    fun beautifySelection() {
        if (selStrokes.isEmpty()) return
        val updated = currentPage.strokes.map { s ->
            if (s.id in selStrokes && s.kind == InkKind.PEN && s.points.size >= 3) {
                s.copy(points = StrokeBeautifier.beautify(s.points), beautified = true)
            } else s
        }
        commitPage(currentPage.copy(strokes = updated))
    }

    fun levelSelection() {
        if (selStrokes.isEmpty()) return
        val leveled = StrokeBeautifier.levelStrokes(currentPage, selStrokes)
        if (leveled != currentPage) commitPage(leveled)
    }

    fun openPdfTextSheet() {
        val pdfIdx = page.pdfPageIndex ?: return
        showPdfTextSheet = true
        if (pdfExtractedText == null && !pdfTextLoading) {
            pdfTextLoading = true
            scope.launch {
                pdfExtractedText = PdfHelper.extractPageText(context, repo.pdfFile(notebook.id), pdfIdx)
                pdfTextLoading = false
            }
        }
    }

    val selBounds = remember(page, selStrokes, selTexts, selImages) {
        StrokeBeautifier.selectionBounds(page, selStrokes, selTexts, selImages)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(
                            notebook.title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        val curLayer = page.activeLayer()
                        val layerTag = buildString {
                            append(" • ")
                            append(curLayer.name)
                            if (!curLayer.visible) append(" (hidden)")
                            else if (curLayer.locked) append(" (locked)")
                        }
                        Text(
                            "Page ${pageIndex + 1} of $pageCount$layerTag",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        enabled = undoStack.isNotEmpty(),
                        onClick = {
                            if (undoStack.isNotEmpty()) {
                                val prev = undoStack.removeAt(undoStack.lastIndex)
                                redoStack.add(page)
                                clearSelection()
                                onPageChanged(prev)
                            }
                        }
                    ) { Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo") }
                    IconButton(
                        enabled = redoStack.isNotEmpty(),
                        onClick = {
                            if (redoStack.isNotEmpty()) {
                                val next = redoStack.removeAt(redoStack.lastIndex)
                                undoStack.add(page)
                                clearSelection()
                                onPageChanged(next)
                            }
                        }
                    ) { Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo") }
                    if (page.pdfPageIndex != null && notebook.hasPdfSource) {
                        IconButton(onClick = ::openPdfTextSheet) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy PDF text")
                        }
                    }
                    IconButton(onClick = { showLayersSheet = true }) {
                        Icon(Icons.Default.Layers, contentDescription = "Layers")
                    }
                    if (zoom > 1.02f) {
                        IconButton(onClick = { zoom = 1f; panX = 0f; panY = 0f }) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Reset zoom")
                        }
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Page menu")
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Insert Image") },
                                leadingIcon = { Icon(Icons.Default.Image, null) },
                                onClick = { showMenu = false; onPickImage() }
                            )
                            if (page.pdfPageIndex != null && notebook.hasPdfSource) {
                                DropdownMenuItem(
                                    text = { Text("Copy Text from PDF") },
                                    leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                                    onClick = { showMenu = false; openPdfTextSheet() }
                                )
                            }
                            if (page.pdfPageIndex == null) {
                                DropdownMenuItem(
                                    text = { Text("Change Paper Template") },
                                    leadingIcon = { Icon(Icons.Default.GridOn, null) },
                                    onClick = { showMenu = false; showTemplateDialog = true }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Add Page") },
                                leadingIcon = { Icon(Icons.Default.Add, null) },
                                onClick = { showMenu = false; onAddPage() }
                            )
                            DropdownMenuItem(
                                text = { Text("Duplicate Page") },
                                leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                                onClick = { showMenu = false; onDuplicatePage() }
                            )
                            DropdownMenuItem(
                                text = { Text("Export Page as PNG") },
                                leadingIcon = { Icon(Icons.Default.Share, null) },
                                onClick = { showMenu = false; onExportPng() }
                            )
                            DropdownMenuItem(
                                text = { Text("Export Notebook as PDF") },
                                leadingIcon = { Icon(Icons.Default.PictureAsPdf, null) },
                                onClick = { showMenu = false; onExportPdf() }
                            )
                            if (pageCount > 1) {
                                DropdownMenuItem(
                                    text = { Text("Delete Current Page") },
                                    leadingIcon = { Icon(Icons.Default.Delete, null) },
                                    onClick = { showMenu = false; onDeletePage() }
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(bottom = 6.dp)) {
                    // Selection action bar (Lasso / selected image / selected text)
                    AnimatedVisibility(visible = hasSelection) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selTexts.size == 1 && selStrokes.isEmpty() && selImages.isEmpty()) {
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        editingText = currentPage.texts.find { it.id in selTexts }
                                    },
                                    leadingIcon = { Icon(Icons.Default.Edit, null, Modifier.size(16.dp)) },
                                    label = { Text("Edit Text") }
                                )
                            }
                            if (selStrokes.isNotEmpty()) {
                                FilterChip(
                                    selected = false,
                                    onClick = ::beautifySelection,
                                    leadingIcon = { Icon(Icons.Default.AutoAwesome, null, Modifier.size(16.dp)) },
                                    label = { Text("Beautify") }
                                )
                                FilterChip(
                                    selected = false,
                                    onClick = ::levelSelection,
                                    label = { Text("Straighten") }
                                )
                            }
                            FilterChip(
                                selected = false,
                                onClick = ::duplicateSelection,
                                leadingIcon = { Icon(Icons.Default.ContentCopy, null, Modifier.size(16.dp)) },
                                label = { Text("Duplicate") }
                            )
                            FilterChip(
                                selected = false,
                                onClick = ::deleteSelection,
                                leadingIcon = { Icon(Icons.Default.Delete, null, Modifier.size(16.dp)) },
                                label = { Text("Delete") }
                            )
                            FilterChip(
                                selected = false,
                                onClick = ::clearSelection,
                                leadingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) },
                                label = { Text("Done") }
                            )
                        }
                    }

                    // Pen / Highlighter style & beautify panel
                    AnimatedVisibility(visible = showStylePanel && (activeTool == ToolType.PEN || activeTool == ToolType.HIGHLIGHTER)) {
                        val colors = if (activeTool == ToolType.PEN) INK_COLORS else HIGHLIGHTER_COLORS
                        val selColor = if (activeTool == ToolType.PEN) penColor else highlighterColor
                        val selWidth = if (activeTool == ToolType.PEN) penWidth else highlighterWidth
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                colors.forEach { c ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(c))
                                            .border(
                                                width = if (c == selColor) 2.5.dp else 1.dp,
                                                color = if (c == selColor) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                if (activeTool == ToolType.PEN) penColor = c else highlighterColor = c
                                            }
                                    )
                                }
                            }
                            if (activeTool == ToolType.PEN) {
                                Row(
                                    modifier = Modifier.padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = beautifyEnabled,
                                        onClick = { beautifyEnabled = !beautifyEnabled },
                                        leadingIcon = { Icon(Icons.Default.AutoAwesome, null, Modifier.size(16.dp)) },
                                        label = { Text("Beautify ink") }
                                    )
                                    FilterChip(
                                        selected = shapeSnapEnabled,
                                        onClick = { shapeSnapEnabled = !shapeSnapEnabled },
                                        label = { Text("Shape snap") }
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Size", style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.width(8.dp))
                                Slider(
                                    value = selWidth,
                                    onValueChange = {
                                        if (activeTool == ToolType.PEN) penWidth = it else highlighterWidth = it
                                    },
                                    valueRange = if (activeTool == ToolType.PEN) 2f..22f else 5f..24f,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("${selWidth.roundToInt()}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ToolButton(
                                selected = activeTool == ToolType.PEN,
                                onClick = {
                                    if (activeTool == ToolType.PEN) showStylePanel = !showStylePanel
                                    else { activeTool = ToolType.PEN; showStylePanel = true }
                                    clearSelection()
                                },
                                icon = { Icon(Icons.Default.Edit, contentDescription = "Pen", Modifier.size(20.dp)) }
                            )
                            ToolButton(
                                selected = activeTool == ToolType.HIGHLIGHTER,
                                onClick = {
                                    if (activeTool == ToolType.HIGHLIGHTER) showStylePanel = !showStylePanel
                                    else { activeTool = ToolType.HIGHLIGHTER; showStylePanel = true }
                                    clearSelection()
                                },
                                icon = { Icon(Icons.Default.Brush, contentDescription = "Highlighter", Modifier.size(20.dp)) }
                            )
                            ToolButton(
                                selected = activeTool == ToolType.ERASER,
                                onClick = { activeTool = ToolType.ERASER; showStylePanel = false; clearSelection() },
                                icon = { Icon(Icons.Default.AutoFixHigh, contentDescription = "Eraser", Modifier.size(20.dp)) }
                            )
                            ToolButton(
                                selected = activeTool == ToolType.LASSO,
                                onClick = { activeTool = ToolType.LASSO; showStylePanel = false },
                                icon = { Icon(Icons.Default.Gesture, contentDescription = "Lasso select", Modifier.size(20.dp)) }
                            )
                            ToolButton(
                                selected = activeTool == ToolType.TEXT,
                                onClick = { activeTool = ToolType.TEXT; showStylePanel = false },
                                icon = { Icon(Icons.Default.TextFields, contentDescription = "Text", Modifier.size(20.dp)) }
                            )
                            ToolButton(
                                selected = activeTool == ToolType.PAN,
                                onClick = { activeTool = ToolType.PAN; showStylePanel = false },
                                icon = { Icon(Icons.Default.PanTool, contentDescription = "Select & pan", Modifier.size(20.dp)) }
                            )
                            IconButton(onClick = onPickImage, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.Image, contentDescription = "Add image", modifier = Modifier.size(20.dp))
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                enabled = pageIndex > 0,
                                onClick = { onSwitchPage(pageIndex - 1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous page", modifier = Modifier.size(18.dp))
                            }
                            Text(
                                "${pageIndex + 1}/$pageCount",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                            IconButton(
                                onClick = {
                                    if (pageIndex < pageCount - 1) onSwitchPage(pageIndex + 1)
                                    else onAddPage()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    if (pageIndex < pageCount - 1) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.Add,
                                    contentDescription = if (pageIndex < pageCount - 1) "Next page" else "Add page",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val padPx = with(density) { 20.dp.toPx() }
            val availW = (constraints.maxWidth - padPx).coerceAtLeast(100f)
            val availH = (constraints.maxHeight - padPx).coerceAtLeast(100f)
            val baseScale = min(availW / page.width, availH / page.height)
            val pageWDp = with(density) { (page.width * baseScale).toDp() }
            val pageHDp = with(density) { (page.height * baseScale).toDp() }

            Box(
                modifier = Modifier
                    .size(pageWDp, pageHDp)
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = panX
                        translationY = panY
                    }
                    .shadow(6.dp, RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(page.backgroundArgb))
                    .pointerInput(page.id, baseScale) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = true)
                            if (isTransformingSelection || down.isConsumed) return@awaitEachGesture
                            val tool = currentTool
                            val activeLayerNow = currentPage.activeLayer()
                            var drew = false
                            var erasedAny = false
                            var snapshotBeforeErase: NotePage? = null
                            var lassoing = false
                            val startPos = down.position
                            var moved = false

                            fun toPage(pt: Offset, pressure: Float = 0.5f): StrokePoint = StrokePoint(
                                x = (pt.x / baseScale).coerceIn(0f, currentPage.width),
                                y = (pt.y / baseScale).coerceIn(0f, currentPage.height),
                                pressure = pressure.coerceIn(0.15f, 1f)
                            )

                            if (tool == ToolType.PEN || tool == ToolType.HIGHLIGHTER) {
                                if (!activeLayerNow.visible || activeLayerNow.locked) {
                                    toastLayerBlocked(activeLayerNow)
                                } else {
                                    livePoints.clear()
                                    livePoints.add(toPage(down.position, down.pressure))
                                    liveStrokeTemplate = Stroke(
                                        kind = if (tool == ToolType.HIGHLIGHTER) InkKind.HIGHLIGHTER else InkKind.PEN,
                                        colorArgb = if (tool == ToolType.HIGHLIGHTER) currentHlColor else currentPenColor,
                                        width = if (tool == ToolType.HIGHLIGHTER) currentHlWidth else currentPenWidth,
                                        points = emptyList(),
                                        beautified = false,
                                        layerId = activeLayerNow.id
                                    )
                                    strokeTick++
                                    drew = true
                                }
                            } else if (tool == ToolType.LASSO) {
                                liveLassoPoints.clear()
                                liveLassoPoints.add(toPage(down.position))
                                lassoTick++
                                lassoing = true
                            }

                            while (true) {
                                val event = awaitPointerEvent()
                                val pressed = event.changes.filter { it.pressed }
                                if (pressed.isEmpty()) break

                                if (isTransformingSelection || pressed.any { it.isConsumed }) {
                                    if (drew) {
                                        livePoints.clear()
                                        liveStrokeTemplate = null
                                        strokeTick++
                                        drew = false
                                    }
                                    if (lassoing) {
                                        liveLassoPoints.clear()
                                        lassoTick++
                                        lassoing = false
                                    }
                                    continue
                                }

                                if (pressed.size >= 2) {
                                    if (drew && livePoints.size <= 3) {
                                        livePoints.clear()
                                        liveStrokeTemplate = null
                                        strokeTick++
                                        drew = false
                                    }
                                    if (lassoing) {
                                        liveLassoPoints.clear()
                                        lassoTick++
                                        lassoing = false
                                    }
                                    val z = event.calculateZoom()
                                    val p = event.calculatePan()
                                    val centroid = event.calculateCentroid(useCurrent = true)
                                    val oldZoom = zoom
                                    val newZoom = (oldZoom * z).coerceIn(0.75f, 4.0f)
                                    if (centroid != Offset.Unspecified) {
                                        val cx = centroid.x - size.width / 2f
                                        val cy = centroid.y - size.height / 2f
                                        panX = (panX + p.x * oldZoom) + cx * (oldZoom - newZoom)
                                        panY = (panY + p.y * oldZoom) + cy * (oldZoom - newZoom)
                                    } else {
                                        panX += p.x * oldZoom
                                        panY += p.y * oldZoom
                                    }
                                    zoom = newZoom
                                    event.changes.forEach { it.consume() }
                                    continue
                                }

                                val ch = pressed.first()
                                if (!moved && hypot(ch.position.x - startPos.x, ch.position.y - startPos.y) > 10f) {
                                    moved = true
                                }

                                when (tool) {
                                    ToolType.PEN, ToolType.HIGHLIGHTER -> {
                                        if (drew) {
                                            var addedAny = false
                                            // Consume batched historical touch samples (120-240Hz smooth curves)
                                            for (hist in ch.historical) {
                                                val hp = toPage(hist.position, ch.pressure)
                                                val last = livePoints.last()
                                                if (hypot(hp.x - last.x, hp.y - last.y) >= 0.8f) {
                                                    livePoints.add(hp)
                                                    addedAny = true
                                                }
                                            }
                                            val np = toPage(ch.position, ch.pressure)
                                            val last = livePoints.last()
                                            if (hypot(np.x - last.x, np.y - last.y) >= 0.8f) {
                                                livePoints.add(np)
                                                addedAny = true
                                            }
                                            if (addedAny) strokeTick++
                                            ch.consume()
                                        }
                                    }
                                    ToolType.LASSO -> {
                                        if (lassoing) {
                                            var addedAny = false
                                            for (hist in ch.historical) {
                                                val hp = toPage(hist.position)
                                                val last = liveLassoPoints.last()
                                                if (hypot(hp.x - last.x, hp.y - last.y) >= 3.5f) {
                                                    liveLassoPoints.add(hp)
                                                    addedAny = true
                                                }
                                            }
                                            val np = toPage(ch.position)
                                            val last = liveLassoPoints.last()
                                            if (hypot(np.x - last.x, np.y - last.y) >= 3.5f) {
                                                liveLassoPoints.add(np)
                                                addedAny = true
                                            }
                                            if (addedAny) lassoTick++
                                            ch.consume()
                                        }
                                    }
                                    ToolType.ERASER -> {
                                        val radius = 28f / zoom.coerceAtLeast(1f)
                                        val samplePts = ArrayList<StrokePoint>(ch.historical.size + 1)
                                        for (hist in ch.historical) samplePts.add(toPage(hist.position))
                                        samplePts.add(toPage(ch.position))
                                        val hitIds = mutableSetOf<String>()
                                        for (s in currentPage.strokes) {
                                            if (!isItemEditable(currentPage, s.layerId)) continue
                                            val maxDist = radius + s.width
                                            var hit = false
                                            for (tp in samplePts) {
                                                for (sp in s.points) {
                                                    if (hypot(sp.x - tp.x, sp.y - tp.y) <= maxDist) {
                                                        hit = true
                                                        break
                                                    }
                                                }
                                                if (hit) break
                                            }
                                            if (hit) hitIds.add(s.id)
                                        }
                                        if (hitIds.isNotEmpty()) {
                                            if (!erasedAny) {
                                                snapshotBeforeErase = currentPage
                                                erasedAny = true
                                            }
                                            onPageChanged(currentPage.copy(strokes = currentPage.strokes.filterNot { it.id in hitIds }))
                                        }
                                        ch.consume()
                                    }
                                    ToolType.PAN -> {
                                        val delta = event.calculatePan()
                                        panX += delta.x * zoom
                                        panY += delta.y * zoom
                                        ch.consume()
                                    }
                                    ToolType.TEXT -> {
                                        ch.consume()
                                    }
                                }
                            }

                            if (drew) {
                                val tmpl = liveStrokeTemplate
                                val rawPts = livePoints.toList()
                                livePoints.clear()
                                liveStrokeTemplate = null
                                strokeTick++
                                if (tmpl != null && rawPts.isNotEmpty()) {
                                    val isPen = tmpl.kind == InkKind.PEN
                                    val snapped = if (isPen && currentShapeSnap) StrokeBeautifier.trySnapShape(rawPts) else null
                                    val finalStroke = when {
                                        snapped != null -> tmpl.copy(points = snapped, beautified = false)
                                        isPen && currentBeautify && rawPts.size >= 3 ->
                                            tmpl.copy(points = StrokeBeautifier.beautify(rawPts), beautified = true)
                                        else -> tmpl.copy(points = rawPts)
                                    }
                                    commitPage(currentPage.copy(strokes = currentPage.strokes + finalStroke), pushUndo = true)
                                }
                            } else if (lassoing) {
                                val poly = liveLassoPoints.toList()
                                liveLassoPoints.clear()
                                lassoTick++
                                if (moved && poly.size >= 3) {
                                    selStrokes = currentPage.strokes
                                        .filter { isItemEditable(currentPage, it.layerId) && StrokeBeautifier.strokeInsidePolygon(it, poly) }
                                        .map { it.id }.toSet()
                                    selTexts = currentPage.texts
                                        .filter {
                                            isItemEditable(currentPage, it.layerId) && run {
                                                val b = StrokeBeautifier.textApproxBounds(it)
                                                StrokeBeautifier.pointInPolygon(b.centerX, b.centerY, poly)
                                            }
                                        }
                                        .map { it.id }.toSet()
                                    selImages = currentPage.images
                                        .filter {
                                            isItemEditable(currentPage, it.layerId) &&
                                                StrokeBeautifier.pointInPolygon(it.x + it.width / 2f, it.y + it.height / 2f, poly)
                                        }
                                        .map { it.id }.toSet()
                                } else {
                                    clearSelection()
                                }
                            } else if (erasedAny && snapshotBeforeErase != null) {
                                pushUndoSnapshot(snapshotBeforeErase)
                            } else if (tool == ToolType.TEXT && !moved) {
                                val al = currentPage.activeLayer()
                                if (!al.visible || al.locked) {
                                    toastLayerBlocked(al)
                                } else {
                                    val tp = toPage(startPos)
                                    pendingNewTextPos = Offset(tp.x, tp.y)
                                }
                            } else if (tool == ToolType.PAN && !moved) {
                                clearSelection()
                            }
                        }
                    }
            ) {
                // 1. Base Document Layer (Template + PDF Background, protected)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (page.baseVisible) {
                        val native = drawContext.canvas.nativeCanvas
                        native.save()
                        native.scale(baseScale, baseScale)
                        PdfHelper.drawTemplate(native, page)
                        pdfBitmap?.let { bmp ->
                            drawImage(
                                image = bmp,
                                dstOffset = IntOffset.Zero,
                                dstSize = IntSize(page.width.roundToInt(), page.height.roundToInt())
                            )
                        }
                        native.restore()
                    } else {
                        drawRect(color = Color.White, size = size)
                    }
                }

                // 2. Non-destructive editing layers (bottom to top)
                val orderedLayers = page.effectiveLayers()
                orderedLayers.forEach { layer ->
                    if (!layer.visible) return@forEach
                    val layerImages = page.images.filter { itemBelongsToLayer(page, it.layerId, layer.id) }
                    val layerStrokes = page.strokes.filter { itemBelongsToLayer(page, it.layerId, layer.id) }
                    val layerTexts = page.texts.filter { itemBelongsToLayer(page, it.layerId, layer.id) }
                    val canInteract = !layer.locked

                    // 2a. Images on this layer
                    layerImages.forEach { im ->
                        val bmp = imageBitmaps[im.id]
                        if (bmp != null) {
                            Box(
                                modifier = Modifier
                                    .offset { IntOffset((im.x * baseScale).roundToInt(), (im.y * baseScale).roundToInt()) }
                                    .size(
                                        with(density) { (im.width * baseScale).toDp() },
                                        with(density) { (im.height * baseScale).toDp() }
                                    )
                                    .graphicsLayer { rotationZ = im.rotation }
                                    .clickable(enabled = canInteract && (activeTool == ToolType.PAN || activeTool == ToolType.TEXT || activeTool == ToolType.LASSO)) {
                                        selStrokes = emptySet()
                                        selTexts = emptySet()
                                        selImages = setOf(im.id)
                                    }
                            ) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    // 2b. Strokes on this layer (smooth & calligraphic tapered ink)
                    if (layerStrokes.isNotEmpty()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val native = drawContext.canvas.nativeCanvas
                            native.save()
                            native.scale(baseScale, baseScale)
                            layerStrokes.forEach { drawSmoothStroke(it) }
                            native.restore()
                        }
                    }

                    // 2c. Text boxes on this layer
                    layerTexts.forEach { tb ->
                        val scaledSp = with(density) { (tb.fontSize * baseScale).toSp() }
                        Box(
                            modifier = Modifier
                                .offset { IntOffset((tb.x * baseScale).roundToInt(), (tb.y * baseScale).roundToInt()) }
                                .graphicsLayer { rotationZ = tb.rotation }
                                .clickable(enabled = canInteract && (activeTool == ToolType.TEXT || activeTool == ToolType.PAN || activeTool == ToolType.LASSO)) {
                                    selStrokes = emptySet()
                                    selImages = emptySet()
                                    selTexts = setOf(tb.id)
                                }
                                .padding(2.dp)
                        ) {
                            Text(
                                text = tb.text,
                                color = Color(tb.colorArgb),
                                fontSize = scaledSp,
                                lineHeight = scaledSp * 1.28f
                            )
                        }
                    }
                }

                // 3. Dedicated low-latency live ink & lasso overlay (draw-phase only, zero recomposition!)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    @Suppress("UNUSED_VARIABLE")
                    val st = strokeTick
                    @Suppress("UNUSED_VARIABLE")
                    val lt = lassoTick

                    val tmpl = liveStrokeTemplate
                    if (tmpl != null && livePoints.isNotEmpty()) {
                        val native = drawContext.canvas.nativeCanvas
                        native.save()
                        native.scale(baseScale, baseScale)
                        drawSmoothStroke(tmpl, livePoints)
                        native.restore()
                    }
                    if (liveLassoPoints.size >= 2) {
                        val native = drawContext.canvas.nativeCanvas
                        native.save()
                        native.scale(baseScale, baseScale)
                        val lp = androidx.compose.ui.graphics.Path().apply {
                            moveTo(liveLassoPoints[0].x, liveLassoPoints[0].y)
                            for (i in 1 until liveLassoPoints.size) lineTo(liveLassoPoints[i].x, liveLassoPoints[i].y)
                        }
                        drawPath(
                            path = lp,
                            color = Color(0xFF2D6A4F),
                            style = DrawStroke(
                                width = 3.5f / zoom.coerceAtLeast(1f),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                            )
                        )
                        native.restore()
                    }
                }

                // 4. Interactive Transform Overlay (Move + Center-pivoted Resize + Rotate!)
                if (selBounds != null && hasSelection) {
                    val b = selBounds
                    val leftPx = b.left * baseScale
                    val topPx = b.top * baseScale
                    val wPx = b.width * baseScale
                    val hPx = b.height * baseScale
                    val handleSizeDp = 28.dp
                    val handleHalfPx = with(density) { (handleSizeDp / 2).toPx() }
                    val rotGapPx = with(density) { 30.dp.toPx() }
                    val primary = MaterialTheme.colorScheme.primary

                    val curLeftPx by rememberUpdatedState(leftPx)
                    val curTopPx by rememberUpdatedState(topPx)
                    val curResizeX by rememberUpdatedState(leftPx + wPx - handleHalfPx)
                    val curResizeY by rememberUpdatedState(topPx + hPx - handleHalfPx)
                    val curRotateX by rememberUpdatedState(leftPx + wPx / 2f - handleHalfPx)
                    val curRotateY by rememberUpdatedState(topPx - rotGapPx - handleHalfPx)

                    // Dashed border + drag-to-move body
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(leftPx.roundToInt(), topPx.roundToInt()) }
                            .size(with(density) { wPx.toDp() }, with(density) { hPx.toDp() })
                            .pointerInput(page.id, selStrokes, selTexts, selImages, baseScale) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()
                                    isTransformingSelection = true
                                    val snap = currentPage
                                    var pushed = false
                                    var lastWindowPos = Offset(curLeftPx + down.position.x, curTopPx + down.position.y)
                                    var lastPinchDist: Float? = null
                                    try {
                                        while (true) {
                                            val ev = awaitPointerEvent()
                                            val pressed = ev.changes.filter { it.pressed }
                                            if (pressed.isEmpty()) break
                                            ev.changes.forEach { it.consume() }
                                            if (pressed.size >= 2) {
                                                val p0 = Offset(curLeftPx + pressed[0].position.x, curTopPx + pressed[0].position.y)
                                                val p1 = Offset(curLeftPx + pressed[1].position.x, curTopPx + pressed[1].position.y)
                                                val dist = hypot(p1.x - p0.x, p1.y - p0.y).coerceAtLeast(10f)
                                                val mid = Offset((p0.x + p1.x) / 2f, (p0.y + p1.y) / 2f)
                                                val sf = lastPinchDist?.let { (dist / it).coerceIn(0.85f, 1.18f) } ?: 1f
                                                val delta = mid - lastWindowPos
                                                lastPinchDist = dist
                                                lastWindowPos = mid
                                                if (!pushed && (delta != Offset.Zero || sf != 1f)) {
                                                    pushUndoSnapshot(snap); pushed = true
                                                }
                                                val curB = StrokeBeautifier.selectionBounds(currentPage, curSelStrokes, curSelTexts, curSelImages) ?: b
                                                onPageChanged(
                                                    StrokeBeautifier.transformSelection(
                                                        page = currentPage,
                                                        strokeIds = curSelStrokes,
                                                        textIds = curSelTexts,
                                                        imageIds = curSelImages,
                                                        pivotX = curB.centerX,
                                                        pivotY = curB.centerY,
                                                        dx = delta.x / baseScale,
                                                        dy = delta.y / baseScale,
                                                        scaleFactor = sf
                                                    )
                                                )
                                            } else {
                                                lastPinchDist = null
                                                val ch = pressed.first()
                                                val winPos = Offset(curLeftPx + ch.position.x, curTopPx + ch.position.y)
                                                val delta = winPos - lastWindowPos
                                                lastWindowPos = winPos
                                                if (delta != Offset.Zero) {
                                                    if (!pushed) { pushUndoSnapshot(snap); pushed = true }
                                                    val curB = StrokeBeautifier.selectionBounds(currentPage, curSelStrokes, curSelTexts, curSelImages) ?: b
                                                    onPageChanged(
                                                        StrokeBeautifier.transformSelection(
                                                            page = currentPage,
                                                            strokeIds = curSelStrokes,
                                                            textIds = curSelTexts,
                                                            imageIds = curSelImages,
                                                            pivotX = curB.centerX,
                                                            pivotY = curB.centerY,
                                                            dx = delta.x / baseScale,
                                                            dy = delta.y / baseScale
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    } finally {
                                        isTransformingSelection = false
                                    }
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(
                                color = primary.copy(alpha = 0.08f),
                                size = Size(size.width, size.height)
                            )
                            drawRect(
                                color = primary,
                                size = Size(size.width, size.height),
                                style = DrawStroke(
                                    width = 4f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                )
                            )
                        }
                    }

                    // Bottom-Right Resize Handle (center-pivoted so rotated items stay centered)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset((leftPx + wPx - handleHalfPx).roundToInt(), (topPx + hPx - handleHalfPx).roundToInt()) }
                            .size(handleSizeDp)
                            .clip(CircleShape)
                            .background(primary)
                            .border(2.dp, Color.White, CircleShape)
                            .pointerInput(page.id, selStrokes, selTexts, selImages, baseScale) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()
                                    isTransformingSelection = true
                                    pushUndoSnapshot(currentPage)
                                    var lastWindowPos = Offset(curResizeX + down.position.x, curResizeY + down.position.y)
                                    try {
                                        while (true) {
                                            val ev = awaitPointerEvent()
                                            val pressed = ev.changes.filter { it.pressed }
                                            if (pressed.isEmpty()) break
                                            ev.changes.forEach { it.consume() }
                                            val ch = pressed.first()
                                            val winPos = Offset(curResizeX + ch.position.x, curResizeY + ch.position.y)
                                            val delta = winPos - lastWindowPos
                                            lastWindowPos = winPos
                                            if (delta == Offset.Zero) continue
                                            val curB = StrokeBeautifier.selectionBounds(currentPage, curSelStrokes, curSelTexts, curSelImages) ?: continue
                                            val oldHalfX = (curB.width / 2f).coerceAtLeast(15f)
                                            val oldHalfY = (curB.height / 2f).coerceAtLeast(15f)
                                            val oldDist = hypot(oldHalfX, oldHalfY)
                                            val newDist = hypot(
                                                (oldHalfX + delta.x / baseScale).coerceAtLeast(15f),
                                                (oldHalfY + delta.y / baseScale).coerceAtLeast(15f)
                                            )
                                            val sf = (newDist / oldDist).coerceIn(0.84f, 1.20f)
                                            onPageChanged(
                                                StrokeBeautifier.transformSelection(
                                                    page = currentPage,
                                                    strokeIds = curSelStrokes,
                                                    textIds = curSelTexts,
                                                    imageIds = curSelImages,
                                                    pivotX = curB.centerX,
                                                    pivotY = curB.centerY,
                                                    scaleFactor = sf
                                                )
                                            )
                                        }
                                    } finally {
                                        isTransformingSelection = false
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.OpenInFull, contentDescription = "Resize", tint = Color.White, modifier = Modifier.size(16.dp))
                    }

                    // Top-Center Rotate Handle
                    Box(
                        modifier = Modifier
                            .offset { IntOffset((leftPx + wPx / 2f - handleHalfPx).roundToInt(), (topPx - rotGapPx - handleHalfPx).roundToInt()) }
                            .size(handleSizeDp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                            .border(2.dp, Color.White, CircleShape)
                            .pointerInput(page.id, selStrokes, selTexts, selImages, baseScale) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()
                                    isTransformingSelection = true
                                    pushUndoSnapshot(currentPage)
                                    var lastWindowPos = Offset(curRotateX + down.position.x, curRotateY + down.position.y)
                                    try {
                                        while (true) {
                                            val ev = awaitPointerEvent()
                                            val pressed = ev.changes.filter { it.pressed }
                                            if (pressed.isEmpty()) break
                                            ev.changes.forEach { it.consume() }
                                            val ch = pressed.first()
                                            val winPos = Offset(curRotateX + ch.position.x, curRotateY + ch.position.y)
                                            val delta = winPos - lastWindowPos
                                            lastWindowPos = winPos
                                            if (delta.x == 0f) continue
                                            val curB = StrokeBeautifier.selectionBounds(currentPage, curSelStrokes, curSelTexts, curSelImages) ?: continue
                                            val deltaDeg = (delta.x / 2.2f).coerceIn(-18f, 18f)
                                            onPageChanged(
                                                StrokeBeautifier.transformSelection(
                                                    page = currentPage,
                                                    strokeIds = curSelStrokes,
                                                    textIds = curSelTexts,
                                                    imageIds = curSelImages,
                                                    pivotX = curB.centerX,
                                                    pivotY = curB.centerY,
                                                    deltaDeg = deltaDeg
                                                )
                                            )
                                        }
                                    } finally {
                                        isTransformingSelection = false
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = "Rotate", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }

    // Add new text box dialog
    pendingNewTextPos?.let { pos ->
        TextEditorDialog(
            initial = "",
            initialSize = 36f,
            initialColor = penColor,
            onDismiss = { pendingNewTextPos = null },
            onDelete = null,
            onSave = { text, size, color ->
                pendingNewTextPos = null
                if (text.isNotBlank()) {
                    val tb = TextBlock(
                        text = text.trim(),
                        x = pos.x,
                        y = pos.y,
                        fontSize = size,
                        colorArgb = color,
                        layerId = currentPage.activeLayer().id
                    )
                    commitPage(currentPage.copy(texts = currentPage.texts + tb))
                    // Auto-select & switch to move/resize/rotate mode
                    selStrokes = emptySet()
                    selImages = emptySet()
                    selTexts = setOf(tb.id)
                    activeTool = ToolType.PAN
                }
            }
        )
    }

    // Edit existing text box dialog
    editingText?.let { tb ->
        TextEditorDialog(
            initial = tb.text,
            initialSize = tb.fontSize,
            initialColor = tb.colorArgb,
            onDismiss = { editingText = null },
            onDelete = {
                editingText = null
                commitPage(currentPage.copy(texts = currentPage.texts.filterNot { it.id == tb.id }))
                clearSelection()
            },
            onSave = { text, size, color ->
                editingText = null
                if (text.isNotBlank()) {
                    val updated = currentPage.texts.map {
                        if (it.id == tb.id) it.copy(text = text.trim(), fontSize = size, colorArgb = color) else it
                    }
                    commitPage(currentPage.copy(texts = updated))
                }
            }
        )
    }

    if (showTemplateDialog) {
        val opts = listOf(
            PaperTemplate.BLANK,
            PaperTemplate.LINED,
            PaperTemplate.GRID,
            PaperTemplate.DOTTED,
            PaperTemplate.CORNELL
        )
        AlertDialog(
            onDismissRequest = { showTemplateDialog = false },
            title = { Text("Paper Template") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    opts.forEach { t ->
                        FilterChip(
                            selected = page.template == t,
                            onClick = {
                                showTemplateDialog = false
                                commitPage(page.copy(template = t))
                            },
                            label = { Text(t.label) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showTemplateDialog = false }) { Text("Close") } }
        )
    }

    // Copy PDF Text bottom sheet (selectable words & sentences)
    if (showPdfTextSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPdfTextSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Copy PDF Text",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Long-press any word to select and copy",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        enabled = !pdfTextLoading && !pdfExtractedText.isNullOrBlank(),
                        onClick = {
                            val txt = pdfExtractedText.orEmpty()
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("PDF text", txt))
                            Toast.makeText(context, "Copied page text", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy All")
                    }
                }

                Spacer(Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 380.dp)
                ) {
                    if (pdfTextLoading) {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }
                    } else if (pdfExtractedText.isNullOrBlank()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "No selectable text found on this PDF page (it may be a scanned image).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        SelectionContainer {
                            Text(
                                text = pdfExtractedText.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Layers bottom sheet (Canva-style non-destructive editing stack)
    if (showLayersSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val layersBottomToTop = page.effectiveLayers()
        val layersTopToBottom = layersBottomToTop.reversed()
        val curActiveId = page.activeLayer().id

        ModalBottomSheet(
            onDismissRequest = { showLayersSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Layers",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Edits stay separate from the base document",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(onClick = ::addLayer) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Layer")
                    }
                }

                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(layersTopToBottom, key = { _, l -> l.id }) { visualIdx, layer ->
                        val isActive = layer.id == curActiveId
                        val itemCount = page.strokes.count { itemBelongsToLayer(page, it.layerId, layer.id) } +
                            page.texts.count { itemBelongsToLayer(page, it.layerId, layer.id) } +
                            page.images.count { itemBelongsToLayer(page, it.layerId, layer.id) }
                        var rowMenuOpen by remember(layer.id) { mutableStateOf(false) }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isActive) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isActive) 1.5.dp else 0.dp,
                                    color = if (isActive) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    commitPage(page.copy(layers = layersBottomToTop, activeLayerId = layer.id), pushUndo = false)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        layer.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val statusParts = buildList {
                                        add("$itemCount ${if (itemCount == 1) "item" else "items"}")
                                        if (isActive) add("Active")
                                        if (!layer.visible) add("Hidden")
                                        if (layer.locked) add("Locked")
                                    }
                                    Text(
                                        statusParts.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                IconButton(
                                    enabled = visualIdx > 0,
                                    onClick = { moveLayer(layer.id, moveUpInVisualStack = true) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move layer up", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    enabled = visualIdx < layersTopToBottom.lastIndex,
                                    onClick = { moveLayer(layer.id, moveUpInVisualStack = false) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move layer down", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        val nextVis = !layer.visible
                                        if (!nextVis) clearSelectionForLayer(page, layer.id)
                                        val updatedLayers = layersBottomToTop.map {
                                            if (it.id == layer.id) it.copy(visible = nextVis) else it
                                        }
                                        commitPage(page.copy(layers = updatedLayers))
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        if (layer.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (layer.visible) "Hide layer" else "Show layer",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val nextLock = !layer.locked
                                        if (nextLock) clearSelectionForLayer(page, layer.id)
                                        val updatedLayers = layersBottomToTop.map {
                                            if (it.id == layer.id) it.copy(locked = nextLock) else it
                                        }
                                        commitPage(page.copy(layers = updatedLayers))
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        if (layer.locked) Icons.Default.Lock else Icons.Default.LockOpen,
                                        contentDescription = if (layer.locked) "Unlock layer" else "Lock layer",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Box {
                                    IconButton(
                                        onClick = { rowMenuOpen = true },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "Layer options", modifier = Modifier.size(18.dp))
                                    }
                                    DropdownMenu(expanded = rowMenuOpen, onDismissRequest = { rowMenuOpen = false }) {
                                        DropdownMenuItem(
                                            text = { Text("Rename") },
                                            leadingIcon = { Icon(Icons.Default.Edit, null) },
                                            onClick = {
                                                rowMenuOpen = false
                                                renamingLayer = layer
                                            }
                                        )
                                        DropdownMenuItem(
                                            enabled = layersBottomToTop.size > 1,
                                            text = { Text("Delete Layer") },
                                            leadingIcon = { Icon(Icons.Default.Delete, null) },
                                            onClick = {
                                                rowMenuOpen = false
                                                if (itemCount > 0) deletingLayer = layer else performDeleteLayer(layer)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(Modifier.height(10.dp))

                // Pinned Base Document Row (permanently locked)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (page.pdfPageIndex != null) "PDF Page (Base)" else "${page.template.label} Paper (Base)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                if (page.baseVisible) "Protected • Untouched original" else "Protected • Hidden",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { commitPage(page.copy(baseVisible = !page.baseVisible)) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                if (page.baseVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (page.baseVisible) "Hide base document" else "Show base document",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Base document is always locked",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .size(18.dp)
                        )
                    }
                }
            }
        }
    }

    renamingLayer?.let { layer ->
        var newName by remember(layer.id) { mutableStateOf(layer.name) }
        AlertDialog(
            onDismissRequest = { renamingLayer = null },
            title = { Text("Rename Layer") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = newName.trim()
                    if (trimmed.isNotEmpty()) {
                        val updated = page.effectiveLayers().map {
                            if (it.id == layer.id) it.copy(name = trimmed) else it
                        }
                        commitPage(page.copy(layers = updated))
                        renamingLayer = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renamingLayer = null }) { Text("Cancel") }
            }
        )
    }

    deletingLayer?.let { layer ->
        AlertDialog(
            onDismissRequest = { deletingLayer = null },
            title = { Text("Delete \"${layer.name}\"?") },
            text = { Text("All drawings, text boxes, and images on this layer will be removed. The base document stays untouched.") },
            confirmButton = {
                Button(onClick = {
                    performDeleteLayer(layer)
                    deletingLayer = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingLayer = null }) { Text("Cancel") }
            }
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothStroke(
    s: Stroke,
    overridePoints: List<StrokePoint>? = null
) {
    val pts = overridePoints ?: s.points
    if (pts.isEmpty()) return
    val col = Color(s.colorArgb).let {
        if (s.kind == InkKind.HIGHLIGHTER) it.copy(alpha = 0.38f) else it
    }
    if (s.beautified && s.kind == InkKind.PEN && pts.size >= 2) {
        for (i in 0 until pts.size - 1) {
            val p0 = pts[i]
            val p1 = pts[i + 1]
            val sw = (s.width * ((p0.pressure + p1.pressure) * 0.5f)).coerceAtLeast(1f)
            drawLine(
                color = col,
                start = Offset(p0.x, p0.y),
                end = Offset(p1.x, p1.y),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
        }
    } else {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(pts[0].x, pts[0].y)
            if (pts.size == 1) {
                lineTo(pts[0].x + 0.1f, pts[0].y + 0.1f)
            } else {
                for (i in 1 until pts.size) {
                    val prev = pts[i - 1]
                    val cur = pts[i]
                    quadraticTo(prev.x, prev.y, (prev.x + cur.x) / 2f, (prev.y + cur.y) / 2f)
                }
                lineTo(pts.last().x, pts.last().y)
            }
        }
        drawPath(
            path = path,
            color = col,
            style = DrawStroke(
                width = if (s.kind == InkKind.HIGHLIGHTER) s.width * 3.6f else s.width,
                cap = if (s.kind == InkKind.HIGHLIGHTER) StrokeCap.Square else StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
private fun ToolButton(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val fg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        contentColor = fg,
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) { icon() }
    }
}

@Composable
private fun TextEditorDialog(
    initial: String,
    initialSize: Float,
    initialColor: Long,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)?,
    onSave: (String, Float, Long) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    var size by remember { mutableFloatStateOf(initialSize) }
    var color by remember { mutableStateOf(initialColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.isEmpty()) "Add Text" else "Edit Text") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Type note text...") },
                    minLines = 2,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    INK_COLORS.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .border(
                                    width = if (c == color) 2.5.dp else 1.dp,
                                    color = if (c == color) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { color = c }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Size", style = MaterialTheme.typography.labelSmall)
                    Slider(value = size, onValueChange = { size = it }, valueRange = 20f..80f, modifier = Modifier.weight(1f))
                    Text("${size.roundToInt()}", style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(text, size, color) }) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Delete") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
