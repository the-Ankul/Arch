package com.ankul.clearnotes.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BotDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bot: BotProfileEntity)

    @Update
    suspend fun update(bot: BotProfileEntity)

    @Delete
    suspend fun delete(bot: BotProfileEntity)

    @Query("SELECT * FROM bot_profiles WHERE id = :botId")
    suspend fun getBot(botId: String): BotProfileEntity?

    @Query("SELECT * FROM bot_profiles WHERE id = :botId")
    fun observeBot(botId: String): Flow<BotProfileEntity?>

    @Query("SELECT * FROM bot_profiles ORDER BY updatedAt DESC")
    suspend fun getAllBots(): List<BotProfileEntity>

    @Query("SELECT * FROM bot_profiles ORDER BY updatedAt DESC")
    fun observeAllBots(): Flow<List<BotProfileEntity>>

    @Query("DELETE FROM bot_profiles WHERE id = :botId")
    suspend fun deleteById(botId: String)
}