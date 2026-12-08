package com.hyperkhit.vpn.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hyperkhit.vpn.data.ProfileStorage
import com.hyperkhit.vpn.model.ConnectionState
import com.hyperkhit.vpn.model.PingStatus
import com.hyperkhit.vpn.model.VpnProfile
import com.hyperkhit.vpn.network.SubscriptionRepository
import com.hyperkhit.vpn.vpn.HyperKhitVpnService
import com.hyperkhit.vpn.vpn.TrafficStats
import com.hyperkhit.vpn.vpn.VpnStateHolder
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

data class CountryFilterOption(
  val countryName: String,
  val flag: String,
  val count: Int,
)

data class MainUiState(
  val profiles: List<VpnProfile> = emptyList(),
  val visibleProfiles: List<VpnProfile> = emptyList(),
  val countryFilters: List<CountryFilterOption> = emptyList(),
  val searchQuery: String = "",
  val selectedCountry: String? = null,
  val sortByFastestPing: Boolean = true,
  val selectedProfile: VpnProfile? = null,
  val connectionState: ConnectionState = ConnectionState.DISCONNECTED,
  val activeProfileId: String? = null,
  val connectedSinceMillis: Long? = null,
  val trafficStats: TrafficStats = TrafficStats(),
  val subscriptionUrl: String = SubscriptionRepository.DEFAULT_SUBSCRIPTION_URL,
  val isSyncing: Boolean = false,
  val isPinging: Boolean = false,
  val pingMap: Map<String, PingStatus> = emptyMap(),
)

private data class SyncAndPingState(
  val subscriptionUrl: String = SubscriptionRepository.DEFAULT_SUBSCRIPTION_URL,
  val isSyncing: Boolean = false,
  val isPinging: Boolean = false,
  val pingMap: Map<String, PingStatus> = emptyMap(),
)

private data class FilterAndSortState(
  val searchQuery: String = "",
  val selectedCountry: String? = null,
  val sortByFastestPing: Boolean = true,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val storage = ProfileStorage(application.applicationContext)

  private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 6)
  val snackbarMessages = _snackbarMessages.asSharedFlow()

  private val _isSyncing = MutableStateFlow(false)
  private val _isPinging = MutableStateFlow(false)
  private val _pingMap = MutableStateFlow<Map<String, PingStatus>>(emptyMap())

  private val _searchQuery = MutableStateFlow("")
  private val _selectedCountry = MutableStateFlow<String?>(null)
  private val _sortByFastestPing = MutableStateFlow(true)

  private var pingJob: Job? = null

  private val syncPingStateFlow =
    combine(
      storage.subscriptionUrlFlow,
      _isSyncing,
      _isPinging,
      _pingMap,
    ) { subUrl, syncing, pinging, pings ->
      SyncAndPingState(
        subscriptionUrl = subUrl,
        isSyncing = syncing,
        isPinging = pinging,
        pingMap = pings,
      )
    }

  private val filterSortStateFlow =
    combine(
      _searchQuery,
      _selectedCountry,
      _sortByFastestPing,
    ) { query, country, sortFastest ->
      FilterAndSortState(
        searchQuery = query,
        selectedCountry = country,
        sortByFastestPing = sortFastest,
      )
    }

  val uiState: StateFlow<MainUiState> =
    combine(
        storage.profilesFlow,
        storage.selectedProfileIdFlow,
        VpnStateHolder.connectionState,
        VpnStateHolder.activeProfileId,
        VpnStateHolder.connectedSinceMillis,
        VpnStateHolder.trafficStats,
        syncPingStateFlow,
        filterSortStateFlow,
      ) { values ->
        @Suppress("UNCHECKED_CAST")
        val profiles = values[0] as List<VpnProfile>
        val selectedId = values[1] as String?
        val connState = values[2] as ConnectionState
        val activeId = values[3] as String?
        val connectedSince = values[4] as Long?
        val traffic = values[5] as TrafficStats
        val syncPing = values[6] as SyncAndPingState
        val filterSort = values[7] as FilterAndSortState

        val countryFilters = buildCountryFilters(profiles)
        val effectiveCountry =
          filterSort.selectedCountry?.takeIf { c -> countryFilters.any { it.countryName == c } }

        val visibleProfiles =
          computeVisibleProfiles(
            profiles = profiles,
            searchQuery = filterSort.searchQuery,
            selectedCountry = effectiveCountry,
            sortByFastestPing = filterSort.sortByFastestPing,
            pingMap = syncPing.pingMap,
          )

        val selected = profiles.firstOrNull { it.id == selectedId } ?: profiles.firstOrNull()
        MainUiState(
          profiles = profiles,
          visibleProfiles = visibleProfiles,
          countryFilters = countryFilters,
          searchQuery = filterSort.searchQuery,
          selectedCountry = effectiveCountry,
          sortByFastestPing = filterSort.sortByFastestPing,
          selectedProfile = selected,
          connectionState = connState,
          activeProfileId = activeId,
          connectedSinceMillis = connectedSince,
          trafficStats = traffic,
          subscriptionUrl = syncPing.subscriptionUrl,
          isSyncing = syncPing.isSyncing,
          isPinging = syncPing.isPinging,
          pingMap = syncPing.pingMap,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
      )

  init {
    viewModelScope.launch {
      VpnStateHolder.lastError.collect { errorMsg ->
        if (!errorMsg.isNullOrBlank()) {
          _snackbarMessages.tryEmit(errorMsg)
        }
      }
    }

    // Automatically load servers from the backend subscription on startup
    syncSubscription(showFeedback = false)
  }

  fun syncSubscription(showFeedback: Boolean = true) {
    if (_isSyncing.value) return
    viewModelScope.launch {
      _isSyncing.value = true
      val url = storage.subscriptionUrlFlow.first()
      val result = SubscriptionRepository.fetchProfiles(url)
      result.fold(
        onSuccess = { fetched ->
          val merged = storage.replaceSubscriptionProfiles(fetched)
          _isSyncing.value = false
          if (showFeedback) {
            _snackbarMessages.tryEmit("Updated ${fetched.size} servers from cloud.")
          }
          pingProfiles(merged)
        },
        onFailure = { error ->
          _isSyncing.value = false
          val existing = storage.getProfilesSnapshot()
          if (showFeedback || existing.isEmpty()) {
            _snackbarMessages.tryEmit(error.message ?: "Failed to sync servers.")
          }
          if (existing.isNotEmpty()) {
            pingProfiles(existing)
          }
        },
      )
    }
  }

  fun pingAllServers() {
    val profiles = uiState.value.profiles
    if (profiles.isEmpty()) {
      _snackbarMessages.tryEmit("No servers available to ping.")
      return
    }
    pingProfiles(profiles)
  }

  fun onSearchQueryChange(query: String) {
    _searchQuery.value = query
  }

  fun onSelectCountryFilter(countryName: String?) {
    _selectedCountry.value =
      if (_selectedCountry.value == countryName) null else countryName
  }

  fun onToggleSortByPing() {
    _sortByFastestPing.update { !it }
  }

  private fun pingProfiles(profiles: List<VpnProfile>) {
    if (profiles.isEmpty()) return
    pingJob?.cancel()
    pingJob =
      viewModelScope.launch {
        _isPinging.value = true
        _pingMap.update { current ->
          val next = current.toMutableMap()
          profiles.forEach { next[it.id] = PingStatus.Measuring }
          next
        }

        val semaphore = Semaphore(6)
        profiles
          .map { profile ->
            async {
              semaphore.withPermit {
                val ms = SubscriptionRepository.measureTcpPingMs(profile.address, profile.port)
                val status =
                  if (ms != null) PingStatus.Success(ms) else PingStatus.Timeout
                _pingMap.update { current -> current + (profile.id to status) }
              }
            }
          }
          .awaitAll()

        _isPinging.value = false
      }
  }

  fun selectProfile(profile: VpnProfile) {
    viewModelScope.launch {
      storage.selectProfile(profile.id)
      val state = uiState.value
      if (
        (state.connectionState == ConnectionState.CONNECTED ||
          state.connectionState == ConnectionState.CONNECTING) &&
          state.activeProfileId != profile.id
      ) {
        HyperKhitVpnService.start(getApplication(), profile)
        _snackbarMessages.tryEmit("Switched tunnel to ${profile.locationFlag} ${profile.name}")
      }
    }
  }

  fun startSelectedVpn() {
    val profile = uiState.value.selectedProfile
    if (profile == null) {
      _snackbarMessages.tryEmit("Please sync servers first.")
      return
    }
    VpnStateHolder.clearError()
    HyperKhitVpnService.start(getApplication(), profile)
  }

  fun disconnectVpn() {
    HyperKhitVpnService.stop(getApplication())
  }

  fun showError(message: String) {
    _snackbarMessages.tryEmit(message)
  }

  companion object {
    fun buildCountryFilters(profiles: List<VpnProfile>): List<CountryFilterOption> {
      return profiles
        .groupBy { it.countryName }
        .map { (country, group) ->
          CountryFilterOption(
            countryName = country,
            flag = group.first().locationFlag,
            count = group.size,
          )
        }
        .sortedWith(
          compareBy<CountryFilterOption> { it.countryName == "Other" }
            .thenByDescending { it.count }
            .thenBy { it.countryName }
        )
    }

    fun computeVisibleProfiles(
      profiles: List<VpnProfile>,
      searchQuery: String,
      selectedCountry: String?,
      sortByFastestPing: Boolean,
      pingMap: Map<String, PingStatus>,
    ): List<VpnProfile> {
      val trimmedQuery = searchQuery.trim().lowercase()
      val filtered =
        profiles.filter { profile ->
          val matchesCountry =
            selectedCountry == null || profile.countryName == selectedCountry
          val matchesQuery =
            trimmedQuery.isEmpty() ||
              profile.name.lowercase().contains(trimmedQuery) ||
              profile.countryName.lowercase().contains(trimmedQuery) ||
              profile.address.lowercase().contains(trimmedQuery) ||
              profile.protocol.displayName.lowercase().contains(trimmedQuery) ||
              profile.transportBadge.lowercase().contains(trimmedQuery)
          matchesCountry && matchesQuery
        }

      if (!sortByFastestPing) return filtered

      return filtered.sortedWith(
        compareBy<VpnProfile> { profile ->
          when (val status = pingMap[profile.id]) {
            is PingStatus.Success -> status.latencyMs
            PingStatus.Measuring,
            PingStatus.Idle,
            null -> Long.MAX_VALUE - 1
            PingStatus.Timeout -> Long.MAX_VALUE
          }
        }
      )
    }
  }
}
