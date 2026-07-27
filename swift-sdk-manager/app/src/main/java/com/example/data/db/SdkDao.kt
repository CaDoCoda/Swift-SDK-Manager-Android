package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SdkDao {

    @Query("SELECT * FROM sdks ORDER BY isSystemSdk DESC, lastUpdated DESC")
    fun getAllSdks(): Flow<List<SdkEntity>>

    @Query("SELECT * FROM sdks WHERE id = :id")
    suspend fun getSdkById(id: String): SdkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSdk(sdk: SdkEntity)

    @Update
    suspend fun updateSdk(sdk: SdkEntity)

    @Query("DELETE FROM sdks WHERE id = :id")
    suspend fun deleteSdkById(id: String)

    @Query("SELECT * FROM sdk_versions WHERE sdkId = :sdkId ORDER BY versionCode DESC")
    fun getVersionsForSdk(sdkId: String): Flow<List<SdkVersionEntity>>

    @Query("SELECT * FROM sdk_versions WHERE sdkId = :sdkId ORDER BY versionCode DESC")
    suspend fun getVersionsListForSdk(sdkId: String): List<SdkVersionEntity>

    @Query("SELECT * FROM sdk_versions WHERE id = :versionId")
    suspend fun getVersionById(versionId: String): SdkVersionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: SdkVersionEntity)

    @Query("DELETE FROM sdk_versions WHERE sdkId = :sdkId")
    suspend fun deleteVersionsForSdk(sdkId: String)

    @Query("SELECT * FROM scan_audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<ScanAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: ScanAuditLogEntity)
}
