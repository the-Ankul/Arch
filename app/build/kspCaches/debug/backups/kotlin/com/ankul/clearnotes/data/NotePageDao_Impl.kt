package com.ankul.clearnotes.`data`

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class NotePageDao_Impl(
  __db: RoomDatabase,
) : NotePageDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfNotePage: EntityInsertAdapter<NotePage>

  private val __converters: Converters = Converters()

  private val __deleteAdapterOfNotePage: EntityDeleteOrUpdateAdapter<NotePage>

  private val __updateAdapterOfNotePage: EntityDeleteOrUpdateAdapter<NotePage>
  init {
    this.__db = __db
    this.__insertAdapterOfNotePage = object : EntityInsertAdapter<NotePage>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `notepages` (`id`,`notebookId`,`template`,`width`,`height`,`pdfPageIndex`,`backgroundArgb`,`baseVisible`,`layers`,`activeLayerId`,`strokes`,`texts`,`images`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: NotePage) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.notebookId)
        val _tmp: String = __converters.fromPaperTemplate(entity.template)
        statement.bindText(3, _tmp)
        statement.bindDouble(4, entity.width.toDouble())
        statement.bindDouble(5, entity.height.toDouble())
        val _tmpPdfPageIndex: Int? = entity.pdfPageIndex
        if (_tmpPdfPageIndex == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpPdfPageIndex.toLong())
        }
        statement.bindLong(7, entity.backgroundArgb)
        val _tmp_1: Int = if (entity.baseVisible) 1 else 0
        statement.bindLong(8, _tmp_1.toLong())
        val _tmp_2: String = __converters.fromNoteLayerList(entity.layers)
        statement.bindText(9, _tmp_2)
        statement.bindText(10, entity.activeLayerId)
        val _tmp_3: String = __converters.fromStrokeList(entity.strokes)
        statement.bindText(11, _tmp_3)
        val _tmp_4: String = __converters.fromTextBlockList(entity.texts)
        statement.bindText(12, _tmp_4)
        val _tmp_5: String = __converters.fromImageBlockList(entity.images)
        statement.bindText(13, _tmp_5)
      }
    }
    this.__deleteAdapterOfNotePage = object : EntityDeleteOrUpdateAdapter<NotePage>() {
      protected override fun createQuery(): String = "DELETE FROM `notepages` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: NotePage) {
        statement.bindText(1, entity.id)
      }
    }
    this.__updateAdapterOfNotePage = object : EntityDeleteOrUpdateAdapter<NotePage>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `notepages` SET `id` = ?,`notebookId` = ?,`template` = ?,`width` = ?,`height` = ?,`pdfPageIndex` = ?,`backgroundArgb` = ?,`baseVisible` = ?,`layers` = ?,`activeLayerId` = ?,`strokes` = ?,`texts` = ?,`images` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: NotePage) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.notebookId)
        val _tmp: String = __converters.fromPaperTemplate(entity.template)
        statement.bindText(3, _tmp)
        statement.bindDouble(4, entity.width.toDouble())
        statement.bindDouble(5, entity.height.toDouble())
        val _tmpPdfPageIndex: Int? = entity.pdfPageIndex
        if (_tmpPdfPageIndex == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpPdfPageIndex.toLong())
        }
        statement.bindLong(7, entity.backgroundArgb)
        val _tmp_1: Int = if (entity.baseVisible) 1 else 0
        statement.bindLong(8, _tmp_1.toLong())
        val _tmp_2: String = __converters.fromNoteLayerList(entity.layers)
        statement.bindText(9, _tmp_2)
        statement.bindText(10, entity.activeLayerId)
        val _tmp_3: String = __converters.fromStrokeList(entity.strokes)
        statement.bindText(11, _tmp_3)
        val _tmp_4: String = __converters.fromTextBlockList(entity.texts)
        statement.bindText(12, _tmp_4)
        val _tmp_5: String = __converters.fromImageBlockList(entity.images)
        statement.bindText(13, _tmp_5)
        statement.bindText(14, entity.id)
      }
    }
  }

  public override suspend fun insert(page: NotePage): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfNotePage.insert(_connection, page)
  }

  public override suspend fun delete(page: NotePage): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfNotePage.handle(_connection, page)
  }

  public override suspend fun update(page: NotePage): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfNotePage.handle(_connection, page)
  }

  public override suspend fun getPage(pageId: String): NotePage? {
    val _sql: String = "SELECT * FROM notepages WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, pageId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNotebookId: Int = getColumnIndexOrThrow(_stmt, "notebookId")
        val _columnIndexOfTemplate: Int = getColumnIndexOrThrow(_stmt, "template")
        val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
        val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
        val _columnIndexOfPdfPageIndex: Int = getColumnIndexOrThrow(_stmt, "pdfPageIndex")
        val _columnIndexOfBackgroundArgb: Int = getColumnIndexOrThrow(_stmt, "backgroundArgb")
        val _columnIndexOfBaseVisible: Int = getColumnIndexOrThrow(_stmt, "baseVisible")
        val _columnIndexOfLayers: Int = getColumnIndexOrThrow(_stmt, "layers")
        val _columnIndexOfActiveLayerId: Int = getColumnIndexOrThrow(_stmt, "activeLayerId")
        val _columnIndexOfStrokes: Int = getColumnIndexOrThrow(_stmt, "strokes")
        val _columnIndexOfTexts: Int = getColumnIndexOrThrow(_stmt, "texts")
        val _columnIndexOfImages: Int = getColumnIndexOrThrow(_stmt, "images")
        val _result: NotePage?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpNotebookId: String
          _tmpNotebookId = _stmt.getText(_columnIndexOfNotebookId)
          val _tmpTemplate: PaperTemplate
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfTemplate)
          _tmpTemplate = __converters.toPaperTemplate(_tmp)
          val _tmpWidth: Float
          _tmpWidth = _stmt.getDouble(_columnIndexOfWidth).toFloat()
          val _tmpHeight: Float
          _tmpHeight = _stmt.getDouble(_columnIndexOfHeight).toFloat()
          val _tmpPdfPageIndex: Int?
          if (_stmt.isNull(_columnIndexOfPdfPageIndex)) {
            _tmpPdfPageIndex = null
          } else {
            _tmpPdfPageIndex = _stmt.getLong(_columnIndexOfPdfPageIndex).toInt()
          }
          val _tmpBackgroundArgb: Long
          _tmpBackgroundArgb = _stmt.getLong(_columnIndexOfBackgroundArgb)
          val _tmpBaseVisible: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfBaseVisible).toInt()
          _tmpBaseVisible = _tmp_1 != 0
          val _tmpLayers: List<NoteLayer>
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfLayers)
          _tmpLayers = __converters.toNoteLayerList(_tmp_2)
          val _tmpActiveLayerId: String
          _tmpActiveLayerId = _stmt.getText(_columnIndexOfActiveLayerId)
          val _tmpStrokes: List<Stroke>
          val _tmp_3: String
          _tmp_3 = _stmt.getText(_columnIndexOfStrokes)
          _tmpStrokes = __converters.toStrokeList(_tmp_3)
          val _tmpTexts: List<TextBlock>
          val _tmp_4: String
          _tmp_4 = _stmt.getText(_columnIndexOfTexts)
          _tmpTexts = __converters.toTextBlockList(_tmp_4)
          val _tmpImages: List<ImageBlock>
          val _tmp_5: String
          _tmp_5 = _stmt.getText(_columnIndexOfImages)
          _tmpImages = __converters.toImageBlockList(_tmp_5)
          _result = NotePage(_tmpId,_tmpNotebookId,_tmpTemplate,_tmpWidth,_tmpHeight,_tmpPdfPageIndex,_tmpBackgroundArgb,_tmpBaseVisible,_tmpLayers,_tmpActiveLayerId,_tmpStrokes,_tmpTexts,_tmpImages)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observePage(pageId: String): Flow<NotePage?> {
    val _sql: String = "SELECT * FROM notepages WHERE id = ?"
    return createFlow(__db, false, arrayOf("notepages")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, pageId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNotebookId: Int = getColumnIndexOrThrow(_stmt, "notebookId")
        val _columnIndexOfTemplate: Int = getColumnIndexOrThrow(_stmt, "template")
        val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
        val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
        val _columnIndexOfPdfPageIndex: Int = getColumnIndexOrThrow(_stmt, "pdfPageIndex")
        val _columnIndexOfBackgroundArgb: Int = getColumnIndexOrThrow(_stmt, "backgroundArgb")
        val _columnIndexOfBaseVisible: Int = getColumnIndexOrThrow(_stmt, "baseVisible")
        val _columnIndexOfLayers: Int = getColumnIndexOrThrow(_stmt, "layers")
        val _columnIndexOfActiveLayerId: Int = getColumnIndexOrThrow(_stmt, "activeLayerId")
        val _columnIndexOfStrokes: Int = getColumnIndexOrThrow(_stmt, "strokes")
        val _columnIndexOfTexts: Int = getColumnIndexOrThrow(_stmt, "texts")
        val _columnIndexOfImages: Int = getColumnIndexOrThrow(_stmt, "images")
        val _result: NotePage?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpNotebookId: String
          _tmpNotebookId = _stmt.getText(_columnIndexOfNotebookId)
          val _tmpTemplate: PaperTemplate
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfTemplate)
          _tmpTemplate = __converters.toPaperTemplate(_tmp)
          val _tmpWidth: Float
          _tmpWidth = _stmt.getDouble(_columnIndexOfWidth).toFloat()
          val _tmpHeight: Float
          _tmpHeight = _stmt.getDouble(_columnIndexOfHeight).toFloat()
          val _tmpPdfPageIndex: Int?
          if (_stmt.isNull(_columnIndexOfPdfPageIndex)) {
            _tmpPdfPageIndex = null
          } else {
            _tmpPdfPageIndex = _stmt.getLong(_columnIndexOfPdfPageIndex).toInt()
          }
          val _tmpBackgroundArgb: Long
          _tmpBackgroundArgb = _stmt.getLong(_columnIndexOfBackgroundArgb)
          val _tmpBaseVisible: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfBaseVisible).toInt()
          _tmpBaseVisible = _tmp_1 != 0
          val _tmpLayers: List<NoteLayer>
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfLayers)
          _tmpLayers = __converters.toNoteLayerList(_tmp_2)
          val _tmpActiveLayerId: String
          _tmpActiveLayerId = _stmt.getText(_columnIndexOfActiveLayerId)
          val _tmpStrokes: List<Stroke>
          val _tmp_3: String
          _tmp_3 = _stmt.getText(_columnIndexOfStrokes)
          _tmpStrokes = __converters.toStrokeList(_tmp_3)
          val _tmpTexts: List<TextBlock>
          val _tmp_4: String
          _tmp_4 = _stmt.getText(_columnIndexOfTexts)
          _tmpTexts = __converters.toTextBlockList(_tmp_4)
          val _tmpImages: List<ImageBlock>
          val _tmp_5: String
          _tmp_5 = _stmt.getText(_columnIndexOfImages)
          _tmpImages = __converters.toImageBlockList(_tmp_5)
          _result = NotePage(_tmpId,_tmpNotebookId,_tmpTemplate,_tmpWidth,_tmpHeight,_tmpPdfPageIndex,_tmpBackgroundArgb,_tmpBaseVisible,_tmpLayers,_tmpActiveLayerId,_tmpStrokes,_tmpTexts,_tmpImages)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getPagesForNotebook(notebookId: String): List<NotePage> {
    val _sql: String = "SELECT * FROM notepages WHERE notebookId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, notebookId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNotebookId: Int = getColumnIndexOrThrow(_stmt, "notebookId")
        val _columnIndexOfTemplate: Int = getColumnIndexOrThrow(_stmt, "template")
        val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
        val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
        val _columnIndexOfPdfPageIndex: Int = getColumnIndexOrThrow(_stmt, "pdfPageIndex")
        val _columnIndexOfBackgroundArgb: Int = getColumnIndexOrThrow(_stmt, "backgroundArgb")
        val _columnIndexOfBaseVisible: Int = getColumnIndexOrThrow(_stmt, "baseVisible")
        val _columnIndexOfLayers: Int = getColumnIndexOrThrow(_stmt, "layers")
        val _columnIndexOfActiveLayerId: Int = getColumnIndexOrThrow(_stmt, "activeLayerId")
        val _columnIndexOfStrokes: Int = getColumnIndexOrThrow(_stmt, "strokes")
        val _columnIndexOfTexts: Int = getColumnIndexOrThrow(_stmt, "texts")
        val _columnIndexOfImages: Int = getColumnIndexOrThrow(_stmt, "images")
        val _result: MutableList<NotePage> = mutableListOf()
        while (_stmt.step()) {
          val _item: NotePage
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpNotebookId: String
          _tmpNotebookId = _stmt.getText(_columnIndexOfNotebookId)
          val _tmpTemplate: PaperTemplate
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfTemplate)
          _tmpTemplate = __converters.toPaperTemplate(_tmp)
          val _tmpWidth: Float
          _tmpWidth = _stmt.getDouble(_columnIndexOfWidth).toFloat()
          val _tmpHeight: Float
          _tmpHeight = _stmt.getDouble(_columnIndexOfHeight).toFloat()
          val _tmpPdfPageIndex: Int?
          if (_stmt.isNull(_columnIndexOfPdfPageIndex)) {
            _tmpPdfPageIndex = null
          } else {
            _tmpPdfPageIndex = _stmt.getLong(_columnIndexOfPdfPageIndex).toInt()
          }
          val _tmpBackgroundArgb: Long
          _tmpBackgroundArgb = _stmt.getLong(_columnIndexOfBackgroundArgb)
          val _tmpBaseVisible: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfBaseVisible).toInt()
          _tmpBaseVisible = _tmp_1 != 0
          val _tmpLayers: List<NoteLayer>
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfLayers)
          _tmpLayers = __converters.toNoteLayerList(_tmp_2)
          val _tmpActiveLayerId: String
          _tmpActiveLayerId = _stmt.getText(_columnIndexOfActiveLayerId)
          val _tmpStrokes: List<Stroke>
          val _tmp_3: String
          _tmp_3 = _stmt.getText(_columnIndexOfStrokes)
          _tmpStrokes = __converters.toStrokeList(_tmp_3)
          val _tmpTexts: List<TextBlock>
          val _tmp_4: String
          _tmp_4 = _stmt.getText(_columnIndexOfTexts)
          _tmpTexts = __converters.toTextBlockList(_tmp_4)
          val _tmpImages: List<ImageBlock>
          val _tmp_5: String
          _tmp_5 = _stmt.getText(_columnIndexOfImages)
          _tmpImages = __converters.toImageBlockList(_tmp_5)
          _item = NotePage(_tmpId,_tmpNotebookId,_tmpTemplate,_tmpWidth,_tmpHeight,_tmpPdfPageIndex,_tmpBackgroundArgb,_tmpBaseVisible,_tmpLayers,_tmpActiveLayerId,_tmpStrokes,_tmpTexts,_tmpImages)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllForNotebook(notebookId: String) {
    val _sql: String = "DELETE FROM notepages WHERE notebookId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, notebookId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deletePages(pageIds: List<String>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM notepages WHERE id IN (")
    val _inputSize: Int = pageIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: String in pageIds) {
          _stmt.bindText(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
