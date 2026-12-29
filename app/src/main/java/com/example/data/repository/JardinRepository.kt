package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.core.i18n.AppLanguage
import com.example.core.util.BackupManager
import com.example.core.util.ParsedBackup
import com.example.core.util.PhotoStorageHelper
import com.example.data.local.ActivityLogEntity
import com.example.data.local.ActivityType
import com.example.data.local.AppointmentEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.GardenEntryEntity
import com.example.data.local.GardenPhotoEntity
import com.example.data.local.InterventionEntity
import com.example.data.local.JardinDao
import com.example.data.local.PhotoStage
import com.example.data.local.PortfolioPhotoEntity
import com.example.data.preferences.OwnerPreferences
import com.example.data.preferences.OwnerSettings
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class JardinRepository(
    private val context: Context,
    private val dao: JardinDao,
    val preferences: OwnerPreferences,
) {
    val customersFlow: Flow<List<CustomerEntity>> = dao.observeCustomers()
    val gardenEntriesFlow: Flow<List<GardenEntryEntity>> = dao.observeGardenEntries()
    val photosFlow: Flow<List<GardenPhotoEntity>> = dao.observeAllPhotos()
    val interventionsFlow: Flow<List<InterventionEntity>> = dao.observeInterventions()
    val appointmentsFlow: Flow<List<AppointmentEntity>> = dao.observeAppointments()
    val activitiesFlow: Flow<List<ActivityLogEntity>> = dao.observeRecentActivities()
    val portfolioPhotosFlow: Flow<List<PortfolioPhotoEntity>> = dao.observePortfolioPhotos()
    val settingsFlow: Flow<OwnerSettings> = preferences.settingsFlow

    suspend fun saveCustomer(
        customer: CustomerEntity,
        newAvatarUri: Uri? = null,
        newGardenPhotoUris: List<Uri> = emptyList(),
        isEdit: Boolean = false,
    ): Result<CustomerEntity> = runCatching {
        var finalAvatarPath = customer.avatarPath
        if (newAvatarUri != null) {
            val saved = PhotoStorageHelper.savePickedPhoto(context, newAvatarUri).getOrThrow()
            if (isEdit && customer.avatarPath != null && customer.avatarPath != saved) {
                PhotoStorageHelper.deleteLocalFile(customer.avatarPath)
            }
            finalAvatarPath = saved
        }
        val toSave = customer.copy(avatarPath = finalAvatarPath)
        dao.upsertCustomer(toSave)

        newGardenPhotoUris.forEach { uri ->
            val path = PhotoStorageHelper.savePickedPhoto(context, uri).getOrThrow()
            dao.upsertPhoto(
                GardenPhotoEntity(
                    customerId = toSave.id,
                    stage = PhotoStage.GENERAL,
                    filePath = path,
                    caption = "",
                )
            )
        }

        dao.insertActivity(
            ActivityLogEntity(
                type = ActivityType.CUSTOMER,
                title = toSave.fullName,
                subtitle = "${toSave.city} · ${toSave.serviceType}",
            )
        )
        toSave
    }

    suspend fun deleteCustomer(customer: CustomerEntity): Result<Unit> = runCatching {
        val photos = dao.getPhotosForCustomer(customer.id)
        PhotoStorageHelper.deleteLocalFile(customer.avatarPath)
        photos.forEach { PhotoStorageHelper.deleteLocalFile(it.filePath) }
        dao.deleteCustomerById(customer.id)
    }

    suspend fun addGardenPhotos(
        customerId: String,
        gardenEntryId: String?,
        stage: String,
        caption: String,
        uris: List<Uri>,
        customerName: String,
    ): Result<Int> = runCatching {
        var savedCount = 0
        uris.forEach { uri ->
            val path = PhotoStorageHelper.savePickedPhoto(context, uri).getOrThrow()
            dao.upsertPhoto(
                GardenPhotoEntity(
                    customerId = customerId,
                    gardenEntryId = gardenEntryId,
                    stage = stage,
                    filePath = path,
                    caption = caption.trim(),
                )
            )
            savedCount++
        }
        if (savedCount > 0) {
            dao.insertActivity(
                ActivityLogEntity(
                    type = ActivityType.GARDEN,
                    title = customerName,
                    subtitle = "$savedCount photo(s) · $stage",
                )
            )
        }
        savedCount
    }

    suspend fun saveGardenEntry(
        entry: GardenEntryEntity,
        customerName: String,
        photoUris: List<Uri>,
        stage: String,
        caption: String,
    ): Result<GardenEntryEntity> = runCatching {
        dao.upsertGardenEntry(entry)
        photoUris.forEach { uri ->
            val path = PhotoStorageHelper.savePickedPhoto(context, uri).getOrThrow()
            dao.upsertPhoto(
                GardenPhotoEntity(
                    customerId = entry.customerId,
                    gardenEntryId = entry.id,
                    stage = stage,
                    filePath = path,
                    caption = caption.trim(),
                )
            )
        }
        dao.insertActivity(
            ActivityLogEntity(
                type = ActivityType.GARDEN,
                title = customerName,
                subtitle = entry.completedWork.ifBlank { entry.description }.take(60),
            )
        )
        entry
    }

    suspend fun deleteGardenEntry(entryId: String): Result<Unit> = runCatching {
        dao.deleteGardenEntryById(entryId)
    }

    suspend fun deletePhoto(photo: GardenPhotoEntity): Result<Unit> = runCatching {
        PhotoStorageHelper.deleteLocalFile(photo.filePath)
        dao.deletePhotoById(photo.id)
    }

    suspend fun addPortfolioPhotos(
        uris: List<Uri>,
        stage: String,
        caption: String,
    ): Result<Int> = runCatching {
        var count = 0
        uris.forEach { uri ->
            val path = PhotoStorageHelper.savePickedPhoto(context, uri).getOrThrow()
            dao.upsertPortfolioPhoto(
                PortfolioPhotoEntity(
                    filePath = path,
                    caption = caption.trim(),
                    stage = stage,
                )
            )
            count++
        }
        if (count > 0) {
            dao.insertActivity(
                ActivityLogEntity(
                    type = ActivityType.GARDEN,
                    title = "Portfolio",
                    subtitle = caption.ifBlank { "$count photo(s) · $stage" },
                )
            )
        }
        count
    }

    suspend fun deletePortfolioPhoto(photo: PortfolioPhotoEntity): Result<Unit> = runCatching {
        PhotoStorageHelper.deleteLocalFile(photo.filePath)
        dao.deletePortfolioPhotoById(photo.id)
    }

    suspend fun downloadSinglePortfolioPhoto(photo: PortfolioPhotoEntity): Result<Unit> =
        PhotoStorageHelper.exportPhotoToGallery(
            context,
            photo.filePath,
            "portfolio_${photo.stage}_${photo.id.take(6)}.jpg",
        )

    suspend fun saveIntervention(
        intervention: InterventionEntity,
        customerName: String,
    ): Result<Unit> = runCatching {
        dao.upsertIntervention(intervention)
        dao.insertActivity(
            ActivityLogEntity(
                type = if (intervention.isCompleted) ActivityType.INTERVENTION_DONE else ActivityType.INTERVENTION,
                title = customerName,
                subtitle = intervention.serviceType,
            )
        )
    }

    suspend fun toggleInterventionStatus(
        intervention: InterventionEntity,
        customerName: String,
    ): Result<Unit> = runCatching {
        val updated = intervention.copy(isCompleted = !intervention.isCompleted)
        dao.updateIntervention(updated)
        dao.insertActivity(
            ActivityLogEntity(
                type = if (updated.isCompleted) ActivityType.INTERVENTION_DONE else ActivityType.INTERVENTION,
                title = customerName,
                subtitle = updated.serviceType,
            )
        )
    }

    suspend fun deleteIntervention(id: String): Result<Unit> = runCatching {
        dao.deleteInterventionById(id)
    }

    suspend fun saveAppointment(
        appointment: AppointmentEntity,
        customerName: String,
    ): Result<Unit> = runCatching {
        dao.upsertAppointment(appointment)
        dao.insertActivity(
            ActivityLogEntity(
                type = ActivityType.APPOINTMENT,
                title = customerName,
                subtitle = appointment.notes.ifBlank { appointment.reminder }.take(60),
            )
        )
    }

    suspend fun toggleAppointmentDone(appointment: AppointmentEntity): Result<Unit> = runCatching {
        dao.updateAppointment(appointment.copy(isDone = !appointment.isDone))
    }

    suspend fun deleteAppointment(id: String): Result<Unit> = runCatching {
        dao.deleteAppointmentById(id)
    }

    suspend fun exportCsv(): Result<String> = runCatching {
        val csv = BackupManager.buildCustomersCsv(dao.getAllCustomers())
        dao.insertActivity(
            ActivityLogEntity(
                type = ActivityType.BACKUP,
                title = "CSV",
                subtitle = "Export clients CSV",
            )
        )
        csv
    }

    suspend fun exportJson(): Result<String> = runCatching {
        val json = BackupManager.buildFullBackupJson(
            customers = dao.getAllCustomers(),
            gardens = dao.getAllGardenEntries(),
            interventions = dao.getAllInterventions(),
            appointments = dao.getAllAppointments(),
        )
        dao.insertActivity(
            ActivityLogEntity(
                type = ActivityType.BACKUP,
                title = "JSON",
                subtitle = "Sauvegarde complète JSON",
            )
        )
        json
    }

    suspend fun restoreFromJson(rawJson: String): Result<Triple<Int, Int, Int>> = runCatching {
        val parsed: ParsedBackup = BackupManager.parseBackupJson(rawJson).getOrThrow()
        val insertedC = dao.insertCustomersIgnore(parsed.customers).count { it != -1L }
        val existingIds = dao.getAllCustomers().map { it.id }.toSet()
        val validGardens = parsed.gardens.filter { it.customerId in existingIds }
        val validInterventions = parsed.interventions.filter { it.customerId in existingIds }
        val validAppointments = parsed.appointments.filter { it.customerId in existingIds }

        dao.insertGardenEntriesIgnore(validGardens)
        val insertedI = dao.insertInterventionsIgnore(validInterventions).count { it != -1L }
        val insertedA = dao.insertAppointmentsIgnore(validAppointments).count { it != -1L }

        dao.insertActivity(
            ActivityLogEntity(
                type = ActivityType.BACKUP,
                title = "JSON Restore",
                subtitle = "+$insertedC / +$insertedI / +$insertedA",
            )
        )
        Triple(insertedC, insertedI, insertedA)
    }

    suspend fun downloadAllPhotosToGallery(): Result<Int> = runCatching {
        var count = 0
        val customers = dao.getAllCustomers()
        val photos = dao.getAllPhotos()
        customers.forEach { c ->
            c.avatarPath?.let { path ->
                if (PhotoStorageHelper.exportPhotoToGallery(context, path, "client_${c.firstName}_${c.id.take(6)}.jpg").isSuccess) {
                    count++
                }
            }
        }
        photos.forEach { p ->
            if (PhotoStorageHelper.exportPhotoToGallery(context, p.filePath, "garden_${p.stage}_${p.id.take(6)}.jpg").isSuccess) {
                count++
            }
        }
        dao.getAllPortfolioPhotos().forEach { p ->
            if (PhotoStorageHelper.exportPhotoToGallery(context, p.filePath, "portfolio_${p.stage}_${p.id.take(6)}.jpg").isSuccess) {
                count++
            }
        }
        count
    }

    suspend fun downloadSinglePhotoToGallery(photo: GardenPhotoEntity): Result<Unit> =
        PhotoStorageHelper.exportPhotoToGallery(context, photo.filePath, "jardin_${photo.stage}_${photo.id.take(6)}.jpg")

    suspend fun loadTunisianExamples(language: AppLanguage): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        val isAr = language == AppLanguage.AR

        val c1 = CustomerEntity(
            id = UUID.randomUUID().toString(),
            firstName = if (isAr) "سليم" else "Selim",
            lastName = if (isAr) "بن علي" else "Ben Ali",
            phone = "+216 98 412 330",
            whatsapp = "+216 98 412 330",
            address = if (isAr) "نهج الياسمين، فيلا 14" else "Rue du Jasmin, Villa 14",
            city = if (isAr) "المرسى" else "La Marsa",
            serviceType = if (isAr) "صيانة شاملة" else "Entretien complet",
            notes = if (isAr) "حديقة بها أشجار زيتون ومسبح" else "Jardin avec oliviers centenaires et piscine",
            createdAt = now - 3 * day,
        )
        val c2 = CustomerEntity(
            id = UUID.randomUUID().toString(),
            firstName = if (isAr) "آمنة" else "Amna",
            lastName = if (isAr) "الطرابلسي" else "Trabelsi",
            phone = "+216 55 789 102",
            whatsapp = "+216 55 789 102",
            address = if (isAr) "إقامة قرطاج، عدد 8" else "Résidence Carthage, n°8",
            city = if (isAr) "قرطاج" else "Carthage",
            serviceType = if (isAr) "تنسيق الحدائق" else "Aménagement paysager",
            notes = if (isAr) "مشروع إعادة تهيئة المدخل والزهور" else "Refonte des massifs de bougainvilliers et allée en pierre",
            createdAt = now - 2 * day,
        )
        val c3 = CustomerEntity(
            id = UUID.randomUUID().toString(),
            firstName = if (isAr) "يوسف" else "Youssef",
            lastName = if (isAr) "المهذبي" else "Mehedhbi",
            phone = "+216 22 604 519",
            whatsapp = "+216 22 604 519",
            address = if (isAr) "طريق الحمامات، الكلم 3" else "Route d'Hammamet, Km 3",
            city = if (isAr) "الحمامات" else "Hammamet",
            serviceType = if (isAr) "شبكات الري" else "Système d'arrosage",
            notes = if (isAr) "صيانة شهرية لنظام الري بالتنقيط" else "Contrôle mensuel du goutte-à-goutte",
            createdAt = now - day,
        )
        listOf(c1, c2, c3).forEach { dao.upsertCustomer(it) }

        dao.upsertGardenEntry(
            GardenEntryEntity(
                customerId = c1.id,
                description = if (isAr) "حديقة متوسطية بمساحة 400 م² تضم أشجار زيتون وعشب طبيعي." else "Jardin méditerranéen de 400 m² avec oliviers et pelouse.",
                completedWork = if (isAr) "قص العشب وتقليم الأسوار الخضراء" else "Tonte du gazon et taille des haies de cyprès",
                createdAt = now - 2 * day,
            )
        )
        dao.upsertIntervention(
            InterventionEntity(
                customerId = c1.id,
                serviceType = if (isAr) "تقليم الأشجار والأسوار" else "Taille d'arbres & haies",
                dateMillis = now - 2 * day,
                notes = if (isAr) "تقليم تشكيل لأربع شجرات زيتون" else "Taille de formation sur 4 oliviers",
                isCompleted = true,
            )
        )
        dao.upsertIntervention(
            InterventionEntity(
                customerId = c2.id,
                serviceType = if (isAr) "غراسة الزهور والنباتات" else "Plantation & fleurs",
                dateMillis = now,
                notes = if (isAr) "غراسة الجهنمية والياسمين التونسي" else "Plantation de jasmins et bougainvilliers",
                isCompleted = false,
            )
        )
        dao.upsertAppointment(
            AppointmentEntity(
                customerId = c3.id,
                dateTimeMillis = now + day + 3_600_000L * 2,
                reminder = if (isAr) "قبل يوم" else "1 jour avant",
                notes = if (isAr) "فحص مضخة الري وتبديل الفلاتر" else "Vérification de la pompe et des goutteurs",
                isDone = false,
            )
        )
        dao.upsertAppointment(
            AppointmentEntity(
                customerId = c1.id,
                dateTimeMillis = now + 3 * day,
                reminder = if (isAr) "في نفس الصباح" else "Le matin même",
                notes = if (isAr) "الزيارة الدورية الأسبوعية" else "Passage d'entretien hebdomadaire",
                isDone = false,
            )
        )
        dao.insertActivity(
            ActivityLogEntity(
                type = ActivityType.CUSTOMER,
                title = if (isAr) "أمثلة تونسية" else "Exemples tunisiens",
                subtitle = "La Marsa · Carthage · Hammamet",
            )
        )
    }
}
