package com.example.projek_ghania_mobile.Data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.projek_ghania_mobile.Data.Dao.EventDao
import com.example.projek_ghania_mobile.Data.Dao.FavoriteDao
import com.example.projek_ghania_mobile.Data.Dao.TiketDao
import com.example.projek_ghania_mobile.Data.Entity.EventEntity
import com.example.projek_ghania_mobile.Data.Entity.FavoriteEntity
import com.example.projek_ghania_mobile.Data.Entity.TiketEntity

@Database(
    entities = [
        EventEntity::class,
        FavoriteEntity::class,
        TiketEntity::class
    ],
    version = 9,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun eventDao(): EventDao

    abstract fun favoriteDao(): FavoriteDao

    abstract fun tiketDao(): TiketDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {

                // Menambahkan kolom username
                db.execSQL("""
                    ALTER TABLE tickets
                    ADD COLUMN username TEXT NOT NULL DEFAULT ''
                """)

                // Menghapus seluruh transaksi tiket lama
                db.execSQL("DELETE FROM tickets")
            }
        }

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "popkraf_database"
                )
                    .addMigrations(MIGRATION_8_9)
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}
