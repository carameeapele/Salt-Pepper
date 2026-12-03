package com.example.saltpepper.data.profile.model

data class MemberProfile(
    val displayName: String?,
    val email: String,
    val memberSince: String,
    val hasPassword: Boolean = false
)
