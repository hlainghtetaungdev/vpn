package com.hyperkhit.vpn.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hyperkhit.vpn.model.VpnProfile
import com.hyperkhit.vpn.network.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.profileDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "hyper_khit_vpn_profiles")

class ProfileStorage(private val context: Context) {

  private val gson = Gson()
  private val profilesKey = stringPreferencesKey("saved_profiles_json")
  private val selectedIdKey = stringPreferencesKey("selected_profile_id")
  private val subscriptionUrlKey = stringPreferencesKey("subscription_url")
  private val profileListType = object : TypeToken<List<VpnProfile>>() {}.type

  val profilesFlow: Flow<List<VpnProfile>> =
    context.profileDataStore.data.map { prefs -> decodeProfiles(prefs[profilesKey]) }

  val selectedProfileIdFlow: Flow<String?> =
    context.profileDataStore.data.map { prefs -> prefs[selectedIdKey] }

  val subscriptionUrlFlow: Flow<String> =
    context.profileDataStore.data.map { prefs ->
      prefs[subscriptionUrlKey]?.takeIf { it.isNotBlank() }
        ?: SubscriptionRepository.DEFAULT_SUBSCRIPTION_URL
    }

  suspend fun replaceSubscriptionProfiles(fetchedProfiles: List<VpnProfile>): List<VpnProfile> {
    var refreshedResult: List<VpnProfile> = emptyList()
    context.profileDataStore.edit { prefs ->
      val current = decodeProfiles(prefs[profilesKey])
      val existingByRawLink =
        current.filter { it.rawLink.isNotBlank() }.associateBy { it.rawLink }

      refreshedResult =
        fetchedProfiles.map { incoming ->
          val existing = existingByRawLink[incoming.rawLink]
          if (existing != null) {
            incoming.copy(id = existing.id, isFromSubscription = true)
          } else {
            incoming.copy(isFromSubscription = true)
          }
        }

      prefs[profilesKey] = gson.toJson(refreshedResult, profileListType)

      val currentSelectedId = prefs[selectedIdKey]
      val selectionStillExists =
        currentSelectedId != null && refreshedResult.any { it.id == currentSelectedId }
      if (!selectionStillExists) {
        val firstId = refreshedResult.firstOrNull()?.id
        if (firstId != null) {
          prefs[selectedIdKey] = firstId
        } else {
          prefs.remove(selectedIdKey)
        }
      }
    }
    return refreshedResult
  }

  suspend fun selectProfile(profileId: String) {
    context.profileDataStore.edit { prefs -> prefs[selectedIdKey] = profileId }
  }

  suspend fun getProfilesSnapshot(): List<VpnProfile> = profilesFlow.first()

  private fun decodeProfiles(json: String?): List<VpnProfile> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { gson.fromJson<List<VpnProfile>>(json, profileListType) ?: emptyList() }
      .getOrDefault(emptyList())
  }
}
