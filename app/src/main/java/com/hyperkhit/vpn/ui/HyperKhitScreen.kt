package com.hyperkhit.vpn.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NetworkPing
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hyperkhit.vpn.R
import com.hyperkhit.vpn.model.ConnectionState
import com.hyperkhit.vpn.model.PingStatus
import com.hyperkhit.vpn.model.VpnProfile
import com.hyperkhit.vpn.ui.components.ConnectionHeroCard
import com.hyperkhit.vpn.ui.components.EmptyFilteredServersCard
import com.hyperkhit.vpn.ui.components.EmptyServersCard
import com.hyperkhit.vpn.ui.components.ServerProfileCard
import com.hyperkhit.vpn.ui.components.ServerSearchAndCountryBar
import com.hyperkhit.vpn.ui.components.ServersHeader
import com.hyperkhit.vpn.ui.components.SyncingServersCard
import com.hyperkhit.vpn.ui.theme.AppBackground
import com.hyperkhit.vpn.ui.theme.DeepNavy
import com.hyperkhit.vpn.ui.theme.PrimaryBlue
import com.hyperkhit.vpn.ui.theme.PureWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HyperKhitScreen(
  uiState: MainUiState,
  snackbarHostState: SnackbarHostState,
  onToggleConnection: () -> Unit,
  onSyncSubscription: () -> Unit,
  onPingAll: () -> Unit,
  onSelectServer: (VpnProfile) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onSelectCountryFilter: (String?) -> Unit,
  onToggleSortByPing: () -> Unit,
) {
  val syncTransition = rememberInfiniteTransition(label = "sync_spin")
  val syncRotation by
    syncTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(900, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "sync_rotation",
    )

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.ic_hyper_khit_logo_custom),
              contentDescription = stringResource(R.string.app_name),
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)),
            )
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.titleLarge,
              color = DeepNavy,
            )
          }
        },
        actions = {
          IconButton(
            onClick = onPingAll,
            enabled = !uiState.isPinging && uiState.profiles.isNotEmpty(),
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("top_ping_all_button"),
          ) {
            if (uiState.isPinging) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = PrimaryBlue,
              )
            } else {
              Icon(
                imageVector = Icons.Rounded.NetworkPing,
                contentDescription = stringResource(R.string.action_ping_all),
                tint = PrimaryBlue,
              )
            }
          }

          IconButton(
            onClick = onSyncSubscription,
            enabled = !uiState.isSyncing,
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("top_sync_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Sync,
              contentDescription = stringResource(R.string.action_sync_servers),
              tint = PrimaryBlue,
              modifier = if (uiState.isSyncing) Modifier.rotate(syncRotation) else Modifier,
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = AppBackground,
            titleContentColor = DeepNavy,
          ),
      )
    },
    snackbarHost = {
      SnackbarHost(hostState = snackbarHostState) { data ->
        Snackbar(
          snackbarData = data,
          containerColor = DeepNavy,
          contentColor = PureWhite,
          shape = RoundedCornerShape(14.dp),
        )
      }
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding)
    ) {
      val isWide = maxWidth >= 720.dp

      if (isWide) {
        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
          Column(
            modifier =
              Modifier.weight(0.45f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            ConnectionHeroCard(
              uiState = uiState,
              onToggleConnection = onToggleConnection,
            )
          }

          LazyColumn(
            modifier = Modifier.weight(0.55f).fillMaxHeight(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              ServersHeader(
                visibleCount = uiState.visibleProfiles.size,
                totalCount = uiState.profiles.size,
                sortByFastestPing = uiState.sortByFastestPing,
                isSyncing = uiState.isSyncing,
                isPinging = uiState.isPinging,
                onToggleSortByPing = onToggleSortByPing,
                onSync = onSyncSubscription,
                onPingAll = onPingAll,
              )
            }
            if (uiState.profiles.isNotEmpty()) {
              item {
                ServerSearchAndCountryBar(
                  searchQuery = uiState.searchQuery,
                  totalCount = uiState.profiles.size,
                  countryFilters = uiState.countryFilters,
                  selectedCountry = uiState.selectedCountry,
                  onSearchQueryChange = onSearchQueryChange,
                  onSelectCountryFilter = onSelectCountryFilter,
                )
              }
            }
            when {
              uiState.profiles.isEmpty() -> {
                item {
                  if (uiState.isSyncing) {
                    SyncingServersCard()
                  } else {
                    EmptyServersCard(onSync = onSyncSubscription)
                  }
                }
              }
              uiState.visibleProfiles.isEmpty() -> {
                item {
                  EmptyFilteredServersCard(
                    onClearFilters = {
                      onSearchQueryChange("")
                      onSelectCountryFilter(null)
                    }
                  )
                }
              }
              else -> {
                items(items = uiState.visibleProfiles, key = { it.id }) { profile ->
                  ServerProfileCard(
                    profile = profile,
                    pingStatus = uiState.pingMap[profile.id] ?: PingStatus.Idle,
                    isSelected = uiState.selectedProfile?.id == profile.id,
                    isActiveTunnel =
                      uiState.activeProfileId == profile.id &&
                        (uiState.connectionState == ConnectionState.CONNECTED ||
                          uiState.connectionState == ConnectionState.CONNECTING),
                    onSelect = { onSelectServer(profile) },
                  )
                }
              }
            }
          }
        }
      } else {
        LazyColumn(
          modifier =
            Modifier.fillMaxSize()
              .widthIn(max = 600.dp)
              .align(Alignment.TopCenter),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            ConnectionHeroCard(
              uiState = uiState,
              onToggleConnection = onToggleConnection,
            )
          }

          item {
            Spacer(modifier = Modifier.height(2.dp))
            ServersHeader(
              visibleCount = uiState.visibleProfiles.size,
              totalCount = uiState.profiles.size,
              sortByFastestPing = uiState.sortByFastestPing,
              isSyncing = uiState.isSyncing,
              isPinging = uiState.isPinging,
              onToggleSortByPing = onToggleSortByPing,
              onSync = onSyncSubscription,
              onPingAll = onPingAll,
            )
          }

          if (uiState.profiles.isNotEmpty()) {
            item {
              ServerSearchAndCountryBar(
                searchQuery = uiState.searchQuery,
                totalCount = uiState.profiles.size,
                countryFilters = uiState.countryFilters,
                selectedCountry = uiState.selectedCountry,
                onSearchQueryChange = onSearchQueryChange,
                onSelectCountryFilter = onSelectCountryFilter,
              )
            }
          }

          when {
            uiState.profiles.isEmpty() -> {
              item {
                if (uiState.isSyncing) {
                  SyncingServersCard()
                } else {
                  EmptyServersCard(onSync = onSyncSubscription)
                }
              }
            }
            uiState.visibleProfiles.isEmpty() -> {
              item {
                EmptyFilteredServersCard(
                  onClearFilters = {
                    onSearchQueryChange("")
                    onSelectCountryFilter(null)
                  }
                )
              }
            }
            else -> {
              items(items = uiState.visibleProfiles, key = { it.id }) { profile ->
                ServerProfileCard(
                  profile = profile,
                  pingStatus = uiState.pingMap[profile.id] ?: PingStatus.Idle,
                  isSelected = uiState.selectedProfile?.id == profile.id,
                  isActiveTunnel =
                    uiState.activeProfileId == profile.id &&
                      (uiState.connectionState == ConnectionState.CONNECTED ||
                        uiState.connectionState == ConnectionState.CONNECTING),
                  onSelect = { onSelectServer(profile) },
                )
              }
            }
          }

          item { Spacer(modifier = Modifier.height(16.dp)) }
        }
      }
    }
  }
}
