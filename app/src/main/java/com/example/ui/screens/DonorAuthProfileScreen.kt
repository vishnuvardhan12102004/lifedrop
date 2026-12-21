package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.DonorEntity
import com.example.model.AvailabilityStatus
import com.example.model.BloodGroup
import com.example.model.INDIA_CITY_PRESETS
import com.example.model.INDIAN_STATES
import com.example.ui.components.AvailabilityPill
import com.example.ui.components.BloodGroupBadge
import com.example.ui.components.OnDeviceModeBanner
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonPrimary
import com.example.util.LocationHelper
import com.example.util.SecurityUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorAuthProfileScreen(
  currentDonor: DonorEntity?,
  initialTab: Int = 0, // 0 = Register, 1 = Login
  onSaveDonor:
    (
      existingId: Long,
      fullName: String,
      mobile: String,
      bloodGroup: String,
      state: String,
      district: String,
      villageOrCity: String,
      lat: Double,
      lon: Double,
      lastDonationDate: String,
      status: String,
      allowDirectCall: Boolean,
      allowNearbyAlerts: Boolean,
      consent: Boolean,
      pin: String,
      onComplete: (Boolean, String) -> Unit,
    ) -> Unit,
  onLogin: (mobile: String, pin: String, onResult: (Boolean, String) -> Unit) -> Unit,
  onUpdateAvailability: (AvailabilityStatus) -> Unit,
  onUpdatePrivacy: (Boolean, Boolean) -> Unit,
  onDeleteProfile: (Long) -> Unit,
  onSignOut: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  var isEditing by remember(currentDonor?.id) { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }
  var authTab by remember { mutableStateOf(initialTab) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text =
              when {
                currentDonor != null && !isEditing -> "My Donor Profile"
                isEditing -> "Update Donor Profile"
                authTab == 1 -> "Donor Login"
                else -> "Register as Donor"
              },
            fontWeight = FontWeight.Bold,
          )
        },
        navigationIcon = {
          IconButton(onClick = { if (isEditing) isEditing = false else onBack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          if (currentDonor != null && !isEditing) {
            IconButton(onClick = onSignOut) {
              Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out")
            }
          }
        },
      )
    }
  ) { innerPadding ->
    if (currentDonor != null && !isEditing) {
      DonorProfileView(
        donor = currentDonor,
        onEditClick = { isEditing = true },
        onStatusChange = onUpdateAvailability,
        onPrivacyChange = onUpdatePrivacy,
        onDeleteClick = { showDeleteConfirm = true },
        modifier = Modifier.padding(innerPadding),
      )
    } else if (currentDonor != null && isEditing) {
      DonorFormView(
        existingDonor = currentDonor,
        submitLabel = "Save Profile Changes",
        onSubmit = { name, mobile, group, state, district, village, lat, lon, lastDate, status, callConsent, alertConsent, consent, pin, onErr ->
          onSaveDonor(
            currentDonor.id,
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
            if (ok) isEditing = false else onErr(msg)
          }
        },
        modifier = Modifier.padding(innerPadding),
      )
    } else {
      LazyColumn(
        modifier =
          Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item { OnDeviceModeBanner() }
        item {
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
              selected = authTab == 0,
              onClick = { authTab = 0 },
              shape = SegmentedButtonDefaults.itemShape(0, 2),
              modifier = Modifier.testTag("auth_tab_register"),
            ) {
              Text("Register as Donor")
            }
            SegmentedButton(
              selected = authTab == 1,
              onClick = { authTab = 1 },
              shape = SegmentedButtonDefaults.itemShape(1, 2),
              modifier = Modifier.testTag("auth_tab_login"),
            ) {
              Text("Login")
            }
          }
        }
        item {
          if (authTab == 1) {
            LoginFormCard(onLogin = onLogin)
          } else {
            DonorFormCard(
              existingDonor = null,
              submitLabel = "Complete Donor Registration",
              onSubmit = { name, mobile, group, state, district, village, lat, lon, lastDate, status, callConsent, alertConsent, consent, pin, onErr ->
                onSaveDonor(
                  0L,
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
                  if (!ok) onErr(msg)
                }
              },
            )
          }
        }
      }
    }
  }

  if (showDeleteConfirm && currentDonor != null) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      icon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = CrimsonDark) },
      title = { Text("Delete Donor Profile?") },
      text = {
        Text("This permanently removes your donor record and privacy preferences from this device.")
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteProfile(currentDonor.id)
            showDeleteConfirm = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonDark),
        ) {
          Text("Delete Permanently")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun DonorProfileView(
  donor: DonorEntity,
  onEditClick: () -> Unit,
  onStatusChange: (AvailabilityStatus) -> Unit,
  onPrivacyChange: (Boolean, Boolean) -> Unit,
  onDeleteClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            BloodGroupBadge(bloodGroup = donor.bloodGroup)
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = donor.fullName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${donor.villageOrCity}, ${donor.district}, ${donor.state}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(6.dp))
              AvailabilityPill(statusKey = donor.availabilityStatus)
            }
          }
          Text(
            text = "Mobile (masked for privacy): ${SecurityUtils.maskPhone(donor.mobileNumber)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedButton(
            onClick = onEditClick,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("edit_profile_button"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Edit Profile & Location")
          }
        }
      }
    }

    // Availability Status Switcher
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Availability Status",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          AvailabilityStatus.entries.forEach { status ->
            val selected = donor.availabilityStatus == status.name
            Surface(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable { onStatusChange(status) }
                  .testTag("availability_option_${status.name}"),
              shape = RoundedCornerShape(12.dp),
              color = if (selected) CrimsonContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) CrimsonPrimary else MaterialTheme.colorScheme.outline),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = status.displayLabel,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  color = if (selected) CrimsonPrimary else MaterialTheme.colorScheme.onSurface,
                )
                if (selected) {
                  Icon(
                    Icons.Filled.VerifiedUser,
                    contentDescription = "Selected",
                    tint = CrimsonPrimary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                Icons.Filled.Info,
                contentDescription = null,
                tint = CrimsonPrimary,
                modifier = Modifier.size(18.dp),
              )
              Column {
                Text(
                  text = SecurityUtils.eligibilityMessage(donor.lastDonationDate),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = "Medical eligibility must always be confirmed by a doctor before donation.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }

    // Privacy & Consent Controls
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = CrimsonPrimary)
            Text(
              text = "Privacy & Consent Settings",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text("Allow Direct Calling", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
              Text(
                "Number stays hidden; emergencies open dialer directly.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = donor.allowDirectCall,
              onCheckedChange = { onPrivacyChange(it, donor.allowNearbyAlerts) },
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text("Nearby Emergency Alerts", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
              Text(
                "Consent to be matched for urgent requests in your area.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = donor.allowNearbyAlerts,
              onCheckedChange = { onPrivacyChange(donor.allowDirectCall, it) },
            )
          }
        }
      }
    }

    item {
      OutlinedButton(
        onClick = onDeleteClick,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonDark),
        border = BorderStroke(1.dp, CrimsonDark.copy(alpha = 0.5f)),
      ) {
        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Delete My Donor Profile")
      }
    }
  }
}

@Composable
private fun LoginFormCard(onLogin: (String, String, (Boolean, String) -> Unit) -> Unit) {
  var mobile by remember { mutableStateOf("") }
  var pin by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text(
        text = "Access Your Donor Account",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "Sign in with the mobile number and 4-digit PIN you registered on this device.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      OutlinedTextField(
        value = mobile,
        onValueChange = { mobile = it },
        label = { Text("Mobile Number") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("login_mobile_input"),
      )
      OutlinedTextField(
        value = pin,
        onValueChange = { pin = it.filter(Char::isDigit).take(6) },
        label = { Text("4-Digit PIN") },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("login_pin_input"),
      )
      errorText?.let {
        Text(text = it, color = CrimsonPrimary, style = MaterialTheme.typography.labelMedium)
      }
      Button(
        onClick = {
          errorText = null
          onLogin(mobile, pin) { ok, msg -> if (!ok) errorText = msg }
        },
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("login_submit_button"),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text("Sign In")
      }
    }
  }
}

@Composable
private fun DonorFormView(
  existingDonor: DonorEntity?,
  submitLabel: String,
  onSubmit:
    (
      name: String,
      mobile: String,
      group: String,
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
      onError: (String) -> Unit,
    ) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
  ) {
    item {
      DonorFormCard(
        existingDonor = existingDonor,
        submitLabel = submitLabel,
        onSubmit = onSubmit,
      )
    }
  }
}

@Composable
fun DonorFormCard(
  existingDonor: DonorEntity?,
  submitLabel: String,
  onSubmit:
    (
      name: String,
      mobile: String,
      group: String,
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
      onError: (String) -> Unit,
    ) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var fullName by remember { mutableStateOf(existingDonor?.fullName ?: "") }
  var mobile by remember { mutableStateOf(existingDonor?.mobileNumber ?: "") }
  var bloodGroup by remember { mutableStateOf(existingDonor?.bloodGroup ?: "O+") }
  var stateName by remember { mutableStateOf(existingDonor?.state ?: "Karnataka") }
  var district by remember { mutableStateOf(existingDonor?.district ?: "Bengaluru Urban") }
  var village by remember { mutableStateOf(existingDonor?.villageOrCity ?: "") }
  var lat by remember { mutableDoubleStateOf(existingDonor?.latitude ?: INDIA_CITY_PRESETS.first().latitude) }
  var lon by remember { mutableDoubleStateOf(existingDonor?.longitude ?: INDIA_CITY_PRESETS.first().longitude) }
  var lastDonationDate by remember { mutableStateOf(existingDonor?.lastDonationDate ?: "") }
  var status by remember { mutableStateOf(existingDonor?.availabilityStatus ?: AvailabilityStatus.AVAILABLE.name) }
  var allowDirectCall by remember { mutableStateOf(existingDonor?.allowDirectCall ?: true) }
  var allowNearbyAlerts by remember { mutableStateOf(existingDonor?.allowNearbyAlerts ?: true) }
  var consent by remember { mutableStateOf(existingDonor?.consentAccepted ?: false) }
  var pin by remember { mutableStateOf("") }
  var gpsNote by remember { mutableStateOf<String?>(null) }
  var errorText by remember { mutableStateOf<String?>(null) }
  var showStateMenu by remember { mutableStateOf(false) }

  val permLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
      if (res.values.any { it }) {
        scope.launch {
          val loc = LocationHelper.fetchCurrentLocation(context)
          if (loc != null) {
            lat = loc.latitude
            lon = loc.longitude
            gpsNote = "GPS coordinates captured safely"
          } else {
            gpsNote = "GPS unavailable — using city coordinates"
          }
        }
      } else {
        gpsNote = "Location permission declined"
      }
    }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      OutlinedTextField(
        value = fullName,
        onValueChange = { fullName = it },
        label = { Text("Full Name *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("reg_name_input"),
      )
      OutlinedTextField(
        value = mobile,
        onValueChange = { mobile = it },
        label = { Text("Mobile Number (kept private) *") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("reg_phone_input"),
      )

      Text("Blood Group *", style = MaterialTheme.typography.labelLarge)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(BloodGroup.entries) { bg ->
          FilterChip(
            selected = bloodGroup == bg.label,
            onClick = { bloodGroup = bg.label },
            label = { Text(bg.label, fontWeight = FontWeight.Bold) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = CrimsonPrimary,
                selectedLabelColor = Color.White,
              ),
          )
        }
      }

      // State Dropdown
      Surface(
        modifier = Modifier.fillMaxWidth().clickable { showStateMenu = true },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
          Text("State", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(stateName, style = MaterialTheme.typography.bodyLarge)
        }
        DropdownMenu(expanded = showStateMenu, onDismissRequest = { showStateMenu = false }) {
          INDIAN_STATES.forEach { st ->
            DropdownMenuItem(
              text = { Text(st) },
              onClick = {
                stateName = st
                showStateMenu = false
              },
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = district,
          onValueChange = { district = it },
          label = { Text("District") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = village,
          onValueChange = { village = it },
          label = { Text("Village / City") },
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("reg_city_input"),
        )
      }

      OutlinedButton(
        onClick = {
          val granted =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
              PackageManager.PERMISSION_GRANTED
          if (granted) {
            scope.launch {
              val loc = LocationHelper.fetchCurrentLocation(context)
              if (loc != null) {
                lat = loc.latitude
                lon = loc.longitude
                gpsNote = "GPS coordinates captured safely"
              }
            }
          } else {
            permLauncher.launch(
              arrayOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
              )
            )
          }
        },
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(gpsNote ?: "Attach GPS Location (Optional)")
      }

      OutlinedTextField(
        value = lastDonationDate,
        onValueChange = { lastDonationDate = it },
        label = { Text("Last Donation Date (YYYY-MM-DD)") },
        placeholder = { Text("Leave blank if first-time donor") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Text("Availability Status", style = MaterialTheme.typography.labelLarge)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(AvailabilityStatus.entries) { st ->
          FilterChip(
            selected = status == st.name,
            onClick = { status = st.name },
            label = { Text(st.shortLabel) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = CrimsonContainer,
                selectedLabelColor = CrimsonPrimary,
              ),
          )
        }
      }

      OutlinedTextField(
        value = pin,
        onValueChange = { pin = it.filter(Char::isDigit).take(6) },
        label = { Text(if (existingDonor == null) "Create 4-Digit Login PIN (Optional)" else "Change PIN (Optional)") },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Allow emergency dialer calls", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(checked = allowDirectCall, onCheckedChange = { allowDirectCall = it })
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Consent to nearby urgent alerts", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(checked = allowNearbyAlerts, onCheckedChange = { allowNearbyAlerts = it })
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
          checked = consent,
          onCheckedChange = { consent = it },
          modifier = Modifier.testTag("reg_consent_checkbox"),
        )
        Text(
          text = "I consent to store my donor profile for voluntary blood donation matching. My phone number will never be shown publicly.",
          style = MaterialTheme.typography.bodySmall,
        )
      }

      Text(
        text = "Medical eligibility (age 18–65, weight ≥ 45 kg, 90-day gap) must be confirmed before donating.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      errorText?.let {
        Text(text = it, color = CrimsonPrimary, style = MaterialTheme.typography.labelMedium)
      }

      Button(
        onClick = {
          errorText = null
          // Match coordinates to selected city/state preset if GPS wasn't changed
          val preset =
            INDIA_CITY_PRESETS.firstOrNull {
              it.name.equals(village.trim(), ignoreCase = true) ||
                it.district.equals(district.trim(), ignoreCase = true) ||
                it.state.equals(stateName, ignoreCase = true)
            }
          val finalLat = if (existingDonor == null && gpsNote == null && preset != null) preset.latitude else lat
          val finalLon = if (existingDonor == null && gpsNote == null && preset != null) preset.longitude else lon
          onSubmit(
            fullName,
            mobile,
            bloodGroup,
            stateName,
            district,
            village.ifBlank { district },
            finalLat,
            finalLon,
            lastDonationDate,
            status,
            allowDirectCall,
            allowNearbyAlerts,
            consent,
            pin,
          ) { msg -> errorText = msg }
        },
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("reg_submit_button"),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text(submitLabel)
      }
    }
  }
}
