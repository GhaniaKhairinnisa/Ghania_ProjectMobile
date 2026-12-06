package com.example.projek_ghania_mobile.Data.model

import com.google.gson.annotations.SerializedName

data class UserProfile(
    val id: Long? = null,
    val username: String = "",

    @SerializedName("full_name")
    val fullName: String = "",

    val email: String? = null,

    @SerializedName("phone_number")
    val phoneNumber: String? = null,

    @SerializedName("photo_url")
    val photoUrl: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null
)
