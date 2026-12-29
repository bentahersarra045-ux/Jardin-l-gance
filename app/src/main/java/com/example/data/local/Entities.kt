package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val firstName: String,
    val lastName: String,
    val phone: String,
    val whatsapp: String,
    val address: String,
    val city: String,
    val serviceType: String,
    val notes: String = "",
    val avatarPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val fullName: String get() = "$firstName $lastName".trim()
}

@Entity(
    tableName = "garden_entries",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("customerId")],
)
data class GardenEntryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val customerId: String,
    val description: String,
    val completedWork: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

object PhotoStage {
    const val BEFORE = "BEFORE"
    const val AFTER = "AFTER"
    const val GENERAL = "GENERAL"
}

@Entity(
    tableName = "garden_photos",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("customerId"), Index("gardenEntryId")],
)
data class GardenPhotoEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val customerId: String,
    val gardenEntryId: String? = null,
    val stage: String = PhotoStage.GENERAL,
    val filePath: String,
    val caption: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "interventions",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("customerId")],
)
data class InterventionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val customerId: String,
    val serviceType: String,
    val dateMillis: Long,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "appointments",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("customerId")],
)
data class AppointmentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val customerId: String,
    val dateTimeMillis: Long,
    val reminder: String = "",
    val notes: String = "",
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

object ActivityType {
    const val CUSTOMER = "CUSTOMER"
    const val INTERVENTION = "INTERVENTION"
    const val INTERVENTION_DONE = "INTERVENTION_DONE"
    const val APPOINTMENT = "APPOINTMENT"
    const val GARDEN = "GARDEN"
    const val BACKUP = "BACKUP"
}

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val type: String,
    val title: String,
    val subtitle: String,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "portfolio_photos")
data class PortfolioPhotoEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val filePath: String,
    val caption: String = "",
    val stage: String = PhotoStage.AFTER,
    val createdAt: Long = System.currentTimeMillis(),
)
