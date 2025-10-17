package com.ecocollet.user.model

data class User(
    val name: String = "",
    val lastname: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val role: String? = "ROLE_USER"
)