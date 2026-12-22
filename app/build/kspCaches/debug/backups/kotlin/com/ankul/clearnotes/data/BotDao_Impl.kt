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
public class BotDao_Impl(
  __db: RoomDatabase,
) : BotDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfBotProfileEntity: EntityInsertAdapter<BotProfileEntity>

  private val __deleteAdapterOfBotProfileEntity: EntityDeleteOrUpdateAdapter<BotProfileEntity>

  private val __updateAdapterOfBotProfileEntity: EntityDeleteOrUpdateAdapter<BotProfileEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfBotProfileEntity = object : EntityInsertAdapter<BotProfileEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `bot_profiles` (`id`,`name`,`baseUrl`,`password`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: BotProfileEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.baseUrl)
        statement.bindText(4, entity.password)
        statement.bindLong(5, entity.createdAt)
        statement.bindLong(6, entity.updatedAt)
      }
    }
    this.__deleteAdapterOfBotProfileEntity = object : EntityDeleteOrUpdateAdapter<BotProfileEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `bot_profiles` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: BotProfileEntity) {
        statement.bindText(1, entity.id)
      }
    }
    this.__updateAdapterOfBotProfileEntity = object : EntityDeleteOrUpdateAdapter<BotProfileEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `bot_profiles` SET `id` = ?,`name` = ?,`baseUrl` = ?,`password` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: BotProfileEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.baseUrl)
        statement.bindText(4, entity.password)
        statement.bindLong(5, entity.createdAt)
        statement.bindLong(6, entity.updatedAt)
        statement.bindText(7, entity.id)
      }
    }
  }

  public override suspend fun insert(bot: BotProfileEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfBotProfileEntity.insert(_connection, bot)
  }

  public override suspend fun delete(bot: BotProfileEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfBotProfileEntity.handle(_connection, bot)
  }

  public override suspend fun update(bot: BotProfileEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfBotProfileEntity.handle(_connection, bot)
  }

  public override suspend fun getBot(botId: String): BotProfileEntity? {
    val _sql: String = "SELECT * FROM bot_profiles WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, botId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfBaseUrl: Int = getColumnIndexOrThrow(_stmt, "baseUrl")
        val _columnIndexOfPassword: Int = getColumnIndexOrThrow(_stmt, "password")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: BotProfileEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpBaseUrl: String
          _tmpBaseUrl = _stmt.getText(_columnIndexOfBaseUrl)
          val _tmpPassword: String
          _tmpPassword = _stmt.getText(_columnIndexOfPassword)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = BotProfileEntity(_tmpId,_tmpName,_tmpBaseUrl,_tmpPassword,_tmpCreatedAt,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeBot(botId: String): Flow<BotProfileEntity?> {
    val _sql: String = "SELECT * FROM bot_profiles WHERE id = ?"
    return createFlow(__db, false, arrayOf("bot_profiles")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, botId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfBaseUrl: Int = getColumnIndexOrThrow(_stmt, "baseUrl")
        val _columnIndexOfPassword: Int = getColumnIndexOrThrow(_stmt, "password")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: BotProfileEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpBaseUrl: String
          _tmpBaseUrl = _stmt.getText(_columnIndexOfBaseUrl)
          val _tmpPassword: String
          _tmpPassword = _stmt.getText(_columnIndexOfPassword)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = BotProfileEntity(_tmpId,_tmpName,_tmpBaseUrl,_tmpPassword,_tmpCreatedAt,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllBots(): List<BotProfileEntity> {
    val _sql: String = "SELECT * FROM bot_profiles ORDER BY updatedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfBaseUrl: Int = getColumnIndexOrThrow(_stmt, "baseUrl")
        val _columnIndexOfPassword: Int = getColumnIndexOrThrow(_stmt, "password")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<BotProfileEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BotProfileEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpBaseUrl: String
          _tmpBaseUrl = _stmt.getText(_columnIndexOfBaseUrl)
          val _tmpPassword: String
          _tmpPassword = _stmt.getText(_columnIndexOfPassword)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item = BotProfileEntity(_tmpId,_tmpName,_tmpBaseUrl,_tmpPassword,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllBots(): Flow<List<BotProfileEntity>> {
    val _sql: String = "SELECT * FROM bot_profiles ORDER BY updatedAt DESC"
    return createFlow(__db, false, arrayOf("bot_profiles")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfBaseUrl: Int = getColumnIndexOrThrow(_stmt, "baseUrl")
        val _columnIndexOfPassword: Int = getColumnIndexOrThrow(_stmt, "password")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<BotProfileEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BotProfileEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpBaseUrl: String
          _tmpBaseUrl = _stmt.getText(_columnIndexOfBaseUrl)
          val _tmpPassword: String
          _tmpPassword = _stmt.getText(_columnIndexOfPassword)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item = BotProfileEntity(_tmpId,_tmpName,_tmpBaseUrl,_tmpPassword,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(botId: String) {
    val _sql: String = "DELETE FROM bot_profiles WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, botId)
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
