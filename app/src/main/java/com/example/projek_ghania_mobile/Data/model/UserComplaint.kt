package com.example.projek_ghania_mobile.Data.model

import com.google.gson.annotations.SerializedName

data class UserComplaint(

    val id: Long? = null,

    val username: String = "",

    val category: String = "",

    val subject: String = "",

    val description: String = "",

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null
)
