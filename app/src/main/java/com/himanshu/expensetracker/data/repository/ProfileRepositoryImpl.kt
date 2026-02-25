package com.himanshu.expensetracker.data.repository

import com.himanshu.expensetracker.data.local.dao.ProfileDao
import com.himanshu.expensetracker.data.local.entity.ProfileEntity
import com.himanshu.expensetracker.domain.model.Profile
import com.himanshu.expensetracker.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val dao: ProfileDao
) : ProfileRepository {

    override fun getProfile(): Flow<Profile?> =
        dao.getProfile().map { it?.toDomain() }

    override suspend fun updateProfile(profile: Profile) {
        dao.upsertProfile(profile.toEntity())
    }

    override suspend fun updateName(name: String) {
        dao.updateName(name)
    }

    private fun ProfileEntity.toDomain() = Profile(
        id = id,
        name = name,
        updatedAt = updatedAt
    )

    private fun Profile.toEntity() = ProfileEntity(
        id = id,
        name = name,
        updatedAt = updatedAt
    )
}
