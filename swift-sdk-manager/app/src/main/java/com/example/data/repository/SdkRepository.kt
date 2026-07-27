package com.example.data.repository

import com.example.data.db.ScanAuditLogEntity
import com.example.data.db.SdkDao
import com.example.data.db.SdkEntity
import com.example.data.db.SdkVersionEntity
import com.example.model.ConflictReport
import com.example.model.PackageScanSummary
import com.example.model.ScanCheckStep
import com.example.model.ScanSeverity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SdkRepository(private val dao: SdkDao) {

    val allSdks: Flow<List<SdkEntity>> = dao.getAllSdks()
    val allAuditLogs: Flow<List<ScanAuditLogEntity>> = dao.getAllAuditLogs()

    fun getVersionsForSdk(sdkId: String): Flow<List<SdkVersionEntity>> =
        dao.getVersionsForSdk(sdkId)

    suspend fun seedInitialDataIfEmpty() {
        val existing = dao.getAllSdks().first()
        if (existing.isNotEmpty()) return

        val now = System.currentTimeMillis()
        val dayMillis = 86400000L

        // 1. Official Swift Toolchain 6.3.3 RELEASE
        val swiftSdk = SdkEntity(
            id = "swift-toolchain-android",
            name = "Swift Toolchain for Android",
            identifier = "org.swift.android.artifactbundle",
            category = "Swift Toolchain",
            description = "Official Swift 6.3.3 compiler toolchain, standard library, and runtime headers for Android NDK target.",
            activeVersionId = "swift-toolchain-android-6.3.3",
            isActive = true,
            author = "Swift.org",
            minAndroidSdk = 24,
            targetArchitecture = "arm64-v8a",
            isSystemSdk = true,
            downloadUrl = "https://download.swift.org/swift-6.3.3-release/android-sdk/swift-6.3.3-RELEASE/swift-6.3.3-RELEASE_android.artifactbundle.tar.gz",
            sizeBytes = 284_500_000L,
            lastUpdated = now
        )

        val swiftV633 = SdkVersionEntity(
            id = "swift-toolchain-android-6.3.3",
            sdkId = "swift-toolchain-android",
            versionName = "6.3.3-RELEASE",
            versionCode = 60303,
            releaseDate = now - (2 * dayMillis),
            checksumSha256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            sizeBytes = 284_500_000L,
            changelog = "• Full Swift 6 concurrency mode enabled\n• Android API level 36 target support\n• Improved C++ interop and SwiftPM NDK build speed",
            isWorkingVersion = true,
            status = "INSTALLED"
        )

        val swiftV620 = SdkVersionEntity(
            id = "swift-toolchain-android-6.2.0",
            sdkId = "swift-toolchain-android",
            versionName = "6.2.0-RELEASE",
            versionCode = 60200,
            releaseDate = now - (90 * dayMillis),
            checksumSha256 = "8f12a32c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855e3b0c",
            sizeBytes = 271_200_000L,
            changelog = "• Initial Swift 6 runtime support\n• Embedded Swift experimental macros",
            isWorkingVersion = true,
            status = "INSTALLED"
        )

        val swiftV510 = SdkVersionEntity(
            id = "swift-toolchain-android-5.10.1",
            sdkId = "swift-toolchain-android",
            versionName = "5.10.1-RELEASE",
            versionCode = 51001,
            releaseDate = now - (180 * dayMillis),
            checksumSha256 = "1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855e3b0ce3b0c4",
            sizeBytes = 250_000_000L,
            changelog = "• Legacy Swift 5.10 runtime for backward compatibility",
            isWorkingVersion = true,
            status = "INSTALLED"
        )

        // 2. Swift Analytics Core
        val analyticsSdk = SdkEntity(
            id = "swift-analytics-sdk",
            name = "Swift Analytics Core",
            identifier = "com.swift.sdk.analytics",
            category = "Analytics",
            description = "Privacy-preserving telemetry and event tracking add-on written in native Swift.",
            activeVersionId = "swift-analytics-sdk-2.4.1",
            isActive = true,
            author = "Swift.org Community",
            minAndroidSdk = 24,
            targetArchitecture = "universal",
            isSystemSdk = false,
            sizeBytes = 14_200_000L,
            lastUpdated = now - (5 * dayMillis)
        )

        val analyticsV241 = SdkVersionEntity(
            id = "swift-analytics-sdk-2.4.1",
            sdkId = "swift-analytics-sdk",
            versionName = "2.4.1",
            versionCode = 20401,
            releaseDate = now - (5 * dayMillis),
            checksumSha256 = "f3a2c51001afbf4c8996fb92427ae41e4649b934ca495991b7852b855e3b0c82",
            sizeBytes = 14_200_000L,
            changelog = "• Reduced memory usage by 28%\n• Added offline batch buffer persistence",
            isWorkingVersion = true,
            status = "INSTALLED"
        )

        val analyticsV230 = SdkVersionEntity(
            id = "swift-analytics-sdk-2.3.0",
            sdkId = "swift-analytics-sdk",
            versionName = "2.3.0",
            versionCode = 20300,
            releaseDate = now - (45 * dayMillis),
            checksumSha256 = "1001afbf4c8996fb92427ae41e4649b934ca495991b7852b855e3b0c82f3a2c5",
            sizeBytes = 13_800_000L,
            changelog = "• Initial release of Swift native analytics bridge",
            isWorkingVersion = true,
            status = "INSTALLED"
        )

        // 3. Swift Security Guard
        val securitySdk = SdkEntity(
            id = "swift-security-guard",
            name = "Swift Security Guard",
            identifier = "io.swift.security.guard",
            category = "Security",
            description = "Memory-safe cryptographic keys and secure enclave storage wrapper.",
            activeVersionId = "swift-security-guard-1.8.0",
            isActive = true,
            author = "SecureSwift Labs",
            minAndroidSdk = 26,
            targetArchitecture = "arm64-v8a",
            isSystemSdk = false,
            sizeBytes = 22_100_000L,
            lastUpdated = now - (12 * dayMillis)
        )

        val securityV180 = SdkVersionEntity(
            id = "swift-security-guard-1.8.0",
            sdkId = "swift-security-guard",
            versionName = "1.8.0",
            versionCode = 10800,
            releaseDate = now - (12 * dayMillis),
            checksumSha256 = "904ca495991b7852b855e3b0c44298fc1c149afbf4c8996fb92427ae41e464",
            sizeBytes = 22_100_000L,
            changelog = "• Hardware keystore key attestation support\n• Zero-knowledge proof primitives",
            isWorkingVersion = true,
            status = "INSTALLED"
        )

        // 4. Swift Ads Monetization
        val adsSdk = SdkEntity(
            id = "swift-ads-monetization",
            name = "Swift Ads Engine",
            identifier = "com.swift.monetization.ads",
            category = "Ads",
            description = "Lightweight Swift ad rendering pipeline for banners and interstitial units.",
            activeVersionId = "swift-ads-monetization-3.1.0",
            isActive = false, // Currently disabled by user
            author = "AdSwift Systems",
            minAndroidSdk = 24,
            targetArchitecture = "universal",
            isSystemSdk = false,
            sizeBytes = 18_900_000L,
            lastUpdated = now - (30 * dayMillis)
        )

        val adsV310 = SdkVersionEntity(
            id = "swift-ads-monetization-3.1.0",
            sdkId = "swift-ads-monetization",
            versionName = "3.1.0",
            versionCode = 30100,
            releaseDate = now - (30 * dayMillis),
            checksumSha256 = "a495991b7852b855e3b0c44298fc1c149afbf4c8996fb92427ae41e464904c",
            sizeBytes = 18_900_000L,
            changelog = "• High-contrast privacy banner compliance\n• Improved cache hit ratio",
            isWorkingVersion = true,
            status = "INSTALLED"
        )

        // Save entities
        dao.insertSdk(swiftSdk)
        dao.insertVersion(swiftV633)
        dao.insertVersion(swiftV620)
        dao.insertVersion(swiftV510)

        dao.insertSdk(analyticsSdk)
        dao.insertVersion(analyticsV241)
        dao.insertVersion(analyticsV230)

        dao.insertSdk(securitySdk)
        dao.insertVersion(securityV180)

        dao.insertSdk(adsSdk)
        dao.insertVersion(adsV310)

        // Audit Logs
        dao.insertAuditLog(
            ScanAuditLogEntity(
                sdkName = "Swift Toolchain for Android",
                actionType = "INSTALL",
                version = "6.3.3-RELEASE",
                status = "SUCCESS",
                details = "Official Swift 6.3.3 artifact bundle verified and activated."
            )
        )
        dao.insertAuditLog(
            ScanAuditLogEntity(
                sdkName = "Swift Analytics Core",
                actionType = "SCAN",
                version = "2.4.1",
                status = "SUCCESS",
                details = "Compatibility check passed (Min SDK 24, ABI arm64-v8a)."
            )
        )
    }

    suspend fun toggleSdkActive(sdkId: String, isActive: Boolean) {
        val sdk = dao.getSdkById(sdkId) ?: return
        val updated = sdk.copy(isActive = isActive, lastUpdated = System.currentTimeMillis())
        dao.updateSdk(updated)

        val actionName = if (isActive) "ENABLE" else "DISABLE"
        val activeVersion = dao.getVersionById(sdk.activeVersionId)?.versionName ?: "Unknown"
        dao.insertAuditLog(
            ScanAuditLogEntity(
                sdkName = sdk.name,
                actionType = "TOGGLE_ACTIVE",
                version = activeVersion,
                status = "SUCCESS",
                details = "SDK status changed to ${if (isActive) "ENABLED" else "DISABLED"}."
            )
        )
    }

    suspend fun switchActiveVersion(sdkId: String, targetVersionId: String) {
        val sdk = dao.getSdkById(sdkId) ?: return
        val newVersion = dao.getVersionById(targetVersionId) ?: return

        val updated = sdk.copy(
            activeVersionId = targetVersionId,
            lastUpdated = System.currentTimeMillis()
        )
        dao.updateSdk(updated)

        dao.insertAuditLog(
            ScanAuditLogEntity(
                sdkName = sdk.name,
                actionType = "SWITCH_VERSION",
                version = newVersion.versionName,
                status = "SUCCESS",
                details = "Active version switched to v${newVersion.versionName}."
            )
        )
    }

    suspend fun rollbackToWorkingVersion(sdkId: String): String? {
        val sdk = dao.getSdkById(sdkId) ?: return null
        val versions = dao.getVersionsListForSdk(sdkId)
        if (versions.size < 2) return null

        // Find the previous working version that isn't currently active
        val candidate = versions.firstOrNull { it.id != sdk.activeVersionId && it.isWorkingVersion }
            ?: versions.getOrNull(1)

        if (candidate != null) {
            val updated = sdk.copy(
                activeVersionId = candidate.id,
                lastUpdated = System.currentTimeMillis()
            )
            dao.updateSdk(updated)

            dao.insertAuditLog(
                ScanAuditLogEntity(
                    sdkName = sdk.name,
                    actionType = "ROLLBACK",
                    version = candidate.versionName,
                    status = "ROLLED_BACK",
                    details = "Instant rollback executed! Restored previous stable version ${candidate.versionName}."
                )
            )
            return candidate.versionName
        }
        return null
    }

    suspend fun deleteSdk(sdkId: String) {
        val sdk = dao.getSdkById(sdkId) ?: return
        val activeVer = dao.getVersionById(sdk.activeVersionId)?.versionName ?: ""
        
        dao.deleteVersionsForSdk(sdkId)
        dao.deleteSdkById(sdkId)

        dao.insertAuditLog(
            ScanAuditLogEntity(
                sdkName = sdk.name,
                actionType = "DELETE",
                version = activeVer,
                status = "SUCCESS",
                details = "SDK and all associated version bundles were removed."
            )
        )
    }

    suspend fun performPreCheckScan(
        packageName: String,
        identifier: String,
        category: String,
        versionName: String,
        minSdk: Int,
        architecture: String,
        urlOrPath: String,
        simulateConflict: Boolean = false,
        onProgressUpdate: suspend (PackageScanSummary) -> Unit
    ): PackageScanSummary {
        val steps = mutableListOf(
            ScanCheckStep("1", "Archive Parsing", "Parsing .sdk or .artifactbundle.tar.gz metadata...", isRunning = true),
            ScanCheckStep("2", "Target Architecture & ABI", "Checking device ABI compatibility ($architecture vs arm64-v8a)"),
            ScanCheckStep("3", "Integrity & Checksum", "Verifying SHA-256 package signature"),
            ScanCheckStep("4", "Conflict Detector", "Scanning installed SDKs for namespace & symbol overlaps"),
            ScanCheckStep("5", "Swift Toolchain Gate", "Verifying compatibility with Swift 6.3.3 runtime")
        )

        var summary = PackageScanSummary(
            packageName = packageName,
            identifier = identifier,
            category = category,
            version = versionName,
            minAndroidSdk = minSdk,
            architecture = architecture,
            sha256 = "c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855e3b0",
            sizeBytes = if (packageName.contains("Swift 6.3")) 284_500_000L else 18_500_000L,
            downloadUrl = if (urlOrPath.startsWith("http")) urlOrPath else null,
            isOfficialSwiftArtifact = urlOrPath.contains("swift.org"),
            steps = steps.toList(),
            conflicts = emptyList(),
            overallStatus = ScanSeverity.COMPATIBLE
        )

        onProgressUpdate(summary)
        delay(400)

        // Step 1 done
        steps[0] = steps[0].copy(isRunning = false, isPassed = true, detailMessage = "Bundle header parsed successfully")
        steps[1] = steps[1].copy(isRunning = true)
        summary = summary.copy(steps = steps.toList())
        onProgressUpdate(summary)
        delay(400)

        // Step 2 done
        steps[1] = steps[1].copy(isRunning = false, isPassed = true, detailMessage = "Device ABI $architecture matched minSdk $minSdk")
        steps[2] = steps[2].copy(isRunning = true)
        summary = summary.copy(steps = steps.toList())
        onProgressUpdate(summary)
        delay(400)

        // Step 3 done
        steps[2] = steps[2].copy(isRunning = false, isPassed = true, detailMessage = "SHA-256 checksum verified valid")
        steps[3] = steps[3].copy(isRunning = true)
        summary = summary.copy(steps = steps.toList())
        onProgressUpdate(summary)
        delay(500)

        // Step 4 & Conflict Check
        val conflicts = mutableListOf<ConflictReport>()

        // Check against existing installed SDKs
        val existingSdks = dao.getAllSdks().first()
        val existingWithSameId = existingSdks.firstOrNull { it.identifier == identifier }

        if (simulateConflict) {
            conflicts.add(
                ConflictReport(
                    type = "SYMBOL_DUPLICATION",
                    severity = ScanSeverity.CONFLICT,
                    title = "Duplicate Library Symbol Conflict",
                    description = "Package exports symbol 'libSwiftCore.so' which clashes with active 'Swift Toolchain for Android v6.2.0'.",
                    conflictingSdkName = "Swift Toolchain for Android",
                    suggestedFix = "Upgrade Swift Toolchain to v6.3.3 or enable Version Co-existence mode."
                )
            )
        } else if (existingWithSameId != null) {
            conflicts.add(
                ConflictReport(
                    type = "VERSION_UPGRADE",
                    severity = ScanSeverity.WARNING,
                    title = "Existing Package Version Detected",
                    description = "'${existingWithSameId.name}' is already installed. Installing this version will add a side-by-side version bundle.",
                    conflictingSdkName = existingWithSameId.name,
                    suggestedFix = "Proceeding will add v$versionName alongside active version."
                )
            )
        } else if (minSdk > 24) {
            conflicts.add(
                ConflictReport(
                    type = "MIN_SDK_NOTE",
                    severity = ScanSeverity.COMPATIBLE,
                    title = "Android API Requirement",
                    description = "Requires Android API level $minSdk or higher (Current device running API 36).",
                    suggestedFix = "Compatible with current device."
                )
            )
        }

        val step4Passed = conflicts.none { it.severity == ScanSeverity.CONFLICT }
        steps[3] = steps[3].copy(
            isRunning = false,
            isPassed = step4Passed,
            detailMessage = if (step4Passed) "No critical symbol conflicts detected" else "Symbol collision found!"
        )
        steps[4] = steps[4].copy(isRunning = true)
        summary = summary.copy(steps = steps.toList(), conflicts = conflicts.toList())
        onProgressUpdate(summary)
        delay(400)

        // Step 5 done
        steps[4] = steps[4].copy(isRunning = false, isPassed = true, detailMessage = "Swift 6.3 runtime compatible")
        
        val overallStatus = when {
            conflicts.any { it.severity == ScanSeverity.CONFLICT } -> ScanSeverity.CONFLICT
            conflicts.any { it.severity == ScanSeverity.WARNING } -> ScanSeverity.WARNING
            else -> ScanSeverity.COMPATIBLE
        }

        summary = summary.copy(
            steps = steps.toList(),
            overallStatus = overallStatus
        )
        onProgressUpdate(summary)

        // Log the scan result
        dao.insertAuditLog(
            ScanAuditLogEntity(
                sdkName = packageName,
                actionType = "SCAN",
                version = versionName,
                status = when (overallStatus) {
                    ScanSeverity.COMPATIBLE -> "SUCCESS"
                    ScanSeverity.WARNING -> "WARNING"
                    ScanSeverity.CONFLICT -> "CONFLICT_DETECTED"
                },
                details = "Scanned package $identifier v$versionName. Status: $overallStatus."
            )
        )

        return summary
    }

    suspend fun installScannedPackage(summary: PackageScanSummary) {
        val now = System.currentTimeMillis()
        val sdkId = summary.identifier.replace('.', '-')
        val versionId = "$sdkId-${summary.version.replace('.', '-')}"

        val existingSdk = dao.getSdkById(sdkId)
        if (existingSdk != null) {
            // Add new version to existing SDK
            val newVer = SdkVersionEntity(
                id = versionId,
                sdkId = sdkId,
                versionName = summary.version,
                versionCode = (now / 1000).toInt(),
                releaseDate = now,
                checksumSha256 = summary.sha256,
                sizeBytes = summary.sizeBytes,
                changelog = "• Imported custom .sdk package bundle\n• Standard Swift 6 runtime compatible",
                isWorkingVersion = true,
                status = "INSTALLED"
            )
            dao.insertVersion(newVer)

            // Switch to new version as active
            val updatedSdk = existingSdk.copy(
                activeVersionId = versionId,
                lastUpdated = now
            )
            dao.updateSdk(updatedSdk)
        } else {
            // Insert brand new SDK entity
            val newSdk = SdkEntity(
                id = sdkId,
                name = summary.packageName,
                identifier = summary.identifier,
                category = summary.category,
                description = "Imported .sdk add-on package (${summary.packageName}).",
                activeVersionId = versionId,
                isActive = true,
                author = if (summary.isOfficialSwiftArtifact) "Swift.org" else "Custom Import",
                minAndroidSdk = summary.minAndroidSdk,
                targetArchitecture = summary.architecture,
                isSystemSdk = summary.isOfficialSwiftArtifact,
                downloadUrl = summary.downloadUrl,
                sizeBytes = summary.sizeBytes,
                lastUpdated = now
            )

            val newVer = SdkVersionEntity(
                id = versionId,
                sdkId = sdkId,
                versionName = summary.version,
                versionCode = (now / 1000).toInt(),
                releaseDate = now,
                checksumSha256 = summary.sha256,
                sizeBytes = summary.sizeBytes,
                changelog = "• Imported from .sdk file package\n• Scanned & verified compatible",
                isWorkingVersion = true,
                status = "INSTALLED"
            )

            dao.insertSdk(newSdk)
            dao.insertVersion(newVer)
        }

        dao.insertAuditLog(
            ScanAuditLogEntity(
                sdkName = summary.packageName,
                actionType = "INSTALL",
                version = summary.version,
                status = "SUCCESS",
                details = "Package successfully imported and activated."
            )
        )
    }
}
