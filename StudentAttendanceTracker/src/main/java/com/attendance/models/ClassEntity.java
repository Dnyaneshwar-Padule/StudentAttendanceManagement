package com.attendance.models;

import java.time.LocalDateTime;

/**
 * Represents a class (group of students) in the Student Attendance Management System.
 * This entity corresponds to the Classes table in the database.
 * 
 * Final Schema for Classes:
 * - class_id SERIAL PRIMARY KEY
 * - class_name VARCHAR(100) NOT NULL
 * - department_id INTEGER NOT NULL REFERENCES Departments(department_id)
 * - class_teacher_id INTEGER REFERENCES Users(user_id)
 * - created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
 * - updated_at TIMESTAMP
 */
public class ClassEntity {
    // Primary key (class_id in the database)
    private int id;
    
    // Name of the class (stored as class_name)
    private String className;
    
    // Foreign key: the ID of the department to which this class belongs
    private int departmentId;
    
    // Optional: the ID of the class teacher (referencing Users)
    private Integer classTeacherId;
    
    // Timestamp when this record was created
    private LocalDateTime createdAt;
    
    // Timestamp when this record was last updated
    private LocalDateTime updatedAt;
    
    // Reference to the Department object for additional relationship handling
    private Department department;
    
    /**
     * Default constructor.
     * Initializes createdAt and updatedAt to the current time.
     */
    public ClassEntity() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Constructor with essential fields.
     * 
     * @param className      the name of the class
     * @param departmentId   the department ID this class belongs to
     * @param classTeacherId the class teacher's user ID (can be null)
     */
    public ClassEntity(String className, int departmentId, Integer classTeacherId) {
        this();
        this.className = className;
        this.departmentId = departmentId;
        this.classTeacherId = classTeacherId;
    }
    
    /**
     * Full constructor.
     * 
     * @param id             the class ID
     * @param className      the name of the class
     * @param departmentId   the department ID this class belongs to
     * @param classTeacherId the class teacher's user ID (can be null)
     * @param createdAt      the creation timestamp
     * @param updatedAt      the last update timestamp
     */
    public ClassEntity(int id, String className, int departmentId, Integer classTeacherId, 
                       LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.className = className;
        this.departmentId = departmentId;
        this.classTeacherId = classTeacherId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // Getters and Setters

    /**
     * Returns the unique ID of the class.
     * @return class ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique ID of the class.
     * @param id the class ID
     */
    public void setId(int id) {
        this.id = id;
    }
    
    /**
     * Returns the name of the class.
     * @return class name
     */
    public String getClassName() {
        return className;
    }
    
    /**
     * Sets the name of the class.
     * @param className the class name
     */
    public void setClassName(String className) {
        this.className = className;
    }
    
    /**
     * Returns the department ID to which the class belongs.
     * @return department ID
     */
    public int getDepartmentId() {
        return departmentId;
    }
    
    /**
     * Sets the department ID for this class.
     * @param departmentId the department ID
     */
    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }
    
    /**
     * Returns the class teacher's user ID.
     * @return class teacher ID, or null if not assigned
     */
    public Integer getClassTeacherId() {
        return classTeacherId;
    }
    
    /**
     * Sets the class teacher's user ID.
     * @param classTeacherId the class teacher ID
     */
    public void setClassTeacherId(Integer classTeacherId) {
        this.classTeacherId = classTeacherId;
    }
    
    /**
     * Returns the creation timestamp of the class record.
     * @return creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Sets the creation timestamp of the class record.
     * @param createdAt the creation timestamp
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Returns the last update timestamp of the class record.
     * @return update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    /**
     * Sets the last update timestamp of the class record.
     * @param updatedAt the update timestamp
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    /**
     * Returns the associated Department object.
     * @return Department object
     */
    public Department getDepartment() {
        return department;
    }
    
    /**
     * Sets the associated Department object.
     * Also updates the departmentId field.
     * @param department the Department object
     */
    public void setDepartment(Department department) {
        this.department = department;
        if (department != null) {
            this.departmentId = department.getDepartmentId();
        }
    }
    
    /**
     * Updates the updatedAt field to the current time.
     */
    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Returns a human-readable representation of the class.
     * @return string representation of the class
     */
    @Override
    public String toString() {
        return "ClassEntity [id=" + id + ", className=" + className 
                + ", departmentId=" + departmentId 
                + ", classTeacherId=" + classTeacherId 
                + ", createdAt=" + createdAt 
                + ", updatedAt=" + updatedAt + "]";
    }
}
