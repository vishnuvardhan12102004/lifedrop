package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.EmergencyRequestEntity
import com.example.model.BloodGroup
import com.example.ui.components.BloodGroupBadge
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenContainer
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(
  requests: List<EmergencyRequestEntity>,
  defaultCity: String,
  onSubmitRequest:
    (
      patientName: String,
      bloodGroup: String,
      units: Int,
      urgency: String,
      hospital: String,
      city: String,
      contactName: String,
      contactPhone: String,
      onResult: (Boolean, String) -> Unit,
    ) -> Unit,
  onMarkFulfilled: (Long) -> Unit,
  onFindMatchingGroup: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  var patientName by remember { mutableStateOf("") }
  var selectedGroup by remember { mutableStateOf("O+") }
  var unitsText by remember { mutableStateOf("2") }
  var urgency by remember { mutableStateOf("Critical") }
  var hospital by remember { mutableStateOf("") }
  var city by remember { mutableStateOf(defaultCity) }
  var contactName by remember { mutableStateOf("") }
  var contactPhone by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Emergency Request", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
      )
    }
  ) { innerPadding ->
    LazyColumn(
      modifier =
        Modifier.fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Filled.Emergency, contentDescription = null, tint = CrimsonPrimary)
              Text(
                text = "Post Urgent Blood Need",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
            Text(
              text = "Saved locally and matches consenting nearby donors immediately.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
              value = patientName,
              onValueChange = { patientName = it },
              label = { Text("Patient Name") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("emergency_patient_input"),
            )

            Text("Required Blood Group", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(BloodGroup.entries) { bg ->
                FilterChip(
                  selected = selectedGroup == bg.label,
                  onClick = { selectedGroup = bg.label },
                  label = { Text(bg.label, fontWeight = FontWeight.Bold) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = CrimsonPrimary,
                      selectedLabelColor = Color.White,
                    ),
                )
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedTextField(
                value = unitsText,
                onValueChange = { unitsText = it.filter(Char::isDigit).take(2) },
                label = { Text("Units") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.4f),
              )
              Column(modifier = Modifier.weight(0.6f)) {
                Text("Urgency", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  items(listOf("Critical", "Urgent", "Scheduled")) { level ->
                    FilterChip(
                      selected = urgency == level,
                      onClick = { urgency = level },
                      label = { Text(level) },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = CrimsonContainer,
                          selectedLabelColor = CrimsonPrimary,
                        ),
                    )
                  }
                }
              }
            }

            OutlinedTextField(
              value = hospital,
              onValueChange = { hospital = it },
              label = { Text("Hospital / Blood Bank Name") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("emergency_hospital_input"),
            )
            OutlinedTextField(
              value = city,
              onValueChange = { city = it },
              label = { Text("Village / City / Area") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
              value = contactName,
              onValueChange = { contactName = it },
              label = { Text("Attender / Contact Name") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
              value = contactPhone,
              onValueChange = { contactPhone = it },
              label = { Text("Attender Mobile Number") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("emergency_phone_input"),
            )

            errorMsg?.let {
              Text(text = it, color = CrimsonPrimary, style = MaterialTheme.typography.labelMedium)
            }

            Button(
              onClick = {
                errorMsg = null
                onSubmitRequest(
                  patientName,
                  selectedGroup,
                  unitsText.toIntOrNull() ?: 1,
                  urgency,
                  hospital,
                  city,
                  contactName,
                  contactPhone,
                ) { ok, msg ->
                  if (ok) {
                    patientName = ""
                    hospital = ""
                    contactPhone = ""
                    onFindMatchingGroup(selectedGroup)
                  } else {
                    errorMsg = msg
                  }
                }
              },
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_emergency_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.Emergency, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Post Request & Find Donors")
            }
          }
        }
      }

      if (requests.isNotEmpty()) {
        item {
          Text(
            text = "Recent Requests (${requests.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
        items(requests, key = { it.id }) { req ->
          val isFulfilled = req.status == "Fulfilled"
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
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                BloodGroupBadge(bloodGroup = req.bloodGroup, compact = true)
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${req.patientName} • ${req.unitsNeeded} unit(s)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "${req.hospitalName}, ${req.cityOrArea}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = if (isFulfilled) AvailableGreenContainer else CrimsonContainer,
                ) {
                  Text(
                    text = if (isFulfilled) "Fulfilled" else req.urgency,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isFulfilled) AvailableGreen else CrimsonPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                  onClick = { onFindMatchingGroup(req.bloodGroup) },
                  modifier = Modifier.weight(1f).height(48.dp),
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Match ${req.bloodGroup}")
                }
                if (!isFulfilled) {
                  Button(
                    onClick = { onMarkFulfilled(req.id) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                  ) {
                    Icon(
                      Icons.Filled.CheckCircle,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Fulfilled")
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
