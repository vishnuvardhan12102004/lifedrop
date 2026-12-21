package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeDropDao {
  // Donors
  @Query("SELECT * FROM donors ORDER BY createdAtMillis DESC")
  fun observeAllDonors(): Flow<List<DonorEntity>>

  @Query("SELECT * FROM donors WHERE id = :id LIMIT 1")
  fun observeDonorById(id: Long): Flow<DonorEntity?>

  @Query("SELECT * FROM donors WHERE mobileNumber = :mobile LIMIT 1")
  suspend fun findDonorByMobile(mobile: String): DonorEntity?

  @Query("SELECT COUNT(*) FROM donors")
  suspend fun countDonors(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDonor(donor: DonorEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDonors(donors: List<DonorEntity>)

  @Update
  suspend fun updateDonor(donor: DonorEntity)

  @Delete
  suspend fun deleteDonor(donor: DonorEntity)

  @Query("DELETE FROM donors WHERE id = :id")
  suspend fun deleteDonorById(id: Long)

  // Camps
  @Query("SELECT * FROM camps ORDER BY isActive DESC, createdAtMillis DESC")
  fun observeAllCamps(): Flow<List<CampEntity>>

  @Query("SELECT COUNT(*) FROM camps")
  suspend fun countCamps(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCamp(camp: CampEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCamps(camps: List<CampEntity>)

  @Update
  suspend fun updateCamp(camp: CampEntity)

  @Query("UPDATE camps SET registeredCount = registeredCount + 1 WHERE id = :campId")
  suspend fun incrementCampRegistration(campId: Long)

  @Query("DELETE FROM camps WHERE id = :campId")
  suspend fun deleteCampById(campId: Long)

  // Camp registrations
  @Query("SELECT * FROM camp_registrations ORDER BY registeredAtMillis DESC")
  fun observeAllRegistrations(): Flow<List<CampRegistrationEntity>>

  @Query("SELECT * FROM camp_registrations WHERE campId = :campId ORDER BY registeredAtMillis DESC")
  fun observeRegistrationsForCamp(campId: Long): Flow<List<CampRegistrationEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRegistration(registration: CampRegistrationEntity): Long

  // Emergency Requests
  @Query("SELECT * FROM emergency_requests ORDER BY createdAtMillis DESC")
  fun observeEmergencyRequests(): Flow<List<EmergencyRequestEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEmergencyRequest(request: EmergencyRequestEntity): Long

  @Query("UPDATE emergency_requests SET status = :status WHERE id = :id")
  suspend fun updateEmergencyStatus(id: Long, status: String)

  // Contact messages
  @Query("SELECT * FROM contact_messages ORDER BY createdAtMillis DESC")
  fun observeContactMessages(): Flow<List<ContactMessageEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertContactMessage(message: ContactMessageEntity): Long
}
