package com.example.model

import androidx.compose.ui.graphics.Color

enum class RomBrand(
    val displayName: String,
    val osName: String,
    val defaultVersion: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val bootTagline: String,
) {
    XIAOMI(
        displayName = "Xiaomi / Redmi / POCO",
        osName = "HyperOS",
        defaultVersion = "HyperOS 2.0 • Android 15",
        primaryColor = Color(0xFFFF6900),
        secondaryColor = Color(0xFF007DFF),
        bootTagline = "Powered by Xiaomi HyperOS (Profile VM)",
    ),
    OPPO(
        displayName = "OPPO / OnePlus / Realme",
        osName = "ColorOS",
        defaultVersion = "ColorOS 15 • Android 15",
        primaryColor = Color(0xFF00A870),
        secondaryColor = Color(0xFF14B8A6),
        bootTagline = "Smart & Smooth ColorOS (Profile VM)",
    ),
    SAMSUNG(
        displayName = "Samsung Galaxy",
        osName = "One UI",
        defaultVersion = "One UI 7 • Android 15",
        primaryColor = Color(0xFF2563EB),
        secondaryColor = Color(0xFF60A5FA),
        bootTagline = "Samsung One UI (Profile VM)",
    ),
    PIXEL(
        displayName = "Google Pixel",
        osName = "Pixel AOSP",
        defaultVersion = "Android 15 QPR",
        primaryColor = Color(0xFF8B5CF6),
        secondaryColor = Color(0xFF4285F4),
        bootTagline = "Google Pixel Experience (Profile VM)",
    ),
    CUSTOM(
        displayName = "Custom GSI / ROM",
        osName = "Generic System",
        defaultVersion = "Treble GSI ARM64",
        primaryColor = Color(0xFFD97745),
        secondaryColor = Color(0xFFF59E0B),
        bootTagline = "Generic ARM64 Environment",
    ),
}

data class VmInstance(
    val id: String,
    val name: String,
    val brand: RomBrand,
    val androidVersion: String,
    val ramGb: Int,
    val storageGb: Int,
    val romFileName: String,
    val romSizeText: String,
    val romHashPreview: String,
    val romFormat: String,
    val compatibilityNote: String,
    val darkMode: Boolean,
    val notes: String,
    val createdAt: String,
)

data class RomInspection(
    val fileName: String,
    val sizeBytes: Long,
    val sizeFormatted: String,
    val sha256Prefix: String,
    val detectedBrand: RomBrand,
    val detectedFormat: String,
    val detectedVersion: String,
    val entryCountScanned: Int,
    val keyMarkers: List<String>,
    val isStockVendorRom: Boolean,
    val compatibilitySummary: String,
)

data class HostCapabilities(
    val manufacturer: String,
    val model: String,
    val androidRelease: String,
    val sdkInt: Int,
    val abis: String,
    val totalRamGb: Double,
    val freeRamGb: Double,
    val totalStorageGb: Double,
    val freeStorageGb: Double,
    val kvmExists: Boolean,
    val kvmReadable: Boolean,
    val avfSupported: Boolean,
    val rootBinaryFound: Boolean,
    val termuxInstalled: Boolean,
    val shizukuInstalled: Boolean,
)

enum class VirtualSubScreen {
    HOME,
    SETTINGS,
    NOTES,
    ROM_INFO,
}
