package com.example.data.model

import com.example.BuildConfig

data class AppSettings(
    val themeAccent: String = "WARM_AMBER",
    val layoutDensity: String = "COMFORT",
    val hapticEnabled: Boolean = true,
    val backgroundSyncMinutes: Int = 15,
    val autoTrimCacheEnabled: Boolean = true,
    val silentTelemetryEnabled: Boolean = true,
    val appVersion: String = "v${BuildConfig.VERSION_NAME}",
    val buildId: String = "build-${BuildConfig.VERSION_CODE}"
)
