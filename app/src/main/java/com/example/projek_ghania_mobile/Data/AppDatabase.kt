package com.example.projek_ghania_mobile.Data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.projek_ghania_mobile.Dao.TenantDao
import com.example.projek_ghania_mobile.Data.Dao.EventDao
import com.example.projek_ghania_mobile.Data.Dao.FavoriteDao
import com.example.projek_ghania_mobile.Data.Dao.TenantRegistrationDao
import com.example.projek_ghania_mobile.Data.Dao.TiketDao
import com.example.projek_ghania_mobile.Data.Entity.EventEntity
import com.example.projek_ghania_mobile.Data.Entity.FavoriteEntity
import com.example.projek_ghania_mobile.Data.Entity.TenantEntity
import com.example.projek_ghania_mobile.Data.Entity.TenantRegistrationEntity
import com.example.projek_ghania_mobile.Data.Entity.TiketEntity

@Database(
    entities = [
        EventEntity::class,
        FavoriteEntity::class,
        TenantEntity::class,
        TenantRegistrationEntity::class,
        TiketEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun eventDao(): EventDao

    abstract fun favoriteDao(): FavoriteDao

    abstract fun tenantDao(): TenantDao

    abstract fun tenantRegistrationDao(): TenantRegistrationDao

    abstract fun tiketDao(): TiketDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Migrasi database versi 6 ke versi 7
        private val MIGRATION_6_7 = object : Migration(6, 7) {

            override fun migrate(db: SupportSQLiteDatabase) {

                // Menambahkan waktu selesai event pada tiket
                db.execSQL(
                    """
                    ALTER TABLE tickets
                    ADD COLUMN endDateTimeMillis INTEGER NOT NULL DEFAULT 0
                    """.trimIndent()
                )

                // Mengisi waktu selesai berdasarkan data event lama
                db.execSQL(
                    """
                    UPDATE tickets
                    SET endDateTimeMillis = COALESCE(
                        (
                            SELECT events.endDateTimeMillis
                            FROM events
                            WHERE events.eventId = tickets.eventId
                        ),
                        tickets.startDateTimeMillis
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "popkraf_database"
                )
                    .addMigrations(MIGRATION_6_7)
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}
