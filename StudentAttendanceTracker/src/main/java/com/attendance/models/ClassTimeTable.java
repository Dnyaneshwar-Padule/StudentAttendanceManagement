package com.attendance.models;

import java.sql.Time;
import java.sql.Timestamp;

/**
 * Represents a time table entry for a specific class.
 * Each record defines one lecture/session scheduled for a class on a particular weekday.
 */
public class ClassTimeTable {

    private int timetableId;        // Unique ID for the timetable entry (Primary Key)
    private int classId;            // ID of the class (Foreign Key to Classes table)
    private String subjectCode;     // Subject code (Foreign Key to Subjects table)
    private String weekday;         // Day of the week (e.g., Monday, Tuesday, etc.)
    private Time startTime;         // Starting time of the lecture
    private Time endTime;           // Ending time of the lecture
    private String room;            // Room number or location (optional)
    private Timestamp createdAt;    // Timestamp when the entry was created
    private Timestamp updatedAt;    // Timestamp when the entry was last updated

    // Getters and Setters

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

    public String getWeekday() {
        return weekday;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
