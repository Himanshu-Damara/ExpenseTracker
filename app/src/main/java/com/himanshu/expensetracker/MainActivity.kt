package com.himanshu.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import android.content.Context
import com.himanshu.expensetracker.core.navigation.AppNavGraph
import com.himanshu.expensetracker.core.theme.ExpenseTrackerTheme
import com.himanshu.expensetracker.core.utils.Constants
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

val Context.dataStore by preferencesDataStore(name = Constants.DATASTORE_NAME)
val DARK_MODE_KEY = booleanPreferencesKey(Constants.KEY_DARK_MODE)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // Observe dark mode preference from DataStore
            var isDarkTheme by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                dataStore.data
                    .map { prefs -> prefs[DARK_MODE_KEY] ?: false }
                    .collect { isDark ->
                        isDarkTheme = isDark
                    }
            }

            ExpenseTrackerTheme(darkTheme = isDarkTheme) {
                AppNavGraph(
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = { enabled ->
                        isDarkTheme = enabled
                        lifecycleScope.launch {
                            dataStore.edit { prefs ->
                                prefs[DARK_MODE_KEY] = enabled
                            }
                        }
                    }
                )
            }
        }
    }
}
