package com.oralrehab.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "exercise_logs")
public class ExerciseLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "daily_log_id", nullable = false)
    @JsonIgnore  // prevent circular serialization dailyLog → exercises → dailyLog
    private DailyLog dailyLog;

    // Optional FK — allows submitting by name without requiring the exercise to pre-exist
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_id", nullable = true)
    private Exercise exercise;

    // Denormalised name so Android can display the exercise even without the FK
    private String name;

    private Boolean completed = false;

    public ExerciseLog() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public DailyLog getDailyLog() { return dailyLog; }
    public void setDailyLog(DailyLog dailyLog) { this.dailyLog = dailyLog; }

    public Exercise getExercise() { return exercise; }
    public void setExercise(Exercise exercise) { this.exercise = exercise; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
}
