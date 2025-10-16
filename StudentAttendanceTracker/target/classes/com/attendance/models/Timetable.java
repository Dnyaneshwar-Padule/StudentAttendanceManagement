package com.attendance.models;

import java.time.LocalTime;

/**
 * Represents a scheduled subject period for a class in the academic timetable.
 * Supports both full-class lectures and batch-wise practical sessions.
 */
public class Timetable {

    private int timetableId;
    
    /**
     * ID of the class this timetable entry belongs to.
     */
    private int classId;

    /**
     * Subject code for the scheduled lecture or practical.
     */
    private String subjectCode;

    /**
     * Day of the week (e.g., Monday, Tuesday).
     */
    private String dayOfWeek;

    /**
     * Starting time of the lecture/practical.
     */
    private LocalTime startTime;

    /**
     * Ending time of the lecture/practical.
     */
    private LocalTime endTime;

    /**
     * Room in which the lecture/practical will be conducted.
     */
    private String room;

    /**
     * Name of the batch (A, B, C) for batch-wise practicals.
     * Nullable if the lecture is for the full class.
     */
    private String batchName;

    /**
     * Academic year for which this timetable entry is valid.
     */
    private String academicYear;

    // ---------------- Getters and Setters ----------------

    public int getTimetableId() {
        return timetableId;
    }

    public void setTimetableId(int timetableId) {
        this.timetableId = timetableId;
    }

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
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

    public void setEndTime(LocalTime localTime) {
        this.endTime = localTime;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getBatchName() {
        return batchName;
    }

    public void setBatchName(String batchName) {
        this.batchName = batchName;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }
}
