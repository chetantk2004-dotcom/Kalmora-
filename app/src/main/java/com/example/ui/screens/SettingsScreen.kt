package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.CustomCategoryEntity
import com.example.data.preferences.TextSizeOption
import com.example.ui.KalamoraViewModel
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.CustomInputDialog
import com.example.ui.components.KalamoraSurfaceCard
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.MetadataPill
import com.example.ui.components.SectionHeader
import com.example.ui.theme.DevanagariSerifFontFamily
import com.example.ui.theme.LiterarySerifFontFamily
import com.example.util.DateFormatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: KalamoraViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val stats by viewModel.writingStats.collectAsStateWithLifecycle()
    val customCategories by viewModel.customCategories.collectAsStateWithLifecycle()

    var showPenNameDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var categoryToDelete by remember { mutableStateOf<CustomCategoryEntity?>(null) }
    var showAppInfoDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val exportAllTxtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            viewModel.exportAllWritingToTxt(context, uri) { success, wasEmpty ->
                scope.launch {
                    snackbarHostState.showSnackbar(
                        when {
                            wasEmpty -> "No personal writing to export yet."
                            success -> context.getString(R.string.msg_export_success)
                            else -> context.getString(R.string.msg_export_failed)
                        }
                    )
                }
            }
        }
    }

    val exportAllPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            viewModel.exportAllWritingToPdf(context, uri) { success, wasEmpty ->
                scope.launch {
                    snackbarHostState.showSnackbar(
                        when {
                            wasEmpty -> "No personal writing to export yet."
                            success -> context.getString(R.string.msg_export_success)
                            else -> context.getString(R.string.msg_export_failed)
                        }
                    )
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "KALAMORA – कलम की दुनिया",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = DevanagariSerifFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Local Author Profile Card
            item {
                KalamoraSurfaceCard(
                    highlightBorder = true,
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(54.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = "Writer profile",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = preferences.penName,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = "${stats.totalWorks} works • ${stats.totalWords} words",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                MetadataPill(text = "100% Offline • On-Device Only", accent = true)
                            }
                        }
                        IconButton(
                            onClick = { showPenNameDialog = true },
                            modifier = Modifier.testTag("settings_edit_pen_name")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit pen name",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Appearance (Dark / Light Theme)
            item {
                Column(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(title = stringResource(R.string.settings_appearance))
                    KalamoraSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (preferences.isDarkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (preferences.isDarkTheme) {
                                            stringResource(R.string.settings_dark_theme)
                                        } else {
                                            stringResource(R.string.settings_light_theme)
                                        },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Switch between obsidian gold and warm parchment",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = preferences.isDarkTheme,
                                onCheckedChange = { viewModel.setDarkTheme(it) },
                                modifier = Modifier.testTag("settings_theme_switch")
                            )
                        }
                    }
                }
            }

            // Writing Preferences: Default Language & Text Size
            item {
                Column(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(title = stringResource(R.string.settings_writing_prefs))
                    KalamoraSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = stringResource(R.string.settings_language),
                                style = MaterialTheme.typography.titleMedium
                            )
                            LanguageSelectorRow(
                                selectedLanguage = preferences.defaultLanguage,
                                onLanguageSelected = { viewModel.setDefaultLanguage(it) }
                            )

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.settings_text_size),
                                style = MaterialTheme.typography.titleMedium
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TextSizeOption.entries.forEach { option ->
                                    FilterChip(
                                        selected = preferences.textSizeOption == option,
                                        onClick = { viewModel.setTextSize(option) },
                                        label = { Text(option.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        modifier = Modifier.testTag("settings_text_size_${option.name}")
                                    )
                                }
                            }

                            // Live Multilingual Typography Preview
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "कलम की दुनिया — लफ़्ज़ों में बसता है जहाँ।",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = LiterarySerifFontFamily,
                                            fontSize = (16f * preferences.textSizeOption.scale).sp,
                                            lineHeight = (26f * preferences.textSizeOption.scale).sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Your Words, Your World.",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = LiterarySerifFontFamily,
                                            fontSize = (14.5f * preferences.textSizeOption.scale).sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Custom Categories Management
            item {
                Column(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = "Custom Categories",
                        actionLabel = "+ Add",
                        onActionClick = { showAddCategoryDialog = true }
                    )
                    KalamoraSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        if (customCategories.isEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Create custom Shayari categories alongside the 8 built-in themes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { showAddCategoryDialog = true }) {
                                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add")
                                }
                            }
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                customCategories.forEach { cat ->
                                    InputChip(
                                        selected = false,
                                        onClick = { categoryToDelete = cat },
                                        label = { Text(cat.name) },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = "Remove ${cat.name}",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Export All Personal Writing
            item {
                Column(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(title = stringResource(R.string.settings_export_section))
                    KalamoraSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Export all your Shayari, diary entries, and books directly to your device storage as a readable TXT archive or formatted PDF anthology.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (stats.totalWorks == 0) {
                                            scope.launch { snackbarHostState.showSnackbar("Write something first before exporting.") }
                                        } else {
                                            exportAllTxtLauncher.launch("Kalamora_Archive_${DateFormatter.formatFileTimestamp()}.txt")
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("settings_export_all_txt")
                                ) {
                                    Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Export TXT")
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (stats.totalWorks == 0) {
                                            scope.launch { snackbarHostState.showSnackbar("Write something first before exporting.") }
                                        } else {
                                            exportAllPdfLauncher.launch("Kalamora_Anthology_${DateFormatter.formatFileTimestamp()}.pdf")
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("settings_export_all_pdf")
                                ) {
                                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Export PDF")
                                }
                            }
                        }
                    }
                }
            }

            // App Information & Privacy Information
            item {
                Column(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(title = stringResource(R.string.settings_about_section))
                    KalamoraSurfaceCard(
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_privacy_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_privacy_info),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "100% local Room storage • Never uploaded • No accounts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    KalamoraSurfaceCard(
                        onClick = { showAppInfoDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_app_info_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_app_info),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Kalamora v1.0 • Your Words, Your World.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    if (showPenNameDialog) {
        CustomInputDialog(
            title = "Author Pen Name",
            label = "Pen name (stored locally only)",
            initialValue = preferences.penName,
            errorMessage = "Please enter a name.",
            onConfirm = { newName ->
                viewModel.setPenName(newName)
                showPenNameDialog = false
            },
            onDismiss = { showPenNameDialog = false }
        )
    }

    if (showAddCategoryDialog) {
        CustomInputDialog(
            title = stringResource(R.string.action_add_category),
            label = "Category name",
            initialValue = "",
            errorMessage = stringResource(R.string.error_category_required),
            onConfirm = { name ->
                viewModel.addCustomCategory(name)
                showAddCategoryDialog = false
            },
            onDismiss = { showAddCategoryDialog = false }
        )
    }

    categoryToDelete?.let { cat ->
        ConfirmDeleteDialog(
            title = "Remove Custom Category",
            message = "Remove \"${cat.name}\" from custom categories? Existing Shayari using this category will remain untouched.",
            onConfirm = {
                viewModel.deleteCustomCategory(cat.id)
                categoryToDelete = null
            },
            onDismiss = { categoryToDelete = null }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            icon = {
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            title = { Text(stringResource(R.string.settings_privacy_info)) },
            text = { Text(stringResource(R.string.privacy_summary), style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") }
            }
        )
    }

    if (showAppInfoDialog) {
        AlertDialog(
            onDismissRequest = { showAppInfoDialog = false },
            icon = {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            title = { Text(stringResource(R.string.settings_app_info)) },
            text = { Text(stringResource(R.string.app_info_summary), style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { showAppInfoDialog = false }) { Text("Close") }
            }
        )
    }
}
