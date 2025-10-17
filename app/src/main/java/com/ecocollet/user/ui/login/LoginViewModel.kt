package com.ecocollet.user.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ecocollet.user.model.AuthResponse
import com.ecocollet.user.model.LoginRequest
import com.ecocollet.user.network.ApiClient
import com.ecocollet.user.utils.AuthManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val authManager = AuthManager(application.applicationContext)
    private val apiClient = ApiClient(application.applicationContext)

    private val _loginResult = MutableLiveData<LoginResult>()
    val loginResult: LiveData<LoginResult> = _loginResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun login(username: String, password: String) {
        _isLoading.value = true

        val loginRequest = LoginRequest(username, password)
        val authService = apiClient.getAuthService()

        authService.login(loginRequest).enqueue(object : Callback<AuthResponse> {
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                _isLoading.value = false

                when {
                    response.isSuccessful -> {
                        val authResponse = response.body()
                        if (authResponse != null) {
                            saveAuthData(authResponse)
                            _loginResult.value = LoginResult(
                                success = true,
                                message = "Login exitoso"
                            )
                        } else {
                            _loginResult.value = LoginResult(
                                success = false,
                                message = "Error en la respuesta del servidor"
                            )
                        }
                    }
                    response.code() == 401 -> {
                        _loginResult.value = LoginResult(
                            success = false,
                            message = "Credenciales incorrectas"
                        )
                    }
                    else -> {
                        _loginResult.value = LoginResult(
                            success = false,
                            message = "Error del servidor: ${response.code()}"
                        )
                    }
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                _isLoading.value = false
                _loginResult.value = LoginResult(
                    success = false,
                    message = "Error de conexión: ${t.message}"
                )
            }
        })
    }

    private fun saveAuthData(authResponse: AuthResponse) {
        authManager.saveAuthData(
            token = authResponse.token,
            userId = authResponse.userId,
            email = authResponse.email,
            name = authResponse.name,
            username = authResponse.username,
            phone = authResponse.phone,
            lastname = authResponse.lastname,
            role = authResponse.role
        )
    }
}

data class LoginResult(
    val success: Boolean,
    val message: String? = null
)