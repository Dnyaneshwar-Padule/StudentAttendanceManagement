package com.attendance.models;

import java.time.LocalTime;

/**
 * Represents a recess period within a specific academic year.
 * Recess periods are used to exclude attendance scans within the break time.
 */
public class RecessPeriod {

    private int recessId;

    /**
     * Start time of the recess period (e.g., 12:30 PM)
     */
    private LocalTime startTime;

    /**
     * End time of the recess period (e.g., 1:00 PM)
     */
    private LocalTime endTime;

    /**
     * Academic year in which this recess period is valid
     */
    private String academicYear;

    // ----------------- Getters & Setters ------------------

    public int getRecessId() {
        return recessId;
    }

    public void setRecessId(int recessId) {
        this.recessId = recessId;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }
}
