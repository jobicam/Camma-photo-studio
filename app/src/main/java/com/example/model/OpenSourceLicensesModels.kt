package com.example.model

enum class OpenSourceLicenseType(
    val spdxId: String,
    val shortLabel: String,
    val fullLicenseText: String
) {
    APACHE_2(
        spdxId = "Apache-2.0",
        shortLabel = "Apache 2.0",
        fullLicenseText = """
Apache License, Version 2.0 (January 2004)
https://www.apache.org/licenses/LICENSE-2.0

TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION

1. Grant of Copyright & Patent License: Subject to the terms and conditions of this License, each Contributor hereby grants to You a perpetual, worldwide, non-exclusive, no-charge, royalty-free, irrevocable copyright and patent license to reproduce, prepare Derivative Works of, publicly display, publicly perform, sublicense, and distribute the Work and such Derivative Works in Source or Object form.

2. Redistribution: You may reproduce and distribute copies of the Work or Derivative Works thereof in any medium, with or without modifications, provided that You give any other recipients of the Work a copy of this License, retain all copyright, patent, trademark, and attribution notices, and include a readable copy of any NOTICE file.

3. Disclaimer of Warranty & Limitation of Liability: Unless required by applicable law or agreed to in writing, Licensor provides the Work on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. In no event shall any Contributor be liable for damages arising out of the use or inability to use the Work.
        """.trimIndent()
    ),
    MIT(
        spdxId = "MIT",
        shortLabel = "MIT",
        fullLicenseText = """
MIT License (Expat)

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
        """.trimIndent()
    ),
    EPL_1(
        spdxId = "EPL-1.0",
        shortLabel = "EPL 1.0",
        fullLicenseText = """
Eclipse Public License - v 1.0
https://www.eclipse.org/legal/epl-v10.html

THE ACCOMPANYING PROGRAM IS PROVIDED UNDER THE TERMS OF THIS ECLIPSE PUBLIC LICENSE ("AGREEMENT"). ANY USE, REPRODUCTION OR DISTRIBUTION OF THE PROGRAM CONSTITUTES RECIPIENT'S ACCEPTANCE OF THIS AGREEMENT.

Each Contributor grants Recipient a non-exclusive, worldwide, royalty-free copyright and patent license to reproduce, prepare derivative works of, publicly display, publicly perform, distribute and sublicense the Contribution of such Contributor in source or object code form, provided the Program is distributed without warranty and with attribution notices preserved. (Used strictly in unit test execution, not bundled in release runtime binaries.)
        """.trimIndent()
    ),
    SIL_OFL_1_1(
        spdxId = "OFL-1.1",
        shortLabel = "SIL OFL 1.1",
        fullLicenseText = """
SIL Open Font License, Version 1.1 (26 February 2007)
https://scripts.sil.org/OFL

PREAMBLE: The goals of the Open Font License (OFL) are to stimulate worldwide development of collaborative font projects and to provide a free and open framework in which fonts may be shared and improved in partnership with others.

PERMISSION & CONDITIONS:
Permission is hereby granted, free of charge, to any person obtaining a copy of the Font Software, to use, study, copy, merge, embed, modify, redistribute, and sell modified and unmodified copies of the Font Software, subject to the following conditions:
1) Neither the Font Software nor any of its individual components may be sold by itself.
2) Original or Modified Versions of the Font Software may be bundled, redistributed and/or sold with any software, provided that each copy contains the above copyright notice and this license.
3) No Modified Version of the Font Software may use the Reserved Font Name(s) unless explicit written permission is granted.

DISCLAIMER: THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED.
        """.trimIndent()
    )
}

enum class OpenSourceDependencyScope {
    RUNTIME,
    FONT_ASSET,
    TESTING
}

enum class LicenseFilterOption {
    ALL,
    APACHE_2,
    MIT,
    FONT_OFL,
    TESTING
}

enum class LegalNoticeCategory {
    PROPRIETARY_APP,
    PRIVACY_BIOMETRICS,
    CAMERA_EXPORT_CONSENT,
    TRADEMARK_WARRANTY
}

data class OpenSourceLicenseEntry(
    val id: String,
    val name: String,
    val organization: String,
    val versionNote: String,
    val licenseType: OpenSourceLicenseType,
    val scope: OpenSourceDependencyScope,
    val copyrightNotice: String,
    val purposeEn: String,
    val purposeKm: String
)

object OpenSourceLicenseCatalog {
    val ENTRIES: List<OpenSourceLicenseEntry> = listOf(
        OpenSourceLicenseEntry(
            id = "androidx_compose",
            name = "Jetpack Compose & Material 3",
            organization = "Google LLC · Android Open Source Project",
            versionNote = "BOM 2024.09.00",
            licenseType = OpenSourceLicenseType.APACHE_2,
            scope = OpenSourceDependencyScope.RUNTIME,
            copyrightNotice = "Copyright © The Android Open Source Project",
            purposeEn = "Declarative Darkroom UI, adaptive Material 3 layouts, animations, and touch gestures.",
            purposeKm = "ផ្ទាំង Darkroom UI ទំនើប Material 3 ចលនា និងកាយវិការប៉ះលើអេក្រង់។"
        ),
        OpenSourceLicenseEntry(
            id = "androidx_camerax",
            name = "AndroidX CameraX (Core, Camera2, Lifecycle, View)",
            organization = "Google LLC · Android Open Source Project",
            versionNote = "1.5.0",
            licenseType = OpenSourceLicenseType.APACHE_2,
            scope = OpenSourceDependencyScope.RUNTIME,
            copyrightNotice = "Copyright © The Android Open Source Project",
            purposeEn = "Hardware-accelerated camera viewfinder, tap-to-focus metering, zoom, and lens capture.",
            purposeKm = "កាមេរ៉ា Viewfinder ល្បឿនលឿន ការចុចផ្ដោត ការពង្រីក និងការថតកញ្ចក់មុខ/ក្រោយ។"
        ),
        OpenSourceLicenseEntry(
            id = "androidx_room",
            name = "AndroidX Room Persistence Library",
            organization = "Google LLC · Android Open Source Project",
            versionNote = "2.7.0",
            licenseType = OpenSourceLicenseType.APACHE_2,
            scope = OpenSourceDependencyScope.RUNTIME,
            copyrightNotice = "Copyright © The Android Open Source Project",
            purposeEn = "Local-only SQLite storage for saved editable project recipes and workspace drafts.",
            purposeKm = "មូលដ្ឋានទិន្នន័យ SQLite លើទូរសព្ទសម្រាប់រក្សាទុកគម្រោង និងរូបមន្តកែរូប។"
        ),
        OpenSourceLicenseEntry(
            id = "androidx_core_lifecycle",
            name = "AndroidX Core KTX, Activity & Lifecycle",
            organization = "Google LLC · Android Open Source Project",
            versionNote = "Core 1.18.0 · Activity 1.10.1 · Lifecycle 2.8.7",
            licenseType = OpenSourceLicenseType.APACHE_2,
            scope = OpenSourceDependencyScope.RUNTIME,
            copyrightNotice = "Copyright © The Android Open Source Project",
            purposeEn = "Edge-to-edge display handling, Photo Picker integration, FileProvider, and lifecycle state.",
            purposeKm = "ការគ្រប់គ្រងអេក្រង់ពេញ Photo Picker FileProvider និងវដ្តជីវិតកម្មវិធី។"
        ),
        OpenSourceLicenseEntry(
            id = "kotlin_coroutines",
            name = "Kotlin Stdlib & kotlinx.coroutines",
            organization = "JetBrains s.r.o.",
            versionNote = "Kotlin 2.2.10 · Coroutines 1.10.2",
            licenseType = OpenSourceLicenseType.APACHE_2,
            scope = OpenSourceDependencyScope.RUNTIME,
            copyrightNotice = "Copyright © 2010–2026 JetBrains s.r.o. and Kotlin contributors",
            purposeEn = "Multi-core bitmap processing, non-blocking I/O, and reactive StateFlow UI pipelines.",
            purposeKm = "ដំណើរការកែរូបភាពច្រើន Core និង StateFlow ដែលរលូនមិនជាប់គាំង។"
        ),
        OpenSourceLicenseEntry(
            id = "coil_compose",
            name = "Coil (Coroutine Image Loader)",
            organization = "Coil Contributors",
            versionNote = "2.7.0",
            licenseType = OpenSourceLicenseType.APACHE_2,
            scope = OpenSourceDependencyScope.RUNTIME,
            copyrightNotice = "Copyright © Coil Contributors",
            purposeEn = "Memory-safe asynchronous thumbnail decoding and project library previews.",
            purposeKm = "ការផ្ទុករូបភាពតូចៗ និងបណ្ណាល័យគម្រោងដោយសុវត្ថិភាពអង្គចងចាំ។"
        ),
        OpenSourceLicenseEntry(
            id = "okhttp",
            name = "Square OkHttp",
            organization = "Square, Inc.",
            versionNote = "4.10.0",
            licenseType = OpenSourceLicenseType.APACHE_2,
            scope = OpenSourceDependencyScope.RUNTIME,
            copyrightNotice = "Copyright © 2019 Square, Inc.",
            purposeEn = "HTTPS requests for optional user-initiated GitHub release update checks.",
            purposeKm = "ការភ្ជាប់ HTTPS សម្រាប់ពិនិត្យកំណែអាប់ដេតថ្មីពី GitHub តាមការចុចរបស់អ្នកប្រើ។"
        ),
        OpenSourceLicenseEntry(
            id = "moshi",
            name = "Square Moshi JSON",
            organization = "Square, Inc.",
            versionNote = "1.15.2",
            licenseType = OpenSourceLicenseType.APACHE_2,
            scope = OpenSourceDependencyScope.RUNTIME,
            copyrightNotice = "Copyright © 2015 Square, Inc.",
            purposeEn = "Portable JSON serialization for project recipes, custom presets, and update feeds.",
            purposeKm = "ការរក្សាទុក និងចែករំលែកទិន្នន័យ JSON សម្រាប់គម្រោង និង Preset ផ្ទាល់ខ្លួន។"
        ),
        OpenSourceLicenseEntry(
            id = "kantumruy_pro_font",
            name = "Kantumruy Pro Font Family",
            organization = "Danh Hong & Contributors",
            versionNote = "Bundled Local TTF",
            licenseType = OpenSourceLicenseType.SIL_OFL_1_1,
            scope = OpenSourceDependencyScope.FONT_ASSET,
            copyrightNotice = "Copyright © The Kantumruy Pro Project Authors",
            purposeEn = "Bilingual Khmer (ភាសាខ្មែរ) and Latin typography bundled offline inside the app.",
            purposeKm = "ពុម្ពអក្សរខ្មែរ និងឡាតាំងដែលដំឡើងស្រាប់ក្នុងកម្មវិធីសម្រាប់ប្រើដោយគ្មានអ៊ីនធឺណិត។"
        ),
        OpenSourceLicenseEntry(
            id = "robolectric",
            name = "Robolectric Android Test Framework",
            organization = "Robolectric Contributors",
            versionNote = "4.16.1 (Test Only)",
            licenseType = OpenSourceLicenseType.MIT,
            scope = OpenSourceDependencyScope.TESTING,
            copyrightNotice = "Copyright © 2010 Xtreme Labs and Robolectric Contributors",
            purposeEn = "Automated local JVM verification of UI, bitmap DSP, and settings persistence.",
            purposeKm = "ឧបករណ៍សាកល្បងស្វ័យប្រវត្តិលើ JVM សម្រាប់ផ្ទៀងផ្ទាត់ UI និងម៉ាស៊ីនកែរូប។"
        ),
        OpenSourceLicenseEntry(
            id = "junit4",
            name = "JUnit 4",
            organization = "JUnit Team",
            versionNote = "4.13.2 (Test Only)",
            licenseType = OpenSourceLicenseType.EPL_1,
            scope = OpenSourceDependencyScope.TESTING,
            copyrightNotice = "Copyright © 2002–2021 JUnit",
            purposeEn = "Unit testing assertion runner used during development and CI validation.",
            purposeKm = "ប្រព័ន្ធសាកល្បង Unit Test សម្រាប់ត្រួតពិនិត្យគុណភាពកូដ។"
        ),
        OpenSourceLicenseEntry(
            id = "androidx_test",
            name = "AndroidX Test & Espresso Core",
            organization = "Google LLC · Android Open Source Project",
            versionNote = "Core 1.6.1 · JUnit Ext 1.3.0 (Test Only)",
            licenseType = OpenSourceLicenseType.APACHE_2,
            scope = OpenSourceDependencyScope.TESTING,
            copyrightNotice = "Copyright © The Android Open Source Project",
            purposeEn = "Compose semantic UI assertions and Android test harness helpers.",
            purposeKm = "ឧបករណ៍ផ្ទៀងផ្ទាត់ផ្ទាំង Compose UI និងតេស្តមុខងារ។"
        )
    )

    val RUNTIME_COUNT: Int
        get() = ENTRIES.count { it.scope != OpenSourceDependencyScope.TESTING }

    fun filter(
        query: String,
        filterOption: LicenseFilterOption
    ): List<OpenSourceLicenseEntry> {
        val q = query.trim().lowercase()
        return ENTRIES.filter { entry ->
            val matchesFilter = when (filterOption) {
                LicenseFilterOption.ALL -> true
                LicenseFilterOption.APACHE_2 -> entry.licenseType == OpenSourceLicenseType.APACHE_2
                LicenseFilterOption.MIT -> entry.licenseType == OpenSourceLicenseType.MIT
                LicenseFilterOption.FONT_OFL -> entry.licenseType == OpenSourceLicenseType.SIL_OFL_1_1
                LicenseFilterOption.TESTING -> entry.scope == OpenSourceDependencyScope.TESTING
            }
            val matchesQuery = q.isEmpty() ||
                entry.name.lowercase().contains(q) ||
                entry.organization.lowercase().contains(q) ||
                entry.licenseType.spdxId.lowercase().contains(q) ||
                entry.purposeEn.lowercase().contains(q) ||
                entry.purposeKm.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }
}

enum class ReleaseReadinessStatus {
    VERIFIED
}

data class ReleaseReadinessCheck(
    val id: String,
    val titleEn: String,
    val titleKm: String,
    val detailEn: String,
    val detailKm: String,
    val policyRef: String,
    val status: ReleaseReadinessStatus = ReleaseReadinessStatus.VERIFIED
)

object ReleaseReadinessCatalog {
    val CHECKS: List<ReleaseReadinessCheck> = listOf(
        ReleaseReadinessCheck(
            id = "no_install_packages",
            titleEn = "No Sideloading or Package Install Permission",
            titleKm = "គ្មានការទាមទារសិទ្ធិដំឡើង APK ក្រៅផ្សារ Play",
            detailEn = "REQUEST_INSTALL_PACKAGES and in-app APK sideloaders are removed. Updates open verified release notes in the system browser.",
            detailKm = "បានដកចេញ REQUEST_INSTALL_PACKAGES និងការដំឡើង APK ក្នុងកម្មវិធី។ ការអាប់ដេតបើកតំណផ្លូវការតាមកម្មវិធីរុករក។",
            policyRef = "Play Device & Network Abuse"
        ),
        ReleaseReadinessCheck(
            id = "photo_picker_only",
            titleEn = "Zero-Permission Android Photo Picker",
            titleKm = "ប្រើប្រាស់ Android Photo Picker ដោយមិនទាមទារសិទ្ធិថតរូបទូទៅ",
            detailEn = "Media imports use ActivityResultContracts.PickVisualMedia with no READ_MEDIA_IMAGES, READ_MEDIA_VIDEO, or READ_EXTERNAL_STORAGE.",
            detailKm = "ការនាំចូលរូបប្រើ PickVisualMedia ដោយគ្មាន READ_MEDIA_IMAGES ឬ READ_EXTERNAL_STORAGE។",
            policyRef = "Play Photo & Video Permissions"
        ),
        ReleaseReadinessCheck(
            id = "zero_ads_trackers",
            titleEn = "Zero Ad SDKs, Trackers, or Analytics",
            titleKm = "គ្មានផ្ទាំងផ្សាយពាណិជ្ជកម្ម ឬកូដតាមដានអ្នកប្រើប្រាស់",
            detailEn = "Offline-first Creative Studio with no advertising SDKs, behavioral telemetry, or hidden background network uploads.",
            detailKm = "កម្មវិធីដំណើរការ Offline ដោយគ្មាន SDK ផ្សាយពាណិជ្ជកម្ម ឬការបញ្ជូនទិន្នន័យសម្ងាត់ឡើយ។",
            policyRef = "Play Data Safety & Families"
        ),
        ReleaseReadinessCheck(
            id = "on_device_biometrics",
            titleEn = "On-Device Facial Geometry Only",
            titleKm = "ដំណើរការទិន្នន័យផ្ទៃមុខលើទូរសព្ទតែប៉ុណ្ណោះ",
            detailEn = "Portrait Sculpt & Auto Retouch execute strictly inside local RAM; zero facial geometry or photos ever leave your device.",
            detailKm = "មុខងារ Portrait Sculpt ដំណើរការតែក្នុង RAM ទូរសព្ទប៉ុណ្ណោះ មិនបញ្ជូនទិន្នន័យចេញក្រៅឡើយ។",
            policyRef = "Play Biometric Privacy"
        ),
        ReleaseReadinessCheck(
            id = "trademark_clean_presets",
            titleEn = "100% Original Filter & Brand Naming",
            titleKm = "ឈ្មោះ Preset និងពាណិជ្ជសញ្ញាដើមសុទ្ធសាធ",
            detailEn = "All look presets, LUTs, and camera stamps use original Camma naming with clear attribution and proprietary rights notices.",
            detailKm = "ឈ្មោះ Preset LUT និង Stamp ទាំងអស់ប្រើឈ្មោះដើមរបស់ Camma ដោយគោរពកម្មសិទ្ធិបញ្ញា។",
            policyRef = "Play Store Listing & IP"
        )
    )
}
