package com.example.pam7sql

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pam7sql.data.local.SettingsManager
import com.example.pam7sql.di.AppContainer
import com.example.pam7sql.presentation.notes.NoteEditorViewModel
import com.example.pam7sql.presentation.notes.NoteEditorScreen
import com.example.pam7sql.presentation.notes.NotesListScreen
import com.example.pam7sql.presentation.notes.NotesViewModel
import com.example.pam7sql.presentation.settings.SettingsScreen
import com.example.pam7sql.presentation.settings.SettingsViewModel

// Simple in-memory navigation
sealed interface Screen {
    data object NotesList : Screen
    data class NoteEditor(val noteId: Long? = null) : Screen
    data object Settings : Screen
}

@Composable
fun App(appContainer: AppContainer) {
    val themeFlow = remember { appContainer.settingsManager.themeFlow }
    val theme by themeFlow.collectAsState(initial = SettingsManager.THEME_SYSTEM)

    val colorScheme = when (theme) {
        SettingsManager.THEME_DARK -> darkColorScheme()
        SettingsManager.THEME_LIGHT -> lightColorScheme()
        else -> if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    }

    MaterialTheme(colorScheme = colorScheme) {
        var currentScreen by remember { mutableStateOf<Screen>(Screen.NotesList) }

        when (val screen = currentScreen) {
            is Screen.NotesList -> {
                val vm = viewModel {
                    NotesViewModel(appContainer.noteRepository)
                }
                NotesListScreen(
                    viewModel = vm,
                    onAddNote = { currentScreen = Screen.NoteEditor(null) },
                    onEditNote = { id -> currentScreen = Screen.NoteEditor(id) },
                    onSettingsClick = { currentScreen = Screen.Settings }
                )
            }
            is Screen.NoteEditor -> {
                val vm = viewModel(key = "editor_${screen.noteId}") {
                    NoteEditorViewModel(appContainer.noteRepository)
                }
                NoteEditorScreen(
                    viewModel = vm,
                    noteId = screen.noteId,
                    onNavigateBack = { currentScreen = Screen.NotesList }
                )
            }
            is Screen.Settings -> {
                val vm = viewModel {
                    SettingsViewModel(appContainer.settingsManager)
                }
                SettingsScreen(
                    viewModel = vm,
                    onNavigateBack = { currentScreen = Screen.NotesList }
                )
            }
        }
    }
}

// expect/actual for system dark theme detection
@Composable
expect fun isSystemInDarkTheme(): Boolean
