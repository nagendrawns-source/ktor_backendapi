package com.mybackend

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int? = null,
    var name: String,
    var email: String
)

@Serializable
data class ApiResponse(val message: String)
