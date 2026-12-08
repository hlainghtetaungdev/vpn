package com.hyperkhit.vpn

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hyperkhit.vpn.model.ConnectionState
import com.hyperkhit.vpn.ui.HyperKhitScreen
import com.hyperkhit.vpn.ui.MainViewModel
import com.hyperkhit.vpn.ui.theme.HyperKhitVpnTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      HyperKhitVpnTheme {
        val viewModel: MainViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }

        val vpnPermissionLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
          ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
              viewModel.startSelectedVpn()
            } else {
              viewModel.showError(getString(R.string.error_vpn_permission_denied))
            }
          }

        val launchVpnWithPermissionCheck = {
          val prepareIntent = VpnService.prepare(this@MainActivity)
          if (prepareIntent != null) {
            vpnPermissionLauncher.launch(prepareIntent)
          } else {
            viewModel.startSelectedVpn()
          }
        }

        val notificationPermissionLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
          ) {
            launchVpnWithPermissionCheck()
          }

        LaunchedEffect(Unit) {
          viewModel.snackbarMessages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
          }
        }

        HyperKhitScreen(
          uiState = uiState,
          snackbarHostState = snackbarHostState,
          onToggleConnection = {
            when (uiState.connectionState) {
              ConnectionState.CONNECTED,
              ConnectionState.CONNECTING -> viewModel.disconnectVpn()
              ConnectionState.DISCONNECTED,
              ConnectionState.ERROR -> {
                if (uiState.selectedProfile == null) {
                  viewModel.showError(getString(R.string.error_no_server_selected))
                } else if (
                  Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                      this@MainActivity,
                      Manifest.permission.POST_NOTIFICATIONS,
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                  notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                  launchVpnWithPermissionCheck()
                }
              }
            }
          },
          onSyncSubscription = { viewModel.syncSubscription(showFeedback = true) },
          onPingAll = { viewModel.pingAllServers() },
          onSelectServer = { profile -> viewModel.selectProfile(profile) },
          onSearchQueryChange = { query -> viewModel.onSearchQueryChange(query) },
          onSelectCountryFilter = { country -> viewModel.onSelectCountryFilter(country) },
          onToggleSortByPing = { viewModel.onToggleSortByPing() },
        )
      }
    }
  }
}
