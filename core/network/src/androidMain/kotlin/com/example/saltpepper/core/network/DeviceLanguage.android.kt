package com.example.saltpepper.core.network

import java.util.Locale

internal actual fun deviceLanguageCode(): String = Locale.getDefault().language
