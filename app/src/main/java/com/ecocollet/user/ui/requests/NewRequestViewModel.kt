package com.ecocollet.user.ui.requests

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ecocollet.user.model.CollectionRequest
import com.ecocollet.user.model.CreateRequestRequest
import com.ecocollet.user.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NewRequestViewModel(application: Application) : AndroidViewModel(application) {

    private val apiClient = ApiClient(application.applicationContext)

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _successMessage = MutableLiveData<String>()
    val successMessage: LiveData<String> = _successMessage

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun createRequest(
        material: String,
        description: String,
        latitude: Double?,
        longitude: Double?,
        address: String?,
        district: String?,      // NUEVO PARÁMETRO
        province: String?,      // NUEVO PARÁMETRO
        region: String?,        // NUEVO PARÁMETRO
        addressUser: String?,   // NUEVO PARÁMETRO
        reference: String?,     // NUEVO PARÁMETRO
        userId: Long
    ) {
        _isLoading.value = true

        val request = CreateRequestRequest(
            material = material,
            description = description,
            latitude = latitude,
            longitude = longitude,
            address = address,
            district = district,      // NUEVO
            province = province,      // NUEVO
            region = region,          // NUEVO
            addressUser = addressUser, // NUEVO
            reference = reference      // NUEVO
        )

        val apiService = apiClient.getRequestService()
        apiService.createRequest(request, userId).enqueue(object : Callback<CollectionRequest> {
            override fun onResponse(call: Call<CollectionRequest>, response: Response<CollectionRequest>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _successMessage.value = "Solicitud creada exitosamente"
                } else {
                    _errorMessage.value = "Error al crear solicitud: ${response.code()}"
                }
            }

            override fun onFailure(call: Call<CollectionRequest>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "Error de conexión: ${t.message}"
            }
        })
    }
}