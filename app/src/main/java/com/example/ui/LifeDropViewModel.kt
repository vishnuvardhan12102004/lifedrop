package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CampEntity
import com.example.data.CampRegistrationEntity
import com.example.data.ContactMessageEntity
import com.example.data.DonorEntity
import com.example.data.EmergencyRequestEntity
import com.example.data.LifeDropDatabase
import com.example.data.LifeDropRepository
import com.example.model.AvailabilityStatus
import com.example.model.BloodGroup
import com.example.model.DonorWithDistance
import com.example.model.INDIA_CITY_PRESETS
import com.example.model.UserLocation
import com.example.util.LocationHelper
import com.example.util.SecurityUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DonorFilterState(
  val bloodGroup: String? = null, // null = All
  val maxRadiusKm: Int? = 20, // 5, 10, 20, 50, or null = Any
  val locationQuery: String = "",
  val availableOnly: Boolean = false,
)

class LifeDropViewModel(application: Application) : AndroidViewModel(application) {
  private val repository =
    LifeDropRepository(
      dao = LifeDropDatabase.getInstance(application).lifeDropDao(),
      context = application,
    )

  private val _userLocation =
    MutableStateFlow(
      UserLocation(
        label = "Bengaluru, Karnataka",
        latitude = INDIA_CITY_PRESETS.first().latitude,
        longitude = INDIA_CITY_PRESETS.first().longitude,
        isGps = false,
      )
    )
  val userLocation: StateFlow<UserLocation> = _userLocation.asStateFlow()

  private val _filterState = MutableStateFlow(DonorFilterState())
  val filterState: StateFlow<DonorFilterState> = _filterState.asStateFlow()

  private val _signedInDonorId = MutableStateFlow(repository.getSignedInDonorId())
  val signedInDonorId: StateFlow<Long> = _signedInDonorId.asStateFlow()

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  private val _isFetchingLocation = MutableStateFlow(false)
  val isFetchingLocation: StateFlow<Boolean> = _isFetchingLocation.asStateFlow()

  val allDonors: StateFlow<List<DonorEntity>> =
    repository.donors.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val camps: StateFlow<List<CampEntity>> =
    repository.camps.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val campRegistrations: StateFlow<List<CampRegistrationEntity>> =
    repository.campRegistrations.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val emergencyRequests: StateFlow<List<EmergencyRequestEntity>> =
    repository.emergencyRequests.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val contactMessages: StateFlow<List<ContactMessageEntity>> =
    repository.contactMessages.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  @OptIn(ExperimentalCoroutinesApi::class)
  val currentDonor: StateFlow<DonorEntity?> =
    _signedInDonorId
      .flatMapLatest { id ->
        if (id > 0L) repository.observeDonorById(id) else flowOf(null)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null,
      )

  val donorsWithDistance: StateFlow<List<DonorWithDistance>> =
    combine(allDonors, _userLocation) { list, loc ->
        list
          .map { donor ->
            val d = LocationHelper.distanceKm(loc.latitude, loc.longitude, donor.latitude, donor.longitude)
            DonorWithDistance(donor = donor, distanceKm = d)
          }
          .sortedWith(
            compareBy<DonorWithDistance> { statusSortRank(it.donor.availabilityStatus) }
              .thenBy { it.distanceKm }
          )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  val filteredDonors: StateFlow<List<DonorWithDistance>> =
    combine(donorsWithDistance, _filterState) { list, filter ->
        val query = filter.locationQuery.trim().lowercase()
        list.filter { item ->
          val d = item.donor
          val matchesGroup =
            filter.bloodGroup == null || d.bloodGroup.equals(filter.bloodGroup, ignoreCase = true)
          val matchesRadius =
            filter.maxRadiusKm == null || item.distanceKm <= filter.maxRadiusKm.toDouble()
          val matchesAvail =
            !filter.availableOnly || d.availabilityStatus == AvailabilityStatus.AVAILABLE.name
          val matchesLocation =
            query.isBlank() ||
              d.villageOrCity.lowercase().contains(query) ||
              d.district.lowercase().contains(query) ||
              d.state.lowercase().contains(query) ||
              d.fullName.lowercase().contains(query)
          matchesGroup && matchesRadius && matchesAvail && matchesLocation
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  val bloodGroupCounts: StateFlow<Map<String, Pair<Int, Int>>> =
    allDonors
      .combine(flowOf(Unit)) { list, _ ->
        BloodGroup.entries.associate { bg ->
          val matching = list.filter { it.bloodGroup == bg.label }
          val available = matching.count { it.availabilityStatus == AvailabilityStatus.AVAILABLE.name }
          bg.label to (matching.size to available)
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BloodGroup.entries.associate { it.label to (0 to 0) },
      )

  init {
    viewModelScope.launch { repository.ensureSeeded() }
  }

  private fun statusSortRank(status: String): Int =
    when (AvailabilityStatus.fromKey(status)) {
      AvailabilityStatus.AVAILABLE -> 0
      AvailabilityStatus.TEMP_UNAVAILABLE -> 1
      AvailabilityStatus.NOT_AVAILABLE -> 2
    }

  fun clearToast() {
    _toastMessage.value = null
  }

  fun showToast(message: String) {
    _toastMessage.value = message
  }

  fun selectBloodGroupFilter(group: String?) {
    _filterState.update { it.copy(bloodGroup = group) }
  }

  fun selectRadiusFilter(radiusKm: Int?) {
    _filterState.update { it.copy(maxRadiusKm = radiusKm) }
  }

  fun updateLocationQuery(query: String) {
    _filterState.update { it.copy(locationQuery = query) }
  }

  fun setAvailableOnly(enabled: Boolean) {
    _filterState.update { it.copy(availableOnly = enabled) }
  }

  fun resetFiltersForBloodGroup(group: String) {
    _filterState.value = DonorFilterState(bloodGroup = group, maxRadiusKm = null)
  }

  fun setPresetLocation(name: String, state: String, lat: Double, lon: Double) {
    _userLocation.value =
      UserLocation(label = "$name, $state", latitude = lat, longitude = lon, isGps = false)
    _toastMessage.value = "Search center updated to $name"
  }

  fun refreshGpsLocation() {
    viewModelScope.launch {
      _isFetchingLocation.value = true
      val loc = LocationHelper.fetchCurrentLocation(getApplication())
      _isFetchingLocation.value = false
      if (loc != null) {
        _userLocation.value =
          UserLocation(
            label = "Current GPS Location",
            latitude = loc.latitude,
            longitude = loc.longitude,
            isGps = true,
          )
        _toastMessage.value = "GPS location detected. Sorting donors by nearest distance."
      } else {
        _toastMessage.value =
          "Could not get a GPS fix right now. Select a city or district manually."
      }
    }
  }

  fun registerOrUpdateDonor(
    existingId: Long = 0L,
    fullName: String,
    mobileNumber: String,
    bloodGroup: String,
    state: String,
    district: String,
    villageOrCity: String,
    latitude: Double,
    longitude: Double,
    lastDonationDate: String,
    availabilityStatus: String,
    allowDirectCall: Boolean,
    allowNearbyAlerts: Boolean,
    consentAccepted: Boolean,
    pin: String = "",
    sourceCampId: Long? = null,
    signInAfterSave: Boolean = true,
    onComplete: (Boolean, String) -> Unit = { _, _ -> },
  ) {
    viewModelScope.launch {
      val cleanPhone = SecurityUtils.normalizePhone(mobileNumber)
      if (fullName.trim().length < 2 || cleanPhone.length < 10) {
        onComplete(false, "Enter a valid full name and 10-digit mobile number.")
        return@launch
      }
      if (!consentAccepted) {
        onComplete(false, "Please accept the privacy consent before saving donor details.")
        return@launch
      }

      val existing = if (existingId > 0L) allDonors.value.find { it.id == existingId } else null
      val salt: String
      val pinHash: String
      if (pin.length >= 4) {
        salt = SecurityUtils.generateSalt()
        pinHash = SecurityUtils.hashPin(pin, salt)
      } else {
        salt = existing?.salt ?: ""
        pinHash = existing?.pinHash ?: ""
      }

      val donor =
        DonorEntity(
          id = existingId,
          fullName = fullName.trim(),
          mobileNumber = cleanPhone,
          bloodGroup = bloodGroup,
          state = state.trim(),
          district = district.trim(),
          villageOrCity = villageOrCity.trim(),
          latitude = latitude,
          longitude = longitude,
          lastDonationDate = lastDonationDate.trim(),
          availabilityStatus = availabilityStatus,
          allowDirectCall = allowDirectCall,
          allowNearbyAlerts = allowNearbyAlerts,
          consentAccepted = consentAccepted,
          sourceCampId = sourceCampId ?: existing?.sourceCampId,
          pinHash = pinHash,
          salt = salt,
          isSample = false,
          createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis(),
        )
      val savedId = repository.saveDonor(donor)
      if (signInAfterSave) {
        repository.setSignedInDonorId(savedId)
        _signedInDonorId.value = savedId
      }
      val msg =
        if (existingId == 0L) "Donor profile registered. Thank you for saving lives!"
        else "Donor profile updated."
      _toastMessage.value = msg
      onComplete(true, msg)
    }
  }

  fun loginWithMobileAndPin(
    mobileNumber: String,
    pin: String,
    onResult: (Boolean, String) -> Unit,
  ) {
    viewModelScope.launch {
      val cleanPhone = SecurityUtils.normalizePhone(mobileNumber)
      val donor = repository.findDonorByMobile(cleanPhone)
      if (donor == null) {
        onResult(false, "No local donor account found for this number. Register first.")
        return@launch
      }
      if (donor.pinHash.isNotBlank()) {
        if (!SecurityUtils.verifyPin(pin, donor.salt, donor.pinHash)) {
          onResult(false, "Incorrect 4-digit PIN. Please try again.")
          return@launch
        }
      }
      repository.setSignedInDonorId(donor.id)
      _signedInDonorId.value = donor.id
      _toastMessage.value = "Welcome back, ${donor.fullName}"
      onResult(true, "Signed in successfully.")
    }
  }

  fun signOut() {
    repository.clearSession()
    _signedInDonorId.value = -1L
    _toastMessage.value = "Signed out of local donor profile."
  }

  fun updateMyAvailability(status: AvailabilityStatus) {
    val donor = currentDonor.value ?: return
    viewModelScope.launch {
      repository.saveDonor(donor.copy(availabilityStatus = status.name))
      _toastMessage.value = "Status updated to ${status.displayLabel}"
    }
  }

  fun updateMyPrivacy(allowDirectCall: Boolean, allowNearbyAlerts: Boolean) {
    val donor = currentDonor.value ?: return
    viewModelScope.launch {
      repository.saveDonor(
        donor.copy(allowDirectCall = allowDirectCall, allowNearbyAlerts = allowNearbyAlerts)
      )
      _toastMessage.value = "Privacy preferences saved."
    }
  }

  fun deleteDonor(id: Long) {
    viewModelScope.launch {
      repository.deleteDonorById(id)
      if (_signedInDonorId.value == id) {
        _signedInDonorId.value = -1L
      }
      _toastMessage.value = "Donor record removed."
    }
  }

  fun createCamp(
    title: String,
    organizer: String,
    dateText: String,
    timeText: String,
    venue: String,
    villageOrCity: String,
    district: String,
    state: String,
    targetUnits: Int,
    contactPerson: String,
  ) {
    viewModelScope.launch {
      repository.saveCamp(
        CampEntity(
          title = title.trim(),
          organizer = organizer.trim(),
          dateText = dateText.trim(),
          timeText = timeText.trim(),
          venue = venue.trim(),
          villageOrCity = villageOrCity.trim(),
          district = district.trim(),
          state = state.trim(),
          targetUnits = targetUnits.coerceAtLeast(10),
          registeredCount = 0,
          contactPerson = contactPerson.trim(),
          isActive = true,
        )
      )
      _toastMessage.value = "Blood donation camp created."
    }
  }

  fun deleteCamp(campId: Long) {
    viewModelScope.launch {
      repository.deleteCamp(campId)
      _toastMessage.value = "Camp deleted."
    }
  }

  fun registerForCamp(
    campId: Long,
    donorName: String,
    bloodGroup: String,
    mobileNumber: String,
    villageOrCity: String,
    consentAccepted: Boolean,
    onResult: (Boolean, String) -> Unit,
  ) {
    viewModelScope.launch {
      val cleanPhone = SecurityUtils.normalizePhone(mobileNumber)
      if (donorName.isBlank() || cleanPhone.length < 10 || !consentAccepted) {
        onResult(false, "Please enter name, valid mobile number, and accept consent.")
        return@launch
      }
      repository.registerForCamp(
        CampRegistrationEntity(
          campId = campId,
          donorName = donorName.trim(),
          bloodGroup = bloodGroup,
          mobileNumber = cleanPhone,
          villageOrCity = villageOrCity.trim(),
          consentAccepted = consentAccepted,
        )
      )
      _toastMessage.value = "Registered for camp! Confirmation saved."
      onResult(true, "Registration confirmed.")
    }
  }

  fun submitEmergencyRequest(
    patientName: String,
    bloodGroup: String,
    unitsNeeded: Int,
    urgency: String,
    hospitalName: String,
    cityOrArea: String,
    contactName: String,
    contactPhone: String,
    onResult: (Boolean, String) -> Unit,
  ) {
    viewModelScope.launch {
      val cleanPhone = SecurityUtils.normalizePhone(contactPhone)
      if (patientName.isBlank() || hospitalName.isBlank() || cleanPhone.length < 10) {
        onResult(false, "Fill patient name, hospital, and valid contact phone.")
        return@launch
      }
      val loc = _userLocation.value
      repository.createEmergencyRequest(
        EmergencyRequestEntity(
          patientName = patientName.trim(),
          bloodGroup = bloodGroup,
          unitsNeeded = unitsNeeded.coerceIn(1, 20),
          urgency = urgency,
          hospitalName = hospitalName.trim(),
          cityOrArea = cityOrArea.trim().ifBlank { loc.label },
          contactName = contactName.trim(),
          contactPhone = cleanPhone,
          latitude = loc.latitude,
          longitude = loc.longitude,
          status = "Active",
        )
      )
      selectBloodGroupFilter(bloodGroup)
      _toastMessage.value = "Emergency $bloodGroup request posted locally. Showing matching donors."
      onResult(true, "Emergency request posted.")
    }
  }

  fun markEmergencyFulfilled(id: Long) {
    viewModelScope.launch {
      repository.markEmergencyFulfilled(id)
      _toastMessage.value = "Emergency request marked as fulfilled."
    }
  }

  fun submitContactMessage(
    senderName: String,
    senderContact: String,
    subject: String,
    message: String,
    onResult: (Boolean, String) -> Unit,
  ) {
    viewModelScope.launch {
      if (senderName.isBlank() || message.isBlank()) {
        onResult(false, "Please enter your name and message.")
        return@launch
      }
      repository.sendContactMessage(
        ContactMessageEntity(
          senderName = senderName.trim(),
          senderContact = senderContact.trim(),
          subject = subject.trim().ifBlank { "General Inquiry" },
          message = message.trim(),
        )
      )
      _toastMessage.value = "Message saved. Thank you for reaching out!"
      onResult(true, "Message received.")
    }
  }
}
