package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.ImportSdkModal
import com.example.ui.components.PreCheckScannerModal
import com.example.ui.components.RollbackDialog
import com.example.ui.components.SdkDetailSheet
import com.example.ui.components.VersionSwitcherSheet
import com.example.ui.screens.AuditLogsScreen
import com.example.ui.screens.ConflictCenterScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.SwiftSdkManagerTheme
import com.example.ui.viewmodel.SdkViewModel

enum class Screen {
    DASHBOARD,
    CONFLICT_CENTER,
    AUDIT_LOGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SwiftSdkManagerTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val viewModel: SdkViewModel = viewModel()
    var currentScreen by remember { mutableStateOf(Screen.DASHBOARD) }

    val userMessage by viewModel.userMessage.collectAsState()
    val activeScanSummary by viewModel.activeScanSummary.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val selectedSdkForDetail by viewModel.selectedSdkForDetail.collectAsState()
    val selectedSdkVersions by viewModel.selectedSdkVersions.collectAsState()
    val showImportModal by viewModel.showImportModal.collectAsState()
    val rollbackSdkCandidate by viewModel.rollbackSdkCandidate.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
                when (screen) {
                    Screen.DASHBOARD -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateAuditLogs = { currentScreen = Screen.AUDIT_LOGS },
                        onNavigateConflictCenter = { currentScreen = Screen.CONFLICT_CENTER }
                    )
                    Screen.CONFLICT_CENTER -> ConflictCenterScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = Screen.DASHBOARD }
                    )
                    Screen.AUDIT_LOGS -> AuditLogsScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = Screen.DASHBOARD }
                    )
                }
            }

            // Overlays & Sheets
            ImportSdkModal(
                show = showImportModal,
                onDismiss = { viewModel.closeImportModal() },
                onSelectFileUri = { uri, name, category, version, conflict ->
                    viewModel.triggerPreCheckScanForUri(uri, name, category, version, conflict)
                },
                onImportOfficialSwiftPreset = {
                    viewModel.triggerPreCheckScanForOfficialSwiftPreset()
                }
            )

            PreCheckScannerModal(
                summary = activeScanSummary,
                isScanning = isScanning,
                onDismiss = { viewModel.dismissScanSummary() },
                onConfirmInstall = { viewModel.confirmInstallScannedPackage() }
            )

            SdkDetailSheet(
                sdk = selectedSdkForDetail,
                versions = selectedSdkVersions,
                onDismiss = { viewModel.closeSdkDetail() },
                onSwitchVersion = {
                    // Stay in sheet or prompt version selector
                },
                onRollback = {
                    selectedSdkForDetail?.let { viewModel.promptRollback(it) }
                },
                onDelete = {
                    selectedSdkForDetail?.id?.let { viewModel.deleteSdk(it) }
                }
            )

            if (selectedSdkForDetail != null && selectedSdkVersions.size > 1) {
                VersionSwitcherSheet(
                    sdk = selectedSdkForDetail,
                    versions = selectedSdkVersions,
                    onDismiss = { viewModel.closeSdkDetail() },
                    onSelectVersion = { versionId ->
                        selectedSdkForDetail?.id?.let { sdkId ->
                            viewModel.switchActiveVersion(sdkId, versionId)
                        }
                    },
                    onInstantRollback = { sdkId ->
                        viewModel.executeRollback(sdkId)
                    }
                )
            }

            RollbackDialog(
                sdk = rollbackSdkCandidate,
                onDismiss = { viewModel.dismissRollbackDialog() },
                onConfirmRollback = {
                    rollbackSdkCandidate?.id?.let { sdkId ->
                        viewModel.executeRollback(sdkId)
                    }
                }
            )
        }
    }
}
