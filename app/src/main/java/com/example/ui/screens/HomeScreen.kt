package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DonorEntity
import com.example.model.AvailabilityStatus
import com.example.model.BloodGroup
import com.example.model.DonorWithDistance
import com.example.model.UserLocation
import com.example.ui.components.CallConsentDialog
import com.example.ui.components.DonorCard
import com.example.ui.components.LifeDropLogo
import com.example.ui.components.OnDeviceModeBanner
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonPrimary
import com.example.util.SecurityUtils

@Composable
fun HomeScreen(
  userLocation: UserLocation,
  donorsWithDistance: List<DonorWithDistance>,
  bloodGroupCounts: Map<String, Pair<Int, Int>>,
  activeEmergencyCount: Int,
  onFindDonors: () -> Unit,
  onBecomeDonor: () -> Unit,
  onSelectBloodGroup: (String) -> Unit,
  onOpenEmergency: () -> Unit,
  onOpenAdmin: () -> Unit,
  onContactRequestSent: (DonorEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var selectedCallDonor by remember { mutableStateOf<DonorEntity?>(null) }

  val totalDonors = donorsWithDistance.size
  val availableDonors =
    donorsWithDistance.count { it.donor.availabilityStatus == AvailabilityStatus.AVAILABLE.name }
  val nearbyPreview =
    remember(donorsWithDistance) {
      donorsWithDistance
        .filter { it.donor.availabilityStatus == AvailabilityStatus.AVAILABLE.name }
        .take(4)
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Top Header Bar
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        LifeDropLogo()
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.clickable(onClick = onFindDonors),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = "Search location",
                tint = CrimsonPrimary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = userLocation.label.substringBefore(","),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
          IconButton(
            onClick = onOpenAdmin,
            modifier = Modifier.testTag("home_admin_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.AdminPanelSettings,
              contentDescription = "Admin Dashboard",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Hero Card with Editorial Illustration
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
      ) {
        Column {
          Box(modifier = Modifier.fillMaxWidth().height(172.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_hero_banner),
              contentDescription = "Community blood donors united",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.horizontalGradient(
                      colors =
                        listOf(
                          Color.White.copy(alpha = 0.96f),
                          Color.White.copy(alpha = 0.72f),
                          Color.Transparent,
                        )
                    )
                  )
            )
            Column(
              modifier = Modifier.align(Alignment.CenterStart).padding(18.dp).fillMaxWidth(0.68f),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = CrimsonContainer,
              ) {
                Text(
                  text = "$availableDonors available now",
                  style = MaterialTheme.typography.labelSmall,
                  color = CrimsonPrimary,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Text(
                text = "Donate Blood,\nSave Lives",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1D21),
              )
              Text(
                text = "Fast, privacy-safe donor discovery across villages, towns & cities in India.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF4A515E),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onFindDonors,
              modifier = Modifier.weight(1f).height(50.dp).testTag("home_find_donors_button"),
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Find Donors", maxLines = 1)
            }
            OutlinedButton(
              onClick = onBecomeDonor,
              modifier = Modifier.weight(1f).height(50.dp).testTag("home_become_donor_button"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            ) {
              Icon(
                Icons.Filled.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Donate", maxLines = 1)
            }
          }
        }
      }
    }

    // Emergency Blood Request Callout
    item {
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenEmergency)
            .testTag("home_emergency_banner"),
        color = CrimsonPrimary,
        shape = RoundedCornerShape(18.dp),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Emergency,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(24.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Emergency Blood Request",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            Text(
              text =
                if (activeEmergencyCount > 0)
                  "$activeEmergencyCount active request(s) • Post urgent need or find matches"
                else "Need blood urgently? Alert & match nearby available donors",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.9f),
            )
          }
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open emergency request",
            tint = Color.White,
          )
        }
      }
    }

    // Quick Stats Row
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        HomeMiniKpi(
          title = "Total Donors",
          value = "$totalDonors",
          dotColor = CrimsonPrimary,
          modifier = Modifier.weight(1f),
        )
        HomeMiniKpi(
          title = "Available",
          value = "$availableDonors",
          dotColor = AvailableGreen,
          modifier = Modifier.weight(1f),
        )
        HomeMiniKpi(
          title = "Groups",
          value = "8",
          dotColor = CrimsonDark,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Blood Group Statistics Grid (2 rows of 4)
    item {
      SectionHeader(
        title = "Blood Group Directory",
        actionLabel = "View all",
        onAction = onFindDonors,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BloodGroup.entries.chunked(4).forEach { rowGroups ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowGroups.forEach { bg ->
              val (total, avail) = bloodGroupCounts[bg.label] ?: (0 to 0)
              Card(
                modifier =
                  Modifier.weight(1f)
                    .clickable { onSelectBloodGroup(bg.label) }
                    .testTag("home_blood_group_${bg.name}"),
                shape = RoundedCornerShape(14.dp),
                colors =
                  CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border =
                  BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = bg.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CrimsonPrimary,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "$total donors",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "$avail ready",
                    style = MaterialTheme.typography.labelSmall,
                    color = AvailableGreen,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Nearby Available Donors Section
    item {
      SectionHeader(
        title = "Nearby Available Donors",
        actionLabel = "Search map",
        onAction = onFindDonors,
      )
    }

    items(nearbyPreview, key = { it.donor.id }) { item ->
      DonorCard(
        item = item,
        onCallClick = { selectedCallDonor = it },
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

    item {
      OnDeviceModeBanner()
      Spacer(modifier = Modifier.height(8.dp))
    }
  }

  selectedCallDonor?.let { donor ->
    CallConsentDialog(
      donor = donor,
      onDismiss = { selectedCallDonor = null },
      onConfirmRequest = { onContactRequestSent(donor) },
    )
  }
}

@Composable
private fun HomeMiniKpi(
  title: String,
  value: String,
  dotColor: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        Text(
          text = title,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
