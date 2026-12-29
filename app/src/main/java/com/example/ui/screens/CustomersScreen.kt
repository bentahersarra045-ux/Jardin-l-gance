package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.i18n.LocalAppStrings
import com.example.core.util.ContactActions
import com.example.data.local.CustomerEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.JardinAvatar
import com.example.ui.theme.MintSoft
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.JardinDataState

@Composable
fun CustomersScreen(
    data: JardinDataState,
    openCreateSignal: Int,
    onOpenProfile: (String) -> Unit,
    onSaveCustomer: (CustomerEntity, Uri?, List<Uri>, Boolean, () -> Unit) -> Unit,
    onDeleteCustomer: (CustomerEntity) -> Unit,
    onLoadExamples: () -> Unit,
    onFeedbackError: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("") }
    var editingCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var customerToDelete by remember { mutableStateOf<CustomerEntity?>(null) }

    var lastHandledSignal by remember { mutableStateOf(openCreateSignal) }
    LaunchedEffect(openCreateSignal) {
        if (openCreateSignal > lastHandledSignal) {
            lastHandledSignal = openCreateSignal
            editingCustomer = null
            showForm = true
        }
    }

    val availableCities by remember(data.customers) {
        derivedStateOf { data.customers.map { it.city }.filter { it.isNotBlank() }.distinct().sorted() }
    }

    val filteredCustomers by remember(data.customers, searchQuery, selectedCity) {
        derivedStateOf {
            data.customers.filter { c ->
                val matchesCity = selectedCity.isBlank() || c.city.equals(selectedCity, ignoreCase = true)
                val q = searchQuery.trim().lowercase()
                val matchesQuery = q.isBlank() ||
                    c.fullName.lowercase().contains(q) ||
                    c.phone.lowercase().contains(q) ||
                    c.city.lowercase().contains(q) ||
                    c.serviceType.lowercase().contains(q)
                matchesCity && matchesQuery
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Header count + Add button
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Text(
                        text = strings.customersTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.countClients(filteredCustomers.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = {
                        editingCustomer = null
                        showForm = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("add_customer_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.add)
                }
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.customersSearchHint) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = strings.search) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.cancel)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("customer_search_input"),
            )
        }

        // City Filter Chips
        if (availableCities.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCity.isBlank(),
                            onClick = { selectedCity = "" },
                            label = { Text(strings.filterAll) },
                        )
                    }
                    items(availableCities, key = { it }) { city ->
                        FilterChip(
                            selected = selectedCity == city,
                            onClick = { selectedCity = if (selectedCity == city) "" else city },
                            label = { Text(city) },
                        )
                    }
                }
            }
        }

        // Customer List or Empty State
        if (data.customers.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyCustomersTitle,
                    body = strings.emptyCustomersBody,
                    actionLabel = strings.newCustomer,
                    onAction = {
                        editingCustomer = null
                        showForm = true
                    },
                    secondaryLabel = strings.loadExamples,
                    onSecondaryAction = onLoadExamples,
                )
            }
        } else if (filteredCustomers.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.noResults,
                    body = strings.customersSearchHint,
                    showIllustration = false,
                )
            }
        } else {
            items(filteredCustomers, key = { it.id }) { customer ->
                val photoCount = data.photosForCustomer(customer.id).size
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .clickable { onOpenProfile(customer.id) }
                        .testTag("customer_card_${customer.id}"),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            JardinAvatar(
                                name = customer.fullName,
                                photoPath = customer.avatarPath,
                                size = 54.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = customer.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = customer.city,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (photoCount > 0) {
                                        Spacer(Modifier.width(10.dp))
                                        Icon(
                                            Icons.Rounded.PhotoLibrary,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = "$photoCount",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MintSoft,
                                ) {
                                    Text(
                                        text = customer.serviceType,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (!ContactActions.dialPhone(context, customer.phone)) {
                                        onFeedbackError(strings.phoneAppMissing)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f).testTag("customer_call_${customer.id}"),
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = strings.call, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.call, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    val target = customer.whatsapp.ifBlank { customer.phone }
                                    val msg = strings.whatsappGreeting(customer.firstName)
                                    if (!ContactActions.openWhatsApp(context, target, msg)) {
                                        onFeedbackError(strings.whatsappAppMissing)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f).testTag("customer_wa_${customer.id}"),
                            ) {
                                Icon(
                                    Icons.Rounded.Chat,
                                    contentDescription = strings.whatsapp,
                                    tint = WhatsAppGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(strings.whatsapp, color = WhatsAppGreen, maxLines = 1)
                            }
                            IconButton(
                                onClick = {
                                    editingCustomer = customer
                                    showForm = true
                                },
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.edit)
                            }
                            IconButton(
                                onClick = { customerToDelete = customer },
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = strings.delete,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showForm) {
        CustomerFormBottomSheet(
            initial = editingCustomer,
            onDismiss = { showForm = false },
            onSave = { customer, avatarUri, gardenUris ->
                onSaveCustomer(customer, avatarUri, gardenUris, editingCustomer != null) {
                    showForm = false
                }
            },
        )
    }

    customerToDelete?.let { target ->
        ConfirmDeleteDialog(
            title = strings.confirmDeleteTitle,
            body = strings.deleteCustomerConfirm,
            onConfirm = {
                onDeleteCustomer(target)
                customerToDelete = null
            },
            onDismiss = { customerToDelete = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerFormBottomSheet(
    initial: CustomerEntity?,
    onDismiss: () -> Unit,
    onSave: (CustomerEntity, Uri?, List<Uri>) -> Unit,
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var firstName by remember(initial) { mutableStateOf(initial?.firstName ?: "") }
    var lastName by remember(initial) { mutableStateOf(initial?.lastName ?: "") }
    var phone by remember(initial) { mutableStateOf(initial?.phone ?: "") }
    var whatsapp by remember(initial) { mutableStateOf(initial?.whatsapp ?: "") }
    var address by remember(initial) { mutableStateOf(initial?.address ?: "") }
    var city by remember(initial) { mutableStateOf(initial?.city ?: strings.tunisianCities.first()) }
    var serviceType by remember(initial) { mutableStateOf(initial?.serviceType ?: strings.serviceTypes.first()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }
    var pickedAvatarUri by remember { mutableStateOf<Uri?>(null) }
    var pickedGardenUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedAvatarUri = uri
    }

    val gardenPhotosPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        if (uris.isNotEmpty()) pickedGardenUris = pickedGardenUris + uris
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (initial == null) strings.newCustomer else strings.editCustomer,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            // Avatar selector row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                ) {
                    if (pickedAvatarUri != null) {
                        AsyncImage(
                            model = pickedAvatarUri,
                            contentDescription = strings.customerPhoto,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        JardinAvatar(
                            name = "$firstName $lastName",
                            photoPath = initial?.avatarPath,
                            size = 64.dp,
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        avatarPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.customerPhoto)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it; validationError = null },
                    label = { Text(strings.firstName) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("customer_first_name_input"),
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it; validationError = null },
                    label = { Text(strings.lastName) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("customer_last_name_input"),
                )
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; validationError = null },
                label = { Text(strings.phone) },
                placeholder = { Text("+216 XX XXX XXX") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("customer_phone_input"),
            )

            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it },
                label = { Text("${strings.whatsappNumber} (${strings.optional})") },
                placeholder = { Text("+216 XX XXX XXX") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text(strings.address) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            DropdownSelectorField(
                label = strings.city,
                value = city,
                options = strings.tunisianCities,
                onSelect = { city = it; validationError = null },
            )

            DropdownSelectorField(
                label = strings.serviceType,
                value = serviceType,
                options = strings.serviceTypes,
                onSelect = { serviceType = it },
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.notes) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            // Multiple garden photos picker
            OutlinedButton(
                onClick = {
                    gardenPhotosPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (pickedGardenUris.isEmpty()) strings.addMultiplePhotos
                    else "${strings.gardenPhotos} (${pickedGardenUris.size})"
                )
            }

            if (pickedGardenUris.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(pickedGardenUris, key = { it.toString() }) { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = strings.gardenPhotos,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                    }
                }
            }

            validationError?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        when {
                            firstName.trim().isBlank() || lastName.trim().isBlank() -> {
                                validationError = strings.validationRequiredName
                            }
                            phone.trim().length < 6 -> {
                                validationError = strings.validationRequiredPhone
                            }
                            city.trim().isBlank() -> {
                                validationError = strings.validationRequiredCity
                            }
                            else -> {
                                val entity = (initial ?: CustomerEntity(
                                    firstName = firstName.trim(),
                                    lastName = lastName.trim(),
                                    phone = phone.trim(),
                                    whatsapp = whatsapp.trim().ifBlank { phone.trim() },
                                    address = address.trim(),
                                    city = city.trim(),
                                    serviceType = serviceType.trim(),
                                    notes = notes.trim(),
                                )).copy(
                                    firstName = firstName.trim(),
                                    lastName = lastName.trim(),
                                    phone = phone.trim(),
                                    whatsapp = whatsapp.trim().ifBlank { phone.trim() },
                                    address = address.trim(),
                                    city = city.trim(),
                                    serviceType = serviceType.trim(),
                                    notes = notes.trim(),
                                )
                                onSave(entity, pickedAvatarUri, pickedGardenUris)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("save_customer_button"),
                ) {
                    Text(strings.save)
                }
            }
        }
    }
}
