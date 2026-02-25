package com.himanshu.expensetracker.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem(Screen.Home, "Home", Icons.Default.Home)
    object Settings : BottomNavItem(Screen.Settings, "Settings", Icons.Default.Settings)
}
