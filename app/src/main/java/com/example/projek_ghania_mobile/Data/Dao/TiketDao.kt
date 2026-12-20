package com.example.projek_ghania_mobile.Data.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.projek_ghania_mobile.Data.Entity.TiketEntity

@Dao
interface TiketDao {

    @Insert
    suspend fun insertTiket(tiket: TiketEntity)

    @Insert
    suspend fun insertDaftarTiket(daftarTiket: List<TiketEntity>)

    // Mengambil seluruh tiket milik pengguna
    @Query("""
        SELECT * FROM tickets
        WHERE username = :username
        ORDER BY purchasedAtMillis DESC
    """)
    suspend fun getSemuaTiket(username: String): List<TiketEntity>

    // Mengambil tiket aktif milik pengguna
    @Query("""
        SELECT * FROM tickets
        WHERE username = :username
        AND status = 'ACTIVE'
        ORDER BY purchasedAtMillis DESC
    """)
    suspend fun getTiketAktif(username: String): List<TiketEntity>

    // Mengambil riwayat tiket milik pengguna
    @Query("""
        SELECT * FROM tickets
        WHERE username = :username
        AND status IN ('USED', 'EXPIRED')
        ORDER BY purchasedAtMillis DESC
    """)
    suspend fun getRiwayatTiket(username: String): List<TiketEntity>

    // Mengubah tiket menjadi USED
    @Query("""
        UPDATE tickets
        SET status = 'USED'
        WHERE ticketId = :ticketId
        AND status = 'ACTIVE'
    """)
    suspend fun tandaiTiketDigunakan(ticketId: String): Int

    // Mengubah tiket yang melewati waktu event menjadi EXPIRED
    @Query("""
        UPDATE tickets
        SET status = 'EXPIRED'
        WHERE status = 'ACTIVE'
        AND endDateTimeMillis <= :waktuSekarang
    """)
    suspend fun tandaiTiketKedaluwarsa(waktuSekarang: Long): Int
}
