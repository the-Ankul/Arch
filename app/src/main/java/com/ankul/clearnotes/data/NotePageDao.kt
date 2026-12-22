package com.ankul.clearnotes.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NotePageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(page: NotePage)

    @Update
    suspend fun update(page: NotePage)

    @Delete
    suspend fun delete(page: NotePage)

    @Query("SELECT * FROM notepages WHERE id = :pageId")
    suspend fun getPage(pageId: String): NotePage?

    @Query("SELECT * FROM notepages WHERE id = :pageId")
    fun observePage(pageId: String): Flow<NotePage?>

    @Query("SELECT * FROM notepages WHERE notebookId = :notebookId")
    suspend fun getPagesForNotebook(notebookId: String): List<NotePage>

    @Query("DELETE FROM notepages WHERE notebookId = :notebookId")
    suspend fun deleteAllForNotebook(notebookId: String)

    @Query("DELETE FROM notepages WHERE id IN (:pageIds)")
    suspend fun deletePages(pageIds: List<String>)
}