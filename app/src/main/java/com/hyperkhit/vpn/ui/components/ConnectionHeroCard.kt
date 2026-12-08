package com.hyperkhit.vpn.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hyperkhit.vpn.R
import com.hyperkhit.vpn.model.ConnectionState
import com.hyperkhit.vpn.model.PingStatus
import com.hyperkhit.vpn.ui.MainUiState
import com.hyperkhit.vpn.ui.theme.AccentBlue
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
import com.hyperkhit.vpn.util.TrafficFormatter
import com.hyperkhit.vpn.vpn.TrafficStats
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun ConnectionHeroCard(
  uiState: MainUiState,
  onToggleConnection: () -> Unit,
) {
  val selectedProfile = uiState.selectedProfile
  val state = uiState.connectionState
  val selectedPing =
    selectedProfile?.let { uiState.pingMap[it.id] ?: PingStatus.Idle } ?: PingStatus.Idle

  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(state, uiState.connectedSinceMillis) {
    if (state == ConnectionState.CONNECTED && uiState.connectedSinceMillis != null) {
      while (true) {
        nowMillis = System.currentTimeMillis()
        delay(1_000L)
      }
    }
  }

  val elapsedText =
    if (state == ConnectionState.CONNECTED && uiState.connectedSinceMillis != null) {
      formatElapsedTime((nowMillis - uiState.connectedSinceMillis).coerceAtLeast(0L))
    } else {
      null
    }

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(28.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border = BorderStroke(1.dp, OutlineIce),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(PureWhite, SoftIceBlue.copy(alpha = 0.45f))
            )
          )
          .padding(horizontal = 20.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      ConnectionStatusIndicator(state = state, elapsedText = elapsedText)

      AnimatedConnectButton(
        state = state,
        enabled = selectedProfile != null || state != ConnectionState.DISCONNECTED,
        onClick = onToggleConnection,
      )

      AnimatedVisibility(
        visible = state == ConnectionState.CONNECTED,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        TrafficMeterRow(trafficStats = uiState.trafficStats)
      }

      if (selectedProfile != null) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = PureWhite,
          border = BorderStroke(1.dp, OutlineIce),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier =
                Modifier.size(42.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(SoftIceBlue),
              contentAlignment = Alignment.Center,
            ) {
              Text(text = selectedProfile.locationFlag, fontSize = 22.sp)
            }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = selectedProfile.name,
                style = MaterialTheme.typography.titleMedium,
                color = DeepNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${selectedProfile.endpointSummary} • ${selectedProfile.transportBadge}",
                style =
                  MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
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
              ProtocolBadge(protocol = selectedProfile.protocol)
              PingBadge(status = selectedPing)
            }
          }
        }
      } else {
        Text(
          text =
            if (uiState.isSyncing) {
              stringResource(R.string.loading_subscription)
            } else {
              stringResource(R.string.empty_servers_subtitle)
            },
          style = MaterialTheme.typography.bodyMedium,
          color = MutedSlate,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 12.dp),
        )
      }
    }
  }
}

@Composable
private fun TrafficMeterRow(trafficStats: TrafficStats) {
  Row(
    modifier = Modifier.fillMaxWidth().testTag("live_traffic_meter"),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    TrafficStatCard(
      modifier = Modifier.weight(1f),
      icon = Icons.Rounded.ArrowUpward,
      iconTint = PrimaryBlue,
      iconBg = SoftIceBlue,
      label = stringResource(R.string.traffic_upload_label),
      speedText = TrafficFormatter.formatSpeed(trafficStats.uploadSpeedBytesPerSec),
      totalText =
        "${stringResource(R.string.traffic_used_prefix)} ${TrafficFormatter.formatBytes(trafficStats.totalUploadBytes)}",
    )
    TrafficStatCard(
      modifier = Modifier.weight(1f),
      icon = Icons.Rounded.ArrowDownward,
      iconTint = ConnectedEmerald,
      iconBg = ConnectedSoft,
      label = stringResource(R.string.traffic_download_label),
      speedText = TrafficFormatter.formatSpeed(trafficStats.downloadSpeedBytesPerSec),
      totalText =
        "${stringResource(R.string.traffic_used_prefix)} ${TrafficFormatter.formatBytes(trafficStats.totalDownloadBytes)}",
    )
  }
}

@Composable
private fun TrafficStatCard(
  modifier: Modifier = Modifier,
  icon: ImageVector,
  iconTint: Color,
  iconBg: Color,
  label: String,
  speedText: String,
  totalText: String,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, OutlineIce),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(iconBg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = iconTint,
          modifier = Modifier.size(18.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = speedText,
          style =
            MaterialTheme.typography.labelLarge.copy(
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
            ),
          color = DeepNavy,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = totalText,
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontFamily = JetBrainsMonoFamily,
              fontSize = 10.5.sp,
            ),
          color = MutedSlate,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun ConnectionStatusIndicator(
  state: ConnectionState,
  elapsedText: String?,
) {
  val (pillBg, dotColor, label) =
    when (state) {
      ConnectionState.CONNECTED ->
        Triple(ConnectedSoft, ConnectedEmerald, stringResource(R.string.status_connected))
      ConnectionState.CONNECTING ->
        Triple(SoftIceBlue, ConnectingAmber, stringResource(R.string.status_connecting))
      ConnectionState.ERROR ->
        Triple(ErrorSoft, ErrorCrimson, stringResource(R.string.status_error))
      ConnectionState.DISCONNECTED ->
        Triple(SoftIceBlue, MutedSlate, stringResource(R.string.status_disconnected))
    }

  val infiniteTransition = rememberInfiniteTransition(label = "status_dot")
  val dotScale by
    infiniteTransition.animateFloat(
      initialValue = 0.85f,
      targetValue = 1.25f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "dot_scale",
    )

  Surface(
    shape = RoundedCornerShape(50),
    color = pillBg,
    border = BorderStroke(1.dp, dotColor.copy(alpha = 0.28f)),
    modifier = Modifier.testTag("connection_status_pill"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val activePulse =
        state == ConnectionState.CONNECTED || state == ConnectionState.CONNECTING
      Box(
        modifier =
          Modifier.size(10.dp)
            .scale(if (activePulse) dotScale else 1f)
            .clip(CircleShape)
            .background(dotColor)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (state == ConnectionState.ERROR) ErrorCrimson else DeepNavy,
      )
      if (elapsedText != null) {
        Text(
          text = "• $elapsedText",
          style =
            MaterialTheme.typography.labelLarge.copy(
              fontFamily = JetBrainsMonoFamily,
              fontSize = 13.sp,
            ),
          color = ConnectedEmerald,
        )
      }
    }
  }
}

@Composable
private fun AnimatedConnectButton(
  state: ConnectionState,
  enabled: Boolean,
  onClick: () -> Unit,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "connect_halo")
  val pulseScale by
    infiniteTransition.animateFloat(
      initialValue = 1f,
      targetValue = 1.15f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1400, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "halo_scale",
    )
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.35f,
      targetValue = 0.08f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1400, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "halo_alpha",
    )
  val spinnerRotation by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1100, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "spinner_rotation",
    )

  val buttonScale by
    animateFloatAsState(
      targetValue =
        when (state) {
          ConnectionState.CONNECTED -> 1.03f
          ConnectionState.CONNECTING -> 0.97f
          else -> 1f
        },
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "button_scale",
    )

  val primaryCoreColor by
    animateColorAsState(
      targetValue =
        when (state) {
          ConnectionState.CONNECTED -> ConnectedEmerald
          ConnectionState.CONNECTING -> AccentBlue
          ConnectionState.ERROR -> ErrorCrimson
          ConnectionState.DISCONNECTED -> PrimaryBlue
        },
      animationSpec = tween(280),
      label = "core_color",
    )
  val secondaryCoreColor by
    animateColorAsState(
      targetValue =
        when (state) {
          ConnectionState.CONNECTED -> Color(0xFF057A55)
          ConnectionState.CONNECTING -> PrimaryBlue
          ConnectionState.ERROR -> Color(0xFFB71C1C)
          ConnectionState.DISCONNECTED -> AccentBlue
        },
      animationSpec = tween(280),
      label = "secondary_core_color",
    )

  val haloColor =
    when (state) {
      ConnectionState.CONNECTED -> ConnectedEmerald
      ConnectionState.CONNECTING -> AccentBlue
      else -> PrimaryBlue
    }

  Box(
    modifier = Modifier.size(176.dp),
    contentAlignment = Alignment.Center,
  ) {
    if (state == ConnectionState.CONNECTED || state == ConnectionState.CONNECTING) {
      Box(
        modifier =
          Modifier.size(160.dp)
            .scale(pulseScale)
            .clip(CircleShape)
            .background(haloColor.copy(alpha = pulseAlpha))
      )
    } else {
      Box(
        modifier =
          Modifier.size(156.dp)
            .clip(CircleShape)
            .background(SoftIceBlue)
      )
    }

    if (state == ConnectionState.CONNECTING) {
      Canvas(modifier = Modifier.size(152.dp)) {
        drawArc(
          color = AccentBlue,
          startAngle = spinnerRotation,
          sweepAngle = 110f,
          useCenter = false,
          style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
        )
      }
    }

    Box(
      modifier =
        Modifier.size(134.dp)
          .scale(buttonScale)
          .shadow(
            elevation = if (state == ConnectionState.CONNECTED) 14.dp else 8.dp,
            shape = CircleShape,
            ambientColor = primaryCoreColor,
            spotColor = primaryCoreColor,
          )
          .clip(CircleShape)
          .background(
            brush = Brush.linearGradient(listOf(primaryCoreColor, secondaryCoreColor)),
            alpha = if (enabled) 1f else 0.55f,
          )
          .clickable(
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
          )
          .testTag("connect_toggle_button"),
      contentAlignment = Alignment.Center,
    ) {
      AnimatedContent(
        targetState = state,
        label = "button_icon_label",
      ) { currentState ->
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          val icon =
            when (currentState) {
              ConnectionState.CONNECTED -> Icons.Rounded.VerifiedUser
              ConnectionState.CONNECTING -> Icons.Rounded.Shield
              else -> Icons.Rounded.PowerSettingsNew
            }
          val labelText =
            when (currentState) {
              ConnectionState.CONNECTED -> stringResource(R.string.action_disconnect)
              ConnectionState.CONNECTING -> stringResource(R.string.action_connecting)
              else -> stringResource(R.string.action_connect)
            }
          Icon(
            imageVector = icon,
            contentDescription = labelText,
            tint = PureWhite,
            modifier = Modifier.size(38.dp),
          )
          Text(
            text = labelText,
            style = MaterialTheme.typography.labelLarge,
            color = PureWhite,
          )
        }
      }
    }
  }
}

private fun formatElapsedTime(millis: Long): String {
  val totalSeconds = millis / 1000L
  val hours = totalSeconds / 3600L
  val minutes = (totalSeconds % 3600L) / 60L
  val seconds = totalSeconds % 60L
  return if (hours > 0) {
    String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
  } else {
    String.format(Locale.US, "%02d:%02d", minutes, seconds)
  }
}
