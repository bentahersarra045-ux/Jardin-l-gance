package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.core.i18n.LocalAppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.util.ContactActions
import com.example.core.util.DateFormatters
import com.example.data.local.CustomerEntity
import com.example.data.local.GardenPhotoEntity
import com.example.data.local.PhotoStage
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.JardinAvatar
import com.example.ui.components.StageBadge
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.MintSoft
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.JardinDataState
import java.io.File

@Composable
fun CustomerProfileScreen(
    customer: CustomerEntity,
    data: JardinDataState,
    onBack: () -> Unit,
    onSaveCustomer: (CustomerEntity, Uri?, List<Uri>, Boolean, () -> Unit) -> Unit,
    onDeleteCustomer: (CustomerEntity) -> Unit,
    onAddPhotos: (String, String, List<Uri>) -> Unit,
    onDownloadPhoto: (GardenPhotoEntity) -> Unit,
    onDeletePhoto: (GardenPhotoEntity) -> Unit,
    onFeedbackError: (String) -> Unit,
) {
    BackHandler { onBack() }

    val strings = LocalAppStrings.current
    val isArabic = LocalAppLanguage.current.isRtl
    val context = LocalContext.current

    val photos = data.photosForCustomer(customer.id)
    val interventions = data.interventionsForCustomer(customer.id)
    val appointments = data.appointmentsForCustomer(customer.id)

    var showEditForm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var previewPhoto by remember { mutableStateOf<GardenPhotoEntity?>(null) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onAddPhotos(customer.id, PhotoStage.GENERAL, uris)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Top Action Bar
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                    }
                    Text(
                        text = strings.viewProfile,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Row {
                    IconButton(onClick = { showEditForm = true }, modifier = Modifier.testTag("profile_edit_button")) {
                        Icon(Icons.Rounded.Edit, contentDescription = strings.edit)
                    }
                    IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.testTag("profile_delete_button")) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = strings.delete,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }

        // Profile Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ForestDeep,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    JardinAvatar(
                        name = customer.fullName,
                        photoPath = customer.avatarPath,
                        size = 84.dp,
                    )
                    Text(
                        text = customer.fullName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = customer.city,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = customer.serviceType,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                if (!ContactActions.dialPhone(context, customer.phone)) {
                                    onFeedbackError(strings.phoneAppMissing)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ForestDeep),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("profile_call_button"),
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = strings.call, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.call, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val target = customer.whatsapp.ifBlank { customer.phone }
                                if (!ContactActions.openWhatsApp(context, target, strings.whatsappGreeting(customer.firstName))) {
                                    onFeedbackError(strings.whatsappAppMissing)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("profile_whatsapp_button"),
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = strings.whatsapp, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.whatsapp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Info Details Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileDetailRow(strings.phone, customer.phone)
                    ProfileDetailRow(strings.whatsappNumber, customer.whatsapp.ifBlank { customer.phone })
                    ProfileDetailRow(strings.address, customer.address.ifBlank { "—" })
                    ProfileDetailRow(strings.city, customer.city)
                    ProfileDetailRow(strings.dateAdded, DateFormatters.formatDate(customer.createdAt, isArabic))
                    if (customer.notes.isNotBlank()) {
                        ProfileDetailRow(strings.notes, customer.notes)
                    }
                }
            }
        }

        // Garden Photo Gallery
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "${strings.gardenPhotos} (${photos.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                OutlinedButton(
                    onClick = {
                        multiPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addPhoto)
                }
            }
        }

        if (photos.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = strings.noPhotosForCustomer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        } else {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(photos, key = { it.id }) { photo ->
                        Box(
                            modifier = Modifier
                                .size(150.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { previewPhoto = photo },
                        ) {
                            AsyncImage(
                                model = File(photo.filePath),
                                contentDescription = photo.caption.ifBlank { strings.gardenPhotos },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                                StageBadge(photo.stage)
                            }
                        }
                    }
                }
            }
        }

        // Service History
        item {
            Text(
                text = "${strings.serviceHistory} (${interventions.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        if (interventions.isEmpty()) {
            item {
                Text(
                    text = strings.noInterventionsForCustomer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(interventions, key = { "prof_int_${it.id}" }) { item ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Icon(
                            imageVector = if (item.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (item.isCompleted) MaterialTheme.colorScheme.primary else AmberWarm,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.serviceType, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                DateFormatters.formatDate(item.dateMillis, isArabic),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (item.notes.isNotBlank()) {
                                Text(item.notes, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (item.isCompleted) MintSoft else AmberSoft,
                        ) {
                            Text(
                                text = if (item.isCompleted) strings.completed else strings.pending,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.isCompleted) ForestDeep else AmberWarm,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        // Upcoming Appointments for Customer
        if (appointments.isNotEmpty()) {
            item {
                Text(
                    text = "${strings.appointmentsTitle} (${appointments.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            items(appointments, key = { "prof_app_${it.id}" }) { app ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            DateFormatters.formatDateTime(app.dateTimeMillis, isArabic),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        if (app.reminder.isNotBlank()) {
                            Text(
                                "${strings.reminderLabel}: ${app.reminder}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (app.notes.isNotBlank()) {
                            Text(app.notes, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showEditForm) {
        CustomerFormBottomSheet(
            initial = customer,
            onDismiss = { showEditForm = false },
            onSave = { updated, avatarUri, gardenUris ->
                onSaveCustomer(updated, avatarUri, gardenUris, true) { showEditForm = false }
            },
        )
    }

    if (showDeleteConfirm) {
        ConfirmDeleteDialog(
            title = strings.confirmDeleteTitle,
            body = strings.deleteCustomerConfirm,
            onConfirm = {
                showDeleteConfirm = false
                onDeleteCustomer(customer)
            },
            onDismiss = { showDeleteConfirm = false },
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
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun PhotoPreviewDialog(
    photo: GardenPhotoEntity,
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
                        contentDescription = photo.caption.ifBlank { strings.gardenPhotos },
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
