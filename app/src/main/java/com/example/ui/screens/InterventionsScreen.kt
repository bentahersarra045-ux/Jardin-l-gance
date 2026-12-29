package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.util.DateFormatters
import com.example.data.local.InterventionEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.EmptyStatePanel
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.MintSoft
import com.example.ui.viewmodel.JardinDataState

@Composable
fun InterventionsScreen(
    data: JardinDataState,
    openCreateSignal: Int,
    onSaveIntervention: (InterventionEntity, () -> Unit) -> Unit,
    onToggleIntervention: (InterventionEntity) -> Unit,
    onDeleteIntervention: (String) -> Unit,
    onQuickAddCustomer: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val isArabic = LocalAppLanguage.current.isRtl

    var statusFilter by remember { mutableStateOf("ALL") } // ALL, PENDING, COMPLETED
    var showForm by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<InterventionEntity?>(null) }
    var itemToDelete by remember { mutableStateOf<InterventionEntity?>(null) }

    var lastSignal by remember { mutableStateOf(openCreateSignal) }
    LaunchedEffect(openCreateSignal) {
        if (openCreateSignal > lastSignal) {
            lastSignal = openCreateSignal
            if (data.customers.isNotEmpty()) {
                editingItem = null
                showForm = true
            }
        }
    }

    val filtered = remember(data.interventions, statusFilter) {
        when (statusFilter) {
            "PENDING" -> data.interventions.filter { !it.isCompleted }
            "COMPLETED" -> data.interventions.filter { it.isCompleted }
            else -> data.interventions
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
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
                        text = strings.interventionsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.interventionsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = {
                        editingItem = null
                        showForm = true
                    },
                    enabled = data.customers.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("add_intervention_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.add)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = statusFilter == "ALL",
                        onClick = { statusFilter = "ALL" },
                        label = { Text(strings.filterAll) },
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == "PENDING",
                        onClick = { statusFilter = "PENDING" },
                        label = { Text(strings.filterPending) },
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == "COMPLETED",
                        onClick = { statusFilter = "COMPLETED" },
                        label = { Text(strings.filterCompleted) },
                    )
                }
            }
        }

        if (data.customers.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyInterventionsTitle,
                    body = strings.emptyCustomersBody,
                    actionLabel = strings.newCustomer,
                    onAction = onQuickAddCustomer,
                )
            }
        } else if (filtered.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyInterventionsTitle,
                    body = strings.emptyInterventionsBody,
                    actionLabel = strings.newIntervention,
                    onAction = {
                        editingItem = null
                        showForm = true
                    },
                    showIllustration = false,
                )
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val customer = data.customerById(item.customerId)
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            IconButton(
                                onClick = { onToggleIntervention(item) },
                                modifier = Modifier.testTag("toggle_intervention_${item.id}"),
                            ) {
                                Icon(
                                    imageVector = if (item.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (item.isCompleted) strings.markPending else strings.markCompleted,
                                    tint = if (item.isCompleted) MaterialTheme.colorScheme.primary else AmberWarm,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.serviceType,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${customer?.fullName ?: ""} · ${DateFormatters.formatDate(item.dateMillis, isArabic)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (item.isCompleted) MintSoft else AmberSoft,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onToggleIntervention(item) },
                            ) {
                                Text(
                                    text = if (item.isCompleted) strings.completed else strings.pending,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.isCompleted) ForestDeep else AmberWarm,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }

                        if (item.notes.isNotBlank()) {
                            Text(
                                text = item.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 12.dp),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            IconButton(
                                onClick = {
                                    editingItem = item
                                    showForm = true
                                },
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.edit)
                            }
                            IconButton(onClick = { itemToDelete = item }) {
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
        InterventionFormSheet(
            data = data,
            initial = editingItem,
            onDismiss = { showForm = false },
            onSave = { entity ->
                onSaveIntervention(entity) { showForm = false }
            },
        )
    }

    itemToDelete?.let { target ->
        ConfirmDeleteDialog(
            title = strings.confirmDeleteTitle,
            body = strings.confirmDeleteBody,
            onConfirm = {
                onDeleteIntervention(target.id)
                itemToDelete = null
            },
            onDismiss = { itemToDelete = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InterventionFormSheet(
    data: JardinDataState,
    initial: InterventionEntity?,
    onDismiss: () -> Unit,
    onSave: (InterventionEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    val isArabic = LocalAppLanguage.current.isRtl
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val customerLabels = remember(data.customers) { data.customers.map { it.fullName } }

    var selectedCustomerName by remember(initial) {
        mutableStateOf(
            initial?.let { data.customerById(it.customerId)?.fullName }
                ?: customerLabels.firstOrNull().orEmpty()
        )
    }
    var serviceType by remember(initial) { mutableStateOf(initial?.serviceType ?: strings.serviceTypes.first()) }
    var dateMillis by remember(initial) { mutableStateOf(initial?.dateMillis ?: System.currentTimeMillis()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }
    var isCompleted by remember(initial) { mutableStateOf(initial?.isCompleted ?: false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
                text = if (initial == null) strings.newIntervention else strings.editIntervention,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            DropdownSelectorField(
                label = strings.selectCustomer,
                value = selectedCustomerName,
                options = customerLabels,
                onSelect = { selectedCustomerName = it; errorMsg = null },
            )

            DropdownSelectorField(
                label = strings.serviceType,
                value = serviceType,
                options = strings.serviceTypes,
                onSelect = { serviceType = it },
            )

            OutlinedButton(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("${strings.dateLabel}: ${DateFormatters.formatDate(dateMillis, isArabic)}")
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.notes) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            ) {
                Text(
                    text = if (isCompleted) strings.completed else strings.pending,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Switch(
                    checked = isCompleted,
                    onCheckedChange = { isCompleted = it },
                )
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
                                (initial ?: InterventionEntity(
                                    customerId = customer.id,
                                    serviceType = serviceType.trim(),
                                    dateMillis = dateMillis,
                                    notes = notes.trim(),
                                    isCompleted = isCompleted,
                                )).copy(
                                    customerId = customer.id,
                                    serviceType = serviceType.trim(),
                                    dateMillis = dateMillis,
                                    notes = notes.trim(),
                                    isCompleted = isCompleted,
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("save_intervention_button"),
                ) {
                    Text(strings.save)
                }
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { dateMillis = it }
                        showDatePicker = false
                    }
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
            },
        ) {
            DatePicker(state = state)
        }
    }
}
