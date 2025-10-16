package com.attendance.models;

import java.sql.SQLException;
import java.time.LocalDateTime;

import com.attendance.dao.ClassDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;

/**
 * Represents an enrollment request submitted by a user (student, teacher, etc.)
 * in the Student Attendance Management System.
 *
 * Final Schema for EnrollmentRequests:
 * ----------------------------------------------------------------------------
 * request_id      SERIAL PRIMARY KEY
 * user_id         INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE
 * academic_year   VARCHAR(20) NOT NULL
 * class_id        INT NOT NULL REFERENCES classes(class_id) ON DELETE CASCADE
 * request_status  VARCHAR(20) DEFAULT 'Pending' 
 *                 CHECK (request_status IN ('Pending', 'Approved', 'Rejected'))
 * requested_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
 * reviewed_at     TIMESTAMP
 * approved_by     INT REFERENCES users(user_id)  -- ID of the approver
 * remarks         TEXT                           -- Comments/remarks on the request
 * ----------------------------------------------------------------------------
 */
public class EnrollmentRequest {
    
    // Unique identifier for the enrollment request
    private int requestId;
    
    // The ID of the user who submitted the request
    private int userId;
    
    // The academic year for which the request is made (e.g., "2024-2025")
    private String academicYear;
    
    // The class the user is requesting to enroll in (foreign key to Classes)
    private int classId;
    
    // The status of the request: 'Pending', 'Approved', or 'Rejected'
    private String requestStatus;
    
    // The timestamp when the request was submitted
    private LocalDateTime requestedAt;
    
    // The timestamp when the request was reviewed (approved/rejected)
    private LocalDateTime reviewedAt;
    
    // The ID of the user who approved/rejected the request
    private Integer approvedBy;
    
    // Optional remarks or comments regarding the request
    private String remarks;
    
    private UserDao userDao = new UserDaoImpl();
    private StudentEnrollmentDao studentEnrollmentDao = new StudentEnrollmentDaoImpl(); 
    private ClassDao classDao = new ClassDaoImpl();
    
    /**
     * Default constructor.
     * Initializes the enrollment request with default values.
     */
    public EnrollmentRequest() {
        // Set default status to 'Pending'
        this.requestStatus = "Pending";
        // Initialize requestedAt to the current time
        this.requestedAt = LocalDateTime.now();
    }
    
    /**
     * Constructor with essential fields.
     *
     * @param userId       the ID of the user submitting the request
     * @param academicYear the academic year (e.g., "2024-2025")
     * @param classId      the class ID the user is requesting enrollment in
     */
    public EnrollmentRequest(int userId, String academicYear, int classId) {
        this();
        this.userId = userId;
        this.academicYear = academicYear;
        this.classId = classId;
    }
    
    // Getters and Setters
    
    public int getRequestId() {
        return requestId;
    }
    
    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getAcademicYear() {
        return academicYear;
    }
    
    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }
    
    public int getClassId() {
        return classId;
    }
    
    public void setClassId(int classId) {
        this.classId = classId;
    }
    
    public String getRequestStatus() {
        return requestStatus;
    }
    
    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }
    
    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }
    
    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }
    
    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }
    
    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
    
    public Integer getApprovedBy() {
        return approvedBy;
    }
    
    public void setApprovedBy(Integer approvedBy) {
        this.approvedBy = approvedBy;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    
    public User getUser() {
    	try {
			return userDao.findById(userId);
		} catch (SQLException e) {
			e.printStackTrace();
			return null;
		}
    }
    
    public ClassEntity getClassEntity() {
    	return classDao.getClassById(classId);
    }
    
    public StudentEnrollment getStudentEnrollment() {
    	try {
    		return studentEnrollmentDao.getById(String.valueOf(userId));
    	}catch(Exception e){
    		return null;
    	}
    }
    
    @Override
    public String toString() {
        return "EnrollmentRequest{" +
                "requestId=" + requestId +
                ", userId=" + userId +
                ", academicYear='" + academicYear + '\'' +
                ", classId=" + classId +
                ", requestStatus='" + requestStatus + '\'' +
                ", requestedAt=" + requestedAt +
                ", reviewedAt=" + reviewedAt +
                ", approvedBy=" + approvedBy +
                ", remarks='" + remarks + '\'' +
                '}';
    }
}
