package com.example.projek_ghania_mobile.Data.model

import com.google.gson.annotations.SerializedName

data class UserPrivacySettings(
    val id: Long? = null,
    val username: String = "",

    @SerializedName("show_profile")
    val showProfile: Boolean = true,

    @SerializedName("show_email")
    val showEmail: Boolean = false,

    @SerializedName("show_phone_number")
    val showPhoneNumber: Boolean = false,

    @SerializedName("allow_notifications")
    val allowNotifications: Boolean = true,

    @SerializedName("updated_at")
    val updatedAt: String? = null
)
