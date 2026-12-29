package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface JardinDao {
    // Customers
    @Query("SELECT * FROM customers ORDER BY createdAt DESC")
    fun observeCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers ORDER BY createdAt DESC")
    suspend fun getAllCustomers(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getCustomerById(id: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomer(customer: CustomerEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCustomersIgnore(customers: List<CustomerEntity>): List<Long>

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteCustomerById(id: String)

    // Garden Entries
    @Query("SELECT * FROM garden_entries ORDER BY createdAt DESC")
    fun observeGardenEntries(): Flow<List<GardenEntryEntity>>

    @Query("SELECT * FROM garden_entries ORDER BY createdAt DESC")
    suspend fun getAllGardenEntries(): List<GardenEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGardenEntry(entry: GardenEntryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGardenEntriesIgnore(entries: List<GardenEntryEntity>): List<Long>

    @Query("DELETE FROM garden_entries WHERE id = :id")
    suspend fun deleteGardenEntryById(id: String)

    // Garden Photos
    @Query("SELECT * FROM garden_photos ORDER BY createdAt DESC")
    fun observeAllPhotos(): Flow<List<GardenPhotoEntity>>

    @Query("SELECT * FROM garden_photos WHERE customerId = :customerId ORDER BY createdAt DESC")
    suspend fun getPhotosForCustomer(customerId: String): List<GardenPhotoEntity>

    @Query("SELECT * FROM garden_photos ORDER BY createdAt DESC")
    suspend fun getAllPhotos(): List<GardenPhotoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPhoto(photo: GardenPhotoEntity)

    @Query("DELETE FROM garden_photos WHERE id = :id")
    suspend fun deletePhotoById(id: String)

    // Interventions
    @Query("SELECT * FROM interventions ORDER BY dateMillis DESC")
    fun observeInterventions(): Flow<List<InterventionEntity>>

    @Query("SELECT * FROM interventions ORDER BY dateMillis DESC")
    suspend fun getAllInterventions(): List<InterventionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIntervention(intervention: InterventionEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertInterventionsIgnore(interventions: List<InterventionEntity>): List<Long>

    @Update
    suspend fun updateIntervention(intervention: InterventionEntity)

    @Query("DELETE FROM interventions WHERE id = :id")
    suspend fun deleteInterventionById(id: String)

    // Appointments
    @Query("SELECT * FROM appointments ORDER BY dateTimeMillis ASC")
    fun observeAppointments(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments ORDER BY dateTimeMillis ASC")
    suspend fun getAllAppointments(): List<AppointmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppointment(appointment: AppointmentEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAppointmentsIgnore(appointments: List<AppointmentEntity>): List<Long>

    @Update
    suspend fun updateAppointment(appointment: AppointmentEntity)

    @Query("DELETE FROM appointments WHERE id = :id")
    suspend fun deleteAppointmentById(id: String)

    // Activity Logs
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 20")
    fun observeRecentActivities(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(log: ActivityLogEntity)

    // Owner Portfolio Work Photos (standalone, offline)
    @Query("SELECT * FROM portfolio_photos ORDER BY createdAt DESC")
    fun observePortfolioPhotos(): Flow<List<PortfolioPhotoEntity>>

    @Query("SELECT * FROM portfolio_photos ORDER BY createdAt DESC")
    suspend fun getAllPortfolioPhotos(): List<PortfolioPhotoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPortfolioPhoto(photo: PortfolioPhotoEntity)

    @Query("DELETE FROM portfolio_photos WHERE id = :id")
    suspend fun deletePortfolioPhotoById(id: String)
}
