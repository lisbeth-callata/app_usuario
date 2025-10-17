package com.ecocollet.user.ui.register

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ecocollet.user.model.RegisterResponse
import com.ecocollet.user.model.User
import com.ecocollet.user.network.ApiClient
import com.ecocollet.user.utils.AuthManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    private val apiClient = ApiClient(application.applicationContext)
    private val authManager = AuthManager(application.applicationContext)

    private val _registerResult = MutableLiveData<RegisterResult>()
    val registerResult: LiveData<RegisterResult> = _registerResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun register(user: User) {
        _isLoading.value = true

        val authService = apiClient.getAuthService()

        authService.register(user).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                _isLoading.value = false

                when {
                    response.isSuccessful -> {
                        val registerResponse = response.body()
                        if (registerResponse != null) {
                            _registerResult.value = RegisterResult(
                                success = true,
                                message = "Cuenta creada exitosamente",
                                userId = registerResponse.userId
                            )
                        } else {
                            _registerResult.value = RegisterResult(
                                success = false,
                                message = "Error en la respuesta del servidor"
                            )
                        }
                    }
                    response.code() == 400 -> {
                        _registerResult.value = RegisterResult(
                            success = false,
                            message = "El email o usuario ya está en uso"
                        )
                    }
                    else -> {
                        _registerResult.value = RegisterResult(
                            success = false,
                            message = "Error del servidor: ${response.code()}"
                        )
                    }
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                _isLoading.value = false
                _registerResult.value = RegisterResult(
                    success = false,
                    message = "Error de conexión: ${t.message}"
                )
            }
        })
    }
}

data class RegisterResult(
    val success: Boolean,
    val message: String? = null,
    val userId: Long? = null
)