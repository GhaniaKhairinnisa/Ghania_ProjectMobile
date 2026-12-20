package com.example.projek_ghania_mobile.Data.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "tickets")
data class TiketEntity(

    @PrimaryKey
    val ticketId: String,

    val eventId: Int,

    val eventName: String,

    val startDateTimeMillis: Long,

    @ColumnInfo(defaultValue = "0")
    val endDateTimeMillis: Long = 0L,

    val location: String,

    val ticketType: String,

    val ticketPrice: Int,

    val paymentMethod: String,

    val purchasedAtMillis: Long,

    val status: String = "ACTIVE",

    @ColumnInfo(defaultValue = "''")
    val username: String
)
