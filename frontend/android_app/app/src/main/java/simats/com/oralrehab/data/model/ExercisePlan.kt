package simats.com.oralrehab.data.model

data class ExercisePlan(
  val uid: String = "",
  val date: String = "",
  val exercises: List<PlannedExercise> = emptyList(),
  val generatedBy: String = "", // "static" or "dynamic"
  val score: Double = 0.0,
  val inputs: Map<String, Any> = emptyMap()
)

data class PlannedExercise(
    val exerciseId: String = "",
    val name: String = "",
    val intensity: ExerciseIntensity = ExerciseIntensity()
)
