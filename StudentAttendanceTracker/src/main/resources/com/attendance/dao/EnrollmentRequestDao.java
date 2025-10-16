package com.attendance.dao;

import java.sql.SQLException;
import java.util.List;

import com.attendance.models.EnrollmentRequest;
import com.attendance.models.User;

/**
 * Data Access Object interface for EnrollmentRequest entity
 */
public interface EnrollmentRequestDao {
    
	
	/**
     * checks if a user's enrollment request is approved
     * 
     * @param userId The id of the user
     * @return true if user is approved, false otherwise
     */
	 boolean isApproved(int userId);
	
    /**
     * Create a new enrollment request in the database
     * 
     * @param request The enrollment request to create
     * @return The ID of the created enrollment request
     */
    int createEnrollmentRequest(EnrollmentRequest request);
    
    /**
     * Get an enrollment request by ID
     * 
     * @param requestId The ID of the enrollment request
     * @return The enrollment request, or null if not found
     */
    EnrollmentRequest getEnrollmentRequestById(int requestId);
    
    /**
     * Get enrollment requests by student ID
     * 
     * @param studentId The ID of the student
     * @return List of enrollment requests for the specified student
     */
    List<EnrollmentRequest> getEnrollmentRequestsByStudentId(int studentId);
    
    /**
     * Get enrollment requests by class ID
     * 
     * @param classId The ID of the class
     * @return List of enrollment requests for the specified class
     */
    List<EnrollmentRequest> getEnrollmentRequestsByClassId(int classId);
    
    /**
     * Get enrollment requests by status
     * 
     * @param status The status of the enrollment request
     * @return List of enrollment requests with the specified status
     */
    List<EnrollmentRequest> getEnrollmentRequestsByStatus(String status);
    
    /**
     * Update an existing enrollment request
     * 
     * @param request The enrollment request with updated information
     * @return true if successful, false otherwise
     */
    boolean updateEnrollmentRequest(EnrollmentRequest request);
    
    /**
     * Delete an enrollment request by ID
     * 
     * @param requestId The ID of the enrollment request to delete
     * @return true if successful, false otherwise
     */
    boolean deleteEnrollmentRequest(int requestId);
    
    /**
     * Get all enrollment requests
     * 
     * @return List of all enrollment requests
     */
    List<EnrollmentRequest> getAllEnrollmentRequests();
    
    /**
     * Approve an enrollment request
     * 
     * @param requestId The ID of the enrollment request to approve
     * @param approverUserId The ID of the user approving the request
     * @return true if successful, false otherwise
     */
    boolean approveEnrollmentRequest(int requestId, int approverUserId);
    
    /**
     * Reject an enrollment request
     * 
     * @param requestId The ID of the enrollment request to reject
     * @param approverUserId The ID of the user rejecting the request
     * @param reason The reason for rejection
     * @return true if successful, false otherwise
     */
    boolean rejectEnrollmentRequest(int requestId, int approverUserId, String reason);
    
    /**
     * Get pending enrollment requests for a department
     * 
     * @param departmentId The ID of the department
     * @return List of pending enrollment requests for the specified department
     */
    List<EnrollmentRequest> getPendingEnrollmentRequestsByDepartmentId(int departmentId);
    
    /**
     * Get an enrollment request by ID
     * 
     * @param requestId The ID of the enrollment request
     * @return The enrollment request, or null if not found
     */
    EnrollmentRequest getRequestById(int requestId);
    
    /**
     * Get pending enrollment requests for a specific verifier role
     * 
     * @param verifierRole The role of the verifier (e.g., "Principal", "HOD", "Class Teacher")
     * @param departmentId The department ID (can be null for Principal)
     * @return List of pending enrollment requests for the specified verifier
     */
    List<EnrollmentRequest> getPendingRequestsForVerifier(String verifierRole, Integer departmentId);
    
    /**
     * Update the status of an enrollment request
     * 
     * @param requestId The ID of the enrollment request
     * @param status The new status of the request
     * @param approverId The ID of the user updating the status
     * @return true if successful, false otherwise
     */
    boolean updateRequestStatus(int requestId, String status, int approverId);

    /**
     * Get Enrollment Request by User ID
     * 
     * @param userId The ID of the user
     * @return EnrollmentRequest object if successful, null otherwise
     */
    EnrollmentRequest getEnrollmentReqiestByUser(int userId);
    
    /**
     * Get Enrollment Request by Academic Year
     * 
     * @param academiYear The academicYear
     * @return List of EnrollmentRequests if successful, null otherwise
     */
    List<EnrollmentRequest> getByAcademicYear(String academicYear);
    
    /**
     * Get Enrollment Request by Approver
     * 
     * @param approverId The id of the enrollment request approver
     * @return List of EnrollmentRequests if successful, null otherwise
     */
    List<EnrollmentRequest> getByApprover(int approverId);
    
    /**
     * Update status of enrollment request
     * 
     * @param requestId The id of the enrollment request
     * @param status The status of the enrollment request ('Approved' || 'Pending' || 'Rejected')
     * @param approverId The id of the enrollment request approver
     * @param comment The comments made by the enrollment request approver
     * @return List of EnrollmentRequests if successful, null otherwise
     */
    boolean updateStatusWithComment(int requestId, String status, int approverId, String comments);

    /**
     * Get pending requests for class teacher
     * 
     * @param classTeacherId The id of the classTeacher
     * @return List of EnrollmentRequests if successful, null otherwise
     */
    List<EnrollmentRequest> getPendingRequestsForClassTeacher(int classTeacherId);

    /**
     * Get all pending HODs
     * 
     * @return List of EnrollmentRequests if successful, null otherwise
     */
    List<EnrollmentRequest> getAllPendingHODs();

    /**
     * Get enrollment requests for users by role
     * 
     * @param u User, currently logged in User
     * @param role Role ('HOD' | 'Teacher' | 'Student')
     * @return List of EnrollmentRequests 
     * 
     * <p>
     *  It accepts two parameters: a User (the currently logged‐in user) and a String (the target role whose enrollment requests should be returned).
	 *	If the logged‐in user is an Admin or Principal, then all enrollment requests for users with the given role will be returned.
	 *	If the logged‐in user is an HOD (and the target role isn’t Admin/Principal/HOD), then we:
	 *	First, determine the HOD’s department (from the Departments table via hod_id),
	 *	Then return only those enrollment requests for users with the specified role who belong to classes within that department.
	 *	If the logged‐in user is a Teacher (and the target role must be "Student"), then we:
	 *	First, check that the teacher is assigned as a class teacher (by checking the Classes table for matching class_teacher_id),
	 *	Then return enrollment requests for users with role "Student" that belong to those classes. 
	 *	</p>
     * 
     */
	List<EnrollmentRequest> getEnrollmentRequestsForUserByRole(User u, String role);

	/**
     * Get enrollment requests for users by role and enrollmentRequest Status
     * @param u User, currently logged in User
     * @param role Role ('HOD' | 'Teacher' | 'Student')
	 * @param status EnrollmentRequest status ('Approved' | 'Pending' | 'Rejected')
     * @return List of EnrollmentRequests 
	 */
	List<EnrollmentRequest> getEnrollmentRequestsForUserByRoleAndStatus(User u, String role, String status);

	List<EnrollmentRequest> getEnrollmentRequestsForHODByStatusANDAcademicYear(int departmentId, String status,
			String academicYear) throws SQLException;

}