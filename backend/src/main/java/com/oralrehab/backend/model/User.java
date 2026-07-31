package com.oralrehab.backend.model;

import jakarta.persistence.*;
import java.util.UUID;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String role; // "patient", "caretaker", "doctor"

    @Column(nullable = false)
    private String password;

    private String dob;
    private String gender;
    private String surgeryDate;
    private String condition;
    private String address;
    private UUID doctorId;
    private UUID caretakerId;
    private UUID linkedPatientId;

    @Column(nullable = false)
    private String algorithmMode = "static"; // "static" or "dynamic"

    private Integer recoveryDay = 0;
    private Integer assignedReps = 10;
    private Integer assignedSets = 2;
    private Integer assignedHoldSec = 5;

    @Column(nullable = true)
    private Boolean isOnboarded = false;

    public User() {}

    public User(UUID id, String name, String email, String role, String password, String dob, String gender, String surgeryDate, UUID doctorId, UUID caretakerId, UUID linkedPatientId, String algorithmMode, Integer recoveryDay, Boolean isOnboarded) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.password = password;
        this.dob = dob;
        this.gender = gender;
        this.surgeryDate = surgeryDate;
        this.doctorId = doctorId;
        this.caretakerId = caretakerId;
        this.linkedPatientId = linkedPatientId;
        this.algorithmMode = algorithmMode;
        this.recoveryDay = recoveryDay;
        this.isOnboarded = isOnboarded;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getSurgeryDate() { return surgeryDate; }
    public void setSurgeryDate(String surgeryDate) { this.surgeryDate = surgeryDate; }
    public UUID getDoctorId() { return doctorId; }
    public void setDoctorId(UUID doctorId) { this.doctorId = doctorId; }
    public UUID getCaretakerId() { return caretakerId; }
    public void setCaretakerId(UUID caretakerId) { this.caretakerId = caretakerId; }
    public UUID getLinkedPatientId() { return linkedPatientId; }
    public void setLinkedPatientId(UUID linkedPatientId) { this.linkedPatientId = linkedPatientId; }
    public String getAlgorithmMode() { return algorithmMode; }
    public void setAlgorithmMode(String algorithmMode) { this.algorithmMode = algorithmMode; }

    public Integer getRecoveryDay() { 
        if (surgeryDate == null || surgeryDate.isEmpty()) return 0;
        try {
            LocalDate surgery = LocalDate.parse(surgeryDate);
            LocalDate today = LocalDate.now();
            long days = ChronoUnit.DAYS.between(surgery, today);
            return (int) Math.max(0, days);
        } catch (Exception e) {
            return 0;
        }
    }
    public void setRecoveryDay(Integer recoveryDay) { this.recoveryDay = recoveryDay; }
    
    public Integer getAssignedReps() { return assignedReps; }
    public void setAssignedReps(Integer assignedReps) { this.assignedReps = assignedReps; }
    public Integer getAssignedSets() { return assignedSets; }
    public void setAssignedSets(Integer assignedSets) { this.assignedSets = assignedSets; }
    public Integer getAssignedHoldSec() { return assignedHoldSec; }
    public void setAssignedHoldSec(Integer assignedHoldSec) { this.assignedHoldSec = assignedHoldSec; }

    public Boolean getIsOnboarded() { return isOnboarded; }
    public void setIsOnboarded(Boolean isOnboarded) { this.isOnboarded = isOnboarded; }

    @Transient
    private Integer latestPainLevel;

    @Transient
    private Double adherenceRate;

    public Integer getLatestPainLevel() { return latestPainLevel; }
    public void setLatestPainLevel(Integer latestPainLevel) { this.latestPainLevel = latestPainLevel; }

    public Double getAdherenceRate() { return adherenceRate; }
    public void setAdherenceRate(Double adherenceRate) { this.adherenceRate = adherenceRate; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
