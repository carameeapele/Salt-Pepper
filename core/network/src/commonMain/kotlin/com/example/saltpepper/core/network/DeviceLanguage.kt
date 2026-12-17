package com.example.saltpepper.core.network

internal expect fun deviceLanguageCode(): String

// The backend only serves French and English content.
internal fun acceptLanguage(): String = if (deviceLanguageCode().lowercase().startsWith("fr")) "fr" else "en"
