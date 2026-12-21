package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CampEntity
import com.example.model.BloodGroup
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenContainer
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary

@Composable
fun CampsScreen(
  camps: List<CampEntity>,
  defaultName: String,
  defaultMobile: String,
  defaultBloodGroup: String,
  defaultCity: String,
  onRegisterForCamp:
    (
      campId: Long,
      name: String,
      bloodGroup: String,
      mobile: String,
      city: String,
      consent: Boolean,
      onResult: (Boolean, String) -> Unit,
    ) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedCamp by remember { mutableStateOf<CampEntity?>(null) }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Donation Camps",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "Join verified community blood donation drives across India.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
      ) {
        Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_camp_banner),
            contentDescription = "Blood donation camp pavilion",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }

    if (camps.isEmpty()) {
      item {
        EmptyStateView(
          title = "No upcoming camps listed",
          subtitle = "Authorized organizers can add new camps in the Admin Dashboard.",
        )
      }
    } else {
      items(camps, key = { it.id }) { camp ->
        val progress =
          (camp.registeredCount.toFloat() / camp.targetUnits.coerceAtLeast(1).toFloat()).coerceIn(
            0f,
            1f,
          )
        Card(
          modifier = Modifier.fillMaxWidth().testTag("camp_card_${camp.id}"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (camp.isActive) AvailableGreenContainer else CrimsonContainer,
              ) {
                Text(
                  text = if (camp.isActive) "Open for Registration" else "Closed",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = if (camp.isActive) AvailableGreen else CrimsonPrimary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Text(
                text = camp.organizer,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Text(
              text = camp.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  Icons.Filled.CalendarMonth,
                  contentDescription = null,
                  tint = CrimsonPrimary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = camp.dateText,
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                  Icons.Filled.Schedule,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = camp.timeText,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  Icons.Filled.LocationOn,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "${camp.venue}, ${camp.villageOrCity}, ${camp.district}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "${camp.registeredCount} registered",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = "Target: ${camp.targetUnits} units",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                color = CrimsonPrimary,
                trackColor = CrimsonContainer,
              )
            }

            Button(
              onClick = { selectedCamp = camp },
              enabled = camp.isActive,
              modifier =
                Modifier.fillMaxWidth().height(48.dp).testTag("register_camp_btn_${camp.id}"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(
                Icons.Filled.EventAvailable,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Register for Camp")
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }
  }

  selectedCamp?.let { camp ->
    CampRegistrationDialog(
      camp = camp,
      initialName = defaultName,
      initialMobile = defaultMobile,
      initialBloodGroup = defaultBloodGroup.ifBlank { "O+" },
      initialCity = defaultCity.ifBlank { camp.villageOrCity },
      onDismiss = { selectedCamp = null },
      onSubmit = { name, group, mobile, city, consent, onError ->
        onRegisterForCamp(camp.id, name, group, mobile, city, consent) { ok, msg ->
          if (ok) selectedCamp = null else onError(msg)
        }
      },
    )
  }
}

@Composable
private fun CampRegistrationDialog(
  camp: CampEntity,
  initialName: String,
  initialMobile: String,
  initialBloodGroup: String,
  initialCity: String,
  onDismiss: () -> Unit,
  onSubmit: (String, String, String, String, Boolean, (String) -> Unit) -> Unit,
) {
  var name by remember { mutableStateOf(initialName) }
  var mobile by remember { mutableStateOf(initialMobile) }
  var bloodGroup by remember { mutableStateOf(initialBloodGroup) }
  var city by remember { mutableStateOf(initialCity) }
  var consent by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CrimsonPrimary) },
    title = { Text("Join ${camp.title}", style = MaterialTheme.typography.titleMedium) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Full Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("camp_reg_name_input"),
        )
        OutlinedTextField(
          value = mobile,
          onValueChange = { mobile = it },
          label = { Text("Mobile Number") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("camp_reg_phone_input"),
        )
        OutlinedTextField(
          value = city,
          onValueChange = { city = it },
          label = { Text("Village / City") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Blood Group", style = MaterialTheme.typography.labelMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(BloodGroup.entries) { bg ->
            FilterChip(
              selected = bloodGroup == bg.label,
              onClick = { bloodGroup = bg.label },
              label = { Text(bg.label) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = CrimsonPrimary,
                  selectedLabelColor = Color.White,
                ),
            )
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = consent, onCheckedChange = { consent = it })
          Text(
            text = "I consent to share my details with the camp organizer for medical screening.",
            style = MaterialTheme.typography.bodySmall,
          )
        }
        errorText?.let {
          Text(text = it, color = CrimsonPrimary, style = MaterialTheme.typography.labelSmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSubmit(name, bloodGroup, mobile, city, consent) { msg -> errorText = msg }
        },
        modifier = Modifier.testTag("camp_reg_submit_button"),
      ) {
        Text("Confirm")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
