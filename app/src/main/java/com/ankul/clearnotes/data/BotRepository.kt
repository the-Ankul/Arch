package com.ankul.clearnotes.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class BotRepository(
    private val botDao: BotDao
) {

    // Reactive UI state
    private val _botsFlow = botDao.observeAllBots()
        .map { entities -> entities.map { it.toProfile() } }
        .distinctUntilChanged()

    val botsFlow: Flow<List<BotProfile>> = _botsFlow

    suspend fun loadBots(): List<BotProfile> = withContext(Dispatchers.IO) {
        botDao.getAllBots().map { it.toProfile() }
    }

    suspend fun saveBots(bots: List<BotProfile>) = withContext(Dispatchers.IO) {
        bots.forEach { profile ->
            botDao.insert(BotProfileEntity.fromProfile(profile))
        }
    }

    suspend fun addBot(name: String, baseUrl: String, password: String): BotProfile {
        val profile = BotProfile(
            name = name,
            baseUrl = baseUrl,
            password = password
        )
        withContext(Dispatchers.IO) {
            botDao.insert(BotProfileEntity.fromProfile(profile))
        }
        return profile
    }

    suspend fun updateBot(profile: BotProfile) = withContext(Dispatchers.IO) {
        botDao.update(BotProfileEntity.fromProfile(profile))
    }

    suspend fun deleteBot(botId: String) = withContext(Dispatchers.IO) {
        botDao.deleteById(botId)
    }
}