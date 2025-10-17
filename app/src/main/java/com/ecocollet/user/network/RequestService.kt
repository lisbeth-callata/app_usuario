package com.ecocollet.user.network

import com.ecocollet.user.model.CollectionRequest
import com.ecocollet.user.model.CreateRequestRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface RequestService {
    @GET("requests/user/{userId}")
    fun getRequestsByUser(@Path("userId") userId: Long): Call<List<CollectionRequest>>

    @POST("requests")
    fun createRequest(
        @Body request: CreateRequestRequest,
        @Query("userId") userId: Long
    ): Call<CollectionRequest>

    @GET("requests/today")
    fun getTodayRequests(): Call<List<CollectionRequest>>
}