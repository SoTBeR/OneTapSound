package ru.sotber.onetapsound.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.sotber.onetapsound.domain.model.SoundProfile

interface SoundProfileRepository {
    fun observeProfile(): Flow<SoundProfile>

    suspend fun getProfile(): SoundProfile

    suspend fun saveProfile(profile: SoundProfile)

    suspend fun updateProfile(transform: (SoundProfile) -> SoundProfile)

    suspend fun resetToDefault()
}
