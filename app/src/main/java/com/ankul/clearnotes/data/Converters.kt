package com.ankul.clearnotes.data

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import java.util.UUID

class Converters {

    @TypeConverter
    fun fromStringList(list: List<String>): String = Json.encodeToString(list)

    @TypeConverter
    fun toStringList(json: String): List<String> = Json.decodeFromString(json)

    @TypeConverter
    fun fromNoteLayerList(list: List<NoteLayer>): String = Json.encodeToString(list)

    @TypeConverter
    fun toNoteLayerList(json: String): List<NoteLayer> = Json.decodeFromString(json)

    @TypeConverter
    fun fromStrokeList(list: List<Stroke>): String = Json.encodeToString(list)

    @TypeConverter
    fun toStrokeList(json: String): List<Stroke> = Json.decodeFromString(json)

    @TypeConverter
    fun fromTextBlockList(list: List<TextBlock>): String = Json.encodeToString(list)

    @TypeConverter
    fun toTextBlockList(json: String): List<TextBlock> = Json.decodeFromString(json)

    @TypeConverter
    fun fromImageBlockList(list: List<ImageBlock>): String = Json.encodeToString(list)

    @TypeConverter
    fun toImageBlockList(json: String): List<ImageBlock> = Json.decodeFromString(json)

    @TypeConverter
    fun fromPaperTemplate(template: PaperTemplate): String = template.name

    @TypeConverter
    fun toPaperTemplate(name: String): PaperTemplate = PaperTemplate.valueOf(name)

    @TypeConverter
    fun fromInkKind(kind: InkKind): String = kind.name

    @TypeConverter
    fun toInkKind(name: String): InkKind = InkKind.valueOf(name)

    @TypeConverter
    fun fromStrokePointList(list: List<StrokePoint>): String = Json.encodeToString(list)

    @TypeConverter
    fun toStrokePointList(json: String): List<StrokePoint> = Json.decodeFromString(json)

    @TypeConverter
    fun fromToolType(type: ToolType): String = type.name

    @TypeConverter
    fun toToolType(name: String): ToolType = ToolType.valueOf(name)
}