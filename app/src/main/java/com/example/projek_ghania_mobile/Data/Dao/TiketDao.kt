package com.example.projek_ghania_mobile.Data.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.projek_ghania_mobile.Data.Entity.TiketEntity

@Dao
interface TiketDao {

    // Menyimpan satu tiket
    @Insert
    suspend fun insertTiket(tiket: TiketEntity)

    // Menyimpan beberapa tiket sekaligus
    @Insert
    suspend fun insertDaftarTiket(daftarTiket: List<TiketEntity>)

    // Mengambil seluruh tiket
    @Query("SELECT * FROM tickets ORDER BY purchasedAtMillis DESC")
    suspend fun getSemuaTiket(): List<TiketEntity>

    // Mengambil tiket yang masih aktif
    @Query("""
        SELECT * FROM tickets
        WHERE status = 'ACTIVE'
        ORDER BY purchasedAtMillis DESC
    """)
    suspend fun getTiketAktif(): List<TiketEntity>

    // Mengambil tiket yang sudah digunakan atau kedaluwarsa
    @Query("""
        SELECT * FROM tickets
        WHERE status IN ('USED', 'EXPIRED')
        ORDER BY purchasedAtMillis DESC
    """)
    suspend fun getRiwayatTiket(): List<TiketEntity>

    // Mengubah tiket aktif menjadi USED
    @Query("""
        UPDATE tickets
        SET status = 'USED'
        WHERE ticketId = :ticketId
        AND status = 'ACTIVE'
    """)
    suspend fun tandaiTiketDigunakan(ticketId: String): Int

    // Mengubah tiket aktif yang melewati waktu selesai event menjadi EXPIRED
    @Query("""
        UPDATE tickets
        SET status = 'EXPIRED'
        WHERE status = 'ACTIVE'
        AND endDateTimeMillis <= :waktuSekarang
    """)
    suspend fun tandaiTiketKedaluwarsa(waktuSekarang: Long): Int
}
