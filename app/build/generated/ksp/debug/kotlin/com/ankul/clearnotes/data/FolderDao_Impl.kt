package com.ankul.clearnotes.`data`

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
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
public class FolderDao_Impl(
  __db: RoomDatabase,
) : FolderDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfFolder: EntityInsertAdapter<Folder>

  private val __deleteAdapterOfFolder: EntityDeleteOrUpdateAdapter<Folder>

  private val __updateAdapterOfFolder: EntityDeleteOrUpdateAdapter<Folder>
  init {
    this.__db = __db
    this.__insertAdapterOfFolder = object : EntityInsertAdapter<Folder>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `folders` (`id`,`name`,`colorHex`,`createdAt`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Folder) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.colorHex)
        statement.bindLong(4, entity.createdAt)
      }
    }
    this.__deleteAdapterOfFolder = object : EntityDeleteOrUpdateAdapter<Folder>() {
      protected override fun createQuery(): String = "DELETE FROM `folders` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Folder) {
        statement.bindText(1, entity.id)
      }
    }
    this.__updateAdapterOfFolder = object : EntityDeleteOrUpdateAdapter<Folder>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `folders` SET `id` = ?,`name` = ?,`colorHex` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Folder) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.colorHex)
        statement.bindLong(4, entity.createdAt)
        statement.bindText(5, entity.id)
      }
    }
  }

  public override suspend fun insert(folder: Folder): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfFolder.insert(_connection, folder)
  }

  public override suspend fun delete(folder: Folder): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfFolder.handle(_connection, folder)
  }

  public override suspend fun update(folder: Folder): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfFolder.handle(_connection, folder)
  }

  public override suspend fun getFolder(folderId: String): Folder? {
    val _sql: String = "SELECT * FROM folders WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, folderId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: Folder?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: Long
          _tmpColorHex = _stmt.getLong(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result = Folder(_tmpId,_tmpName,_tmpColorHex,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeFolder(folderId: String): Flow<Folder?> {
    val _sql: String = "SELECT * FROM folders WHERE id = ?"
    return createFlow(__db, false, arrayOf("folders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, folderId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: Folder?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: Long
          _tmpColorHex = _stmt.getLong(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result = Folder(_tmpId,_tmpName,_tmpColorHex,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllFolders(): List<Folder> {
    val _sql: String = "SELECT * FROM folders ORDER BY createdAt ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<Folder> = mutableListOf()
        while (_stmt.step()) {
          val _item: Folder
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: Long
          _tmpColorHex = _stmt.getLong(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = Folder(_tmpId,_tmpName,_tmpColorHex,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllFolders(): Flow<List<Folder>> {
    val _sql: String = "SELECT * FROM folders ORDER BY createdAt ASC"
    return createFlow(__db, false, arrayOf("folders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<Folder> = mutableListOf()
        while (_stmt.step()) {
          val _item: Folder
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: Long
          _tmpColorHex = _stmt.getLong(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = Folder(_tmpId,_tmpName,_tmpColorHex,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(folderId: String) {
    val _sql: String = "DELETE FROM folders WHERE id = ?"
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
