package com.attendance.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a student's enrollment record in the attendance management system.
 *
 * Maps to the StudentEnrollments table:
 * ----------------------------------------------------------------------------
 * enrollment_id   VARCHAR(24) PRIMARY KEY
 * student_id      INTEGER NOT NULL REFERENCES Users(user_id)
 * class_id        INTEGER NOT NULL REFERENCES Classes(class_id)
 * semester        VARCHAR(10) NOT NULL
 * academic_year   VARCHAR(20) NOT NULL
 * enrollment_date DATE NOT NULL DEFAULT CURRENT_DATE
 * status          VARCHAR(20) NOT NULL DEFAULT 'Active'
 *                 CHECK (status IN ('Active', 'Inactive', 'Completed', 'Dropped'))
 * roll_number     INTEGER                -- Provided by the student (unique within a class)
 * created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
 * updated_at      TIMESTAMP
 * UNIQUE (student_id, academic_year)
 * UNIQUE (class_id, roll_number)
 * ----------------------------------------------------------------------------
 */
public class StudentEnrollment {
    
    // Unique enrollment identifier (provided by the student or generated externally)
    private String enrollmentId;
    
    // Foreign key to the Users table, identifying the student
    private int studentId;
    
    // Foreign key to the Classes table, indicating the class the student is enrolled in
    private int classId;
    
    // The semester of the enrollment (e.g., "1", "2", etc.)
    private String semester;
    
    // The academic year (e.g., "2024-2025")
    private String academicYear;
    
    // The date when the enrollment was recorded
    private LocalDate enrollmentDate;
    
    // Enrollment status: 'Active', 'Inactive', 'Completed', or 'Dropped'
    private String status;
    
    // The student-provided roll number (unique within a specific class)
    private Integer rollNumber;
    
    // Timestamp when the enrollment record was created
    private LocalDateTime createdAt;
    
    // Timestamp when the enrollment record was last updated
    private LocalDateTime updatedAt;
    
    /**
     * Default constructor.
     * Sets default values:
     * - status: "Active"
     * - enrollmentDate: current date
     * - createdAt and updatedAt: current timestamp
     */
    public StudentEnrollment() {
        this.status = "Active";
        this.enrollmentDate = LocalDate.now();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Constructor with essential fields.
     * 
     * @param studentId    ID of the student.
     * @param classId      ID of the class.
     * @param semester     The semester.
     * @param academicYear The academic year.
     * @param rollNumber   The student-provided roll number.
     */
    public StudentEnrollment(int studentId, int classId, String semester, String academicYear, Integer rollNumber) {
        this();
        this.studentId = studentId;
        this.classId = classId;
        this.semester = semester;
        this.academicYear = academicYear;
        this.rollNumber = rollNumber;
    }

    // Getters and Setters

    public String getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(String enrollmentId) {
        this.enrollmentId = enrollmentId;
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

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(Integer rollNumber) {
        this.rollNumber = rollNumber;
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
        return "StudentEnrollment{" +
                "enrollmentId='" + enrollmentId + '\'' +
                ", studentId=" + studentId +
                ", classId=" + classId +
                ", semester='" + semester + '\'' +
                ", academicYear='" + academicYear + '\'' +
                ", enrollmentDate=" + enrollmentDate +
                ", status='" + status + '\'' +
                ", rollNumber=" + rollNumber +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
