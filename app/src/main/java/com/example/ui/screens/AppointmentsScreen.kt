package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.util.DateFormatters
import com.example.data.local.AppointmentEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.EmptyStatePanel
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.MintSoft
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaSoft
import com.example.ui.viewmodel.JardinDataState
import java.util.Calendar

@Composable
fun AppointmentsScreen(
    data: JardinDataState,
    openCreateSignal: Int,
    onSaveAppointment: (AppointmentEntity, () -> Unit) -> Unit,
    onToggleDone: (AppointmentEntity) -> Unit,
    onDeleteAppointment: (String) -> Unit,
    onQuickAddCustomer: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val isArabic = LocalAppLanguage.current.isRtl

    var showForm by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<AppointmentEntity?>(null) }
    var itemToDelete by remember { mutableStateOf<AppointmentEntity?>(null) }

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

    val now = System.currentTimeMillis() - 3_600_000L
    val upcoming = remember(data.appointments) {
        data.appointments.filter { !it.isDone && it.dateTimeMillis >= now }.sortedBy { it.dateTimeMillis }
    }
    val past = remember(data.appointments) {
        data.appointments.filter { it.isDone || it.dateTimeMillis < now }.sortedByDescending { it.dateTimeMillis }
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
                        text = strings.appointmentsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.appointmentsSubtitle,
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
                    modifier = Modifier.testTag("add_appointment_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.add)
                }
            }
        }

        if (data.customers.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyAppointmentsTitle,
                    body = strings.emptyCustomersBody,
                    actionLabel = strings.newCustomer,
                    onAction = onQuickAddCustomer,
                )
            }
        } else if (data.appointments.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyAppointmentsTitle,
                    body = strings.emptyAppointmentsBody,
                    actionLabel = strings.newAppointment,
                    onAction = {
                        editingItem = null
                        showForm = true
                    },
                    showIllustration = false,
                )
            }
        } else {
            if (upcoming.isNotEmpty()) {
                item {
                    Text(
                        text = "${strings.upcomingSection} (${upcoming.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(upcoming, key = { it.id }) { app ->
                    AppointmentCard(
                        app = app,
                        customerName = data.customerById(app.customerId)?.fullName ?: "",
                        customerCity = data.customerById(app.customerId)?.city ?: "",
                        isArabic = isArabic,
                        onToggleDone = { onToggleDone(app) },
                        onEdit = { editingItem = app; showForm = true },
                        onDelete = { itemToDelete = app },
                    )
                }
            }
            if (past.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${strings.pastSection} (${past.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(past, key = { it.id }) { app ->
                    AppointmentCard(
                        app = app,
                        customerName = data.customerById(app.customerId)?.fullName ?: "",
                        customerCity = data.customerById(app.customerId)?.city ?: "",
                        isArabic = isArabic,
                        onToggleDone = { onToggleDone(app) },
                        onEdit = { editingItem = app; showForm = true },
                        onDelete = { itemToDelete = app },
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showForm) {
        AppointmentFormSheet(
            data = data,
            initial = editingItem,
            onDismiss = { showForm = false },
            onSave = { entity -> onSaveAppointment(entity) { showForm = false } },
        )
    }

    itemToDelete?.let { target ->
        ConfirmDeleteDialog(
            title = strings.confirmDeleteTitle,
            body = strings.confirmDeleteBody,
            onConfirm = {
                onDeleteAppointment(target.id)
                itemToDelete = null
            },
            onDismiss = { itemToDelete = null },
        )
    }
}

@Composable
private fun AppointmentCard(
    app: AppointmentEntity,
    customerName: String,
    customerCity: String,
    isArabic: Boolean,
    onToggleDone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val (day, month) = DateFormatters.formatDayBadge(app.dateTimeMillis, isArabic)

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (app.isDone) MintSoft else TerracottaSoft,
                    modifier = Modifier.size(54.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = day,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (app.isDone) ForestDeep else Terracotta,
                        )
                        Text(
                            text = month,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (app.isDone) ForestDeep else Terracotta,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${DateFormatters.formatTime(app.dateTimeMillis)} · $customerCity",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (app.reminder.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = app.reminder,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                IconButton(onClick = onToggleDone) {
                    Icon(
                        imageVector = if (app.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = strings.markDone,
                        tint = if (app.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (app.notes.isNotBlank()) {
                Text(app.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = strings.edit)
                }
                IconButton(onClick = onDelete) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppointmentFormSheet(
    data: JardinDataState,
    initial: AppointmentEntity?,
    onDismiss: () -> Unit,
    onSave: (AppointmentEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    val isArabic = LocalAppLanguage.current.isRtl
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val customerLabels = remember(data.customers) { data.customers.map { it.fullName } }

    val initialCal = remember(initial) {
        Calendar.getInstance().apply {
            timeInMillis = initial?.dateTimeMillis ?: (System.currentTimeMillis() + 86_400_000L)
            if (initial == null) {
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
            }
        }
    }

    var selectedCustomerName by remember(initial) {
        mutableStateOf(
            initial?.let { data.customerById(it.customerId)?.fullName }
                ?: customerLabels.firstOrNull().orEmpty()
        )
    }
    var dateMillis by remember(initial) { mutableStateOf(initialCal.timeInMillis) }
    var hour by remember(initial) { mutableIntStateOf(initialCal.get(Calendar.HOUR_OF_DAY)) }
    var minute by remember(initial) { mutableIntStateOf(initialCal.get(Calendar.MINUTE)) }
    var reminder by remember(initial) { mutableStateOf(initial?.reminder ?: strings.reminderOptions.first()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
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
                text = if (initial == null) strings.newAppointment else strings.editAppointment,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            DropdownSelectorField(
                label = strings.selectCustomer,
                value = selectedCustomerName,
                options = customerLabels,
                onSelect = { selectedCustomerName = it; errorMsg = null },
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(DateFormatters.formatDateShort(dateMillis, isArabic))
                }
                OutlinedButton(
                    onClick = { showTimePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("%02d:%02d".format(hour, minute))
                }
            }

            DropdownSelectorField(
                label = strings.reminderLabel,
                value = reminder,
                options = strings.reminderOptions,
                onSelect = { reminder = it },
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.notes) },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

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
                            val combined = Calendar.getInstance().apply {
                                timeInMillis = dateMillis
                                set(Calendar.HOUR_OF_DAY, hour)
                                set(Calendar.MINUTE, minute)
                                set(Calendar.SECOND, 0)
                            }.timeInMillis
                            onSave(
                                (initial ?: AppointmentEntity(
                                    customerId = customer.id,
                                    dateTimeMillis = combined,
                                    reminder = reminder,
                                    notes = notes.trim(),
                                )).copy(
                                    customerId = customer.id,
                                    dateTimeMillis = combined,
                                    reminder = reminder,
                                    notes = notes.trim(),
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("save_appointment_button"),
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

    if (showTimePicker) {
        val timeState = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        hour = timeState.hour
                        minute = timeState.minute
                        showTimePicker = false
                    }
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(strings.cancel) }
            },
            text = { TimePicker(state = timeState) },
        )
    }
}
