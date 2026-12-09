package com.flibrary.kasirtoko.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("username") val username: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("password") val password: String
)

data class LoginResponse(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: UserSession? = null
)

data class UserSession(
    @SerializedName("userID") val userID: Int? = null,
    @SerializedName("username") val username: String = "",
    @SerializedName("fullname") val fullname: String = "",
    @SerializedName("email") val email: String = "",
    @SerializedName("role") val role: String = "Kasir",
    @SerializedName("mobile_phone") val mobilePhone: String = "",
    @SerializedName("picture") val picture: String = "",
    @SerializedName("token") val token: String = ""
)

data class ApiErrorResponse(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("error") val error: Any? = null
)
