package com.example.lifeinpoints.data.remote.api

import com.example.lifeinpoints.data.sync.SyncPushRequestDto
import com.example.lifeinpoints.data.sync.SyncResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface SyncApi {

    @GET("/api/v1/sync")
    suspend fun pull(
        @Header("Authorization") authorization: String,
        @Query("since") since: String? = null
    ): SyncResponseDto

    @POST("/api/v1/sync")
    suspend fun push(
        @Header("Authorization") authorization: String,
        @Body request: SyncPushRequestDto
    )
}