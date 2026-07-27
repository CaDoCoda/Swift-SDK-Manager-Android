package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sdks")
data class SdkEntity(
    @PrimaryKey val id: String,
    val name: String,
    val identifier: String,
    val category: String, // "Swift Toolchain", "Analytics", "Ads", "Security", "AI & ML", "Graphics"
    val description: String,
    val activeVersionId: String,
    val isActive: Boolean = true,
    val author: String = "Swift Community",
    val minAndroidSdk: Int = 24,
    val targetArchitecture: String = "arm64-v8a",
    val isSystemSdk: Boolean = false,
    val downloadUrl: String? = null,
    val sizeBytes: Long = 0L,
    val lastUpdated: Long = System.currentTimeMillis()
)
