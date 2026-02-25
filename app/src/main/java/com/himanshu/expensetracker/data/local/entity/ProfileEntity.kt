package com.himanshu.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey
    val id: Int = 1, // Single profile record, always id = 1
    val name: String,
    val updatedAt: Long = System.currentTimeMillis()
)
