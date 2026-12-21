package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DonorEntity
import com.example.ui.components.BloodGroupBadge
import com.example.ui.components.OnDeviceModeBanner
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.util.SecurityUtils

@Composable
fun MoreScreen(
  currentDonor: DonorEntity?,
  onOpenProfile: () -> Unit,
  onOpenAdmin: () -> Unit,
  onOpenEmergency: () -> Unit,
  onOpenAbout: () -> Unit,
  onOpenContact: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text(
        text = "More",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
    }

    // Account Banner
    item {
      Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenProfile).testTag("more_profile_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (currentDonor != null) {
            BloodGroupBadge(bloodGroup = currentDonor.bloodGroup)
            Column(modifier = Modifier.weight(1f)) {
              Text(currentDonor.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(
                "${currentDonor.villageOrCity}, ${currentDonor.district}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          } else {
            Box(
              modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(CrimsonContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Filled.Person, contentDescription = null, tint = CrimsonPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
              Text("Register / Login as Donor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(
                "Manage availability, privacy & donations",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
      }
    }

    item {
      MoreMenuRow(
        icon = Icons.Filled.Emergency,
        title = "Emergency Blood Request",
        subtitle = "Post urgent need & match nearby donors",
        onClick = onOpenEmergency,
        testTag = "more_emergency_row",
      )
    }
    item {
      MoreMenuRow(
        icon = Icons.Filled.AdminPanelSettings,
        title = "Admin Dashboard",
        subtitle = "Manage camps, donor records & signups",
        onClick = onOpenAdmin,
        testTag = "more_admin_row",
      )
    }
    item {
      MoreMenuRow(
        icon = Icons.Filled.Info,
        title = "About Us",
        subtitle = "Our mission, safety & privacy pledge",
        onClick = onOpenAbout,
        testTag = "more_about_row",
      )
    }
    item {
      MoreMenuRow(
        icon = Icons.Filled.SupportAgent,
        title = "Contact Us",
        subtitle = "24×7 helpline & feedback support",
        onClick = onOpenContact,
        testTag = "more_contact_row",
      )
    }

    item {
      Spacer(modifier = Modifier.height(6.dp))
      OnDeviceModeBanner()
    }
  }
}

@Composable
private fun MoreMenuRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Card(
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(CrimsonContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(22.dp))
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Icon(
        Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
  BackHandler(onBack = onBack)
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("About LifeDrop", fontWeight = FontWeight.Bold) },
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
        Card(shape = RoundedCornerShape(20.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_community_banner),
            contentDescription = "Connected villages, towns, and cities across India",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(175.dp),
          )
        }
      }
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Donate Blood, Save Lives", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = CrimsonPrimary)
            Text(
              "LifeDrop connects people facing medical emergencies with nearby voluntary blood donors across villages, towns, and cities in India. By prioritizing blood group match, availability, and distance, families spend less time searching and more time saving lives.",
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }
      item {
        InfoPillarCard(
          icon = Icons.Filled.Shield,
          title = "Privacy First",
          body = "Donor phone numbers are never publicly displayed. Direct calls open securely via donor consent preferences, and donors may edit or delete their profiles anytime.",
        )
      }
      item {
        InfoPillarCard(
          icon = Icons.Filled.VerifiedUser,
          title = "Medical Safety Reminder",
          body = "Every donation requires clinical eligibility screening by a qualified physician (typically age 18–65, weight ≥ 45 kg, and at least 90 days since last whole-blood donation).",
        )
      }
    }
  }
}

@Composable
private fun InfoPillarCard(icon: ImageVector, title: String, body: String) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
  ) {
    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      Icon(icon, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(24.dp))
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactScreen(
  onSubmitMessage: (name: String, contact: String, subject: String, msg: String, onResult: (Boolean, String) -> Unit) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current

  var name by remember { mutableStateOf("") }
  var contact by remember { mutableStateOf("") }
  var subject by remember { mutableStateOf("") }
  var message by remember { mutableStateOf("") }
  var feedback by remember { mutableStateOf<String?>(null) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Contact Us", fontWeight = FontWeight.Bold) },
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
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(
            onClick = { SecurityUtils.openDialer(context, "104") },
            modifier = Modifier.weight(1f).height(50.dp),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Helpline 104")
          }
          OutlinedButton(
            onClick = { SecurityUtils.openEmail(context, "support@lifedrop.in", "LifeDrop Support") },
            modifier = Modifier.weight(1f).height(50.dp),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Email Us")
          }
        }
      }
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Send a Message", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Your Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Phone or Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            feedback?.let {
              Text(it, color = CrimsonPrimary, style = MaterialTheme.typography.labelMedium)
            }
            Button(
              onClick = {
                onSubmitMessage(name, contact, subject, message) { ok, msg ->
                  feedback = msg
                  if (ok) {
                    name = ""
                    contact = ""
                    subject = ""
                    message = ""
                  }
                }
              },
              modifier = Modifier.fillMaxWidth().height(50.dp),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text("Submit Message")
            }
          }
        }
      }
    }
  }
}
