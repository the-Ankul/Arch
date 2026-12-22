package com.ankul.clearnotes.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class PaperTemplate(val label: String) {
    BLANK("Blank"),
    LINED("Lined"),
    GRID("Grid"),
    DOTTED("Dotted"),
    CORNELL("Cornell"),
    PDF("PDF Page")
}

@Serializable
enum class ToolType {
    PEN,
    HIGHLIGHTER,
    ERASER,
    LASSO,
    TEXT,
    PAN
}

@Serializable
enum class InkKind {
    PEN,
    HIGHLIGHTER
}

@Serializable
data class NoteLayer(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val visible: Boolean = true,
    val locked: Boolean = false
) {
    companion object {
        const val DEFAULT_LAYER_ID = "default"
        fun defaultLayer(): NoteLayer = NoteLayer(id = DEFAULT_LAYER_ID, name = "Layer 1")
    }
}

@Entity(tableName = "folders")
@Serializable
data class Folder(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colorHex: Long = 0xFF3A7A5EL,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notebooks")
@Serializable
data class Notebook(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val folderId: String? = null,
    val coverColorHex: Long = 0xFF3A7A5EL,
    val defaultTemplate: PaperTemplate = PaperTemplate.LINED,
    val pageIds: List<String> = emptyList(),
    val hasPdfSource: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class StrokePoint(
    val x: Float,
    val y: Float,
    val pressure: Float = 0.5f
)

@Serializable
data class Stroke(
    val id: String = UUID.randomUUID().toString(),
    val kind: InkKind = InkKind.PEN,
    val colorArgb: Long = 0xFF1A2A22L,
    val width: Float = 4.5f,
    val points: List<StrokePoint> = emptyList(),
    val beautified: Boolean = false,
    val layerId: String = NoteLayer.DEFAULT_LAYER_ID
)

@Serializable
data class TextBlock(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val x: Float,
    val y: Float,
    val fontSize: Float = 32f,
    val colorArgb: Long = 0xFF182220L,
    val rotation: Float = 0f,
    val layerId: String = NoteLayer.DEFAULT_LAYER_ID
)

@Serializable
data class ImageBlock(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val rotation: Float = 0f,
    val layerId: String = NoteLayer.DEFAULT_LAYER_ID
)

@Serializable
@Entity(tableName = "notepages")
data class NotePage(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val notebookId: String = "",
    val template: PaperTemplate = PaperTemplate.LINED,
    val width: Float = DEFAULT_PAGE_WIDTH,
    val height: Float = DEFAULT_PAGE_HEIGHT,
    val pdfPageIndex: Int? = null,
    val backgroundArgb: Long = 0xFFFFFDF9L,
    val baseVisible: Boolean = true,
    val layers: List<NoteLayer> = listOf(NoteLayer.defaultLayer()),
    val activeLayerId: String = NoteLayer.DEFAULT_LAYER_ID,
    val strokes: List<Stroke> = emptyList(),
    val texts: List<TextBlock> = emptyList(),
    val images: List<ImageBlock> = emptyList()
) {
    fun effectiveLayers(): List<NoteLayer> = layers.ifEmpty { listOf(NoteLayer.defaultLayer()) }

    fun activeLayer(): NoteLayer {
        val list = effectiveLayers()
        return list.find { it.id == activeLayerId } ?: list.last()
    }

    fun visibleLayerIds(): Set<String> = effectiveLayers().filter { it.visible }.map { it.id }.toSet()

    fun editableLayerIds(): Set<String> = effectiveLayers().filter { it.visible && !it.locked }.map { it.id }.toSet()

    companion object {
        const val DEFAULT_PAGE_WIDTH = 1200f
        const val DEFAULT_PAGE_HEIGHT = 1600f
    }
}

@Serializable
data class LibraryState(
    val folders: List<Folder> = emptyList(),
    val notebooks: List<Notebook> = emptyList()
)

val COVER_COLORS = listOf(
    0xFF3A7A5EL, // Sage Emerald
    0xFF2B5876L, // Deep Slate Blue
    0xFF8E4456L, // Dusty Plum
    0xFF9C6B3BL, // Warm Leather
    0xFF455A64L, // Graphite
    0xFF5D4B8AL, // Twilight Indigo
    0xFF2E6F73L, // Teal
    0xFF6B705CL  // Olive
)

val INK_COLORS = listOf(
    0xFF182220L, // Charcoal Ink
    0xFF1D4ED8L, // Royal Blue
    0xFFDC2626L, // Crimson
    0xFF047857L, // Forest Green
    0xFF7C3AEDL, // Violet
    0xFFD97706L, // Amber
    0xFFF43F5EL, // Coral
    0xFFFFFFFFL  // White
)

val HIGHLIGHTER_COLORS = listOf(
    0x66FFE066L, // Soft Yellow
    0x668CE99AL, // Mint
    0x6674C0FCL, // Sky Blue
    0x66FFA8A8L, // Blush Pink
    0x66D0BFFFL  // Lavender
)

