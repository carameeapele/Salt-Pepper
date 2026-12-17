package com.example.saltpepper.core.network

import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

internal actual fun deviceLanguageCode(): String =
    NSLocale.preferredLanguages.firstOrNull() as? String ?: "en"
