package com.himanshu.expensetracker.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himanshu.expensetracker.domain.usecase.profile.GetProfileUseCase
import com.himanshu.expensetracker.domain.usecase.profile.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getProfile: GetProfileUseCase,
    private val updateProfile: UpdateProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observeProfile()
    }

    private fun observeProfile() {
        viewModelScope.launch {
            getProfile()
                .catch { e -> _uiState.update { it.copy(error = e.message) } }
                .collect { profile ->
                    _uiState.update {
                        it.copy(profileName = profile?.name ?: "")
                    }
                }
        }
    }

    fun startEditing() {
        _uiState.update {
            it.copy(isEditingName = true, editNameInput = it.profileName)
        }
    }

    fun onNameInputChanged(input: String) {
        _uiState.update { it.copy(editNameInput = input) }
    }

    fun saveName() {
        val name = _uiState.value.editNameInput.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(error = "Name cannot be empty") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                updateProfile(name)
                _uiState.update {
                    it.copy(isEditingName = false, isSaving = false, saveSuccess = true)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, error = e.message)
                }
            }
        }
    }

    fun cancelEditing() {
        _uiState.update { it.copy(isEditingName = false, editNameInput = "") }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }
}
