package simats.com.oralrehab.domain.usecase.algorithm

import simats.com.oralrehab.data.model.ExerciseIntensity

fun getStaticIntensity(recoveryDay: Int): ExerciseIntensity {
  return when (recoveryDay) {
    in 1..3 -> ExerciseIntensity("easy", reps=5, holdSec=2, sets=1)
    in 4..7 -> ExerciseIntensity("easy", reps=8, holdSec=3, sets=1)
    in 8..14 -> ExerciseIntensity("medium", reps=12, holdSec=5, sets=2)
    in 15..21 -> ExerciseIntensity("medium", reps=15, holdSec=7, sets=2)
    else -> ExerciseIntensity("hard", reps=20, holdSec=10, sets=3)
  }
}
