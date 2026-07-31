package com.oralrehab.backend.dto;

import java.util.List;

/**
 * DTO for submitting a daily log from the Android app.
 * Avoids exposing raw JPA entities in the API layer and prevents circular JSON issues.
 */
public class DailyLogRequest {

    private String userId;
    private String date;
    private Integer painLevel;
    private Integer romMm;
    private String feedback;
    private String reportedBy;   // "self" or "caretaker"
    private String algorithmMode; // "static" or "dynamic"
    private String overallStatus; // "done", "partial", "missed"
    private List<ExerciseLogDto> exercises;

    public DailyLogRequest() {}

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public Integer getPainLevel() { return painLevel; }
    public void setPainLevel(Integer painLevel) { this.painLevel = painLevel; }

    public Integer getRomMm() { return romMm; }
    public void setRomMm(Integer romMm) { this.romMm = romMm; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public String getReportedBy() { return reportedBy; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }

    public String getAlgorithmMode() { return algorithmMode; }
    public void setAlgorithmMode(String algorithmMode) { this.algorithmMode = algorithmMode; }

    public String getOverallStatus() { return overallStatus; }
    public void setOverallStatus(String overallStatus) { this.overallStatus = overallStatus; }

    public List<ExerciseLogDto> getExercises() { return exercises; }
    public void setExercises(List<ExerciseLogDto> exercises) { this.exercises = exercises; }

    // ─── Nested DTO ───────────────────────────────────────────────────────────

    public static class ExerciseLogDto {
        private String exerciseId;
        private String name;
        private Boolean completed;

        public ExerciseLogDto() {}

        public String getExerciseId() { return exerciseId; }
        public void setExerciseId(String exerciseId) { this.exerciseId = exerciseId; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public Boolean getCompleted() { return completed; }
        public void setCompleted(Boolean completed) { this.completed = completed; }
    }
}
