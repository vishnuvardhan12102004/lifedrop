package com.example.model

enum class BloodGroup(
  val label: String,
  val canDonateTo: List<String>,
  val canReceiveFrom: List<String>,
  val rarityNote: String,
) {
  A_POS("A+", listOf("A+", "AB+"), listOf("A+", "A-", "O+", "O-"), "Common"),
  A_NEG("A-", listOf("A+", "A-", "AB+", "AB-"), listOf("A-", "O-"), "Rare"),
  B_POS("B+", listOf("B+", "AB+"), listOf("B+", "B-", "O+", "O-"), "Very common in India"),
  B_NEG("B-", listOf("B+", "B-", "AB+", "AB-"), listOf("B-", "O-"), "Rare"),
  AB_POS("AB+", listOf("AB+"), listOf("All groups"), "Universal recipient"),
  AB_NEG("AB-", listOf("AB+", "AB-"), listOf("AB-", "A-", "B-", "O-"), "Very rare"),
  O_POS("O+", listOf("O+", "A+", "B+", "AB+"), listOf("O+", "O-"), "High demand"),
  O_NEG("O-", listOf("All groups"), listOf("O-"), "Universal donor");

  companion object {
    fun fromLabel(label: String): BloodGroup =
      entries.firstOrNull { it.label.equals(label.trim(), ignoreCase = true) } ?: O_POS
  }
}

enum class AvailabilityStatus(val displayLabel: String, val shortLabel: String) {
  AVAILABLE("Available to Donate", "Available"),
  TEMP_UNAVAILABLE("Temporarily Unavailable", "Temp. Away"),
  NOT_AVAILABLE("Not Available", "Unavailable");

  companion object {
    fun fromKey(key: String): AvailabilityStatus =
      entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: NOT_AVAILABLE
  }
}

data class UserLocation(
  val label: String,
  val latitude: Double,
  val longitude: Double,
  val isGps: Boolean = false,
)

data class CityPreset(
  val name: String,
  val district: String,
  val state: String,
  val latitude: Double,
  val longitude: Double,
)

val INDIA_CITY_PRESETS =
  listOf(
    CityPreset("Bengaluru", "Bengaluru Urban", "Karnataka", 12.9716, 77.5946),
    CityPreset("Mysuru", "Mysuru", "Karnataka", 12.2958, 76.6394),
    CityPreset("Hyderabad", "Hyderabad", "Telangana", 17.3850, 78.4867),
    CityPreset("Vijayawada", "NTR", "Andhra Pradesh", 16.5062, 80.6480),
    CityPreset("Guntur", "Guntur", "Andhra Pradesh", 16.3067, 80.4365),
    CityPreset("Chennai", "Chennai", "Tamil Nadu", 13.0827, 80.2707),
    CityPreset("Coimbatore", "Coimbatore", "Tamil Nadu", 11.0168, 76.9558),
    CityPreset("Kochi", "Ernakulam", "Kerala", 9.9312, 76.2673),
    CityPreset("Pune", "Pune", "Maharashtra", 18.5204, 73.8567),
    CityPreset("Mumbai", "Mumbai Suburban", "Maharashtra", 19.0760, 72.8777),
    CityPreset("Jaipur", "Jaipur", "Rajasthan", 26.9124, 75.7873),
    CityPreset("Lucknow", "Lucknow", "Uttar Pradesh", 26.8467, 80.9462),
    CityPreset("New Delhi", "New Delhi", "Delhi", 28.6139, 77.2090),
    CityPreset("Kolkata", "Kolkata", "West Bengal", 22.5726, 88.3639),
    CityPreset("Ahmedabad", "Ahmedabad", "Gujarat", 23.0225, 72.5714),
    CityPreset("Visakhapatnam", "Visakhapatnam", "Andhra Pradesh", 17.6868, 83.2185),
    CityPreset("Warangal", "Warangal", "Telangana", 17.9689, 79.5941),
    CityPreset("Nagpur", "Nagpur", "Maharashtra", 21.1458, 79.0882),
    CityPreset("Bhopal", "Bhopal", "Madhya Pradesh", 23.2599, 77.4126),
    CityPreset("Patna", "Patna", "Bihar", 25.5941, 85.1376),
  )

val INDIAN_STATES =
  listOf(
    "Andhra Pradesh",
    "Assam",
    "Bihar",
    "Chhattisgarh",
    "Delhi",
    "Goa",
    "Gujarat",
    "Haryana",
    "Himachal Pradesh",
    "Jharkhand",
    "Karnataka",
    "Kerala",
    "Madhya Pradesh",
    "Maharashtra",
    "Odisha",
    "Punjab",
    "Rajasthan",
    "Tamil Nadu",
    "Telangana",
    "Uttar Pradesh",
    "Uttarakhand",
    "West Bengal",
  )

data class DonorWithDistance(
  val donor: com.example.data.DonorEntity,
  val distanceKm: Double,
)
