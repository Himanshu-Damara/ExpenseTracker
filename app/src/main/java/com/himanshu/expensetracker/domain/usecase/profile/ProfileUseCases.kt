package com.himanshu.expensetracker.domain.usecase.profile

import com.himanshu.expensetracker.domain.model.Profile
import com.himanshu.expensetracker.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    operator fun invoke(): Flow<Profile?> = repository.getProfile()
}

class UpdateProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(name: String) {
        require(name.isNotBlank()) { "Profile name cannot be blank" }
        repository.updateName(name.trim())
    }
}
