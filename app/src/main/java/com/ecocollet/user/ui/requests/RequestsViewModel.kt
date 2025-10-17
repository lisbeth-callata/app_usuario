package com.ecocollet.user.ui.requests

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ecocollet.user.model.CollectionRequest
import com.ecocollet.user.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RequestsViewModel(application: Application) : AndroidViewModel(application) {

    private val _requests = MutableLiveData<List<CollectionRequest>>()
    val requests: LiveData<List<CollectionRequest>> = _requests

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val apiClient = ApiClient(application.applicationContext)

    fun loadRequests(userId: Long) {
        _isLoading.value = true

        val apiService = apiClient.getRequestService()
        apiService.getRequestsByUser(userId).enqueue(object : Callback<List<CollectionRequest>> {
            override fun onResponse(call: Call<List<CollectionRequest>>, response: Response<List<CollectionRequest>>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _requests.value = response.body() ?: emptyList()
                } else {
                    _errorMessage.value = "Error al cargar solicitudes: ${response.code()}"
                }
            }

            override fun onFailure(call: Call<List<CollectionRequest>>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "Error de conexión: ${t.message}"
            }
        })
    }
}