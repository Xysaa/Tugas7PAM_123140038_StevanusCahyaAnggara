package com.example.pam7sql.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.pam7sql.data.local.SettingsManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val currentTheme by viewModel.currentTheme.collectAsState()
    val currentSortOrder by viewModel.currentSortOrder.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SettingsSectionHeader("Theme")
            Column(modifier = Modifier.selectableGroup()) {
                listOf(
                    SettingsManager.THEME_SYSTEM to "System Default",
                    SettingsManager.THEME_LIGHT to "Light",
                    SettingsManager.THEME_DARK to "Dark"
                ).forEach { (value, label) ->
                    RadioOptionRow(
                        label = label,
                        selected = currentTheme == value,
                        onClick = { viewModel.changeTheme(value) }
                    )
                }
            }

            HorizontalDivider()

            SettingsSectionHeader("Sort Notes By")
            Column(modifier = Modifier.selectableGroup()) {
                listOf(
                    SettingsManager.SORT_UPDATED to "Last Updated",
                    SettingsManager.SORT_CREATED to "Date Created",
                    SettingsManager.SORT_TITLE to "Title (A-Z)"
                ).forEach { (value, label) ->
                    RadioOptionRow(
                        label = label,
                        selected = currentSortOrder == value,
                        onClick = { viewModel.changeSortOrder(value) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun RadioOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}
