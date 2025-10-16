package com.attendance.models;

import java.sql.Timestamp;

/**
 * Represents a classroom log entry for a student.
 * This model captures IN/OUT scan data for a student in a specific classroom,
 * for a particular subject, class, and academic year.
 */
public class StudentClassroomLog {

    private int logId;

    /**
     * ID of the student (Foreign Key to users table)
     */
    private int studentId;

    /**
     * ID of the class (Foreign Key to classes table)
     */
    private int classId;

    /**
     * Timestamp when the student scanned (entry or exit)
     */
    private Timestamp logTime;

    /**
     * Type of log: either 'IN' or 'OUT'
     */
    private String logType;

    /**
     * Academic year in which the log entry was recorded
     */
    private String academicYear;

    /**
     * Timestamp when the record was created
     */
    private Timestamp createdAt;
    
    public StudentClassroomLog() {}
    
    public StudentClassroomLog(int logId, int studentId, int classId, Timestamp logTime, String logType, String academicYear, Timestamp createdAt) {
        this.logId = logId;
        this.studentId = studentId;
        this.classId = classId;
        this.logTime = logTime;
        this.logType = logType;
        this.academicYear = academicYear;
        this.createdAt = createdAt;
    }


    // ----------------- Getters & Setters ------------------

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public Timestamp getLogTime() {
        return logTime;
    }

    public void setLogTime(Timestamp logTime) {
        this.logTime = logTime;
    }

    public String getLogType() {
        return logType;
    }

    public void setLogType(String logType) {
        this.logType = logType;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
