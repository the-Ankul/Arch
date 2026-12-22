package com.ankul.clearnotes.io

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.ankul.clearnotes.data.InkKind
import com.ankul.clearnotes.data.NotePage
import com.ankul.clearnotes.data.Notebook
import com.ankul.clearnotes.data.NotesRepository
import com.ankul.clearnotes.data.PaperTemplate
import com.ankul.clearnotes.data.Stroke
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class PdfPageMeta(
    val index: Int,
    val width: Float,
    val height: Float
)

object PdfHelper {
    private val renderLock = Any()
    @Volatile
    private var pdfBoxInitialized = false

    suspend fun extractPageText(context: Context, pdfFile: File, pageIndex: Int): String =
        withContext(Dispatchers.IO) {
            if (!pdfFile.isFile || pageIndex < 0) return@withContext ""
            runCatching {
                if (!pdfBoxInitialized) {
                    PDFBoxResourceLoader.init(context.applicationContext)
                    pdfBoxInitialized = true
                }
                PDDocument.load(pdfFile).use { doc ->
                    val target = pageIndex + 1
                    if (target !in 1..doc.numberOfPages) return@withContext ""
                    val stripper = PDFTextStripper().apply {
                        sortByPosition = true
                        startPage = target
                        endPage = target
                    }
                    stripper.getText(doc).trim()
                }
            }.getOrDefault("")
        }

    suspend fun inspectPdf(pdfFile: File): List<PdfPageMeta> = withContext(Dispatchers.IO) {
        synchronized(renderLock) {
            runCatching {
                ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        buildList {
                            for (i in 0 until renderer.pageCount) {
                                renderer.openPage(i).use { p ->
                                    val w = p.width.toFloat().coerceAtLeast(1f)
                                    val h = p.height.toFloat().coerceAtLeast(1f)
                                    val scale = NotePage.DEFAULT_PAGE_WIDTH / w
                                    add(PdfPageMeta(i, NotePage.DEFAULT_PAGE_WIDTH, h * scale))
                                }
                            }
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }
    }

    suspend fun renderPdfPageBitmap(pdfFile: File, pageIndex: Int, targetWidthPx: Int = 1400): Bitmap? =
        withContext(Dispatchers.IO) {
            synchronized(renderLock) {
                if (!pdfFile.isFile) return@withContext null
                runCatching {
                    ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                        PdfRenderer(pfd).use { renderer ->
                            if (pageIndex < 0 || pageIndex >= renderer.pageCount) return@withContext null
                            renderer.openPage(pageIndex).use { page ->
                                val aspect = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                                val w = targetWidthPx.coerceIn(400, 2000)
                                val h = (w * aspect).roundToInt().coerceIn(400, 3200)
                                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                                bmp.eraseColor(Color.WHITE)
                                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                bmp
                            }
                        }
                    }
                }.getOrNull()
            }
        }

    fun drawTemplate(canvas: Canvas, page: NotePage) {
        canvas.drawColor(page.backgroundArgb.toInt())
        val w = page.width
        val h = page.height
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(42, 58, 122, 94)
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }
        val marginPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(72, 196, 120, 120)
            strokeWidth = 2.4f
            style = Paint.Style.STROKE
        }
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(65, 58, 122, 94)
            style = Paint.Style.FILL
        }

        when (page.template) {
            PaperTemplate.BLANK, PaperTemplate.PDF -> Unit
            PaperTemplate.LINED -> {
                val top = 120f
                val step = 62f
                var y = top
                while (y < h - 60f) {
                    canvas.drawLine(64f, y, w - 64f, y, linePaint)
                    y += step
                }
            }
            PaperTemplate.GRID -> {
                val step = 52f
                var x = step
                while (x < w) {
                    canvas.drawLine(x, 0f, x, h, linePaint)
                    x += step
                }
                var y = step
                while (y < h) {
                    canvas.drawLine(0f, y, w, y, linePaint)
                    y += step
                }
            }
            PaperTemplate.DOTTED -> {
                val step = 52f
                var y = step
                while (y < h) {
                    var x = step
                    while (x < w) {
                        canvas.drawCircle(x, y, 3.2f, dotPaint)
                        x += step
                    }
                    y += step
                }
            }
            PaperTemplate.CORNELL -> {
                val headerY = 170f
                val cueX = 320f
                val summaryY = h - 260f
                canvas.drawLine(0f, headerY, w, headerY, marginPaint)
                canvas.drawLine(cueX, headerY, cueX, summaryY, marginPaint)
                canvas.drawLine(0f, summaryY, w, summaryY, marginPaint)
                var y = headerY + 62f
                while (y < summaryY - 12f) {
                    canvas.drawLine(cueX + 20f, y, w - 48f, y, linePaint)
                    y += 62f
                }
            }
        }
    }

    fun buildStrokePath(stroke: Stroke): Path {
        val path = Path()
        val pts = stroke.points
        if (pts.isEmpty()) return path
        path.moveTo(pts[0].x, pts[0].y)
        if (pts.size == 1) {
            path.lineTo(pts[0].x + 0.1f, pts[0].y + 0.1f)
            return path
        }
        for (i in 1 until pts.size) {
            val prev = pts[i - 1]
            val curr = pts[i]
            val midX = (prev.x + curr.x) / 2f
            val midY = (prev.y + curr.y) / 2f
            path.quadTo(prev.x, prev.y, midX, midY)
        }
        val last = pts.last()
        path.lineTo(last.x, last.y)
        return path
    }

    private fun renderCompositePageBitmap(repo: NotesRepository, notebook: Notebook, page: NotePage, maxWidth: Int = 1400): Bitmap {
        val scale = maxWidth.toFloat() / page.width
        val bw = max(1, (page.width * scale).roundToInt())
        val bh = max(1, (page.height * scale).roundToInt())
        val bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.scale(scale, scale)

        if (page.baseVisible) {
            drawTemplate(canvas, page)
            if (page.pdfPageIndex != null && notebook.hasPdfSource) {
                val pdfFile = repo.pdfFile(notebook.id)
                if (pdfFile.isFile) {
                    synchronized(renderLock) {
                        runCatching {
                            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                                PdfRenderer(pfd).use { renderer ->
                                    if (page.pdfPageIndex in 0 until renderer.pageCount) {
                                        renderer.openPage(page.pdfPageIndex).use { rp ->
                                            val pb = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
                                            pb.eraseColor(Color.WHITE)
                                            rp.render(pb, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                                            canvas.drawBitmap(pb, null, RectF(0f, 0f, page.width, page.height), null)
                                            pb.recycle()
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            canvas.drawColor(Color.WHITE)
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        val knownLayerIds = page.effectiveLayers().map { it.id }.toSet()
        page.effectiveLayers().forEach { layer ->
            if (!layer.visible) return@forEach
            fun belongs(lid: String): Boolean = lid == layer.id || (layer.id == page.effectiveLayers().first().id && lid !in knownLayerIds)

            page.images.filter { belongs(it.layerId) }.forEach { im ->
                val file = repo.loadImageFile(notebook.id, im.fileName)
                if (file.isFile) {
                    BitmapFactory.decodeFile(file.absolutePath)?.let { ib ->
                        canvas.save()
                        if (im.rotation != 0f) {
                            canvas.rotate(im.rotation, im.x + im.width / 2f, im.y + im.height / 2f)
                        }
                        canvas.drawBitmap(ib, null, RectF(im.x, im.y, im.x + im.width, im.y + im.height), null)
                        canvas.restore()
                        ib.recycle()
                    }
                }
            }

            page.strokes.filter { belongs(it.layerId) }.forEach { s ->
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = s.colorArgb.toInt()
                    style = Paint.Style.STROKE
                    strokeWidth = if (s.kind == InkKind.HIGHLIGHTER) s.width * 3.6f else s.width
                    strokeCap = if (s.kind == InkKind.HIGHLIGHTER) Paint.Cap.SQUARE else Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                    if (s.kind == InkKind.HIGHLIGHTER) alpha = 105
                }
                if (s.beautified && s.kind == InkKind.PEN && s.points.size >= 2) {
                    for (i in 0 until s.points.size - 1) {
                        val p0 = s.points[i]
                        val p1 = s.points[i + 1]
                        paint.strokeWidth = (s.width * ((p0.pressure + p1.pressure) * 0.5f)).coerceAtLeast(1f)
                        canvas.drawLine(p0.x, p0.y, p1.x, p1.y, paint)
                    }
                } else {
                    canvas.drawPath(buildStrokePath(s), paint)
                }
            }

            page.texts.filter { belongs(it.layerId) }.forEach { tb ->
                val b = StrokeBeautifier.textApproxBounds(tb)
                canvas.save()
                if (tb.rotation != 0f) {
                    canvas.rotate(tb.rotation, b.centerX, b.centerY)
                }
                textPaint.color = tb.colorArgb.toInt()
                textPaint.textSize = tb.fontSize
                var y = tb.y + tb.fontSize
                tb.text.lines().forEach { line ->
                    canvas.drawText(line, tb.x, y, textPaint)
                    y += tb.fontSize * 1.32f
                }
                canvas.restore()
            }
        }
        return bmp
    }

    suspend fun exportPagePng(repo: NotesRepository, notebook: Notebook, page: NotePage): File? =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeTitle = notebook.title.replace(Regex("[^A-Za-z0-9._-]+"), "_").trim('_').ifEmpty { "note" }
                val out = File(repo.exportDirectory(), "${safeTitle}_page.png")
                val bmp = renderCompositePageBitmap(repo, notebook, page, 1600)
                FileOutputStream(out).use { fos ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
                }
                bmp.recycle()
                out
            }.getOrNull()
        }

    suspend fun exportNotebookPdf(repo: NotesRepository, notebook: Notebook): File? =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeTitle = notebook.title.replace(Regex("[^A-Za-z0-9._-]+"), "_").trim('_').ifEmpty { "notebook" }
                val out = File(repo.exportDirectory(), "$safeTitle.pdf")
                val doc = PdfDocument()
                try {
                    notebook.pageIds.forEachIndexed { idx, pid ->
                        val page = repo.loadPage(notebook.id, pid, notebook.defaultTemplate)
                        val info = PdfDocument.PageInfo.Builder(
                            page.width.roundToInt(),
                            page.height.roundToInt(),
                            idx + 1
                        ).create()
                        val pdfPage = doc.startPage(info)
                        val bmp = renderCompositePageBitmap(repo, notebook, page, 1200)
                        pdfPage.canvas.drawBitmap(bmp, null, RectF(0f, 0f, page.width, page.height), null)
                        bmp.recycle()
                        doc.finishPage(pdfPage)
                    }
                    FileOutputStream(out).use { fos -> doc.writeTo(fos) }
                } finally {
                    doc.close()
                }
                out
            }.getOrNull()
        }
}
