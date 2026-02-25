package com.himanshu.expensetracker.presentation.settings

data class SettingsUiState(
    val profileName: String = "",
    val isEditingName: Boolean = false,
    val editNameInput: String = "",
    val isSaving: Boolean = false,
    val isDarkTheme: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null
)
