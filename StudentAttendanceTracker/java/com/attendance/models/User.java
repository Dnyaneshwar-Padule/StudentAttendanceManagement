package com.attendance.models;

import java.time.LocalDateTime;

import com.attendance.dao.UserDao;
import com.attendance.dao.impl.UserDaoImpl;

/**
 * Represents a user in the attendance management system.
 * 
 * Final Schema:
 * -------------------------------------------------------------
 * user_id      SERIAL PRIMARY KEY
 * full_name    VARCHAR(100) NOT NULL
 * email        VARCHAR(100) UNIQUE NOT NULL
 * password     VARCHAR(100) NOT NULL
 * phone        VARCHAR(20)
 * address      TEXT
 * role         VARCHAR(20) NOT NULL CHECK (role IN ('Admin', 'Principal', 'HOD', 'Teacher', 'Student'))
 * status       VARCHAR(20) NOT NULL DEFAULT 'Active' CHECK (status IN ('Active', 'Inactive', 'Suspended'))
 * created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
 * updated_at   TIMESTAMP
 * -------------------------------------------------------------
 */
public class User {
    private int userId;          // Primary key for the User (maps to user_id)
    private String fullName;     // User's full name (maps to full_name)
    private String email;        // User's email address (must be unique)
    private String password;     // User's password (should be stored hashed)
    private String phone;        // User's phone number (maps to phone)
    private String address;      // User's residential address
    private String role;         // User's role: Admin, Principal, HOD, Teacher, Student
    private String status;       // User status: Active, Inactive, Suspended
    private LocalDateTime createdAt; // Timestamp when the user was created
    private LocalDateTime updatedAt; // Timestamp when the user was last updated

    private int departmentId;
    private UserDao userDao;
    
    /**
     * Default constructor.
     * Initializes the user with default values.
     */
    public User() {
    	this.userDao = new UserDaoImpl();
        this.status = "Active";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Constructor with essential fields.
     *
     * @param fullName User's full name.
     * @param email    User's email address.
     * @param password User's password.
     * @param role     User's role.
     */
    public User(String fullName, String email, String password, String role) {
        this();
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    /**
     * Full constructor for all fields.
     *
     * @param userId     User ID.
     * @param fullName   User's full name.
     * @param email      User's email address.
     * @param password   User's password.
     * @param phone      User's phone number.
     * @param address    User's address.
     * @param role       User's role.
     * @param status     User's status.
     * @param createdAt  Creation timestamp.
     * @param updatedAt  Update timestamp.
     */
    public User(int userId, String fullName, String email, String password, String phone, String address,
                String role, String status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.address = address;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.userDao = new UserDaoImpl();
    }

    // Getters and Setters

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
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

    /**
     * Updates the updatedAt timestamp to the current time.
     */
    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }

    public int getDepartmentId() {
		departmentId =  userDao.getDepartmentId(this);
		return departmentId;
    }
    
    public void setDepartmentId(int id) {
    	departmentId = id;
    }
    
    @Override
    public String toString() {
        return "User [userId=" + userId +
               ", fullName=" + fullName +
               ", email=" + email +
               ", role=" + role +
               ", status=" + status + "]";
    }

}
