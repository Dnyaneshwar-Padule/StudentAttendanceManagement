package com.attendance.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents an attendance record in the Student Attendance Management System.
 *
 * Maps to the Attendance table with the following schema:
 * -----------------------------------------------------------------------------------------
 * attendance_id   SERIAL PRIMARY KEY
 * student_id      INTEGER NOT NULL REFERENCES Users(user_id)
 * subject_code    VARCHAR(20) NOT NULL REFERENCES Subjects(subject_code)
 * attendance_date DATE NOT NULL
 * status          VARCHAR(20) NOT NULL CHECK (status IN ('Present', 'Absent', 'On Leave'))
 * semester        VARCHAR(10) NOT NULL
 * academic_year   VARCHAR(20) NOT NULL
 * marked_by       VARCHAR(100)            -- Identifier of the user who marked attendance
 * remarks         TEXT                    -- Additional comments or remarks
 * created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
 * updated_at      TIMESTAMP
 * UNIQUE (student_id, subject_code, attendance_date)
 * -----------------------------------------------------------------------------------------
 */
public class Attendance {
    // Primary key for the attendance record
    private int attendanceId;
    
    // Foreign key: ID of the student for whom attendance is recorded
    private int studentId;
    
    // Foreign key: Subject code representing the subject for which attendance is taken
    private String subjectCode;
    
    //Foreign key : Department Id representing the department 
    private int departmentId;

    // The date on which attendance is recorded
    private LocalDate attendanceDate;
    
    // Attendance status (allowed values: "Present", "Absent", "On Leave")
    private String status;
    
    // The semester during which this attendance record applies
    private String semester;
    
    // The academic year for this attendance record (e.g., "2024-2025")
    private String academicYear;
    
    // The identifier (typically a username or ID) of the user who marked the attendance
    private String markedBy;
    
    // Optional remarks or comments about the attendance record
    private String remarks;
    
    // Timestamp when the attendance record was created
    private LocalDateTime createdAt;
    
    // Timestamp when the attendance record was last updated
    private LocalDateTime updatedAt;
    
    /**
     * Default constructor.
     * Initializes createdAt and updatedAt to the current timestamp.
     */
    public Attendance() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    
    public int getAttendanceId() {
        return attendanceId;
    }
    
    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }
    
    public int getStudentId() {
        return studentId;
    }
    
    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }
    
    public String getSubjectCode() {
        return subjectCode;
    }
    
    public int getDepartmentId() { 
    	return departmentId;
    }
    
    public void setDepartmentId(int departmentId) {
    	this.departmentId = departmentId;
    }
    
    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }
    
    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }
    
    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getSemester() {
        return semester;
    }
    
    public void setSemester(String semester) {
        this.semester = semester;
    }
    
    public String getAcademicYear() {
        return academicYear;
    }
    
    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }
    
    public String getMarkedBy() {
        return markedBy;
    }
    
    public void setMarkedBy(String markedBy) {
        this.markedBy = markedBy;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "Attendance{" +
               "attendanceId=" + attendanceId +
               ", studentId=" + studentId +
               ", subjectCode='" + subjectCode + '\'' +
               ", attendanceDate=" + attendanceDate +
               ", status='" + status + '\'' +
               ", semester='" + semester + '\'' +
               ", academicYear='" + academicYear + '\'' +
               ", markedBy='" + markedBy + '\'' +
               ", remarks='" + remarks + '\'' +
               ", createdAt=" + createdAt +
               ", updatedAt=" + updatedAt +
               '}';
    }
}
