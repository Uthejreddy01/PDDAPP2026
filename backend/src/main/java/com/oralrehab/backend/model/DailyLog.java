package com.oralrehab.backend.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "daily_logs")
public class DailyLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String date;

    private Integer painLevel = 0;
    private Integer romMm;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    private String reportedBy = "self"; // "self" or "caretaker"
    private String algorithmMode;
    private String assignedIntensityLevel;
    private Integer assignedReps;
    private Integer assignedHoldSec;
    private Integer assignedSets;
    private String overallStatus; // "done", "partial", "missed"

    @OneToMany(mappedBy = "dailyLog", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExerciseLog> exercises;

    public DailyLog() {}

    public DailyLog(UUID id, User user, String date, Integer painLevel, String feedback, String reportedBy, String algorithmMode, String assignedIntensityLevel, Integer assignedReps, Integer assignedHoldSec, Integer assignedSets, String overallStatus, List<ExerciseLog> exercises) {
        this.id = id;
        this.user = user;
        this.date = date;
        this.painLevel = painLevel;
        this.feedback = feedback;
        this.reportedBy = reportedBy;
        this.algorithmMode = algorithmMode;
        this.assignedIntensityLevel = assignedIntensityLevel;
        this.assignedReps = assignedReps;
        this.assignedHoldSec = assignedHoldSec;
        this.assignedSets = assignedSets;
        this.overallStatus = overallStatus;
        this.exercises = exercises;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public Integer getPainLevel() { return painLevel; }
    public void setPainLevel(Integer painLevel) { this.painLevel = painLevel; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public String getReportedBy() { return reportedBy; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }
    public String getAlgorithmMode() { return algorithmMode; }
    public void setAlgorithmMode(String algorithmMode) { this.algorithmMode = algorithmMode; }
    public String getAssignedIntensityLevel() { return assignedIntensityLevel; }
    public void setAssignedIntensityLevel(String assignedIntensityLevel) { this.assignedIntensityLevel = assignedIntensityLevel; }
    public Integer getAssignedReps() { return assignedReps; }
    public void setAssignedReps(Integer assignedReps) { this.assignedReps = assignedReps; }
    public Integer getAssignedHoldSec() { return assignedHoldSec; }
    public void setAssignedHoldSec(Integer assignedHoldSec) { this.assignedHoldSec = assignedHoldSec; }
    public Integer getAssignedSets() { return assignedSets; }
    public void setAssignedSets(Integer assignedSets) { this.assignedSets = assignedSets; }
    public String getOverallStatus() { return overallStatus; }
    public void setOverallStatus(String overallStatus) { this.overallStatus = overallStatus; }
    public Integer getRomMm() { return romMm; }
    public void setRomMm(Integer romMm) { this.romMm = romMm; }
    public List<ExerciseLog> getExercises() { return exercises; }
    public void setExercises(List<ExerciseLog> exercises) { this.exercises = exercises; }
}
