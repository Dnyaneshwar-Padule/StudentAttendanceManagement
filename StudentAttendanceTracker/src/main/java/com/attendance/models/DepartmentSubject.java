package com.attendance.models;

import java.time.LocalDateTime;

/**
 * Represents the mapping between a Department and a Subject for a given semester.
 * This model corresponds to the DepartmentSubjects table in the database.
 * 
 * Final Schema for DepartmentSubjects:
 * - department_subject_id SERIAL PRIMARY KEY
 * - department_id INTEGER NOT NULL REFERENCES Departments(department_id)
 * - subject_code VARCHAR(20) NOT NULL REFERENCES Subjects(subject_code)
 * - semester VARCHAR(10) NOT NULL
 * - created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
 * - updated_at TIMESTAMP
 * - UNIQUE (department_id, subject_code, semester)
 */
public class DepartmentSubject {
    // Primary key: department_subject_id
    private int id;
    
    // Foreign key: Department ID
    private int departmentId;
    
    // Foreign key: Subject Code
    private String subjectCode;
    
    // The semester for which this assignment is valid (e.g., "FY", "SY", "TY")
    private String semester;
    
    // Timestamp for when the record was created
    private LocalDateTime createdAt;
    
    // Timestamp for the last update of the record
    private LocalDateTime updatedAt;
    
    // References to related objects (optional for easier joins)
    private Department department;
    private Subject subject;
    
    /**
     * Default constructor.
     */
    public DepartmentSubject() {
    }
    
    /**
     * Constructor with essential fields.
     *
     * @param id          The mapping ID.
     * @param departmentId The department ID.
     * @param subjectCode The subject code.
     * @param semester    The semester.
     */
    public DepartmentSubject(int id, int departmentId, String subjectCode, String semester) {
        this.id = id;
        this.departmentId = departmentId;
        this.subjectCode = subjectCode;
        this.semester = semester;
    }
    
    // Getters and Setters

    /**
     * Gets the mapping ID.
     * @return the department_subject_id.
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the mapping ID.
     * @param id the department_subject_id.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the department ID.
     * @return the department ID.
     */
    public int getDepartmentId() {
        return departmentId;
    }

    /**
     * Sets the department ID.
     * @param departmentId the department ID.
     */
    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    /**
     * Gets the subject code.
     * @return the subject code.
     */
    public String getSubjectCode() {
        return subjectCode;
    }

    /**
     * Sets the subject code.
     * @param subjectCode the subject code.
     */
    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    /**
     * Gets the semester.
     * @return the semester.
     */
    public String getSemester() {
        return semester;
    }

    /**
     * Sets the semester.
     * @param semester the semester.
     */
    public void setSemester(String semester) {
        this.semester = semester;
    }

    /**
     * Gets the created at timestamp.
     * @return the created at timestamp.
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the created at timestamp.
     * @param createdAt the created at timestamp.
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Gets the updated at timestamp.
     * @return the updated at timestamp.
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the updated at timestamp.
     * @param updatedAt the updated at timestamp.
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    /**
     * Gets the associated Department object.
     * @return the Department object.
     */
    public Department getDepartment() {
        return department;
    }
    
    /**
     * Sets the associated Department object.
     * Also updates the departmentId field.
     * @param department the Department object.
     */
    public void setDepartment(Department department) {
        this.department = department;
        if (department != null) {
            this.departmentId = department.getDepartmentId();
        }
    }
    
    /**
     * Gets the associated Subject object.
     * @return the Subject object.
     */
    public Subject getSubject() {
        return subject;
    }
    
    /**
     * Sets the associated Subject object.
     * Also updates the subjectCode field.
     * @param subject the Subject object.
     */
    public void setSubject(Subject subject) {
        this.subject = subject;
        if (subject != null) {
            this.subjectCode = subject.getSubjectCode();
        }
    }
    
    @Override
    public String toString() {
        return "DepartmentSubject [id=" + id 
                + ", departmentId=" + departmentId 
                + ", subjectCode=" + subjectCode 
                + ", semester=" + semester 
                + ", createdAt=" + createdAt 
                + ", updatedAt=" + updatedAt + "]";
    }
}
