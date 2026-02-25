package com.himanshu.expensetracker.domain.model

data class Profile(
    val id: Int = 1,
    val name: String,
    val updatedAt: Long = System.currentTimeMillis()
)
