package simats.com.oralrehab.data.model

import com.google.gson.annotations.SerializedName

data class User(
  @SerializedName("id")
  val uid: String = "",
  val name: String = "",
  val email: String = "",
  val password: String = "",
  val role: String = "", // "patient", "caretaker", "doctor"
  val dob: String = "",
  val gender: String = "",
  val surgeryDate: String = "",
  val doctorId: String = "",
  val caretakerId: String = "",
  val linkedPatientId: String = "",
  val algorithmMode: String = "static", // "static" or "dynamic"
  val recoveryDay: Int = 0,
  val assignedReps: Int = 10,
  val assignedSets: Int = 2,
  val assignedHoldSec: Int = 5,
  val isOnboarded: Boolean = false,
  val latestPainLevel: Int? = null,
  val adherenceRate: Double? = null,
  val condition: String? = null,
  val address: String? = null
)
