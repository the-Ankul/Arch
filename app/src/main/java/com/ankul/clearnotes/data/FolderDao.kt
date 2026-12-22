package com.ankul.clearnotes.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(folder: Folder)

    @Update
    suspend fun update(folder: Folder)

    @Delete
    suspend fun delete(folder: Folder)

    @Query("SELECT * FROM folders WHERE id = :folderId")
    suspend fun getFolder(folderId: String): Folder?

    @Query("SELECT * FROM folders WHERE id = :folderId")
    fun observeFolder(folderId: String): Flow<Folder?>

    @Query("SELECT * FROM folders ORDER BY createdAt ASC")
    suspend fun getAllFolders(): List<Folder>

    @Query("SELECT * FROM folders ORDER BY createdAt ASC")
    fun observeAllFolders(): Flow<List<Folder>>

    @Query("DELETE FROM folders WHERE id = :folderId")
    suspend fun deleteById(folderId: String)
}