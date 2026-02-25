package com.himanshu.expensetracker.domain.repository

import com.himanshu.expensetracker.domain.model.Profile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun getProfile(): Flow<Profile?>
    suspend fun updateProfile(profile: Profile)
    suspend fun updateName(name: String)
}
