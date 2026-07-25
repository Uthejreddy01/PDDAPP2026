package com.oralrehab.backend.dto;

/**
 * Wraps both the saved DailyLog ID and the next-day intensity recommendation
 * in a single response to avoid a second round-trip from the Android client.
 */
public class DailyLogResponse {

    private String logId;
    private IntensityResponse nextIntensity;

    public DailyLogResponse() {}

    public DailyLogResponse(String logId, IntensityResponse nextIntensity) {
        this.logId = logId;
        this.nextIntensity = nextIntensity;
    }

    public String getLogId() { return logId; }
    public void setLogId(String logId) { this.logId = logId; }

    public IntensityResponse getNextIntensity() { return nextIntensity; }
    public void setNextIntensity(IntensityResponse nextIntensity) { this.nextIntensity = nextIntensity; }
}
