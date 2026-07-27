package com.example.model

enum class ScanSeverity {
    COMPATIBLE,
    WARNING,
    CONFLICT
}

data class ConflictReport(
    val type: String, // "SYMBOL_DUPLICATION", "ABI_INCOMPATIBILITY", "MIN_SDK_MISMATCH", "OUT_OF_DATE", "SWIFT_VERSION_CLASH"
    val severity: ScanSeverity,
    val title: String,
    val description: String,
    val conflictingSdkName: String? = null,
    val suggestedFix: String
)

data class ScanCheckStep(
    val id: String,
    val name: String,
    val description: String,
    val isPassed: Boolean = false,
    val isRunning: Boolean = false,
    val detailMessage: String = ""
)

data class PackageScanSummary(
    val packageName: String,
    val identifier: String,
    val category: String,
    val version: String,
    val minAndroidSdk: Int,
    val architecture: String,
    val sha256: String,
    val sizeBytes: Long,
    val downloadUrl: String? = null,
    val isOfficialSwiftArtifact: Boolean = false,
    val steps: List<ScanCheckStep>,
    val conflicts: List<ConflictReport>,
    val overallStatus: ScanSeverity
)
