package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CustomerEntity::class,
        GardenEntryEntity::class,
        GardenPhotoEntity::class,
        InterventionEntity::class,
        AppointmentEntity::class,
        ActivityLogEntity::class,
        PortfolioPhotoEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class JardinDatabase : RoomDatabase() {
    abstract fun dao(): JardinDao

    companion object {
        @Volatile
        private var INSTANCE: JardinDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `portfolio_photos` (
                        `id` TEXT NOT NULL,
                        `filePath` TEXT NOT NULL,
                        `caption` TEXT NOT NULL,
                        `stage` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): JardinDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JardinDatabase::class.java,
                    "jardin_pro.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
