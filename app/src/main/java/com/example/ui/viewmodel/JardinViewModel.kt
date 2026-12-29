package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.stringsFor
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AppointmentEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.GardenEntryEntity
import com.example.data.local.GardenPhotoEntity
import com.example.data.local.InterventionEntity
import com.example.data.local.PortfolioPhotoEntity
import com.example.data.preferences.OwnerSettings
import com.example.data.repository.JardinRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class JardinRoute {
    DASHBOARD,
    CUSTOMERS,
    CUSTOMER_PROFILE,
    GARDENS,
    INTERVENTIONS,
    APPOINTMENTS,
    BACKUP,
    SETTINGS,
}

data class JardinDataState(
    val customers: List<CustomerEntity> = emptyList(),
    val gardens: List<GardenEntryEntity> = emptyList(),
    val photos: List<GardenPhotoEntity> = emptyList(),
    val interventions: List<InterventionEntity> = emptyList(),
    val appointments: List<AppointmentEntity> = emptyList(),
    val activities: List<ActivityLogEntity> = emptyList(),
    val portfolioPhotos: List<PortfolioPhotoEntity> = emptyList(),
    val settings: OwnerSettings = OwnerSettings(),
    val isReady: Boolean = false,
) {
    val upcomingAppointmentsCount: Int
        get() {
            val now = System.currentTimeMillis() - 3_600_000L
            return appointments.count { !it.isDone && it.dateTimeMillis >= now }
        }

    val pendingInterventionsCount: Int
        get() = interventions.count { !it.isCompleted }

    val totalPhotosCount: Int
        get() = photos.size + portfolioPhotos.size + customers.count { !it.avatarPath.isNullOrBlank() }

    fun customerById(id: String): CustomerEntity? = customers.firstOrNull { it.id == id }
    fun photosForCustomer(id: String): List<GardenPhotoEntity> = photos.filter { it.customerId == id }
    fun gardensForCustomer(id: String): List<GardenEntryEntity> = gardens.filter { it.customerId == id }
    fun interventionsForCustomer(id: String): List<InterventionEntity> = interventions.filter { it.customerId == id }
    fun appointmentsForCustomer(id: String): List<AppointmentEntity> = appointments.filter { it.customerId == id }
}

sealed interface UiMessage {
    data class Success(val text: String) : UiMessage
    data class Error(val text: String) : UiMessage
}

class JardinViewModel(
    private val repository: JardinRepository,
) : ViewModel() {

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _currentRoute = MutableStateFlow(JardinRoute.DASHBOARD)
    val currentRoute: StateFlow<JardinRoute> = _currentRoute.asStateFlow()

    private val _selectedCustomerId = MutableStateFlow<String?>(null)
    val selectedCustomerId: StateFlow<String?> = _selectedCustomerId.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)
    val messages: SharedFlow<UiMessage> = _messages.asSharedFlow()

    // Trigger flags for quick creation dialogs from Dashboard
    private val _openCustomerFormSignal = MutableStateFlow(0)
    val openCustomerFormSignal: StateFlow<Int> = _openCustomerFormSignal.asStateFlow()

    private val _openInterventionFormSignal = MutableStateFlow(0)
    val openInterventionFormSignal: StateFlow<Int> = _openInterventionFormSignal.asStateFlow()

    private val _openAppointmentFormSignal = MutableStateFlow(0)
    val openAppointmentFormSignal: StateFlow<Int> = _openAppointmentFormSignal.asStateFlow()

    private val firstCombine = combine(
        repository.customersFlow,
        repository.gardenEntriesFlow,
        repository.photosFlow,
        repository.interventionsFlow,
    ) { customers, gardens, photos, interventions ->
        listOf(customers, gardens, photos, interventions)
    }

    val dataState: StateFlow<JardinDataState> = combine(
        firstCombine,
        repository.appointmentsFlow,
        repository.activitiesFlow,
        repository.portfolioPhotosFlow,
        repository.settingsFlow,
    ) { tuple, appointments, activities, portfolioPhotos, settings ->
        @Suppress("UNCHECKED_CAST")
        JardinDataState(
            customers = tuple[0] as List<CustomerEntity>,
            gardens = tuple[1] as List<GardenEntryEntity>,
            photos = tuple[2] as List<GardenPhotoEntity>,
            interventions = tuple[3] as List<InterventionEntity>,
            appointments = appointments,
            activities = activities,
            portfolioPhotos = portfolioPhotos,
            settings = settings,
            isReady = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JardinDataState(),
    )

    private val strings get() = stringsFor(dataState.value.settings.language)

    fun navigateTo(route: JardinRoute) {
        _currentRoute.value = route
    }

    fun openCustomerProfile(customerId: String) {
        _selectedCustomerId.value = customerId
        _currentRoute.value = JardinRoute.CUSTOMER_PROFILE
    }

    fun navigateBack() {
        when (_currentRoute.value) {
            JardinRoute.CUSTOMER_PROFILE -> _currentRoute.value = JardinRoute.CUSTOMERS
            JardinRoute.DASHBOARD -> Unit
            else -> _currentRoute.value = JardinRoute.DASHBOARD
        }
    }

    fun quickCreateCustomer() {
        _currentRoute.value = JardinRoute.CUSTOMERS
        _openCustomerFormSignal.value += 1
    }

    fun quickCreateIntervention() {
        _currentRoute.value = JardinRoute.INTERVENTIONS
        _openInterventionFormSignal.value += 1
    }

    fun quickCreateAppointment() {
        _currentRoute.value = JardinRoute.APPOINTMENTS
        _openAppointmentFormSignal.value += 1
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.preferences.setLanguage(language) }
    }

    fun setBusinessName(name: String) {
        viewModelScope.launch {
            repository.preferences.setBusinessName(name)
            _messages.emit(UiMessage.Success(strings.successSaved))
        }
    }

    fun setupOwnerPin(email: String, pin: String, confirmPin: String): String? {
        val allowed = dataState.value.settings.authorizedEmail.trim()
        if (!email.trim().equals(allowed, ignoreCase = true)) {
            return strings.authInvalidEmail
        }
        if (pin.trim().length < 4) return strings.authPinTooShort
        if (pin.trim() != confirmPin.trim()) return strings.authPinMismatch

        viewModelScope.launch {
            repository.preferences.setPin(pin)
            _isUnlocked.value = true
        }
        return null
    }

    fun unlockOwner(email: String, pin: String): String? {
        val settings = dataState.value.settings
        if (!email.trim().equals(settings.authorizedEmail.trim(), ignoreCase = true)) {
            return strings.authInvalidEmail
        }
        if (!repository.preferences.verifyPin(pin, settings)) {
            return strings.authInvalidPin
        }
        _isUnlocked.value = true
        return null
    }

    fun changePin(newPin: String, confirmPin: String): String? {
        if (newPin.trim().length < 4) return strings.authPinTooShort
        if (newPin.trim() != confirmPin.trim()) return strings.authPinMismatch
        viewModelScope.launch {
            repository.preferences.setPin(newPin)
            _messages.emit(UiMessage.Success(strings.pinUpdated))
        }
        return null
    }

    fun lockWorkspace() {
        _isUnlocked.value = false
        _currentRoute.value = JardinRoute.DASHBOARD
    }

    fun saveCustomer(
        customer: CustomerEntity,
        newAvatarUri: Uri?,
        newGardenPhotoUris: List<Uri>,
        isEdit: Boolean,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveCustomer(customer, newAvatarUri, newGardenPhotoUris, isEdit)
                .onSuccess {
                    _messages.emit(UiMessage.Success(strings.successSaved))
                    onDone()
                }
                .onFailure {
                    _messages.emit(UiMessage.Error(strings.errorGeneric))
                }
            _isBusy.value = false
        }
    }

    fun deleteCustomer(customer: CustomerEntity, navigateToList: Boolean = false) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteCustomer(customer)
                .onSuccess {
                    if (navigateToList && _selectedCustomerId.value == customer.id) {
                        _selectedCustomerId.value = null
                        _currentRoute.value = JardinRoute.CUSTOMERS
                    }
                    _messages.emit(UiMessage.Success(strings.successDeleted))
                }
                .onFailure {
                    _messages.emit(UiMessage.Error(strings.errorGeneric))
                }
            _isBusy.value = false
        }
    }

    fun addGardenPhotos(
        customerId: String,
        gardenEntryId: String?,
        stage: String,
        caption: String,
        uris: List<Uri>,
        onDone: () -> Unit = {},
    ) {
        if (uris.isEmpty()) return
        val name = dataState.value.customerById(customerId)?.fullName ?: ""
        viewModelScope.launch {
            _isBusy.value = true
            repository.addGardenPhotos(customerId, gardenEntryId, stage, caption, uris, name)
                .onSuccess {
                    _messages.emit(UiMessage.Success(strings.successSaved))
                    onDone()
                }
                .onFailure {
                    _messages.emit(UiMessage.Error(strings.errorGeneric))
                }
            _isBusy.value = false
        }
    }

    fun saveGardenEntry(
        entry: GardenEntryEntity,
        photoUris: List<Uri>,
        stage: String,
        caption: String,
        onDone: () -> Unit = {},
    ) {
        val name = dataState.value.customerById(entry.customerId)?.fullName ?: ""
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveGardenEntry(entry, name, photoUris, stage, caption)
                .onSuccess {
                    _messages.emit(UiMessage.Success(strings.successSaved))
                    onDone()
                }
                .onFailure {
                    _messages.emit(UiMessage.Error(strings.errorGeneric))
                }
            _isBusy.value = false
        }
    }

    fun deleteGardenEntry(entryId: String) {
        viewModelScope.launch {
            repository.deleteGardenEntry(entryId)
                .onSuccess { _messages.emit(UiMessage.Success(strings.successDeleted)) }
                .onFailure { _messages.emit(UiMessage.Error(strings.errorGeneric)) }
        }
    }

    fun deletePhoto(photo: GardenPhotoEntity) {
        viewModelScope.launch {
            repository.deletePhoto(photo)
                .onSuccess { _messages.emit(UiMessage.Success(strings.successDeleted)) }
                .onFailure { _messages.emit(UiMessage.Error(strings.errorGeneric)) }
        }
    }

    fun addPortfolioPhotos(uris: List<Uri>, stage: String, caption: String, onDone: () -> Unit = {}) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _isBusy.value = true
            repository.addPortfolioPhotos(uris, stage, caption)
                .onSuccess {
                    _messages.emit(UiMessage.Success(strings.successSaved))
                    onDone()
                }
                .onFailure { _messages.emit(UiMessage.Error(strings.errorGeneric)) }
            _isBusy.value = false
        }
    }

    fun deletePortfolioPhoto(photo: PortfolioPhotoEntity) {
        viewModelScope.launch {
            repository.deletePortfolioPhoto(photo)
                .onSuccess { _messages.emit(UiMessage.Success(strings.successDeleted)) }
                .onFailure { _messages.emit(UiMessage.Error(strings.errorGeneric)) }
        }
    }

    fun downloadSinglePortfolioPhoto(photo: PortfolioPhotoEntity) {
        viewModelScope.launch {
            repository.downloadSinglePortfolioPhoto(photo)
                .onSuccess { _messages.emit(UiMessage.Success(strings.photoSavedToDevice)) }
                .onFailure { _messages.emit(UiMessage.Error(strings.photoSaveFailed)) }
        }
    }

    fun notifySuccess(message: String) {
        viewModelScope.launch { _messages.emit(UiMessage.Success(message)) }
    }

    fun saveIntervention(intervention: InterventionEntity, onDone: () -> Unit = {}) {
        val name = dataState.value.customerById(intervention.customerId)?.fullName ?: ""
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveIntervention(intervention, name)
                .onSuccess {
                    _messages.emit(UiMessage.Success(strings.successSaved))
                    onDone()
                }
                .onFailure { _messages.emit(UiMessage.Error(strings.errorGeneric)) }
            _isBusy.value = false
        }
    }

    fun toggleIntervention(intervention: InterventionEntity) {
        val name = dataState.value.customerById(intervention.customerId)?.fullName ?: ""
        viewModelScope.launch {
            repository.toggleInterventionStatus(intervention, name)
                .onFailure { _messages.emit(UiMessage.Error(strings.errorGeneric)) }
        }
    }

    fun deleteIntervention(id: String) {
        viewModelScope.launch {
            repository.deleteIntervention(id)
                .onSuccess { _messages.emit(UiMessage.Success(strings.successDeleted)) }
                .onFailure { _messages.emit(UiMessage.Error(strings.errorGeneric)) }
        }
    }

    fun saveAppointment(appointment: AppointmentEntity, onDone: () -> Unit = {}) {
        val name = dataState.value.customerById(appointment.customerId)?.fullName ?: ""
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveAppointment(appointment, name)
                .onSuccess {
                    _messages.emit(UiMessage.Success(strings.successSaved))
                    onDone()
                }
                .onFailure { _messages.emit(UiMessage.Error(strings.errorGeneric)) }
            _isBusy.value = false
        }
    }

    fun toggleAppointmentDone(appointment: AppointmentEntity) {
        viewModelScope.launch {
            repository.toggleAppointmentDone(appointment)
                .onFailure { _messages.emit(UiMessage.Error(strings.errorGeneric)) }
        }
    }

    fun deleteAppointment(id: String) {
        viewModelScope.launch {
            repository.deleteAppointment(id)
                .onSuccess { _messages.emit(UiMessage.Success(strings.successDeleted)) }
                .onFailure { _messages.emit(UiMessage.Error(strings.errorGeneric)) }
        }
    }

    suspend fun generateCsv(): Result<String> = repository.exportCsv()
    suspend fun generateJson(): Result<String> = repository.exportJson()

    fun notifyExportDone(label: String) {
        viewModelScope.launch { _messages.emit(UiMessage.Success(strings.exportSuccess(label))) }
    }

    fun notifyError(message: String) {
        viewModelScope.launch { _messages.emit(UiMessage.Error(message)) }
    }

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.restoreFromJson(rawJson)
                .onSuccess { (c, i, a) ->
                    _messages.emit(UiMessage.Success(strings.restoreSuccess(c, i, a)))
                }
                .onFailure {
                    _messages.emit(UiMessage.Error(strings.restoreError))
                }
            _isBusy.value = false
        }
    }

    fun downloadAllPhotos() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.downloadAllPhotosToGallery()
                .onSuccess { count ->
                    if (count > 0) {
                        _messages.emit(UiMessage.Success("${strings.photoSavedToDevice} ($count)"))
                    } else {
                        _messages.emit(UiMessage.Error(strings.noPhotosForCustomer))
                    }
                }
                .onFailure { _messages.emit(UiMessage.Error(strings.photoSaveFailed)) }
            _isBusy.value = false
        }
    }

    fun downloadSinglePhoto(photo: GardenPhotoEntity) {
        viewModelScope.launch {
            repository.downloadSinglePhotoToGallery(photo)
                .onSuccess { _messages.emit(UiMessage.Success(strings.photoSavedToDevice)) }
                .onFailure { _messages.emit(UiMessage.Error(strings.photoSaveFailed)) }
        }
    }

    fun loadTunisianExamples() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.loadTunisianExamples(dataState.value.settings.language)
                .onSuccess { _messages.emit(UiMessage.Success(strings.examplesLoaded)) }
                .onFailure { _messages.emit(UiMessage.Error(strings.errorGeneric)) }
            _isBusy.value = false
        }
    }

    class Factory(private val repository: JardinRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return JardinViewModel(repository) as T
        }
    }
}
