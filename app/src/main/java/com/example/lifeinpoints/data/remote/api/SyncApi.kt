package com.example.lifeinpoints.data.remote.api

import com.example.lifeinpoints.data.remote.sync.SyncSnapshotDto
import retrofit2.http.GET
import retrofit2.http.Header

interface SyncApi {
    @GET("/api/v1/sync/snapshot")
    suspend fun getSnapshot(
        @Header("Authorization") authorization: String
    ): SyncSnapshotDto
}
