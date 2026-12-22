package com.ankul.clearnotes.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "bot_profiles")
@Serializable
data class BotProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val baseUrl: String,
    val password: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toProfile(): BotProfile = BotProfile(
        id = id,
        name = name,
        baseUrl = baseUrl,
        password = password
    )

    companion object {
        fun fromProfile(profile: BotProfile): BotProfileEntity = BotProfileEntity(
            id = profile.id,
            name = profile.name,
            baseUrl = profile.baseUrl,
            password = profile.password,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }
}