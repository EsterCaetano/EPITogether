package com.example.fragmentst.network.response

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val userId: Int,
    val username: String,
    val userType: String
)
