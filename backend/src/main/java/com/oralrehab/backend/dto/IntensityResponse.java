package com.oralrehab.backend.dto;

/**
 * Response DTO containing the next-day exercise intensity computed by the adaptive algorithm.
 * Returned alongside the saved DailyLog so the Android app can immediately update its UI.
 */
public class IntensityResponse {

    private String level;      // "easy", "medium", "hard"
    private int reps;
    private int holdSec;
    private int sets;
    private String algorithmMode; // "static" or "dynamic"

    public IntensityResponse() {}

    public IntensityResponse(String level, int reps, int holdSec, int sets, String algorithmMode) {
        this.level = level;
        this.reps = reps;
        this.holdSec = holdSec;
        this.sets = sets;
        this.algorithmMode = algorithmMode;
    }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }

    public int getHoldSec() { return holdSec; }
    public void setHoldSec(int holdSec) { this.holdSec = holdSec; }

    public int getSets() { return sets; }
    public void setSets(int sets) { this.sets = sets; }

    public String getAlgorithmMode() { return algorithmMode; }
    public void setAlgorithmMode(String algorithmMode) { this.algorithmMode = algorithmMode; }
}
