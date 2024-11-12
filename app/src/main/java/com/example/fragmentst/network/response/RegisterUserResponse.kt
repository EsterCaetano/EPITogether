package com.example.fragmentst.network.response

data class RegisterUserResponse(
    val status: String,
    val message: String,
    val user_id: Int? = null // Optional field if the server provides this
)
