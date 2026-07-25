package simats.com.oralrehab.domain.usecase.algorithm

import simats.com.oralrehab.data.model.ExerciseIntensity

fun getDynamicIntensity(pain: Int, completionPct: Double, trend: String): ExerciseIntensity {
  val trendBonus = when(trend) { "improving" -> 10.0; "stable" -> 5.0; else -> 0.0 }
  val score = (10 - pain) * 0.4 + (completionPct / 100 * 10) * 0.4 + trendBonus * 0.2
  return when {
    score < 3.5 -> ExerciseIntensity("easy", reps=7, holdSec=3, sets=1)
    score < 6.5 -> ExerciseIntensity("medium", reps=12, holdSec=5, sets=2)
    else -> ExerciseIntensity("hard", reps=20, holdSec=10, sets=3)
  }
}
