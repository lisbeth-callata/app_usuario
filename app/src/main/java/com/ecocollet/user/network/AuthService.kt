package com.ecocollet.user.network

import com.ecocollet.user.model.AuthResponse
import com.ecocollet.user.model.LoginRequest
import com.ecocollet.user.model.ProfileData
import com.ecocollet.user.model.RegisterResponse
import com.ecocollet.user.model.User
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AuthService {
    @POST("auth/login")
    fun login(@Body loginRequest: LoginRequest): Call<AuthResponse>

    @POST("auth/register")
    fun register(@Body user: User): Call<RegisterResponse>

    @GET("users/{userId}/profile")
    fun getProfile(@Path("userId") userId: Long): Call<ProfileData>

    @GET("users/me/profile")
    fun getMyProfile(): Call<ProfileData>

}
data class PasswordChangeRequest(
    val currentPassword: String,
    val newPassword: String
)

data class PasswordChangeResponse(
    val success: Boolean,
    val message: String
)