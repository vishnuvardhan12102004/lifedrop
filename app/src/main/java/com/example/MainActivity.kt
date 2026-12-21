package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bloodtype
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.LifeDropViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.BloodGroupsScreen
import com.example.ui.screens.CampsScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.DonorAuthProfileScreen
import com.example.ui.screens.EmergencyScreen
import com.example.ui.screens.FindDonorsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.LifeDropTheme

private object Routes {
  const val HOME = "home"
  const val FIND = "find"
  const val GROUPS = "groups"
  const val CAMPS = "camps"
  const val MORE = "more"
  const val PROFILE = "profile"
  const val EMERGENCY = "emergency"
  const val ADMIN = "admin"
  const val ABOUT = "about"
  const val CONTACT = "contact"
}

private data class BottomNavTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val MAIN_TABS =
  listOf(
    BottomNavTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(Routes.FIND, "Find", Icons.Filled.Search, Icons.Outlined.Search),
    BottomNavTab(Routes.GROUPS, "Groups", Icons.Filled.Bloodtype, Icons.Outlined.Bloodtype),
    BottomNavTab(Routes.CAMPS, "Camps", Icons.Filled.EventAvailable, Icons.Outlined.EventAvailable),
    BottomNavTab(Routes.MORE, "More", Icons.Filled.Menu, Icons.Outlined.Menu),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      LifeDropTheme {
        LifeDropApp()
      }
    }
  }
}

@Composable
fun LifeDropApp(vm: LifeDropViewModel = viewModel()) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
  val showChrome = currentRoute in MAIN_TABS.map { it.route }

  val userLocation by vm.userLocation.collectAsStateWithLifecycle()
  val filterState by vm.filterState.collectAsStateWithLifecycle()
  val allDonors by vm.allDonors.collectAsStateWithLifecycle()
  val donorsWithDistance by vm.donorsWithDistance.collectAsStateWithLifecycle()
  val filteredDonors by vm.filteredDonors.collectAsStateWithLifecycle()
  val bloodGroupCounts by vm.bloodGroupCounts.collectAsStateWithLifecycle()
  val camps by vm.camps.collectAsStateWithLifecycle()
  val registrations by vm.campRegistrations.collectAsStateWithLifecycle()
  val emergencies by vm.emergencyRequests.collectAsStateWithLifecycle()
  val currentDonor by vm.currentDonor.collectAsStateWithLifecycle()
  val isFetchingLocation by vm.isFetchingLocation.collectAsStateWithLifecycle()
  val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(toastMessage) {
    toastMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      vm.clearToast()
    }
  }

  fun navigateTab(route: String) {
    navController.navigate(route) {
      popUpTo(Routes.HOME) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 840.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (showChrome && useRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
          modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
          MAIN_TABS.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationRailItem(
              selected = selected,
              onClick = { navigateTab(tab.route) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = tab.label,
                )
              },
              label = { Text(tab.label) },
              modifier = Modifier.testTag("nav_${tab.route}"),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f).fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (showChrome && !useRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
            ) {
              MAIN_TABS.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTab(tab.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  },
                  label = { Text(tab.label) },
                  colors =
                    NavigationBarItemDefaults.colors(
                      selectedIconColor = CrimsonPrimary,
                      selectedTextColor = CrimsonPrimary,
                      indicatorColor = CrimsonContainer,
                    ),
                  modifier = Modifier.testTag("nav_${tab.route}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        NavHost(
          navController = navController,
          startDestination = Routes.HOME,
          modifier = if (showChrome) Modifier.padding(innerPadding) else Modifier,
        ) {
          composable(Routes.HOME) {
            HomeScreen(
              userLocation = userLocation,
              donorsWithDistance = donorsWithDistance,
              bloodGroupCounts = bloodGroupCounts,
              activeEmergencyCount = emergencies.count { it.status == "Active" },
              onFindDonors = { navigateTab(Routes.FIND) },
              onBecomeDonor = { navController.navigate(Routes.PROFILE) },
              onSelectBloodGroup = { group ->
                vm.resetFiltersForBloodGroup(group)
                navigateTab(Routes.FIND)
              },
              onOpenEmergency = { navController.navigate(Routes.EMERGENCY) },
              onOpenAdmin = { navController.navigate(Routes.ADMIN) },
              onContactRequestSent = { donor ->
                vm.showToast("Callback request logged for ${donor.fullName} (consent respected).")
              },
            )
          }

          composable(Routes.FIND) {
            FindDonorsScreen(
              userLocation = userLocation,
              filterState = filterState,
              donors = filteredDonors,
              isFetchingLocation = isFetchingLocation,
              onSelectBloodGroup = vm::selectBloodGroupFilter,
              onSelectRadius = vm::selectRadiusFilter,
              onLocationQueryChange = vm::updateLocationQuery,
              onToggleAvailableOnly = vm::setAvailableOnly,
              onUseGpsClick = vm::refreshGpsLocation,
              onSelectCityPreset = vm::setPresetLocation,
              onContactRequestSent = { donor ->
                vm.showToast("Callback request logged for ${donor.fullName}.")
              },
              onShowMessage = vm::showToast,
            )
          }

          composable(Routes.GROUPS) {
            BloodGroupsScreen(
              donorsWithDistance = donorsWithDistance,
              bloodGroupCounts = bloodGroupCounts,
              onOpenInFind = { group ->
                vm.resetFiltersForBloodGroup(group)
                navigateTab(Routes.FIND)
              },
              onContactRequestSent = { donor ->
                vm.showToast("Callback request logged for ${donor.fullName}.")
              },
            )
          }

          composable(Routes.CAMPS) {
            CampsScreen(
              camps = camps,
              defaultName = currentDonor?.fullName ?: "",
              defaultMobile = currentDonor?.mobileNumber ?: "",
              defaultBloodGroup = currentDonor?.bloodGroup ?: "O+",
              defaultCity = currentDonor?.villageOrCity ?: "",
              onRegisterForCamp = vm::registerForCamp,
            )
          }

          composable(Routes.MORE) {
            MoreScreen(
              currentDonor = currentDonor,
              onOpenProfile = { navController.navigate(Routes.PROFILE) },
              onOpenAdmin = { navController.navigate(Routes.ADMIN) },
              onOpenEmergency = { navController.navigate(Routes.EMERGENCY) },
              onOpenAbout = { navController.navigate(Routes.ABOUT) },
              onOpenContact = { navController.navigate(Routes.CONTACT) },
            )
          }

          composable(Routes.PROFILE) {
            DonorAuthProfileScreen(
              currentDonor = currentDonor,
              onSaveDonor = { id, name, mobile, group, state, district, village, lat, lon, lastDate, status, callConsent, alertConsent, consent, pin, done ->
                vm.registerOrUpdateDonor(
                  existingId = id,
                  fullName = name,
                  mobileNumber = mobile,
                  bloodGroup = group,
                  state = state,
                  district = district,
                  villageOrCity = village,
                  latitude = lat,
                  longitude = lon,
                  lastDonationDate = lastDate,
                  availabilityStatus = status,
                  allowDirectCall = callConsent,
                  allowNearbyAlerts = alertConsent,
                  consentAccepted = consent,
                  pin = pin,
                  signInAfterSave = true,
                  onComplete = done,
                )
              },
              onLogin = vm::loginWithMobileAndPin,
              onUpdateAvailability = vm::updateMyAvailability,
              onUpdatePrivacy = vm::updateMyPrivacy,
              onDeleteProfile = vm::deleteDonor,
              onSignOut = vm::signOut,
              onBack = { navController.popBackStack() },
            )
          }

          composable(Routes.EMERGENCY) {
            EmergencyScreen(
              requests = emergencies,
              defaultCity = userLocation.label,
              onSubmitRequest = vm::submitEmergencyRequest,
              onMarkFulfilled = vm::markEmergencyFulfilled,
              onFindMatchingGroup = { group ->
                vm.resetFiltersForBloodGroup(group)
                navController.navigate(Routes.FIND) {
                  popUpTo(Routes.HOME) { saveState = true }
                  launchSingleTop = true
                }
              },
              onBack = { navController.popBackStack() },
            )
          }

          composable(Routes.ADMIN) {
            AdminDashboardScreen(
              donors = allDonors,
              camps = camps,
              registrations = registrations,
              bloodGroupCounts = bloodGroupCounts,
              onSaveDonor = { id, name, mobile, group, state, district, village, lat, lon, lastDate, status, callConsent, alertConsent, consent, pin, done ->
                vm.registerOrUpdateDonor(
                  existingId = id,
                  fullName = name,
                  mobileNumber = mobile,
                  bloodGroup = group,
                  state = state,
                  district = district,
                  villageOrCity = village,
                  latitude = lat,
                  longitude = lon,
                  lastDonationDate = lastDate,
                  availabilityStatus = status,
                  allowDirectCall = callConsent,
                  allowNearbyAlerts = alertConsent,
                  consentAccepted = consent,
                  pin = pin,
                  signInAfterSave = false,
                  onComplete = done,
                )
              },
              onDeleteDonor = vm::deleteDonor,
              onCreateCamp = vm::createCamp,
              onDeleteCamp = vm::deleteCamp,
              onBack = { navController.popBackStack() },
            )
          }

          composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
          }

          composable(Routes.CONTACT) {
            ContactScreen(
              onSubmitMessage = vm::submitContactMessage,
              onBack = { navController.popBackStack() },
            )
          }
        }
      }
    }
  }
}
