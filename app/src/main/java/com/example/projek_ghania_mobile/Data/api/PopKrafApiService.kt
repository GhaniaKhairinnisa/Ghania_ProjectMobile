package com.example.projek_ghania_mobile.Data.api

import com.example.projek_ghania_mobile.Data.model.UserComplaint
import com.example.projek_ghania_mobile.Data.model.UserProfile
import com.example.projek_ghania_mobile.Data.model.UserPrivacySettings

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface PopKrafApiService {

    @GET("user_profiles")
    suspend fun getUserProfile(
        @Header("apikey") apiKey: String,
        @Header("Accept-Profile") schema: String = "popkraf",
        @Query("username") username: String
    ): Response<List<UserProfile>>

    @POST("user_profiles")
    suspend fun insertUserProfile(
        @Header("apikey") apiKey: String,
        @Header("Content-Profile") schema: String = "popkraf",
        @Header("Prefer") prefer: String = "return=representation",
        @Body profile: UserProfile
    ): Response<List<UserProfile>>

    @PATCH("user_profiles")
    suspend fun updateUserProfile(
        @Header("apikey") apiKey: String,
        @Header("Content-Profile") schema: String = "popkraf",
        @Header("Prefer") prefer: String = "return=representation",
        @Query("username") username: String,
        @Body profile: UserProfile
    ): Response<List<UserProfile>>

    @DELETE("user_profiles")
    suspend fun deleteUserProfile(
        @Header("apikey") apiKey: String,
        @Header("Content-Profile") schema: String = "popkraf",
        @Header("Prefer") prefer: String = "return=representation",
        @Query("username") username: String
    ): Response<List<UserProfile>>

    @GET("user_privacy_settings")
    suspend fun getPrivacySettings(
        @Header("apikey") apiKey: String,
        @Header("Accept-Profile") schema: String = "popkraf",
        @Query("username") username: String
    ): Response<List<UserPrivacySettings>>

    @POST("user_privacy_settings")
    suspend fun insertPrivacySettings(
        @Header("apikey") apiKey: String,
        @Header("Content-Profile") schema: String = "popkraf",
        @Header("Prefer") prefer: String = "return=representation",
        @Body settings: UserPrivacySettings
    ): Response<List<UserPrivacySettings>>

    @PATCH("user_privacy_settings")
    suspend fun updatePrivacySettings(
        @Header("apikey") apiKey: String,
        @Header("Content-Profile") schema: String = "popkraf",
        @Header("Prefer") prefer: String = "return=representation",
        @Query("username") username: String,
        @Body settings: UserPrivacySettings
    ): Response<List<UserPrivacySettings>>

    @DELETE("user_privacy_settings")
    suspend fun deletePrivacySettings(
        @Header("apikey") apiKey: String,
        @Header("Content-Profile") schema: String = "popkraf",
        @Header("Prefer") prefer: String = "return=representation",
        @Query("username") username: String
    ): Response<List<UserPrivacySettings>>

    @GET("user_complaints")
    suspend fun getUserComplaints(
        @Header("apikey") apiKey: String,
        @Header("Accept-Profile") schema: String = "popkraf",
        @Query("username") username: String
    ): Response<List<UserComplaint>>

    @POST("user_complaints")
    suspend fun insertUserComplaint(
        @Header("apikey") apiKey: String,
        @Header("Content-Profile") schema: String = "popkraf",
        @Header("Prefer") prefer: String = "return=representation",
        @Body complaint: UserComplaint
    ): Response<List<UserComplaint>>

    @PATCH("user_complaints")
    suspend fun updateUserComplaint(
        @Header("apikey") apiKey: String,
        @Header("Content-Profile") schema: String = "popkraf",
        @Header("Prefer") prefer: String = "return=representation",
        @Query("id") id: String,
        @Query("username") username: String,
        @Body complaint: UserComplaint
    ): Response<List<UserComplaint>>

    @DELETE("user_complaints")
    suspend fun deleteUserComplaint(
        @Header("apikey") apiKey: String,
        @Header("Content-Profile") schema: String = "popkraf",
        @Header("Prefer") prefer: String = "return=representation",
        @Query("id") id: String,
        @Query("username") username: String
    ): Response<List<UserComplaint>>

}
