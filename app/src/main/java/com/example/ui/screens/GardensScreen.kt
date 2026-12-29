package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.core.i18n.LocalAppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.util.DateFormatters
import com.example.data.local.GardenEntryEntity
import com.example.data.local.GardenPhotoEntity
import com.example.data.local.PhotoStage
import com.example.data.local.PortfolioPhotoEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.OfflineReadyChip
import com.example.ui.components.StageBadge
import com.example.ui.viewmodel.JardinDataState
import java.io.File

@Composable
fun GardensScreen(
    data: JardinDataState,
    onSaveGardenEntry: (GardenEntryEntity, List<Uri>, String, String, () -> Unit) -> Unit,
    onAddPhotos: (String, String?, String, String, List<Uri>) -> Unit,
    onDeleteGardenEntry: (String) -> Unit,
    onDownloadPhoto: (GardenPhotoEntity) -> Unit,
    onDeletePhoto: (GardenPhotoEntity) -> Unit,
    onAddPortfolioPhotos: (List<Uri>, String, String, () -> Unit) -> Unit,
    onDownloadPortfolioPhoto: (PortfolioPhotoEntity) -> Unit,
    onDeletePortfolioPhoto: (PortfolioPhotoEntity) -> Unit,
    onQuickAddCustomer: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val isArabic = LocalAppLanguage.current.isRtl

    var stageFilter by remember { mutableStateOf("") }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showPortfolioUploadSheet by remember { mutableStateOf(false) }
    var previewPhoto by remember { mutableStateOf<GardenPhotoEntity?>(null) }
    var previewPortfolio by remember { mutableStateOf<PortfolioPhotoEntity?>(null) }
    var entryToDelete by remember { mutableStateOf<GardenEntryEntity?>(null) }

    val filteredPortfolio = remember(data.portfolioPhotos, stageFilter) {
        if (stageFilter.isBlank()) data.portfolioPhotos else data.portfolioPhotos.filter { it.stage == stageFilter }
    }
    val filteredPhotos = remember(data.photos, stageFilter) {
        if (stageFilter.isBlank()) data.photos else data.photos.filter { it.stage == stageFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.gardensTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.gardensSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = { showPortfolioUploadSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("add_work_photos_button"),
                ) {
                    Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.add)
                }
            }
        }

        // Before / After Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = stageFilter.isBlank(),
                        onClick = { stageFilter = "" },
                        label = { Text(strings.filterAll) },
                    )
                }
                item {
                    FilterChip(
                        selected = stageFilter == PhotoStage.BEFORE,
                        onClick = { stageFilter = PhotoStage.BEFORE },
                        label = { Text(strings.before) },
                    )
                }
                item {
                    FilterChip(
                        selected = stageFilter == PhotoStage.AFTER,
                        onClick = { stageFilter = PhotoStage.AFTER },
                        label = { Text(strings.after) },
                    )
                }
                item {
                    FilterChip(
                        selected = stageFilter == PhotoStage.GENERAL,
                        onClick = { stageFilter = PhotoStage.GENERAL },
                        label = { Text(strings.general) },
                    )
                }
            }
        }

        // Owner Personal Work Portfolio (ALWAYS available offline, even without customers!)
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.portfolioTitle} (${filteredPortfolio.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = strings.portfolioSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OfflineReadyChip()
                    }

                    if (filteredPortfolio.isEmpty()) {
                        Text(
                            text = strings.emptyPortfolioBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(filteredPortfolio, key = { it.id }) { p ->
                                Column(
                                    modifier = Modifier
                                        .width(156.dp)
                                        .clickable { previewPortfolio = p },
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(4f / 3f)
                                            .clip(RoundedCornerShape(14.dp)),
                                    ) {
                                        AsyncImage(
                                            model = File(p.filePath),
                                            contentDescription = p.caption.ifBlank { strings.portfolioTitle },
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) {
                                            StageBadge(p.stage)
                                        }
                                    }
                                    if (p.caption.isNotBlank()) {
                                        Text(
                                            text = p.caption,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { showPortfolioUploadSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("portfolio_upload_cta"),
                    ) {
                        Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.addWorkPhotos)
                    }
                }
            }
        }

        // Customer Garden Entries Section
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "${strings.gardenPhotos} (${filteredPhotos.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (data.customers.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { showCreateSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_garden_entry_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.newGardenEntry)
                    }
                }
            }
        }

        if (data.customers.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyGardensTitle,
                    body = strings.emptyCustomersBody,
                    actionLabel = strings.newCustomer,
                    onAction = onQuickAddCustomer,
                    showIllustration = false,
                )
            }
        } else if (data.gardens.isEmpty() && filteredPhotos.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyGardensTitle,
                    body = strings.emptyGardensBody,
                    actionLabel = strings.newGardenEntry,
                    onAction = { showCreateSheet = true },
                    showIllustration = false,
                )
            }
        } else {
            if (filteredPhotos.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filteredPhotos, key = { it.id }) { photo ->
                            val customerName = data.customerById(photo.customerId)?.fullName ?: ""
                            Column(
                                modifier = Modifier
                                    .width(164.dp)
                                    .clickable { previewPhoto = photo },
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(4f / 3f)
                                        .clip(RoundedCornerShape(16.dp)),
                                ) {
                                    AsyncImage(
                                        model = File(photo.filePath),
                                        contentDescription = customerName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Box(modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                                        StageBadge(photo.stage)
                                    }
                                }
                                Text(
                                    text = customerName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            items(data.gardens, key = { it.id }) { entry ->
                val customer = data.customerById(entry.customerId)
                val entryPhotos = data.photos.filter { it.gardenEntryId == entry.id }
                val beforePhoto = entryPhotos.firstOrNull { it.stage == PhotoStage.BEFORE }
                val afterPhoto = entryPhotos.firstOrNull { it.stage == PhotoStage.AFTER }

                val quickPhotoPickerBefore = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
                ) { uris ->
                    if (uris.isNotEmpty()) {
                        onAddPhotos(entry.customerId, entry.id, PhotoStage.BEFORE, "", uris)
                    }
                }
                val quickPhotoPickerAfter = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
                ) { uris ->
                    if (uris.isNotEmpty()) {
                        onAddPhotos(entry.customerId, entry.id, PhotoStage.AFTER, "", uris)
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = customer?.fullName ?: strings.navCustomers,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = DateFormatters.formatDate(entry.createdAt, isArabic),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { entryToDelete = entry }) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = strings.delete,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }

                        if (entry.description.isNotBlank()) {
                            Text(entry.description, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (entry.completedWork.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${strings.completedWorkLabel}: ${entry.completedWork}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        if (beforePhoto != null || afterPhoto != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                if (beforePhoto != null) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(4f / 3f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { previewPhoto = beforePhoto },
                                    ) {
                                        AsyncImage(
                                            model = File(beforePhoto.filePath),
                                            contentDescription = strings.before,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) {
                                            StageBadge(PhotoStage.BEFORE)
                                        }
                                    }
                                }
                                if (afterPhoto != null) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(4f / 3f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { previewPhoto = afterPhoto },
                                    ) {
                                        AsyncImage(
                                            model = File(afterPhoto.filePath),
                                            contentDescription = strings.after,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) {
                                            StageBadge(PhotoStage.AFTER)
                                        }
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    quickPhotoPickerBefore.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.before)
                            }
                            OutlinedButton(
                                onClick = {
                                    quickPhotoPickerAfter.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.after)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showPortfolioUploadSheet) {
        PortfolioUploadBottomSheet(
            onDismiss = { showPortfolioUploadSheet = false },
            onSave = { uris, stage, caption ->
                onAddPortfolioPhotos(uris, stage, caption) { showPortfolioUploadSheet = false }
            },
        )
    }

    if (showCreateSheet) {
        GardenEntryBottomSheet(
            data = data,
            onDismiss = { showCreateSheet = false },
            onSave = { entry, uris, stage, caption ->
                onSaveGardenEntry(entry, uris, stage, caption) { showCreateSheet = false }
            },
        )
    }

    previewPhoto?.let { photo ->
        PhotoPreviewDialog(
            photo = photo,
            onDismiss = { previewPhoto = null },
            onDownload = { onDownloadPhoto(photo) },
            onDelete = {
                onDeletePhoto(photo)
                previewPhoto = null
            },
        )
    }

    previewPortfolio?.let { p ->
        PortfolioPreviewDialog(
            photo = p,
            onDismiss = { previewPortfolio = null },
            onDownload = { onDownloadPortfolioPhoto(p) },
            onDelete = {
                onDeletePortfolioPhoto(p)
                previewPortfolio = null
            },
        )
    }

    entryToDelete?.let { entry ->
        ConfirmDeleteDialog(
            title = strings.confirmDeleteTitle,
            body = strings.confirmDeleteBody,
            onConfirm = {
                onDeleteGardenEntry(entry.id)
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null },
        )
    }
}

@Composable
private fun PortfolioPreviewDialog(
    photo: PortfolioPhotoEntity,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black),
                ) {
                    AsyncImage(
                        model = File(photo.filePath),
                        contentDescription = photo.caption.ifBlank { strings.portfolioTitle },
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(modifier = Modifier.align(Alignment.TopStart).padding(10.dp)) {
                        StageBadge(photo.stage)
                    }
                }
                if (photo.caption.isNotBlank()) {
                    Text(photo.caption, style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDownload, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.download)
                    }
                    Button(
                        onClick = onDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.delete)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PortfolioUploadBottomSheet(
    onDismiss: () -> Unit,
    onSave: (List<Uri>, String, String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var stage by remember { mutableStateOf(PhotoStage.AFTER) }
    var caption by remember { mutableStateOf("") }
    var pickedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris -> if (uris.isNotEmpty()) pickedUris = pickedUris + uris }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.addWorkPhotos,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            Text(strings.photoStageLabel, style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = stage == PhotoStage.BEFORE,
                    onClick = { stage = PhotoStage.BEFORE },
                    label = { Text(strings.before) },
                )
                FilterChip(
                    selected = stage == PhotoStage.AFTER,
                    onClick = { stage = PhotoStage.AFTER },
                    label = { Text(strings.after) },
                )
                FilterChip(
                    selected = stage == PhotoStage.GENERAL,
                    onClick = { stage = PhotoStage.GENERAL },
                    label = { Text(strings.general) },
                )
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                placeholder = { Text(strings.photoCaptionHint) },
                label = { Text(strings.notes) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedButton(
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("pick_portfolio_photos_button"),
            ) {
                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (pickedUris.isEmpty()) strings.addMultiplePhotos
                    else "${strings.portfolioTitle} (${pickedUris.size})"
                )
            }

            if (pickedUris.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(pickedUris, key = { it.toString() }) { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = strings.portfolioTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = { onSave(pickedUris, stage, caption) },
                    enabled = pickedUris.isNotEmpty(),
                    modifier = Modifier.weight(1f).testTag("save_portfolio_photos_button"),
                ) {
                    Text(strings.save)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GardenEntryBottomSheet(
    data: JardinDataState,
    onDismiss: () -> Unit,
    onSave: (GardenEntryEntity, List<Uri>, String, String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val customerLabels = remember(data.customers) { data.customers.map { it.fullName } }

    var selectedCustomerName by remember { mutableStateOf(customerLabels.firstOrNull() ?: "") }
    var description by remember { mutableStateOf("") }
    var completedWork by remember { mutableStateOf("") }
    var stage by remember { mutableStateOf(PhotoStage.AFTER) }
    var caption by remember { mutableStateOf("") }
    var pickedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris -> if (uris.isNotEmpty()) pickedUris = pickedUris + uris }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.newGardenEntry,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            DropdownSelectorField(
                label = strings.selectCustomer,
                value = selectedCustomerName,
                options = customerLabels,
                onSelect = { selectedCustomerName = it; errorMsg = null },
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(strings.gardenDescription) },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = completedWork,
                onValueChange = { completedWork = it },
                label = { Text(strings.completedWorkLabel) },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(strings.photoStageLabel, style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = stage == PhotoStage.BEFORE,
                    onClick = { stage = PhotoStage.BEFORE },
                    label = { Text(strings.before) },
                )
                FilterChip(
                    selected = stage == PhotoStage.AFTER,
                    onClick = { stage = PhotoStage.AFTER },
                    label = { Text(strings.after) },
                )
                FilterChip(
                    selected = stage == PhotoStage.GENERAL,
                    onClick = { stage = PhotoStage.GENERAL },
                    label = { Text(strings.general) },
                )
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                placeholder = { Text(strings.photoCaptionHint) },
                label = { Text(strings.notes) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedButton(
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (pickedUris.isEmpty()) strings.addGardenPhotos
                    else "${strings.gardenPhotos} (${pickedUris.size})"
                )
            }

            if (pickedUris.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(pickedUris, key = { it.toString() }) { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = strings.gardenPhotos,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                        )
                    }
                }
            }

            errorMsg?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        val customer = data.customers.firstOrNull { it.fullName == selectedCustomerName }
                        if (customer == null) {
                            errorMsg = strings.validationSelectCustomer
                        } else {
                            onSave(
                                GardenEntryEntity(
                                    customerId = customer.id,
                                    description = description.trim(),
                                    completedWork = completedWork.trim(),
                                ),
                                pickedUris,
                                stage,
                                caption,
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(strings.save)
                }
            }
        }
    }
}
