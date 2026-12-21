package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DonorEntity
import com.example.model.BloodGroup
import com.example.model.DonorWithDistance
import com.example.ui.components.CallConsentDialog
import com.example.ui.components.DonorCard
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenContainer
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.util.SecurityUtils

@Composable
fun BloodGroupsScreen(
  donorsWithDistance: List<DonorWithDistance>,
  bloodGroupCounts: Map<String, Pair<Int, Int>>,
  onOpenInFind: (String) -> Unit,
  onContactRequestSent: (DonorEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var selectedGroup by remember { mutableStateOf(BloodGroup.O_POS) }
  var callTarget by remember { mutableStateOf<DonorEntity?>(null) }

  val matching =
    remember(donorsWithDistance, selectedGroup) {
      donorsWithDistance.filter { it.donor.bloodGroup == selectedGroup.label }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column {
        Text(
          text = "Blood Groups",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Tap any blood group to inspect compatibility and nearby registered donors.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // 4x2 grid of all 8 blood groups
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BloodGroup.entries.chunked(2).forEach { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            pair.forEach { bg ->
              val (total, available) = bloodGroupCounts[bg.label] ?: (0 to 0)
              val isSelected = selectedGroup == bg
              Card(
                modifier =
                  Modifier.weight(1f)
                    .clickable { selectedGroup = bg }
                    .testTag("blood_group_tile_${bg.name}"),
                shape = RoundedCornerShape(18.dp),
                colors =
                  CardDefaults.cardColors(
                    containerColor =
                      if (isSelected) CrimsonPrimary else MaterialTheme.colorScheme.surface
                  ),
                border =
                  BorderStroke(
                    width = if (isSelected) 0.dp else 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.8f),
                  ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                          if (isSelected) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f)
                          else CrimsonContainer
                        ),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = bg.label,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color =
                        if (isSelected) androidx.compose.ui.graphics.Color.White else CrimsonPrimary,
                    )
                  }
                  Column {
                    Text(
                      text = "$total donors",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color =
                        if (isSelected) androidx.compose.ui.graphics.Color.White
                        else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "$available available",
                      style = MaterialTheme.typography.labelSmall,
                      color =
                        if (isSelected) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f)
                        else AvailableGreen,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // Compatibility Details Card for selected group
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Bloodtype,
                contentDescription = null,
                tint = CrimsonPrimary,
              )
              Text(
                text = "Group ${selectedGroup.label} Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
            Surface(shape = RoundedCornerShape(999.dp), color = AvailableGreenContainer) {
              Text(
                text = selectedGroup.rarityNote,
                style = MaterialTheme.typography.labelSmall,
                color = AvailableGreen,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Can Donate To",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = selectedGroup.canDonateTo.joinToString(", "),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Can Receive From",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = selectedGroup.canReceiveFrom.joinToString(", "),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = "Hospital cross-match is always required before transfusion.",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Matching ${selectedGroup.label} Donors (${matching.size})",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "Filter on Map",
          style = MaterialTheme.typography.labelLarge,
          color = CrimsonPrimary,
          modifier =
            Modifier.clip(RoundedCornerShape(8.dp))
              .clickable { onOpenInFind(selectedGroup.label) }
              .padding(horizontal = 8.dp, vertical = 10.dp),
        )
      }
    }

    if (matching.isEmpty()) {
      item {
        EmptyStateView(
          title = "No ${selectedGroup.label} donors yet",
          subtitle = "Share LifeDrop in your village or city to register more voluntary donors.",
        )
      }
    } else {
      items(matching, key = { it.donor.id }) { item ->
        DonorCard(
          item = item,
          onCallClick = { callTarget = it },
          onOpenMaps = { donor ->
            SecurityUtils.openMapsLocation(
              context,
              donor.latitude,
              donor.longitude,
              "${donor.villageOrCity}, ${donor.district}",
            )
          },
        )
      }
    }
  }

  callTarget?.let { donor ->
    CallConsentDialog(
      donor = donor,
      onDismiss = { callTarget = null },
      onConfirmRequest = { onContactRequestSent(donor) },
    )
  }
}
