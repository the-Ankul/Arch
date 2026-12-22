package com.ankul.clearnotes.`data`

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class NotebookDao_Impl(
  __db: RoomDatabase,
) : NotebookDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfNotebook: EntityInsertAdapter<Notebook>

  private val __converters: Converters = Converters()

  private val __deleteAdapterOfNotebook: EntityDeleteOrUpdateAdapter<Notebook>

  private val __updateAdapterOfNotebook: EntityDeleteOrUpdateAdapter<Notebook>
  init {
    this.__db = __db
    this.__insertAdapterOfNotebook = object : EntityInsertAdapter<Notebook>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `notebooks` (`id`,`title`,`folderId`,`coverColorHex`,`defaultTemplate`,`pageIds`,`hasPdfSource`,`updatedAt`,`createdAt`) VALUES (?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Notebook) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.title)
        val _tmpFolderId: String? = entity.folderId
        if (_tmpFolderId == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpFolderId)
        }
        statement.bindLong(4, entity.coverColorHex)
        val _tmp: String = __converters.fromPaperTemplate(entity.defaultTemplate)
        statement.bindText(5, _tmp)
        val _tmp_1: String = __converters.fromStringList(entity.pageIds)
        statement.bindText(6, _tmp_1)
        val _tmp_2: Int = if (entity.hasPdfSource) 1 else 0
        statement.bindLong(7, _tmp_2.toLong())
        statement.bindLong(8, entity.updatedAt)
        statement.bindLong(9, entity.createdAt)
      }
    }
    this.__deleteAdapterOfNotebook = object : EntityDeleteOrUpdateAdapter<Notebook>() {
      protected override fun createQuery(): String = "DELETE FROM `notebooks` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Notebook) {
        statement.bindText(1, entity.id)
      }
    }
    this.__updateAdapterOfNotebook = object : EntityDeleteOrUpdateAdapter<Notebook>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `notebooks` SET `id` = ?,`title` = ?,`folderId` = ?,`coverColorHex` = ?,`defaultTemplate` = ?,`pageIds` = ?,`hasPdfSource` = ?,`updatedAt` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Notebook) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.title)
        val _tmpFolderId: String? = entity.folderId
        if (_tmpFolderId == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpFolderId)
        }
        statement.bindLong(4, entity.coverColorHex)
        val _tmp: String = __converters.fromPaperTemplate(entity.defaultTemplate)
        statement.bindText(5, _tmp)
        val _tmp_1: String = __converters.fromStringList(entity.pageIds)
        statement.bindText(6, _tmp_1)
        val _tmp_2: Int = if (entity.hasPdfSource) 1 else 0
        statement.bindLong(7, _tmp_2.toLong())
        statement.bindLong(8, entity.updatedAt)
        statement.bindLong(9, entity.createdAt)
        statement.bindText(10, entity.id)
      }
    }
  }

  public override suspend fun insert(notebook: Notebook): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfNotebook.insert(_connection, notebook)
  }

  public override suspend fun delete(notebook: Notebook): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfNotebook.handle(_connection, notebook)
  }

  public override suspend fun update(notebook: Notebook): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfNotebook.handle(_connection, notebook)
  }

  public override suspend fun getNotebook(notebookId: String): Notebook? {
    val _sql: String = "SELECT * FROM notebooks WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, notebookId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverColorHex: Int = getColumnIndexOrThrow(_stmt, "coverColorHex")
        val _columnIndexOfDefaultTemplate: Int = getColumnIndexOrThrow(_stmt, "defaultTemplate")
        val _columnIndexOfPageIds: Int = getColumnIndexOrThrow(_stmt, "pageIds")
        val _columnIndexOfHasPdfSource: Int = getColumnIndexOrThrow(_stmt, "hasPdfSource")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: Notebook?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpFolderId: String?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getText(_columnIndexOfFolderId)
          }
          val _tmpCoverColorHex: Long
          _tmpCoverColorHex = _stmt.getLong(_columnIndexOfCoverColorHex)
          val _tmpDefaultTemplate: PaperTemplate
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDefaultTemplate)
          _tmpDefaultTemplate = __converters.toPaperTemplate(_tmp)
          val _tmpPageIds: List<String>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfPageIds)
          _tmpPageIds = __converters.toStringList(_tmp_1)
          val _tmpHasPdfSource: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfHasPdfSource).toInt()
          _tmpHasPdfSource = _tmp_2 != 0
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result = Notebook(_tmpId,_tmpTitle,_tmpFolderId,_tmpCoverColorHex,_tmpDefaultTemplate,_tmpPageIds,_tmpHasPdfSource,_tmpUpdatedAt,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeNotebook(notebookId: String): Flow<Notebook?> {
    val _sql: String = "SELECT * FROM notebooks WHERE id = ?"
    return createFlow(__db, false, arrayOf("notebooks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, notebookId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverColorHex: Int = getColumnIndexOrThrow(_stmt, "coverColorHex")
        val _columnIndexOfDefaultTemplate: Int = getColumnIndexOrThrow(_stmt, "defaultTemplate")
        val _columnIndexOfPageIds: Int = getColumnIndexOrThrow(_stmt, "pageIds")
        val _columnIndexOfHasPdfSource: Int = getColumnIndexOrThrow(_stmt, "hasPdfSource")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: Notebook?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpFolderId: String?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getText(_columnIndexOfFolderId)
          }
          val _tmpCoverColorHex: Long
          _tmpCoverColorHex = _stmt.getLong(_columnIndexOfCoverColorHex)
          val _tmpDefaultTemplate: PaperTemplate
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDefaultTemplate)
          _tmpDefaultTemplate = __converters.toPaperTemplate(_tmp)
          val _tmpPageIds: List<String>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfPageIds)
          _tmpPageIds = __converters.toStringList(_tmp_1)
          val _tmpHasPdfSource: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfHasPdfSource).toInt()
          _tmpHasPdfSource = _tmp_2 != 0
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result = Notebook(_tmpId,_tmpTitle,_tmpFolderId,_tmpCoverColorHex,_tmpDefaultTemplate,_tmpPageIds,_tmpHasPdfSource,_tmpUpdatedAt,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getNotebooksByFolder(folderId: String?): List<Notebook> {
    val _sql: String = "SELECT * FROM notebooks WHERE folderId = ? ORDER BY updatedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (folderId == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, folderId)
        }
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverColorHex: Int = getColumnIndexOrThrow(_stmt, "coverColorHex")
        val _columnIndexOfDefaultTemplate: Int = getColumnIndexOrThrow(_stmt, "defaultTemplate")
        val _columnIndexOfPageIds: Int = getColumnIndexOrThrow(_stmt, "pageIds")
        val _columnIndexOfHasPdfSource: Int = getColumnIndexOrThrow(_stmt, "hasPdfSource")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<Notebook> = mutableListOf()
        while (_stmt.step()) {
          val _item: Notebook
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpFolderId: String?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getText(_columnIndexOfFolderId)
          }
          val _tmpCoverColorHex: Long
          _tmpCoverColorHex = _stmt.getLong(_columnIndexOfCoverColorHex)
          val _tmpDefaultTemplate: PaperTemplate
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDefaultTemplate)
          _tmpDefaultTemplate = __converters.toPaperTemplate(_tmp)
          val _tmpPageIds: List<String>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfPageIds)
          _tmpPageIds = __converters.toStringList(_tmp_1)
          val _tmpHasPdfSource: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfHasPdfSource).toInt()
          _tmpHasPdfSource = _tmp_2 != 0
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = Notebook(_tmpId,_tmpTitle,_tmpFolderId,_tmpCoverColorHex,_tmpDefaultTemplate,_tmpPageIds,_tmpHasPdfSource,_tmpUpdatedAt,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeNotebooksByFolder(folderId: String?): Flow<List<Notebook>> {
    val _sql: String = "SELECT * FROM notebooks WHERE folderId = ? ORDER BY updatedAt DESC"
    return createFlow(__db, false, arrayOf("notebooks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (folderId == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, folderId)
        }
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverColorHex: Int = getColumnIndexOrThrow(_stmt, "coverColorHex")
        val _columnIndexOfDefaultTemplate: Int = getColumnIndexOrThrow(_stmt, "defaultTemplate")
        val _columnIndexOfPageIds: Int = getColumnIndexOrThrow(_stmt, "pageIds")
        val _columnIndexOfHasPdfSource: Int = getColumnIndexOrThrow(_stmt, "hasPdfSource")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<Notebook> = mutableListOf()
        while (_stmt.step()) {
          val _item: Notebook
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpFolderId: String?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getText(_columnIndexOfFolderId)
          }
          val _tmpCoverColorHex: Long
          _tmpCoverColorHex = _stmt.getLong(_columnIndexOfCoverColorHex)
          val _tmpDefaultTemplate: PaperTemplate
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDefaultTemplate)
          _tmpDefaultTemplate = __converters.toPaperTemplate(_tmp)
          val _tmpPageIds: List<String>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfPageIds)
          _tmpPageIds = __converters.toStringList(_tmp_1)
          val _tmpHasPdfSource: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfHasPdfSource).toInt()
          _tmpHasPdfSource = _tmp_2 != 0
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = Notebook(_tmpId,_tmpTitle,_tmpFolderId,_tmpCoverColorHex,_tmpDefaultTemplate,_tmpPageIds,_tmpHasPdfSource,_tmpUpdatedAt,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllNotebooks(): List<Notebook> {
    val _sql: String = "SELECT * FROM notebooks ORDER BY updatedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverColorHex: Int = getColumnIndexOrThrow(_stmt, "coverColorHex")
        val _columnIndexOfDefaultTemplate: Int = getColumnIndexOrThrow(_stmt, "defaultTemplate")
        val _columnIndexOfPageIds: Int = getColumnIndexOrThrow(_stmt, "pageIds")
        val _columnIndexOfHasPdfSource: Int = getColumnIndexOrThrow(_stmt, "hasPdfSource")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<Notebook> = mutableListOf()
        while (_stmt.step()) {
          val _item: Notebook
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpFolderId: String?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getText(_columnIndexOfFolderId)
          }
          val _tmpCoverColorHex: Long
          _tmpCoverColorHex = _stmt.getLong(_columnIndexOfCoverColorHex)
          val _tmpDefaultTemplate: PaperTemplate
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDefaultTemplate)
          _tmpDefaultTemplate = __converters.toPaperTemplate(_tmp)
          val _tmpPageIds: List<String>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfPageIds)
          _tmpPageIds = __converters.toStringList(_tmp_1)
          val _tmpHasPdfSource: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfHasPdfSource).toInt()
          _tmpHasPdfSource = _tmp_2 != 0
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = Notebook(_tmpId,_tmpTitle,_tmpFolderId,_tmpCoverColorHex,_tmpDefaultTemplate,_tmpPageIds,_tmpHasPdfSource,_tmpUpdatedAt,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllNotebooks(): Flow<List<Notebook>> {
    val _sql: String = "SELECT * FROM notebooks ORDER BY updatedAt DESC"
    return createFlow(__db, false, arrayOf("notebooks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverColorHex: Int = getColumnIndexOrThrow(_stmt, "coverColorHex")
        val _columnIndexOfDefaultTemplate: Int = getColumnIndexOrThrow(_stmt, "defaultTemplate")
        val _columnIndexOfPageIds: Int = getColumnIndexOrThrow(_stmt, "pageIds")
        val _columnIndexOfHasPdfSource: Int = getColumnIndexOrThrow(_stmt, "hasPdfSource")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<Notebook> = mutableListOf()
        while (_stmt.step()) {
          val _item: Notebook
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpFolderId: String?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getText(_columnIndexOfFolderId)
          }
          val _tmpCoverColorHex: Long
          _tmpCoverColorHex = _stmt.getLong(_columnIndexOfCoverColorHex)
          val _tmpDefaultTemplate: PaperTemplate
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDefaultTemplate)
          _tmpDefaultTemplate = __converters.toPaperTemplate(_tmp)
          val _tmpPageIds: List<String>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfPageIds)
          _tmpPageIds = __converters.toStringList(_tmp_1)
          val _tmpHasPdfSource: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfHasPdfSource).toInt()
          _tmpHasPdfSource = _tmp_2 != 0
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = Notebook(_tmpId,_tmpTitle,_tmpFolderId,_tmpCoverColorHex,_tmpDefaultTemplate,_tmpPageIds,_tmpHasPdfSource,_tmpUpdatedAt,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(notebookId: String) {
    val _sql: String = "DELETE FROM notebooks WHERE id = ?"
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

  public override suspend fun deleteByFolder(folderId: String) {
    val _sql: String = "DELETE FROM notebooks WHERE folderId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, folderId)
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
