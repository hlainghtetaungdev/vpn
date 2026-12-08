package com.hyperkhit.vpn.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NetworkPing
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hyperkhit.vpn.R
import com.hyperkhit.vpn.model.PingStatus
import com.hyperkhit.vpn.model.VpnProfile
import com.hyperkhit.vpn.model.VpnProtocol
import com.hyperkhit.vpn.ui.CountryFilterOption
import com.hyperkhit.vpn.ui.theme.AppBackground
import com.hyperkhit.vpn.ui.theme.ConnectedEmerald
import com.hyperkhit.vpn.ui.theme.ConnectedSoft
import com.hyperkhit.vpn.ui.theme.ConnectingAmber
import com.hyperkhit.vpn.ui.theme.DeepNavy
import com.hyperkhit.vpn.ui.theme.ErrorCrimson
import com.hyperkhit.vpn.ui.theme.ErrorSoft
import com.hyperkhit.vpn.ui.theme.JetBrainsMonoFamily
import com.hyperkhit.vpn.ui.theme.MutedSlate
import com.hyperkhit.vpn.ui.theme.OutlineIce
import com.hyperkhit.vpn.ui.theme.PrimaryBlue
import com.hyperkhit.vpn.ui.theme.PureWhite
import com.hyperkhit.vpn.ui.theme.SoftIceBlue

@Composable
fun ServersHeader(
  visibleCount: Int,
  totalCount: Int,
  sortByFastestPing: Boolean,
  isSyncing: Boolean,
  isPinging: Boolean,
  onToggleSortByPing: () -> Unit,
  onSync: () -> Unit,
  onPingAll: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = stringResource(R.string.servers_title),
        style = MaterialTheme.typography.titleMedium,
        color = DeepNavy,
      )
      Surface(
        shape = RoundedCornerShape(50),
        color = SoftIceBlue,
      ) {
        val countLabel =
          if (visibleCount == totalCount) "$totalCount" else "$visibleCount/$totalCount"
        Text(
          text = countLabel,
          style = MaterialTheme.typography.labelSmall,
          color = PrimaryBlue,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = if (sortByFastestPing) PrimaryBlue else PureWhite,
        border = BorderStroke(1.dp, if (sortByFastestPing) PrimaryBlue else OutlineIce),
        modifier =
          Modifier.clip(RoundedCornerShape(50))
            .clickable(onClick = onToggleSortByPing)
            .testTag("sort_fastest_ping_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = stringResource(R.string.sort_fastest_ping),
            tint = if (sortByFastestPing) PureWhite else PrimaryBlue,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = stringResource(R.string.sort_fastest_ping),
            style = MaterialTheme.typography.labelSmall,
            color = if (sortByFastestPing) PureWhite else PrimaryBlue,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(50),
        color = PureWhite,
        border = BorderStroke(1.dp, OutlineIce),
        modifier =
          Modifier.clip(RoundedCornerShape(50))
            .clickable(enabled = !isPinging && totalCount > 0, onClick = onPingAll)
            .testTag("header_ping_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.NetworkPing,
            contentDescription = stringResource(R.string.action_ping_all),
            tint = PrimaryBlue,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = if (isPinging) "…" else "Ping",
            style = MaterialTheme.typography.labelSmall,
            color = PrimaryBlue,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(50),
        color = SoftIceBlue,
        modifier =
          Modifier.clip(RoundedCornerShape(50))
            .clickable(enabled = !isSyncing, onClick = onSync)
            .testTag("header_sync_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Sync,
            contentDescription = stringResource(R.string.action_sync_servers),
            tint = PrimaryBlue,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = if (isSyncing) "…" else "Sync",
            style = MaterialTheme.typography.labelSmall,
            color = PrimaryBlue,
          )
        }
      }
    }
  }
}

@Composable
fun ServerSearchAndCountryBar(
  searchQuery: String,
  totalCount: Int,
  countryFilters: List<CountryFilterOption>,
  selectedCountry: String?,
  onSearchQueryChange: (String) -> Unit,
  onSelectCountryFilter: (String?) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OutlinedTextField(
      value = searchQuery,
      onValueChange = onSearchQueryChange,
      modifier = Modifier.fillMaxWidth().testTag("server_search_input"),
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      placeholder = {
        Text(
          text = stringResource(R.string.search_servers_hint),
          style = MaterialTheme.typography.bodyMedium,
          color = MutedSlate,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          tint = PrimaryBlue,
          modifier = Modifier.size(20.dp),
        )
      },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { onSearchQueryChange("") },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_search_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Clear search",
              tint = MutedSlate,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      },
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedContainerColor = PureWhite,
          unfocusedContainerColor = PureWhite,
          focusedBorderColor = PrimaryBlue,
          unfocusedBorderColor = OutlineIce,
          focusedTextColor = DeepNavy,
          unfocusedTextColor = DeepNavy,
        ),
    )

    if (countryFilters.size > 1) {
      LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        item(key = "all_countries") {
          CountryFilterChip(
            flag = "🌐",
            label = stringResource(R.string.filter_all_countries),
            count = totalCount,
            selected = selectedCountry == null,
            testTag = "country_filter_all",
            onClick = { onSelectCountryFilter(null) },
          )
        }
        items(items = countryFilters, key = { it.countryName }) { option ->
          CountryFilterChip(
            flag = option.flag,
            label = option.countryName,
            count = option.count,
            selected = selectedCountry == option.countryName,
            testTag = "country_filter_${option.countryName.lowercase().replace(' ', '_')}",
            onClick = { onSelectCountryFilter(option.countryName) },
          )
        }
      }
    }
  }
}

@Composable
private fun CountryFilterChip(
  flag: String,
  label: String,
  count: Int,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = if (selected) PrimaryBlue else PureWhite,
    border = BorderStroke(1.dp, if (selected) PrimaryBlue else OutlineIce),
    modifier =
      Modifier.heightIn(min = 36.dp)
        .clip(RoundedCornerShape(50))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(text = flag, fontSize = 14.sp)
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = if (selected) PureWhite else DeepNavy,
        maxLines = 1,
      )
      Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) PureWhite.copy(alpha = 0.2f) else SoftIceBlue,
      ) {
        Text(
          text = "$count",
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
          color = if (selected) PureWhite else PrimaryBlue,
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
      }
    }
  }
}

@Composable
fun ServerProfileCard(
  profile: VpnProfile,
  pingStatus: PingStatus,
  isSelected: Boolean,
  isActiveTunnel: Boolean,
  onSelect: () -> Unit,
) {
  Card(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onSelect)
        .testTag("server_card_${profile.id}"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border =
      BorderStroke(
        width = if (isSelected) 2.dp else 1.dp,
        color =
          when {
            isActiveTunnel -> ConnectedEmerald
            isSelected -> PrimaryBlue
            else -> OutlineIce
          },
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(modifier = Modifier.size(46.dp)) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .clip(RoundedCornerShape(14.dp))
              .background(
                when {
                  isActiveTunnel -> ConnectedSoft
                  isSelected -> SoftIceBlue
                  else -> AppBackground
                }
              ),
          contentAlignment = Alignment.Center,
        ) {
          Text(text = profile.locationFlag, fontSize = 24.sp)
        }
        if (isSelected || isActiveTunnel) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Selected server",
            tint = if (isActiveTunnel) ConnectedEmerald else PrimaryBlue,
            modifier =
              Modifier.size(16.dp)
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(PureWhite),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = profile.name,
          style = MaterialTheme.typography.titleMedium,
          color = DeepNavy,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${profile.endpointSummary} • ${profile.transportBadge}",
          style =
            MaterialTheme.typography.bodyMedium.copy(
              fontFamily = JetBrainsMonoFamily,
              fontSize = 11.5.sp,
            ),
          color = MutedSlate,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        ProtocolBadge(protocol = profile.protocol)
        PingBadge(status = pingStatus)
      }
    }
  }
}

@Composable
fun SyncingServersCard() {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border = BorderStroke(1.dp, OutlineIce),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      CircularProgressIndicator(color = PrimaryBlue)
      Text(
        text = stringResource(R.string.loading_subscription),
        style = MaterialTheme.typography.bodyMedium,
        color = MutedSlate,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun EmptyServersCard(onSync: () -> Unit) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border = BorderStroke(1.dp, OutlineIce),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier.size(56.dp).clip(CircleShape).background(SoftIceBlue),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.Dns,
          contentDescription = null,
          tint = PrimaryBlue,
          modifier = Modifier.size(28.dp),
        )
      }
      Text(
        text = stringResource(R.string.empty_servers_title),
        style = MaterialTheme.typography.titleMedium,
        color = DeepNavy,
        textAlign = TextAlign.Center,
      )
      Text(
        text = stringResource(R.string.empty_servers_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MutedSlate,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(4.dp))
      OutlinedButton(
        onClick = onSync,
        modifier = Modifier.heightIn(min = 48.dp).testTag("empty_sync_button"),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, PrimaryBlue),
      ) {
        Icon(
          imageVector = Icons.Rounded.Sync,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.action_sync_servers))
      }
    }
  }
}

@Composable
fun EmptyFilteredServersCard(onClearFilters: () -> Unit) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border = BorderStroke(1.dp, OutlineIce),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.SearchOff,
        contentDescription = null,
        tint = PrimaryBlue,
        modifier = Modifier.size(32.dp),
      )
      Text(
        text = stringResource(R.string.empty_filtered_title),
        style = MaterialTheme.typography.titleMedium,
        color = DeepNavy,
        textAlign = TextAlign.Center,
      )
      Text(
        text = stringResource(R.string.empty_filtered_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MutedSlate,
        textAlign = TextAlign.Center,
      )
      OutlinedButton(
        onClick = onClearFilters,
        modifier = Modifier.heightIn(min = 48.dp).testTag("reset_filters_button"),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, PrimaryBlue),
      ) {
        Text(stringResource(R.string.action_clear_filters))
      }
    }
  }
}

@Composable
fun PingBadge(status: PingStatus) {
  val (bg, fg, text) =
    when (status) {
      PingStatus.Idle -> Triple(AppBackground, MutedSlate, "-- ms")
      PingStatus.Measuring -> Triple(SoftIceBlue, PrimaryBlue, "...")
      PingStatus.Timeout -> Triple(ErrorSoft, ErrorCrimson, "Timeout")
      is PingStatus.Success -> {
        val ms = status.latencyMs
        when {
          ms < 120L -> Triple(ConnectedSoft, ConnectedEmerald, "$ms ms")
          ms <= 260L -> Triple(Color(0xFFFEF3C7), ConnectingAmber, "$ms ms")
          else -> Triple(ErrorSoft, ErrorCrimson, "$ms ms")
        }
      }
    }

  Surface(
    shape = RoundedCornerShape(8.dp),
    color = bg,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (status is PingStatus.Measuring) {
        CircularProgressIndicator(
          modifier = Modifier.size(10.dp),
          strokeWidth = 1.5.dp,
          color = fg,
        )
      }
      Text(
        text = text,
        style =
          MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
          ),
        color = fg,
      )
    }
  }
}

@Composable
fun ProtocolBadge(protocol: VpnProtocol) {
  val (bg, fg) =
    when (protocol) {
      VpnProtocol.VLESS -> SoftIceBlue to PrimaryBlue
      VpnProtocol.VMESS -> Color(0xFFE8F5E9) to Color(0xFF1B5E20)
      VpnProtocol.SHADOWSOCKS -> Color(0xFFEDE7F6) to Color(0xFF4527A0)
    }
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = bg,
    modifier = Modifier.testTag("protocol_badge_${protocol.name.lowercase()}"),
  ) {
    Text(
      text = protocol.displayName.uppercase(),
      style =
        MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 10.sp,
        ),
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}
