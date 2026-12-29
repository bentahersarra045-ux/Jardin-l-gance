package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.MintSoft
import com.example.ui.theme.MintWash
import com.example.ui.viewmodel.JardinDataState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupScreen(
    data: JardinDataState,
    generateCsv: suspend () -> Result<String>,
    generateJson: suspend () -> Result<String>,
    onRestoreJson: (String) -> Unit,
    onDownloadAllPhotos: () -> Unit,
    onExportDone: (String) -> Unit,
    onError: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val dateTag = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                generateCsv().onSuccess { content ->
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(content.toByteArray(Charsets.UTF_8))
                        }
                    }
                    onExportDone("CSV")
                }.onFailure { onError(strings.errorGeneric) }
            }
        }
    }

    val jsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                generateJson().onSuccess { content ->
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(content.toByteArray(Charsets.UTF_8))
                        }
                    }
                    onExportDone("JSON")
                }.onFailure { onError(strings.errorGeneric) }
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                            ?: error("Unreadable file")
                    }
                }.onSuccess { text ->
                    onRestoreJson(text)
                }.onFailure {
                    onError(strings.restoreError)
                }
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Column {
                Text(
                    text = strings.backupTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = strings.backupSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Database summary card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ForestDeep,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = strings.dbSummaryLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MintSoft,
                    )
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        SummaryCount(data.customers.size, strings.recordsCustomers)
                        SummaryCount(data.gardens.size, strings.recordsGardens)
                        SummaryCount(data.interventions.size, strings.recordsInterventions)
                        SummaryCount(data.appointments.size, strings.recordsAppointments)
                        SummaryCount(data.totalPhotosCount, strings.photosCountLabel)
                    }
                }
            }
        }

        // Safety Notice Banner
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MintWash,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp),
                ) {
                    Icon(
                        Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = strings.backupSafetyNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        item {
            BackupActionCard(
                title = strings.exportCsvTitle,
                description = strings.exportCsvDesc,
                buttonLabel = strings.exportCsvButton,
                icon = Icons.Rounded.TableChart,
                isPrimary = true,
                onClick = { csvLauncher.launch("jardin_pro_clients_$dateTag.csv") },
                testTag = "export_csv_button",
            )
        }

        item {
            BackupActionCard(
                title = strings.exportJsonTitle,
                description = strings.exportJsonDesc,
                buttonLabel = strings.exportJsonButton,
                icon = Icons.Rounded.Code,
                isPrimary = true,
                onClick = { jsonLauncher.launch("jardin_pro_backup_$dateTag.json") },
                testTag = "export_json_button",
            )
        }

        item {
            BackupActionCard(
                title = strings.restoreJsonTitle,
                description = strings.restoreJsonDesc,
                buttonLabel = strings.restoreJsonButton,
                icon = Icons.Rounded.Restore,
                isPrimary = false,
                onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                testTag = "restore_json_button",
            )
        }

        item {
            BackupActionCard(
                title = strings.photosBackupTitle,
                description = strings.photosBackupDesc,
                buttonLabel = strings.photosDownloadAll,
                icon = Icons.Rounded.PhotoLibrary,
                isPrimary = false,
                onClick = onDownloadAllPhotos,
                testTag = "download_photos_button",
            )
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun SummaryCount(count: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = androidx.compose.ui.graphics.Color.White,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MintSoft.copy(alpha = 0.85f),
            maxLines = 1,
        )
    }
}

@Composable
private fun BackupActionCard(
    title: String,
    description: String,
    buttonLabel: String,
    icon: ImageVector,
    isPrimary: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MintSoft,
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = ForestDeep,
                        modifier = Modifier.padding(10.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (isPrimary) {
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag(testTag),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(buttonLabel)
                }
            } else {
                OutlinedButton(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag(testTag),
                ) {
                    Text(buttonLabel)
                }
            }
        }
    }
}
