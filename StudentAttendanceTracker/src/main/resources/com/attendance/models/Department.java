package com.attendance.models;

import java.time.LocalDateTime;

/**
 * Represents a Department in the Student Attendance Management System.
 * Final schema:
 * - department_id SERIAL PRIMARY KEY
 * - department_name VARCHAR(100) NOT NULL
 * - hod_id INTEGER REFERENCES Users(user_id)
 * - created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
 * - updated_at TIMESTAMP
 */
public class Department {
    // Primary key for the department
    private int departmentId;
    
    // The name of the department
    private String departmentName;
    
    // Head of Department (User ID); may be null if not assigned
    private Integer hodId;
    
    // Timestamp for when the department record was created
    private LocalDateTime createdAt;
    
    // Timestamp for when the department record was last updated
    private LocalDateTime updatedAt;
    
    /**
     * Default constructor.
     * Initializes createdAt and updatedAt to the current time.
     */
    public Department() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Constructor with essential fields.
     * 
     * @param departmentName The name of the department.
     * @param hodId The head of department's user ID.
     */
    public Department(String departmentName, Integer hodId) {
        this();
        this.departmentName = departmentName;
        this.hodId = hodId;
    }
    
    public Department(String departmentName) {
    	this();
    	this.departmentName = departmentName;
    }
    
    /**
     * Full constructor.
     * 
     * @param departmentId The department ID.
     * @param departmentName The department name.
     * @param hodId The head of department's user ID.
     * @param createdAt The creation timestamp.
     * @param updatedAt The last update timestamp.
     */
    public Department(int departmentId, String departmentName, Integer hodId, 
                      LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.hodId = hodId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // Getters and Setters
    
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
     * Gets the department name.
     * @return the department name.
     */
    public String getDepartmentName() {
        return departmentName;
    }
    
    /**
     * Sets the department name.
     * @param departmentName the department name.
     */
    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }
    
    /**
     * Gets the head of department's user ID.
     * @return the HOD's user ID, or null if not assigned.
     */
    public Integer getHodId() {
        return hodId;
    }
    
    /**
     * Sets the head of department's user ID.
     * @param hodId the HOD's user ID.
     */
    public void setHodId(Integer hodId) {
        this.hodId = hodId;
    }
    
    /**
     * Gets the creation timestamp.
     * @return the creation timestamp.
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Sets the creation timestamp.
     * @param createdAt the creation timestamp.
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Gets the last update timestamp.
     * @return the update timestamp.
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    /**
     * Sets the last update timestamp.
     * @param updatedAt the update timestamp.
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    /**
     * Updates the updatedAt timestamp to the current time.
     */
    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "Department [departmentId=" + departmentId + ", departmentName=" + departmentName 
                + ", hodId=" + hodId + ", createdAt=" + createdAt + ", updatedAt=" + updatedAt + "]";
    }
}
