package com.ankul.clearnotes.io

import com.ankul.clearnotes.data.ImageBlock
import com.ankul.clearnotes.data.NotePage
import com.ankul.clearnotes.data.Stroke
import com.ankul.clearnotes.data.StrokePoint
import com.ankul.clearnotes.data.TextBlock
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class BoundingBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = (right - left).coerceAtLeast(1f)
    val height: Float get() = (bottom - top).coerceAtLeast(1f)
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f
}

object StrokeBeautifier {

    /**
     * Smooths shaky hand/stylus strokes using:
     * 1. Distance-based jitter removal
     * 2. 2-pass weighted moving average
     * 3. 2-pass Chaikin corner-cutting subdivision
     * 4. Calligraphic velocity/length width profile stored in point.pressure
     */
    fun beautify(points: List<StrokePoint>): List<StrokePoint> {
        if (points.size < 3) return points

        // 1. Remove micro-jitter points closer than 2.4 logical units
        val decimated = mutableListOf(points.first())
        for (i in 1 until points.size - 1) {
            val prev = decimated.last()
            val cur = points[i]
            if (hypot(cur.x - prev.x, cur.y - prev.y) >= 2.4f) {
                decimated.add(cur)
            }
        }
        decimated.add(points.last())
        if (decimated.size < 3) return applyCalligraphicProfile(decimated)

        // 2. Weighted moving average (keeps endpoints pinned)
        var work = decimated.toList()
        repeat(2) {
            work = List(work.size) { i ->
                if (i == 0 || i == work.size - 1) work[i]
                else {
                    val a = work[i - 1]
                    val b = work[i]
                    val c = work[i + 1]
                    StrokePoint(
                        x = a.x * 0.22f + b.x * 0.56f + c.x * 0.22f,
                        y = a.y * 0.22f + b.y * 0.56f + c.y * 0.22f,
                        pressure = a.pressure * 0.25f + b.pressure * 0.5f + c.pressure * 0.25f
                    )
                }
            }
        }

        // 3. Chaikin corner-cutting (silky curves, keeping endpoints pinned)
        repeat(2) {
            if (work.size > 260) return@repeat
            val next = mutableListOf(work.first())
            for (i in 0 until work.size - 1) {
                val p0 = work[i]
                val p1 = work[i + 1]
                next.add(
                    StrokePoint(
                        x = 0.75f * p0.x + 0.25f * p1.x,
                        y = 0.75f * p0.y + 0.25f * p1.y,
                        pressure = 0.75f * p0.pressure + 0.25f * p1.pressure
                    )
                )
                next.add(
                    StrokePoint(
                        x = 0.25f * p0.x + 0.75f * p1.x,
                        y = 0.25f * p0.y + 0.75f * p1.y,
                        pressure = 0.25f * p0.pressure + 0.75f * p1.pressure
                    )
                )
            }
            next.add(work.last())
            work = next
        }

        // 4. Calligraphic taper & velocity modulation
        return applyCalligraphicProfile(work)
    }

    private fun applyCalligraphicProfile(pts: List<StrokePoint>): List<StrokePoint> {
        if (pts.size < 2) return pts
        val n = pts.size
        // Compute average step length so faster strokes subtly thin like real ink
        var sumLen = 0f
        val lens = FloatArray(n - 1)
        for (i in 0 until n - 1) {
            val d = hypot(pts[i + 1].x - pts[i].x, pts[i + 1].y - pts[i].y)
            lens[i] = d
            sumLen += d
        }
        val avgLen = (sumLen / (n - 1)).coerceAtLeast(1f)

        return List(n) { i ->
            val seg = when (i) {
                0 -> lens[0]
                n - 1 -> lens[n - 2]
                else -> (lens[i - 1] + lens[i]) * 0.5f
            }
            val ratio = (seg / avgLen).coerceIn(0.3f, 2.4f)
            // Faster segments -> slightly thinner; slower/turns -> slightly fuller
            val speedFactor = (1.16f - 0.26f * ratio).coerceIn(0.58f, 1.24f)
            // Gentle taper at stroke entry and exit
            val edgeDist = min(i, n - 1 - i)
            val taper = if (edgeDist < 5) 0.42f + 0.58f * (edgeDist / 5f) else 1f
            // Gentle directional angle flair (subtle nib feel ~30 deg)
            val p0 = pts[max(0, i - 1)]
            val p1 = pts[min(n - 1, i + 1)]
            val dx = p1.x - p0.x
            val dy = p1.y - p0.y
            val ang = atan2(dy, dx)
            val nib = 0.86f + 0.26f * kotlin.math.abs(sin(ang - 0.55f))
            pts[i].copy(pressure = (speedFactor * taper * nib).coerceIn(0.32f, 1.38f))
        }
    }

    /**
     * Tries to snap a single drawn stroke into a clean straight line or circle/oval
     * when the user pauses at the end of a stroke (hold-to-snap).
     */
    fun trySnapShape(points: List<StrokePoint>): List<StrokePoint>? {
        if (points.size < 6) return null
        val start = points.first()
        val end = points.last()
        val chordLen = hypot(end.x - start.x, end.y - start.y)

        var pathLen = 0f
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        for (i in points.indices) {
            val p = points[i]
            if (p.x < minX) minX = p.x
            if (p.y < minY) minY = p.y
            if (p.x > maxX) maxX = p.x
            if (p.y > maxY) maxY = p.y
            if (i > 0) {
                pathLen += hypot(p.x - points[i - 1].x, p.y - points[i - 1].y)
            }
        }
        if (pathLen < 60f) return null

        // Straight line check
        if (chordLen > 50f && chordLen / pathLen > 0.90f) {
            return listOf(
                StrokePoint(start.x, start.y, 0.95f),
                StrokePoint(end.x, end.y, 0.95f)
            )
        }

        // Closed ellipse/circle check
        val diag = hypot(maxX - minX, maxY - minY)
        if (diag > 70f && chordLen < diag * 0.28f) {
            val cx = (minX + maxX) / 2f
            val cy = (minY + maxY) / 2f
            val rx = max(12f, (maxX - minX) / 2f)
            val ry = max(12f, (maxY - minY) / 2f)
            var errSum = 0f
            for (p in points) {
                val nx = (p.x - cx) / rx
                val ny = (p.y - cy) / ry
                errSum += kotlin.math.abs(sqrt(nx * nx + ny * ny) - 1f)
            }
            val avgErr = errSum / points.size
            if (avgErr < 0.22f) {
                // Snap to circle if roughly square aspect ratio
                val finalRx: Float
                val finalRy: Float
                if (max(rx, ry) / min(rx, ry) < 1.25f) {
                    val r = (rx + ry) / 2f
                    finalRx = r
                    finalRy = r
                } else {
                    finalRx = rx
                    finalRy = ry
                }
                val segs = 64
                return List(segs + 1) { i ->
                    val a = (2.0 * PI * i / segs).toFloat()
                    StrokePoint(cx + finalRx * cos(a), cy + finalRy * sin(a), 0.95f)
                }
            }
        }
        return null
    }

    /** Ray-casting point-in-polygon check for Lasso selection. */
    fun pointInPolygon(x: Float, y: Float, poly: List<StrokePoint>): Boolean {
        if (poly.size < 3) return false
        var inside = false
        var j = poly.lastIndex
        for (i in poly.indices) {
            val xi = poly[i].x
            val yi = poly[i].y
            val xj = poly[j].x
            val yj = poly[j].y
            val intersect = ((yi > y) != (yj > y)) &&
                (x < (xj - xi) * (y - yi) / ((yj - yi).let { if (it == 0f) 1e-6f else it }) + xi)
            if (intersect) inside = !inside
            j = i
        }
        return inside
    }

    fun strokeInsidePolygon(stroke: Stroke, poly: List<StrokePoint>): Boolean {
        if (stroke.points.isEmpty()) return false
        val insideCount = stroke.points.count { pointInPolygon(it.x, it.y, poly) }
        return insideCount >= max(1, (stroke.points.size * 0.45f).toInt())
    }

    fun textApproxBounds(tb: TextBlock): BoundingBox {
        val lines = tb.text.lines()
        val maxChars = lines.maxOfOrNull { it.length } ?: 1
        val w = max(90f, maxChars * tb.fontSize * 0.56f)
        val h = max(tb.fontSize * 1.35f, lines.size * tb.fontSize * 1.28f)
        return BoundingBox(tb.x, tb.y, tb.x + w, tb.y + h)
    }

    fun selectionBounds(
        page: NotePage,
        strokeIds: Set<String>,
        textIds: Set<String>,
        imageIds: Set<String>
    ): BoundingBox? {
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var any = false

        page.strokes.filter { it.id in strokeIds }.forEach { s ->
            val pad = s.width * if (s.kind.name == "HIGHLIGHTER") 2f else 1f
            s.points.forEach { p ->
                any = true
                if (p.x - pad < minX) minX = p.x - pad
                if (p.y - pad < minY) minY = p.y - pad
                if (p.x + pad > maxX) maxX = p.x + pad
                if (p.y + pad > maxY) maxY = p.y + pad
            }
        }
        page.texts.filter { it.id in textIds }.forEach { t ->
            any = true
            val b = textApproxBounds(t)
            if (b.left < minX) minX = b.left
            if (b.top < minY) minY = b.top
            if (b.right > maxX) maxX = b.right
            if (b.bottom > maxY) maxY = b.bottom
        }
        page.images.filter { it.id in imageIds }.forEach { im ->
            any = true
            val cx = im.x + im.width / 2f
            val cy = im.y + im.height / 2f
            val rad = hypot(im.width, im.height) / 2f
            if (im.rotation == 0f) {
                if (im.x < minX) minX = im.x
                if (im.y < minY) minY = im.y
                if (im.x + im.width > maxX) maxX = im.x + im.width
                if (im.y + im.height > maxY) maxY = im.y + im.height
            } else {
                if (cx - rad < minX) minX = cx - rad
                if (cy - rad < minY) minY = cy - rad
                if (cx + rad > maxX) maxX = cx + rad
                if (cy + rad > maxY) maxY = cy + rad
            }
        }
        return if (!any) null else BoundingBox(minX - 12f, minY - 12f, maxX + 12f, maxY + 12f)
    }

    fun rotatePoint(x: Float, y: Float, cx: Float, cy: Float, angleRad: Float): Pair<Float, Float> {
        val dx = x - cx
        val dy = y - cy
        val c = cos(angleRad)
        val s = sin(angleRad)
        return (cx + dx * c - dy * s) to (cy + dx * s + dy * c)
    }

    /** Translates, scales, and rotates a lasso selection around (pivotX, pivotY). */
    fun transformSelection(
        page: NotePage,
        strokeIds: Set<String>,
        textIds: Set<String>,
        imageIds: Set<String>,
        pivotX: Float,
        pivotY: Float,
        dx: Float = 0f,
        dy: Float = 0f,
        scaleFactor: Float = 1f,
        deltaDeg: Float = 0f
    ): NotePage {
        val rad = (deltaDeg * PI / 180.0).toFloat()
        val strokes = page.strokes.map { s ->
            if (s.id !in strokeIds) s
            else s.copy(
                width = (s.width * scaleFactor).coerceIn(1.2f, 48f),
                points = s.points.map { p ->
                    val sx = pivotX + (p.x - pivotX) * scaleFactor
                    val sy = pivotY + (p.y - pivotY) * scaleFactor
                    val (rx, ry) = if (rad != 0f) rotatePoint(sx, sy, pivotX, pivotY, rad) else (sx to sy)
                    p.copy(x = rx + dx, y = ry + dy)
                }
            )
        }
        val texts = page.texts.map { t ->
            if (t.id !in textIds) t
            else {
                val b = textApproxBounds(t)
                val cx = b.centerX
                val cy = b.centerY
                val sx = pivotX + (cx - pivotX) * scaleFactor
                val sy = pivotY + (cy - pivotY) * scaleFactor
                val (rx, ry) = if (rad != 0f) rotatePoint(sx, sy, pivotX, pivotY, rad) else (sx to sy)
                val newFs = (t.fontSize * scaleFactor).coerceIn(14f, 140f)
                val newW = b.width * scaleFactor
                val newH = b.height * scaleFactor
                t.copy(
                    x = rx + dx - newW / 2f,
                    y = ry + dy - newH / 2f,
                    fontSize = newFs,
                    rotation = t.rotation + deltaDeg
                )
            }
        }
        val images = page.images.map { im ->
            if (im.id !in imageIds) im
            else {
                val cx = im.x + im.width / 2f
                val cy = im.y + im.height / 2f
                val sx = pivotX + (cx - pivotX) * scaleFactor
                val sy = pivotY + (cy - pivotY) * scaleFactor
                val (rx, ry) = if (rad != 0f) rotatePoint(sx, sy, pivotX, pivotY, rad) else (sx to sy)
                val newW = (im.width * scaleFactor).coerceIn(80f, page.width * 1.4f)
                val newH = (im.height * scaleFactor).coerceIn(80f, page.height * 1.4f)
                im.copy(
                    x = rx + dx - newW / 2f,
                    y = ry + dy - newH / 2f,
                    width = newW,
                    height = newH,
                    rotation = im.rotation + deltaDeg
                )
            }
        }
        return page.copy(strokes = strokes, texts = texts, images = images)
    }

    /** Estimates dominant tilt of selected handwritten strokes and levels them horizontally. */
    fun levelStrokes(page: NotePage, strokeIds: Set<String>): NotePage {
        val selected = page.strokes.filter { it.id in strokeIds && it.points.size >= 2 }
        if (selected.isEmpty()) return page
        // Compute linear regression slope across all points in selected strokes
        var sumX = 0.0
        var sumY = 0.0
        var count = 0
        selected.forEach { s -> s.points.forEach { p -> sumX += p.x; sumY += p.y; count++ } }
        if (count < 2) return page
        val meanX = sumX / count
        val meanY = sumY / count
        var num = 0.0
        var den = 0.0
        selected.forEach { s ->
            s.points.forEach { p ->
                val dx = p.x - meanX
                num += dx * (p.y - meanY)
                den += dx * dx
            }
        }
        if (den < 1e-3) return page
        val angleDeg = (atan2(num, den) * 180.0 / PI).toFloat()
        // Only auto-level gentle handwriting tilt (<= 22°)
        if (kotlin.math.abs(angleDeg) < 0.8f || kotlin.math.abs(angleDeg) > 22f) return page
        return transformSelection(
            page = page,
            strokeIds = strokeIds,
            textIds = emptySet(),
            imageIds = emptySet(),
            pivotX = meanX.toFloat(),
            pivotY = meanY.toFloat(),
            deltaDeg = -angleDeg
        )
    }
}
