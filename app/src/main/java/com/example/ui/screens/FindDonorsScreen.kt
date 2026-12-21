package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.DonorEntity
import com.example.model.BloodGroup
import com.example.model.DonorWithDistance
import com.example.model.INDIA_CITY_PRESETS
import com.example.model.UserLocation
import com.example.ui.DonorFilterState
import com.example.ui.components.CallConsentDialog
import com.example.ui.components.DonorCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NearbyRadarMapCard
import com.example.ui.theme.CrimsonPrimary
import com.example.util.SecurityUtils

@Composable
fun FindDonorsScreen(
  userLocation: UserLocation,
  filterState: DonorFilterState,
  donors: List<DonorWithDistance>,
  isFetchingLocation: Boolean,
  onSelectBloodGroup: (String?) -> Unit,
  onSelectRadius: (Int?) -> Unit,
  onLocationQueryChange: (String) -> Unit,
  onToggleAvailableOnly: (Boolean) -> Unit,
  onUseGpsClick: () -> Unit,
  onSelectCityPreset: (String, String, Double, Double) -> Unit,
  onContactRequestSent: (DonorEntity) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var showCityPicker by remember { mutableStateOf(false) }
  var showLocationRationale by remember { mutableStateOf(false) }
  var selectedCallDonor by remember { mutableStateOf<DonorEntity?>(null) }

  val permissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
      val granted =
        result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
          result[Manifest.permission.ACCESS_FINE_LOCATION] == true
      if (granted) {
        onUseGpsClick()
      } else {
        onShowMessage("Location permission denied. Pick a city or district manually.")
      }
    }

  fun requestGpsLocation() {
    val hasCoarse =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val hasFine =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    if (hasCoarse || hasFine) {
      onUseGpsClick()
    } else {
      showLocationRationale = true
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Find Blood Donors",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "Available donors appear first, sorted nearest to your selected location.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Location Search Center Bar
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.LocationOn,
              contentDescription = null,
              tint = CrimsonPrimary,
              modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (userLocation.isGps) "GPS Location Active" else "Search Center",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = userLocation.label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
            }
            TextButton(
              onClick = { showCityPicker = true },
              modifier = Modifier.testTag("change_city_button"),
            ) {
              Text("Change City")
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { requestGpsLocation() },
              enabled = !isFetchingLocation,
              modifier = Modifier.weight(1f).height(48.dp).testTag("use_gps_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              if (isFetchingLocation) {
                CircularProgressIndicator(
                  modifier = Modifier.size(16.dp),
                  color = Color.White,
                  strokeWidth = 2.dp,
                )
              } else {
                Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
              }
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (isFetchingLocation) "Locating..." else "Use GPS")
            }
            OutlinedButton(
              onClick = { showCityPicker = true },
              modifier = Modifier.weight(1f).height(48.dp).testTag("pick_district_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text("Select Town/City")
            }
          }
        }
      }
    }

    // Village / City / District Search TextField
    item {
      OutlinedTextField(
        value = filterState.locationQuery,
        onValueChange = onLocationQueryChange,
        modifier = Modifier.fillMaxWidth().testTag("find_location_search_input"),
        placeholder = { Text("Search village, city, district, or donor...") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
          if (filterState.locationQuery.isNotBlank()) {
            IconButton(onClick = { onLocationQueryChange("") }) {
              Icon(Icons.Filled.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          ),
      )
    }

    // Blood Group Filter Chips
    item {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Blood Group",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            FilterChip(
              selected = filterState.bloodGroup == null,
              onClick = { onSelectBloodGroup(null) },
              label = { Text("All") },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = CrimsonPrimary,
                  selectedLabelColor = Color.White,
                ),
              modifier = Modifier.testTag("filter_group_all"),
            )
          }
          items(BloodGroup.entries) { bg ->
            FilterChip(
              selected = filterState.bloodGroup == bg.label,
              onClick = {
                onSelectBloodGroup(if (filterState.bloodGroup == bg.label) null else bg.label)
              },
              label = { Text(bg.label, fontWeight = FontWeight.SemiBold) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = CrimsonPrimary,
                  selectedLabelColor = Color.White,
                ),
              modifier = Modifier.testTag("filter_group_${bg.name}"),
            )
          }
        }
      }
    }

    // Radius Chips + Available Only toggle
    item {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Distance Radius",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val radii: List<Pair<Int?, String>> =
            listOf(5 to "5 km", 10 to "10 km", 20 to "20 km", 50 to "50 km", null to "All India")
          items(radii) { (km, label) ->
            FilterChip(
              selected = filterState.maxRadiusKm == km,
              onClick = { onSelectRadius(km) },
              label = { Text(label) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = CrimsonPrimary,
                ),
              modifier = Modifier.testTag("filter_radius_${km ?: "all"}"),
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Show available donors only",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
          )
          Switch(
            checked = filterState.availableOnly,
            onCheckedChange = onToggleAvailableOnly,
            modifier = Modifier.testTag("available_only_switch"),
          )
        }
      }
    }

    // Proximity Map Visualization
    item {
      NearbyRadarMapCard(
        userLocation = userLocation,
        donors = donors,
        activeRadiusKm = filterState.maxRadiusKm,
      )
    }

    item {
      Text(
        text = "${donors.size} matching donor${if (donors.size == 1) "" else "s"}",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
    }

    if (donors.isEmpty()) {
      item {
        EmptyStateView(
          title = "No donors match this radius",
          subtitle =
            "Try expanding the distance to 50 km or All India, or clearing the location filter.",
          actionLabel = "Search All India",
          onAction = {
            onSelectRadius(null)
            onLocationQueryChange("")
            onToggleAvailableOnly(false)
          },
        )
      }
    } else {
      items(donors, key = { it.donor.id }) { item ->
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
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }
  }

  if (showLocationRationale) {
    AlertDialog(
      onDismissRequest = { showLocationRationale = false },
      icon = { Icon(Icons.Filled.MyLocation, contentDescription = null, tint = CrimsonPrimary) },
      title = { Text("Allow Location Access?") },
      text = {
        Text(
          "LifeDrop uses your approximate foreground location only while searching, to calculate distance and sort nearby blood donors. Your location is never tracked in the background."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showLocationRationale = false
            permissionLauncher.launch(
              arrayOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
              )
            )
          }
        ) {
          Text("Continue")
        }
      },
      dismissButton = {
        TextButton(onClick = { showLocationRationale = false }) { Text("Not Now") }
      },
    )
  }

  if (showCityPicker) {
    AlertDialog(
      onDismissRequest = { showCityPicker = false },
      title = { Text("Select City / District") },
      text = {
        LazyColumn(modifier = Modifier.height(340.dp)) {
          items(INDIA_CITY_PRESETS) { city ->
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable {
                    onSelectCityPreset(city.name, city.state, city.latitude, city.longitude)
                    showCityPicker = false
                  }
                  .padding(vertical = 12.dp, horizontal = 4.dp)
            ) {
              Text(
                text = city.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = "${city.district}, ${city.state}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showCityPicker = false }) { Text("Close") }
      },
    )
  }

  selectedCallDonor?.let { donor ->
    CallConsentDialog(
      donor = donor,
      onDismiss = { selectedCallDonor = null },
      onConfirmRequest = { onContactRequestSent(donor) },
    )
  }
}
