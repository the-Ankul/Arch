package com.ankul.clearnotes.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NotebookDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notebook: Notebook)

    @Update
    suspend fun update(notebook: Notebook)

    @Delete
    suspend fun delete(notebook: Notebook)

    @Query("SELECT * FROM notebooks WHERE id = :notebookId")
    suspend fun getNotebook(notebookId: String): Notebook?

    @Query("SELECT * FROM notebooks WHERE id = :notebookId")
    fun observeNotebook(notebookId: String): Flow<Notebook?>

    @Query("SELECT * FROM notebooks WHERE folderId = :folderId ORDER BY updatedAt DESC")
    suspend fun getNotebooksByFolder(folderId: String?): List<Notebook>

    @Query("SELECT * FROM notebooks WHERE folderId = :folderId ORDER BY updatedAt DESC")
    fun observeNotebooksByFolder(folderId: String?): Flow<List<Notebook>>

    @Query("SELECT * FROM notebooks ORDER BY updatedAt DESC")
    suspend fun getAllNotebooks(): List<Notebook>

    @Query("SELECT * FROM notebooks ORDER BY updatedAt DESC")
    fun observeAllNotebooks(): Flow<List<Notebook>>

    @Query("DELETE FROM notebooks WHERE id = :notebookId")
    suspend fun deleteById(notebookId: String)

    @Query("DELETE FROM notebooks WHERE folderId = :folderId")
    suspend fun deleteByFolder(folderId: String)
}