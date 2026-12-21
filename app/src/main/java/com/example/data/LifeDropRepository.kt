package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class LifeDropRepository(
  private val dao: LifeDropDao,
  context: Context,
) {
  private val prefs = context.applicationContext.getSharedPreferences("lifedrop_session", Context.MODE_PRIVATE)

  val donors: Flow<List<DonorEntity>> = dao.observeAllDonors()
  val camps: Flow<List<CampEntity>> = dao.observeAllCamps()
  val campRegistrations: Flow<List<CampRegistrationEntity>> = dao.observeAllRegistrations()
  val emergencyRequests: Flow<List<EmergencyRequestEntity>> = dao.observeEmergencyRequests()
  val contactMessages: Flow<List<ContactMessageEntity>> = dao.observeContactMessages()

  suspend fun ensureSeeded() {
    if (prefs.getBoolean(KEY_SEEDED, false)) return
    if (dao.countDonors() == 0) {
      dao.insertDonors(SeedData.initialDonors())
    }
    if (dao.countCamps() == 0) {
      dao.insertCamps(SeedData.initialCamps())
    }
    prefs.edit().putBoolean(KEY_SEEDED, true).apply()
  }

  fun getSignedInDonorId(): Long {
    return prefs.getLong(KEY_DONOR_ID, -1L)
  }

  fun setSignedInDonorId(id: Long) {
    prefs.edit().putLong(KEY_DONOR_ID, id).apply()
  }

  fun clearSession() {
    prefs.edit().remove(KEY_DONOR_ID).apply()
  }

  fun observeDonorById(id: Long): Flow<DonorEntity?> = dao.observeDonorById(id)

  suspend fun findDonorByMobile(mobile: String): DonorEntity? = dao.findDonorByMobile(mobile)

  suspend fun saveDonor(donor: DonorEntity): Long {
    return if (donor.id == 0L) {
      dao.insertDonor(donor)
    } else {
      dao.updateDonor(donor)
      donor.id
    }
  }

  suspend fun deleteDonorById(id: Long) {
    dao.deleteDonorById(id)
    if (getSignedInDonorId() == id) {
      clearSession()
    }
  }

  suspend fun saveCamp(camp: CampEntity): Long {
    return if (camp.id == 0L) {
      dao.insertCamp(camp)
    } else {
      dao.updateCamp(camp)
      camp.id
    }
  }

  suspend fun deleteCamp(campId: Long) = dao.deleteCampById(campId)

  suspend fun registerForCamp(registration: CampRegistrationEntity): Long {
    val id = dao.insertRegistration(registration)
    dao.incrementCampRegistration(registration.campId)
    return id
  }

  suspend fun createEmergencyRequest(request: EmergencyRequestEntity): Long {
    return dao.insertEmergencyRequest(request)
  }

  suspend fun markEmergencyFulfilled(id: Long) {
    dao.updateEmergencyStatus(id, "Fulfilled")
  }

  suspend fun sendContactMessage(message: ContactMessageEntity): Long {
    return dao.insertContactMessage(message)
  }

  companion object {
    private const val KEY_SEEDED = "sample_seeded_v1"
    private const val KEY_DONOR_ID = "signed_in_donor_id"
  }
}
