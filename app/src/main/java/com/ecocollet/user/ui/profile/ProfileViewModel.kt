package com.ecocollet.user.ui.profile

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ecocollet.user.model.ProfileData
import com.ecocollet.user.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val _profileData = MutableLiveData<ProfileData>()
    val profileData: LiveData<ProfileData> = _profileData

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val apiClient = ApiClient(application.applicationContext)

    fun loadProfile(userId: Long) {
        _isLoading.value = true
        Log.d("ProfileViewModel", "Loading profile for user ID: $userId")

        val apiService = apiClient.getAuthService()

        apiService.getProfile(userId).enqueue(object : Callback<ProfileData> {
            override fun onResponse(call: Call<ProfileData>, response: Response<ProfileData>) {
                _isLoading.value = false
                Log.d("ProfileViewModel", "API Response code: ${response.code()}")

                if (response.isSuccessful) {
                    val profile = response.body()
                    if (profile != null) {
                        Log.d("ProfileViewModel", "Profile data received: $profile")
                        _profileData.value = profile
                    } else {
                        Log.e("ProfileViewModel", "Profile data is null")
                        _errorMessage.value = "Datos de perfil no disponibles"
                    }
                } else {
                    val errorMsg = "Error al cargar perfil: ${response.code()}"
                    Log.e("ProfileViewModel", errorMsg)
                    _errorMessage.value = errorMsg

                    // Intentar con el endpoint alternativo
                    tryAlternativeEndpoint()
                }
            }

            override fun onFailure(call: Call<ProfileData>, t: Throwable) {
                _isLoading.value = false
                val errorMsg = "Error de conexión: ${t.message}"
                Log.e("ProfileViewModel", errorMsg, t)
                _errorMessage.value = errorMsg
            }
        })
    }

    private fun tryAlternativeEndpoint() {
        Log.d("ProfileViewModel", "Trying alternative endpoint: users/me/profile")

        val apiService = apiClient.getAuthService()
        apiService.getMyProfile().enqueue(object : Callback<ProfileData> {
            override fun onResponse(call: Call<ProfileData>, response: Response<ProfileData>) {
                if (response.isSuccessful) {
                    val profile = response.body()
                    if (profile != null) {
                        Log.d("ProfileViewModel", "Profile data received from alternative endpoint: $profile")
                        _profileData.value = profile
                    } else {
                        _errorMessage.value = "No se pudo cargar el perfil"
                    }
                } else {
                    _errorMessage.value = "Error: ${response.code()}"
                }
            }

            override fun onFailure(call: Call<ProfileData>, t: Throwable) {
                _errorMessage.value = "Error de conexión: ${t.message}"
            }
        })
    }
}