package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DonorEntity
import com.example.model.AvailabilityStatus
import com.example.model.DonorWithDistance
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenContainer
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.TempAmber
import com.example.ui.theme.TempAmberContainer
import com.example.ui.theme.UnavailableSlate
import com.example.ui.theme.UnavailableSlateContainer
import com.example.util.LocationHelper
import com.example.util.SecurityUtils

@Composable
fun LifeDropLogo(modifier: Modifier = Modifier) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier =
        Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(CrimsonPrimary),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.Bloodtype,
        contentDescription = "LifeDrop Logo",
        tint = Color.White,
        modifier = Modifier.size(22.dp),
      )
    }
    Column {
      Text(
        text = "LifeDrop",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
fun BloodGroupBadge(
  bloodGroup: String,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  Box(
    modifier =
      modifier
        .size(if (compact) 42.dp else 52.dp)
        .clip(RoundedCornerShape(if (compact) 12.dp else 16.dp))
        .background(CrimsonContainer),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = bloodGroup,
      style =
        if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = CrimsonPrimary,
    )
  }
}

@Composable
fun AvailabilityPill(statusKey: String, modifier: Modifier = Modifier) {
  val status = AvailabilityStatus.fromKey(statusKey)
  val (bg, fg, icon) =
    when (status) {
      AvailabilityStatus.AVAILABLE ->
        Triple(AvailableGreenContainer, AvailableGreen, Icons.Filled.CheckCircle)
      AvailabilityStatus.TEMP_UNAVAILABLE ->
        Triple(TempAmberContainer, TempAmber, Icons.Filled.Schedule)
      AvailabilityStatus.NOT_AVAILABLE ->
        Triple(UnavailableSlateContainer, UnavailableSlate, Icons.Filled.Info)
    }
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(999.dp),
    color = bg,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(13.dp),
      )
      Text(
        text = status.shortLabel,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun OnDeviceModeBanner(modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.CloudOff,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = "On-device mode — data is stored locally on this phone. Sample directory entries are included for quick testing.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun DonorCard(
  item: DonorWithDistance,
  onCallClick: (DonorEntity) -> Unit,
  onOpenMaps: (DonorEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val donor = item.donor
  Card(
    modifier = modifier.fillMaxWidth().testTag("donor_card_${donor.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        BloodGroupBadge(bloodGroup = donor.bloodGroup)
        Column(modifier = Modifier.weight(1f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = donor.fullName,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            AvailabilityPill(statusKey = donor.availabilityStatus)
          }
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = "${donor.villageOrCity}, ${donor.district}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${LocationHelper.formatDistance(item.distanceKm)}  •  ${donor.state}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.EventAvailable,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text =
            if (donor.lastDonationDate.isBlank()) "First-time voluntary donor"
            else "Last donated: ${donor.lastDonationDate}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(12.dp),
          )
          Text(
            text = "Number hidden",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (donor.isSample) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Sample directory profile • Confirm eligibility medically",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = { onOpenMaps(donor) },
          modifier = Modifier.height(48.dp).testTag("map_donor_btn_${donor.id}"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Map,
            contentDescription = "Open area in maps",
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Map")
        }
        Button(
          onClick = { onCallClick(donor) },
          modifier = Modifier.weight(1f).height(48.dp).testTag("call_donor_btn_${donor.id}"),
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor =
                if (donor.allowDirectCall) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
              contentColor =
                if (donor.allowDirectCall) Color.White
                else MaterialTheme.colorScheme.onSurface,
            ),
        ) {
          Icon(
            imageVector =
              if (donor.allowDirectCall) Icons.Filled.Call else Icons.Filled.NotificationsActive,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (donor.allowDirectCall) "Call Donor" else "Request Contact")
        }
      }
    }
  }
}

@Composable
fun CallConsentDialog(
  donor: DonorEntity,
  onDismiss: () -> Unit,
  onConfirmRequest: () -> Unit,
) {
  val context = LocalContext.current
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Filled.Shield,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = {
      Text(
        text =
          if (donor.allowDirectCall) "Contact ${donor.fullName}"
          else "Contact Consent Protected",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (donor.allowDirectCall) {
          Text(
            text =
              "For donor privacy, mobile numbers are never displayed publicly in LifeDrop. Pressing Open Dialer transfers your call securely to your phone's dialer because this donor consented to emergency calls.",
            style = MaterialTheme.typography.bodyMedium,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = CrimsonPrimary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Confirm medical eligibility & cross-match at a licensed blood bank before transfusion.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
          if (donor.isSample) {
            Text(
              text = "Note: This is a sample directory entry using a placeholder number (${SecurityUtils.maskPhone(donor.mobileNumber)}).",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else {
          Text(
            text =
              "${donor.fullName} has chosen to keep direct calling private. You can log a respectful emergency callback alert so authorized camp/admin coordinators can follow up with consent.",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }
    },
    confirmButton = {
      if (donor.allowDirectCall) {
        Button(
          onClick = {
            SecurityUtils.openDialer(context, donor.mobileNumber)
            onDismiss()
          },
          modifier = Modifier.testTag("confirm_dial_donor_button"),
        ) {
          Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Open Dialer")
        }
      } else {
        Button(
          onClick = {
            onConfirmRequest()
            onDismiss()
          },
          modifier = Modifier.testTag("confirm_contact_request_button"),
        ) {
          Text("Send Callback Request")
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun SectionHeader(
  title: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onBackground,
    )
    if (actionLabel != null && onAction != null) {
      Text(
        text = actionLabel,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier =
          Modifier.clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onAction)
            .padding(horizontal = 8.dp, vertical = 10.dp),
      )
    }
  }
}

@Composable
fun StatTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Box(
        modifier = Modifier.size(10.dp).clip(CircleShape).background(accent),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun EmptyStateView(
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth().padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier =
        Modifier.size(64.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.Bloodtype,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(32.dp),
      )
    }
    Spacer(modifier = Modifier.height(14.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (actionLabel != null && onAction != null) {
      Spacer(modifier = Modifier.height(16.dp))
      Button(onClick = onAction) { Text(actionLabel) }
    }
  }
}
