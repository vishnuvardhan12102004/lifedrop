package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "donors")
data class DonorEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val fullName: String,
  val mobileNumber: String,
  val bloodGroup: String,
  val state: String,
  val district: String,
  val villageOrCity: String,
  val latitude: Double,
  val longitude: Double,
  val lastDonationDate: String = "",
  val availabilityStatus: String = "AVAILABLE",
  val allowDirectCall: Boolean = true,
  val allowNearbyAlerts: Boolean = true,
  val consentAccepted: Boolean = true,
  val sourceCampId: Long? = null,
  val pinHash: String = "",
  val salt: String = "",
  val isSample: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "camps")
data class CampEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val organizer: String,
  val dateText: String,
  val timeText: String,
  val venue: String,
  val villageOrCity: String,
  val district: String,
  val state: String,
  val targetUnits: Int = 100,
  val registeredCount: Int = 0,
  val contactPerson: String = "",
  val isActive: Boolean = true,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "camp_registrations")
data class CampRegistrationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val campId: Long,
  val donorName: String,
  val bloodGroup: String,
  val mobileNumber: String,
  val villageOrCity: String,
  val consentAccepted: Boolean = true,
  val registeredAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "emergency_requests")
data class EmergencyRequestEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val patientName: String,
  val bloodGroup: String,
  val unitsNeeded: Int,
  val urgency: String,
  val hospitalName: String,
  val cityOrArea: String,
  val contactName: String,
  val contactPhone: String,
  val latitude: Double,
  val longitude: Double,
  val status: String = "Active",
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "contact_messages")
data class ContactMessageEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val senderName: String,
  val senderContact: String,
  val subject: String,
  val message: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)
