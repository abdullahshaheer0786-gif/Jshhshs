package com.example.domain.hardware

import com.example.domain.model.DeviceProfileInfo

/**
 * Curated manual device catalog for fallback selection or tuning for another phone/tablet.
 */
object DeviceCatalog {
    val presetDevices: List<DeviceProfileInfo> = listOf(
        DeviceProfileInfo(
            id = "samsung_s24_ultra",
            brand = "Samsung",
            model = "Galaxy S24 Ultra",
            ramGb = 12.0,
            widthPx = 1440,
            heightPx = 3120,
            densityDpi = 505,
            refreshRateHz = 120,
            screenDiagonalInches = 6.8,
            performanceTierLabel = "Flagship Tier"
        ),
        DeviceProfileInfo(
            id = "samsung_a54",
            brand = "Samsung",
            model = "Galaxy A54 5G",
            ramGb = 8.0,
            widthPx = 1080,
            heightPx = 2340,
            densityDpi = 403,
            refreshRateHz = 120,
            screenDiagonalInches = 6.4,
            performanceTierLabel = "Performance Tier"
        ),
        DeviceProfileInfo(
            id = "samsung_a15",
            brand = "Samsung",
            model = "Galaxy A15",
            ramGb = 4.0,
            widthPx = 1080,
            heightPx = 2340,
            densityDpi = 396,
            refreshRateHz = 90,
            screenDiagonalInches = 6.5,
            performanceTierLabel = "Entry Tier"
        ),
        DeviceProfileInfo(
            id = "poco_x6_pro",
            brand = "POCO",
            model = "X6 Pro 5G",
            ramGb = 12.0,
            widthPx = 1220,
            heightPx = 2712,
            densityDpi = 446,
            refreshRateHz = 120,
            screenDiagonalInches = 6.7,
            performanceTierLabel = "Flagship Tier"
        ),
        DeviceProfileInfo(
            id = "poco_f6",
            brand = "POCO",
            model = "F6",
            ramGb = 8.0,
            widthPx = 1220,
            heightPx = 2712,
            densityDpi = 446,
            refreshRateHz = 120,
            screenDiagonalInches = 6.7,
            performanceTierLabel = "Performance Tier"
        ),
        DeviceProfileInfo(
            id = "redmi_note_13",
            brand = "Xiaomi",
            model = "Redmi Note 13",
            ramGb = 6.0,
            widthPx = 1080,
            heightPx = 2400,
            densityDpi = 395,
            refreshRateHz = 120,
            screenDiagonalInches = 6.7,
            performanceTierLabel = "Mid-Range Tier"
        ),
        DeviceProfileInfo(
            id = "redmi_12",
            brand = "Xiaomi",
            model = "Redmi 12",
            ramGb = 4.0,
            widthPx = 1080,
            heightPx = 2460,
            densityDpi = 396,
            refreshRateHz = 90,
            screenDiagonalInches = 6.8,
            performanceTierLabel = "Entry Tier"
        ),
        DeviceProfileInfo(
            id = "oneplus_12",
            brand = "OnePlus",
            model = "12",
            ramGb = 16.0,
            widthPx = 1440,
            heightPx = 3168,
            densityDpi = 510,
            refreshRateHz = 120,
            screenDiagonalInches = 6.8,
            performanceTierLabel = "Flagship Tier"
        ),
        DeviceProfileInfo(
            id = "oneplus_nord_ce4",
            brand = "OnePlus",
            model = "Nord CE4",
            ramGb = 8.0,
            widthPx = 1080,
            heightPx = 2412,
            densityDpi = 394,
            refreshRateHz = 120,
            screenDiagonalInches = 6.7,
            performanceTierLabel = "Performance Tier"
        ),
        DeviceProfileInfo(
            id = "iqoo_12",
            brand = "iQOO",
            model = "12 5G",
            ramGb = 12.0,
            widthPx = 1260,
            heightPx = 2800,
            densityDpi = 453,
            refreshRateHz = 144,
            screenDiagonalInches = 6.8,
            performanceTierLabel = "Flagship Tier"
        ),
        DeviceProfileInfo(
            id = "iqoo_neo_9_pro",
            brand = "iQOO",
            model = "Neo 9 Pro",
            ramGb = 8.0,
            widthPx = 1260,
            heightPx = 2800,
            densityDpi = 453,
            refreshRateHz = 144,
            screenDiagonalInches = 6.8,
            performanceTierLabel = "Performance Tier"
        ),
        DeviceProfileInfo(
            id = "realme_gt_6",
            brand = "Realme",
            model = "GT 6",
            ramGb = 12.0,
            widthPx = 1264,
            heightPx = 2780,
            densityDpi = 450,
            refreshRateHz = 120,
            screenDiagonalInches = 6.8,
            performanceTierLabel = "Flagship Tier"
        ),
        DeviceProfileInfo(
            id = "infinix_gt_20_pro",
            brand = "Infinix",
            model = "GT 20 Pro",
            ramGb = 8.0,
            widthPx = 1080,
            heightPx = 2436,
            densityDpi = 393,
            refreshRateHz = 144,
            screenDiagonalInches = 6.8,
            performanceTierLabel = "Performance Tier"
        ),
        DeviceProfileInfo(
            id = "rog_phone_8",
            brand = "ASUS",
            model = "ROG Phone 8",
            ramGb = 16.0,
            widthPx = 1080,
            heightPx = 2400,
            densityDpi = 388,
            refreshRateHz = 165,
            screenDiagonalInches = 6.8,
            performanceTierLabel = "Flagship Tier"
        ),
        DeviceProfileInfo(
            id = "pixel_8a",
            brand = "Google",
            model = "Pixel 8a",
            ramGb = 8.0,
            widthPx = 1080,
            heightPx = 2400,
            densityDpi = 430,
            refreshRateHz = 120,
            screenDiagonalInches = 6.1,
            performanceTierLabel = "Performance Tier"
        ),
        DeviceProfileInfo(
            id = "tecno_pova_6",
            brand = "Tecno",
            model = "Pova 6 Pro",
            ramGb = 8.0,
            widthPx = 1080,
            heightPx = 2436,
            densityDpi = 393,
            refreshRateHz = 120,
            screenDiagonalInches = 6.8,
            performanceTierLabel = "Performance Tier"
        ),
        DeviceProfileInfo(
            id = "generic_budget_4gb",
            brand = "Generic",
            model = "Budget Android (4GB / 60Hz)",
            ramGb = 4.0,
            widthPx = 720,
            heightPx = 1600,
            densityDpi = 269,
            refreshRateHz = 60,
            screenDiagonalInches = 6.5,
            performanceTierLabel = "Entry Tier"
        ),
        DeviceProfileInfo(
            id = "xiaomi_pad_6",
            brand = "Xiaomi",
            model = "Pad 6 (Tablet)",
            ramGb = 8.0,
            widthPx = 1800,
            heightPx = 2880,
            densityDpi = 309,
            refreshRateHz = 144,
            screenDiagonalInches = 11.0,
            performanceTierLabel = "Performance Tier"
        )
    )
}
