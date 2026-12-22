package com.ankul.clearnotes.`data`

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ClearNotesDatabase_Impl : ClearNotesDatabase() {
  private val _folderDao: Lazy<FolderDao> = lazy {
    FolderDao_Impl(this)
  }

  private val _notebookDao: Lazy<NotebookDao> = lazy {
    NotebookDao_Impl(this)
  }

  private val _notePageDao: Lazy<NotePageDao> = lazy {
    NotePageDao_Impl(this)
  }

  private val _botDao: Lazy<BotDao> = lazy {
    BotDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1, "d61bf65666ba3660778c8d552d4b50e9", "29333fda63f7270dd003464224347502") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `folders` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `colorHex` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `notebooks` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `folderId` TEXT, `coverColorHex` INTEGER NOT NULL, `defaultTemplate` TEXT NOT NULL, `pageIds` TEXT NOT NULL, `hasPdfSource` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `notepages` (`id` TEXT NOT NULL, `notebookId` TEXT NOT NULL, `template` TEXT NOT NULL, `width` REAL NOT NULL, `height` REAL NOT NULL, `pdfPageIndex` INTEGER, `backgroundArgb` INTEGER NOT NULL, `baseVisible` INTEGER NOT NULL, `layers` TEXT NOT NULL, `activeLayerId` TEXT NOT NULL, `strokes` TEXT NOT NULL, `texts` TEXT NOT NULL, `images` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `bot_profiles` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `baseUrl` TEXT NOT NULL, `password` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'd61bf65666ba3660778c8d552d4b50e9')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `folders`")
        connection.execSQL("DROP TABLE IF EXISTS `notebooks`")
        connection.execSQL("DROP TABLE IF EXISTS `notepages`")
        connection.execSQL("DROP TABLE IF EXISTS `bot_profiles`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsFolders: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsFolders.put("id", TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("colorHex", TableInfo.Column("colorHex", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysFolders: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesFolders: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoFolders: TableInfo = TableInfo("folders", _columnsFolders, _foreignKeysFolders, _indicesFolders)
        val _existingFolders: TableInfo = read(connection, "folders")
        if (!_infoFolders.equals(_existingFolders)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |folders(com.ankul.clearnotes.data.Folder).
              | Expected:
              |""".trimMargin() + _infoFolders + """
              |
              | Found:
              |""".trimMargin() + _existingFolders)
        }
        val _columnsNotebooks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNotebooks.put("id", TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotebooks.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotebooks.put("folderId", TableInfo.Column("folderId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotebooks.put("coverColorHex", TableInfo.Column("coverColorHex", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotebooks.put("defaultTemplate", TableInfo.Column("defaultTemplate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotebooks.put("pageIds", TableInfo.Column("pageIds", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotebooks.put("hasPdfSource", TableInfo.Column("hasPdfSource", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotebooks.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotebooks.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNotebooks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesNotebooks: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoNotebooks: TableInfo = TableInfo("notebooks", _columnsNotebooks, _foreignKeysNotebooks, _indicesNotebooks)
        val _existingNotebooks: TableInfo = read(connection, "notebooks")
        if (!_infoNotebooks.equals(_existingNotebooks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |notebooks(com.ankul.clearnotes.data.Notebook).
              | Expected:
              |""".trimMargin() + _infoNotebooks + """
              |
              | Found:
              |""".trimMargin() + _existingNotebooks)
        }
        val _columnsNotepages: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNotepages.put("id", TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("notebookId", TableInfo.Column("notebookId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("template", TableInfo.Column("template", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("width", TableInfo.Column("width", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("height", TableInfo.Column("height", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("pdfPageIndex", TableInfo.Column("pdfPageIndex", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("backgroundArgb", TableInfo.Column("backgroundArgb", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("baseVisible", TableInfo.Column("baseVisible", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("layers", TableInfo.Column("layers", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("activeLayerId", TableInfo.Column("activeLayerId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("strokes", TableInfo.Column("strokes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("texts", TableInfo.Column("texts", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotepages.put("images", TableInfo.Column("images", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNotepages: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesNotepages: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoNotepages: TableInfo = TableInfo("notepages", _columnsNotepages, _foreignKeysNotepages, _indicesNotepages)
        val _existingNotepages: TableInfo = read(connection, "notepages")
        if (!_infoNotepages.equals(_existingNotepages)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |notepages(com.ankul.clearnotes.data.NotePage).
              | Expected:
              |""".trimMargin() + _infoNotepages + """
              |
              | Found:
              |""".trimMargin() + _existingNotepages)
        }
        val _columnsBotProfiles: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsBotProfiles.put("id", TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBotProfiles.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBotProfiles.put("baseUrl", TableInfo.Column("baseUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBotProfiles.put("password", TableInfo.Column("password", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBotProfiles.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBotProfiles.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysBotProfiles: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesBotProfiles: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoBotProfiles: TableInfo = TableInfo("bot_profiles", _columnsBotProfiles, _foreignKeysBotProfiles, _indicesBotProfiles)
        val _existingBotProfiles: TableInfo = read(connection, "bot_profiles")
        if (!_infoBotProfiles.equals(_existingBotProfiles)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |bot_profiles(com.ankul.clearnotes.data.BotProfileEntity).
              | Expected:
              |""".trimMargin() + _infoBotProfiles + """
              |
              | Found:
              |""".trimMargin() + _existingBotProfiles)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "folders", "notebooks", "notepages", "bot_profiles")
  }

  public override fun clearAllTables() {
    super.performClear(false, "folders", "notebooks", "notepages", "bot_profiles")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(FolderDao::class, FolderDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(NotebookDao::class, NotebookDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(NotePageDao::class, NotePageDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(BotDao::class, BotDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun folderDao(): FolderDao = _folderDao.value

  public override fun notebookDao(): NotebookDao = _notebookDao.value

  public override fun notePageDao(): NotePageDao = _notePageDao.value

  public override fun botDao(): BotDao = _botDao.value
}
