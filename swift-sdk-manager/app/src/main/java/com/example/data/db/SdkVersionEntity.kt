package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sdk_versions")
data class SdkVersionEntity(
    @PrimaryKey val id: String,
    val sdkId: String,
    val versionName: String, // e.g., "6.3.3-RELEASE", "6.2.0-RELEASE", "1.0.4"
    val versionCode: Int,
    val releaseDate: Long,
    val checksumSha256: String,
    val sizeBytes: Long,
    val changelog: String,
    val isWorkingVersion: Boolean = true, // Flag for instant rollback candidate
    val installationPath: String = "",
    val dependenciesJson: String = "[]", // Json array of symbols/dependencies
    val status: String = "INSTALLED" // "INSTALLED", "COMPATIBLE", "WARNING", "CONFLICT"
)
