package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.ScanAuditLogEntity
import com.example.data.db.SdkEntity
import com.example.data.db.SdkVersionEntity
import com.example.data.repository.SdkRepository
import com.example.model.PackageScanSummary
import com.example.model.ScanSeverity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SdkViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SdkRepository

    init {
        val dao = AppDatabase.getDatabase(application).sdkDao()
        repository = SdkRepository(dao)
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")

    val allSdks: StateFlow<List<SdkEntity>> = repository.allSdks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val auditLogs: StateFlow<List<ScanAuditLogEntity>> = repository.allAuditLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredSdks: StateFlow<List<SdkEntity>> = combine(
        allSdks,
        searchQuery,
        selectedCategory
    ) { sdks, query, cat ->
        sdks.filter { sdk ->
            val matchesQuery = query.isBlank() ||
                    sdk.name.contains(query, ignoreCase = true) ||
                    sdk.identifier.contains(query, ignoreCase = true) ||
                    sdk.category.contains(query, ignoreCase = true) ||
                    sdk.description.contains(query, ignoreCase = true)

            val matchesCat = cat == "All" || sdk.category.equals(cat, ignoreCase = true)

            matchesQuery && matchesCat
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _activeScanSummary = MutableStateFlow<PackageScanSummary?>(null)
    val activeScanSummary: StateFlow<PackageScanSummary?> = _activeScanSummary.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _selectedSdkForDetail = MutableStateFlow<SdkEntity?>(null)
    val selectedSdkForDetail: StateFlow<SdkEntity?> = _selectedSdkForDetail.asStateFlow()

    private val _selectedSdkVersions = MutableStateFlow<List<SdkVersionEntity>>(emptyList())
    val selectedSdkVersions: StateFlow<List<SdkVersionEntity>> = _selectedSdkVersions.asStateFlow()

    private val _showImportModal = MutableStateFlow(false)
    val showImportModal: StateFlow<Boolean> = _showImportModal.asStateFlow()

    private val _rollbackSdkCandidate = MutableStateFlow<SdkEntity?>(null)
    val rollbackSdkCandidate: StateFlow<SdkEntity?> = _rollbackSdkCandidate.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun toggleSdkActive(sdkId: String, currentActive: Boolean) {
        viewModelScope.launch {
            repository.toggleSdkActive(sdkId, !currentActive)
            _userMessage.value = "SDK ${if (!currentActive) "enabled" else "disabled"}"
        }
    }

    fun openSdkDetail(sdk: SdkEntity) {
        _selectedSdkForDetail.value = sdk
        viewModelScope.launch {
            repository.getVersionsForSdk(sdk.id).collect { versions ->
                _selectedSdkVersions.value = versions
            }
        }
    }

    fun closeSdkDetail() {
        _selectedSdkForDetail.value = null
        _selectedSdkVersions.value = emptyList()
    }

    fun switchActiveVersion(sdkId: String, targetVersionId: String) {
        viewModelScope.launch {
            repository.switchActiveVersion(sdkId, targetVersionId)
            _userMessage.value = "Switched active SDK version successfully"
            // Refresh detail state if open
            _selectedSdkForDetail.value?.let { current ->
                if (current.id == sdkId) {
                    val updated = allSdks.value.firstOrNull { it.id == sdkId }
                    _selectedSdkForDetail.value = updated
                }
            }
        }
    }

    fun getVersionsForSdk(sdkId: String) = repository.getVersionsForSdk(sdkId)

    fun promptRollback(sdk: SdkEntity) {
        _rollbackSdkCandidate.value = sdk
    }

    fun dismissRollbackDialog() {
        _rollbackSdkCandidate.value = null
    }

    fun executeRollback(sdkId: String) {
        viewModelScope.launch {
            val restoredVer = repository.rollbackToWorkingVersion(sdkId)
            if (restoredVer != null) {
                _userMessage.value = "Instant Rollback Executed! Restored v$restoredVer"
            } else {
                _userMessage.value = "No previous working version available for rollback."
            }
            _rollbackSdkCandidate.value = null
            closeSdkDetail()
        }
    }

    fun deleteSdk(sdkId: String) {
        viewModelScope.launch {
            repository.deleteSdk(sdkId)
            _userMessage.value = "SDK removed from manager."
            closeSdkDetail()
        }
    }

    fun openImportModal() {
        _showImportModal.value = true
    }

    fun closeImportModal() {
        _showImportModal.value = false
    }

    fun triggerPreCheckScanForUri(
        uri: Uri?,
        packageName: String,
        category: String,
        version: String,
        simulateConflict: Boolean = false
    ) {
        val fileName = uri?.lastPathSegment ?: "$packageName.sdk"
        val isOfficialSwift = fileName.contains("swift-6.3.3") || packageName.contains("Swift 6.3.3")

        viewModelScope.launch {
            _showImportModal.value = false
            _isScanning.value = true

            repository.performPreCheckScan(
                packageName = packageName.ifBlank { "Imported .sdk Bundle" },
                identifier = if (isOfficialSwift) "org.swift.android.artifactbundle" else "com.swift.addon.${packageName.lowercase().replace(" ", "")}",
                category = category,
                versionName = version.ifBlank { "1.0.0" },
                minSdk = if (isOfficialSwift) 24 else 26,
                architecture = "arm64-v8a",
                urlOrPath = uri?.toString() ?: "file://picker/$fileName",
                simulateConflict = simulateConflict
            ) { progressSummary ->
                _activeScanSummary.value = progressSummary
            }

            _isScanning.value = false
        }
    }

    fun triggerPreCheckScanForOfficialSwiftPreset() {
        viewModelScope.launch {
            _showImportModal.value = false
            _isScanning.value = true

            val officialUrl = "https://download.swift.org/swift-6.3.3-release/android-sdk/swift-6.3.3-RELEASE/swift-6.3.3-RELEASE_android.artifactbundle.tar.gz"

            repository.performPreCheckScan(
                packageName = "Swift 6.3.3 RELEASE Android SDK",
                identifier = "org.swift.android.artifactbundle",
                category = "Swift Toolchain",
                versionName = "6.3.3-RELEASE",
                minSdk = 24,
                architecture = "arm64-v8a",
                urlOrPath = officialUrl,
                simulateConflict = false
            ) { progressSummary ->
                _activeScanSummary.value = progressSummary
            }

            _isScanning.value = false
        }
    }

    fun dismissScanSummary() {
        _activeScanSummary.value = null
    }

    fun confirmInstallScannedPackage() {
        val summary = _activeScanSummary.value ?: return
        viewModelScope.launch {
            repository.installScannedPackage(summary)
            _userMessage.value = "${summary.packageName} v${summary.version} installed successfully!"
            _activeScanSummary.value = null
        }
    }
}
