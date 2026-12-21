package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CampEntity
import com.example.data.CampRegistrationEntity
import com.example.data.DonorEntity
import com.example.model.AvailabilityStatus
import com.example.model.BloodGroup
import com.example.ui.components.AvailabilityPill
import com.example.ui.components.BloodGroupBadge
import com.example.ui.components.OnDeviceModeBanner
import com.example.ui.components.StatTile
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonPrimary
import com.example.util.SecurityUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
  donors: List<DonorEntity>,
  camps: List<CampEntity>,
  registrations: List<CampRegistrationEntity>,
  bloodGroupCounts: Map<String, Pair<Int, Int>>,
  onSaveDonor:
    (
      existingId: Long,
      name: String,
      mobile: String,
      bloodGroup: String,
      state: String,
      district: String,
      village: String,
      lat: Double,
      lon: Double,
      lastDate: String,
      status: String,
      allowDirectCall: Boolean,
      allowNearbyAlerts: Boolean,
      consent: Boolean,
      pin: String,
      onComplete: (Boolean, String) -> Unit,
    ) -> Unit,
  onDeleteDonor: (Long) -> Unit,
  onCreateCamp:
    (
      title: String,
      organizer: String,
      dateText: String,
      timeText: String,
      venue: String,
      city: String,
      district: String,
      state: String,
      targetUnits: Int,
      contactPerson: String,
    ) -> Unit,
  onDeleteCamp: (Long) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  var selectedTab by remember { mutableIntStateOf(0) }
  var searchQuery by remember { mutableStateOf("") }
  var filterGroup by remember { mutableStateOf<String?>(null) }
  var editingDonor by remember { mutableStateOf<DonorEntity?>(null) }
  var showAddDonorDialog by remember { mutableStateOf(false) }
  var showCreateCampDialog by remember { mutableStateOf(false) }
  var pendingDeleteDonor by remember { mutableStateOf<DonorEntity?>(null) }

  val filteredDonors =
    remember(donors, searchQuery, filterGroup) {
      val q = searchQuery.trim().lowercase()
      donors.filter { d ->
        val matchesGroup = filterGroup == null || d.bloodGroup == filterGroup
        val matchesQuery =
          q.isBlank() ||
            d.fullName.lowercase().contains(q) ||
            d.villageOrCity.lowercase().contains(q) ||
            d.district.lowercase().contains(q) ||
            d.state.lowercase().contains(q)
        matchesGroup && matchesQuery
      }
    }

  val availableCount = donors.count { it.availabilityStatus == AvailabilityStatus.AVAILABLE.name }
  val maxGroupCount = (bloodGroupCounts.values.maxOfOrNull { it.first } ?: 1).coerceAtLeast(1)

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Admin Dashboard", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          if (selectedTab == 1) showCreateCampDialog = true else showAddDonorDialog = true
        },
        containerColor = CrimsonPrimary,
        contentColor = Color.White,
        modifier = Modifier.testTag("admin_fab"),
      ) {
        Icon(
          Icons.Filled.Add,
          contentDescription = if (selectedTab == 1) "Create camp" else "Add donor",
        )
      }
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding)
    ) {
      TabRow(selectedTabIndex = selectedTab) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Donors (${donors.size})") },
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Camps (${camps.size})") },
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = { Text("Signups (${registrations.size})") },
        )
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item { OnDeviceModeBanner() }

        // KPI Tiles
        item {
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("Total Donors", "${donors.size}", CrimsonPrimary, Modifier.weight(1f))
            StatTile("Available", "$availableCount", AvailableGreen, Modifier.weight(1f))
            StatTile("Camps", "${camps.size}", CrimsonDark, Modifier.weight(1f))
          }
        }

        // Blood-Group-Wise Bar Breakdown
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Blood-Group-Wise Donor Counts",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Row(
                modifier = Modifier.fillMaxWidth().height(92.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
              ) {
                BloodGroup.entries.forEach { bg ->
                  val total = bloodGroupCounts[bg.label]?.first ?: 0
                  val heightFraction = (total.toFloat() / maxGroupCount.toFloat()).coerceIn(0.08f, 1f)
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                  ) {
                    Text(
                      text = "$total",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                      modifier =
                        Modifier.width(20.dp)
                          .height((50 * heightFraction).dp)
                          .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                          .background(if (total > 0) CrimsonPrimary else CrimsonContainer)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = bg.label,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }

        when (selectedTab) {
          0 -> {
            item {
              OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search donors by name, village, district...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("admin_search_input"),
              )
            }
            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                  FilterChip(
                    selected = filterGroup == null,
                    onClick = { filterGroup = null },
                    label = { Text("All") },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonPrimary,
                        selectedLabelColor = Color.White,
                      ),
                  )
                }
                items(BloodGroup.entries) { bg ->
                  FilterChip(
                    selected = filterGroup == bg.label,
                    onClick = { filterGroup = if (filterGroup == bg.label) null else bg.label },
                    label = { Text(bg.label) },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonPrimary,
                        selectedLabelColor = Color.White,
                      ),
                  )
                }
              }
            }
            items(filteredDonors, key = { it.id }) { donor ->
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  BloodGroupBadge(bloodGroup = donor.bloodGroup, compact = true)
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = donor.fullName,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = "${donor.villageOrCity}, ${donor.district} • ${SecurityUtils.maskPhone(donor.mobileNumber)}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    AvailabilityPill(statusKey = donor.availabilityStatus)
                  }
                  IconButton(onClick = { editingDonor = donor }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit donor")
                  }
                  IconButton(onClick = { pendingDeleteDonor = donor }) {
                    Icon(
                      Icons.Filled.DeleteOutline,
                      contentDescription = "Delete donor",
                      tint = CrimsonDark,
                    )
                  }
                }
              }
            }
          }
          1 -> {
            items(camps, key = { it.id }) { camp ->
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = camp.title,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = "${camp.dateText} • ${camp.venue}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = "${camp.villageOrCity}, ${camp.district} • ${camp.registeredCount}/${camp.targetUnits} registered",
                      style = MaterialTheme.typography.labelSmall,
                      color = CrimsonPrimary,
                    )
                  }
                  IconButton(onClick = { onDeleteCamp(camp.id) }) {
                    Icon(
                      Icons.Filled.DeleteOutline,
                      contentDescription = "Delete camp",
                      tint = CrimsonDark,
                    )
                  }
                }
              }
            }
          }
          2 -> {
            if (registrations.isEmpty()) {
              item {
                Text(
                  text = "No new camp registrations recorded on this device yet.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(vertical = 24.dp),
                )
              }
            } else {
              items(registrations, key = { it.id }) { reg ->
                val campName = camps.find { it.id == reg.campId }?.title ?: "Donation Camp"
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    BloodGroupBadge(bloodGroup = reg.bloodGroup, compact = true)
                    Column(modifier = Modifier.weight(1f)) {
                      Text(reg.donorName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                      Text(
                        text = "$campName • ${reg.villageOrCity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      Text(
                        text = "Phone: ${SecurityUtils.maskPhone(reg.mobileNumber)} • Consent verified",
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
        item { Spacer(modifier = Modifier.height(72.dp)) }
      }
    }
  }

  if (showAddDonorDialog || editingDonor != null) {
    val target = editingDonor
    AlertDialog(
      onDismissRequest = {
        showAddDonorDialog = false
        editingDonor = null
      },
      title = { Text(if (target == null) "Add Camp Donor" else "Edit Donor Record") },
      text = {
        LazyColumn(modifier = Modifier.height(420.dp)) {
          item {
            DonorFormCard(
              existingDonor = target,
              submitLabel = if (target == null) "Add Donor" else "Update Donor",
              onSubmit = { name, mobile, group, state, district, village, lat, lon, lastDate, status, callConsent, alertConsent, consent, pin, onErr ->
                onSaveDonor(
                  target?.id ?: 0L,
                  name,
                  mobile,
                  group,
                  state,
                  district,
                  village,
                  lat,
                  lon,
                  lastDate,
                  status,
                  callConsent,
                  alertConsent,
                  consent,
                  pin,
                ) { ok, msg ->
                  if (ok) {
                    showAddDonorDialog = false
                    editingDonor = null
                  } else {
                    onErr(msg)
                  }
                }
              },
            )
          }
        }
      },
      confirmButton = {},
      dismissButton = {
        TextButton(
          onClick = {
            showAddDonorDialog = false
            editingDonor = null
          }
        ) {
          Text("Close")
        }
      },
    )
  }

  if (showCreateCampDialog) {
    CreateCampDialog(
      onDismiss = { showCreateCampDialog = false },
      onCreate = { title, org, date, time, venue, city, district, state, units, contact ->
        onCreateCamp(title, org, date, time, venue, city, district, state, units, contact)
        showCreateCampDialog = false
      },
    )
  }

  pendingDeleteDonor?.let { d ->
    AlertDialog(
      onDismissRequest = { pendingDeleteDonor = null },
      title = { Text("Remove ${d.fullName}?") },
      text = { Text("Removes this donor record upon request. This cannot be undone.") },
      confirmButton = {
        Button(
          onClick = {
            onDeleteDonor(d.id)
            pendingDeleteDonor = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonDark),
        ) {
          Text("Remove")
        }
      },
      dismissButton = { TextButton(onClick = { pendingDeleteDonor = null }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun CreateCampDialog(
  onDismiss: () -> Unit,
  onCreate: (String, String, String, String, String, String, String, String, Int, String) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var organizer by remember { mutableStateOf("") }
  var dateText by remember { mutableStateOf("15 Jan 2027") }
  var timeText by remember { mutableStateOf("9:00 AM – 3:00 PM") }
  var venue by remember { mutableStateOf("") }
  var city by remember { mutableStateOf("") }
  var district by remember { mutableStateOf("") }
  var state by remember { mutableStateOf("Karnataka") }
  var targetUnits by remember { mutableStateOf("100") }
  var contact by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Create Blood Donation Camp") },
    text = {
      LazyColumn(
        modifier = Modifier.height(360.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        item {
          OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Camp Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
          OutlinedTextField(value = organizer, onValueChange = { organizer = it }, label = { Text("Organizer *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text("Date") }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = targetUnits, onValueChange = { targetUnits = it.filter(Char::isDigit) }, label = { Text("Target") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.6f))
          }
        }
        item {
          OutlinedTextField(value = timeText, onValueChange = { timeText = it }, label = { Text("Timings") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
          OutlinedTextField(value = venue, onValueChange = { venue = it }, label = { Text("Venue *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Village / City") }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("District") }, singleLine = true, modifier = Modifier.weight(1f))
          }
        }
        item {
          OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
          OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Coordinator Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank() && venue.isNotBlank()) {
            onCreate(
              title,
              organizer.ifBlank { "Community Organizer" },
              dateText,
              timeText,
              venue,
              city.ifBlank { district },
              district,
              state,
              targetUnits.toIntOrNull() ?: 100,
              contact,
            )
          }
        }
      ) {
        Text("Create Camp")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
