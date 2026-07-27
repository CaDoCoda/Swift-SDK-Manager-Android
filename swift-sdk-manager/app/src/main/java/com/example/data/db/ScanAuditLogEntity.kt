package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_audit_logs")
data class ScanAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sdkName: String,
    val actionType: String, // "SCAN", "INSTALL", "SWITCH_VERSION", "ROLLBACK", "DELETE", "TOGGLE_ACTIVE"
    val version: String,
    val status: String, // "SUCCESS", "WARNING", "CONFLICT_DETECTED", "ROLLED_BACK"
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
