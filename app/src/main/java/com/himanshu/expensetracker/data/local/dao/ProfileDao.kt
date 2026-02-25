package com.himanshu.expensetracker.data.local.dao

import androidx.room.*
import com.himanshu.expensetracker.data.local.entity.ProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {

    @Query("SELECT * FROM profile WHERE id = 1")
    fun getProfile(): Flow<ProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ProfileEntity)

    @Query("UPDATE profile SET name = :name, updatedAt = :updatedAt WHERE id = 1")
    suspend fun updateName(name: String, updatedAt: Long = System.currentTimeMillis())
}
