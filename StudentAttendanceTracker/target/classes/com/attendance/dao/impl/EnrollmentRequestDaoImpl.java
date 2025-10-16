package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.attendance.constants.Status;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.models.EnrollmentRequest;
import com.attendance.models.User;
import com.attendance.utils.DatabaseConnection;

/**
 * Implementation of EnrollmentRequestDao interface for database operations
 */
public class EnrollmentRequestDaoImpl implements EnrollmentRequestDao {

	@Override
	public List<EnrollmentRequest> getEnrollmentRequestsForHODByStatusANDAcademicYear(int departmentId, String status, String academicYear) throws SQLException {
	    List<EnrollmentRequest> requests = new ArrayList<>();
	    String sql = "SELECT er.* " +
	                 "FROM EnrollmentRequests er " +
	                 "JOIN Users u ON er.user_id = u.user_id " +
	                 "JOIN Classes c ON er.class_id = c.class_id " +
	                 "WHERE (u.role = 'Teacher' OR u.role = 'Student') " +
	                 "AND er.request_status = ? " +
	                 "AND er.academic_year = ? " +
	                 "AND c.department_id = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, status);
	        stmt.setString(2, academicYear);
	        stmt.setInt(3, departmentId);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                requests.add(mapResultSetToEnrollmentRequest(rs));
	            }
	        }
	    } catch (SQLException e) {
	        System.out.println("Error fetching enrollment requests for HOD: " + e.getMessage());
	        e.printStackTrace();
	        throw e;
	    }

	    return requests;
	}

	
	@Override
	public List<EnrollmentRequest> getEnrollmentRequestsForUserByRoleAndStatus(User u, String role, String status) {
	    List<EnrollmentRequest> requests = new ArrayList<>();
	    Connection conn = null;
	    PreparedStatement stmt = null;
	    ResultSet rs = null;
	    
	    try {
	        conn = DatabaseConnection.getConnection();
	        String currentUserRole = u.getRole();
	        boolean filterByStatus = (status != null && !status.equalsIgnoreCase("All"));
	        
	        // Case 1: Admin or Principal see all requests for the specified role (with optional status filter)
	        if (currentUserRole.equals("Admin") || currentUserRole.equals("Principal")) {
	            StringBuilder query = new StringBuilder(
	                "SELECT er.* " +
	                "FROM EnrollmentRequests er " +
	                "JOIN Users u2 ON er.user_id = u2.user_id " +
	                "WHERE u2.role = ? ");
	            if(filterByStatus) {
	                query.append(" AND er.request_status = ? ");
	            }
	            stmt = conn.prepareStatement(query.toString());
	            stmt.setString(1, role);
	            if(filterByStatus) {
	                stmt.setString(2, status);
	            }
	        } 
	        // Case 2: HOD – specified role must not be Admin/Principal/HOD
	        else if (currentUserRole.equals("HOD")) {
	            if (role.equals("Admin") || role.equals("Principal") || role.equals("HOD")) {
	                // HOD cannot see enrollment requests for Admin/Principal/HOD
	                return requests;
	            }
	            // Retrieve the department_id for the HOD
	            int departmentId = -1;
	            String deptQuery = "SELECT department_id FROM Departments WHERE hod_id = ?";
	            try (PreparedStatement deptStmt = conn.prepareStatement(deptQuery)) {
	                deptStmt.setInt(1, u.getUserId());
	                try (ResultSet deptRs = deptStmt.executeQuery()) {
	                    if (deptRs.next()) {
	                        departmentId = deptRs.getInt("department_id");
	                    } else {
	                        return requests; // HOD not assigned to any department
	                    }
	                }
	            }
	            StringBuilder query = new StringBuilder(
	                "SELECT er.* " +
	                "FROM EnrollmentRequests er " +
	                "JOIN Users u2 ON er.user_id = u2.user_id " +
	                "JOIN Classes c ON er.class_id = c.class_id " +
	                "WHERE u2.role = ? AND c.department_id = ? ");
	            if(filterByStatus) {
	                query.append(" AND er.request_status = ? ");
	            }
	            stmt = conn.prepareStatement(query.toString());
	            stmt.setString(1, role);
	            stmt.setInt(2, departmentId);
	            if(filterByStatus) {
	                stmt.setString(3, status);
	            }
	        } 
	        // Case 3: Teacher – specified role must be "Student"
	        else if (currentUserRole.equals("Teacher")) {
	            if (!role.equals("Student")) {
	                // Teacher can only view enrollment requests for Students
	                return requests;
	            }
	            // Get the class IDs where the teacher is a class teacher
	            String classQuery = "SELECT class_id FROM Classes WHERE class_teacher_id = ?";
	            List<Integer> teacherClassIds = new ArrayList<>();
	            try (PreparedStatement classStmt = conn.prepareStatement(classQuery)) {
	                classStmt.setInt(1, u.getUserId());
	                try (ResultSet classRs = classStmt.executeQuery()) {
	                    while (classRs.next()) {
	                        teacherClassIds.add(classRs.getInt("class_id"));
	                    }
	                }
	            }
	            if (teacherClassIds.isEmpty()) {
	                // Teacher is not assigned as a class teacher
	                return requests;
	            }
	            
	            // Build a query with an IN clause for the teacher's classes
	            StringBuilder query = new StringBuilder(
	                "SELECT er.* " +
	                "FROM EnrollmentRequests er " +
	                "JOIN Users u2 ON er.user_id = u2.user_id " +
	                "WHERE u2.role = 'Student' AND er.class_id IN (");
	            for (int i = 0; i < teacherClassIds.size(); i++) {
	                query.append("?");
	                if (i < teacherClassIds.size() - 1) {
	                    query.append(",");
	                }
	            }
	            query.append(") ");
	            if(filterByStatus) {
	                query.append(" AND er.request_status = ? ");
	            }
	            
	            stmt = conn.prepareStatement(query.toString());
	            int index = 1;
	            for (Integer classId : teacherClassIds) {
	                stmt.setInt(index++, classId);
	            }
	            if(filterByStatus) {
	                stmt.setString(index, status);
	            }
	        } 
	        // Other roles are not supported for this operation
	        else {
	            return requests;
	        }
	        
	        // Execute query and map results
	        rs = stmt.executeQuery();
	        while (rs.next()) {
	            EnrollmentRequest er = mapResultSetToEnrollmentRequest(rs);
	            requests.add(er);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace(); // Replace with proper logging
	    } finally {
	        try { if (rs != null) rs.close(); } catch (Exception e) {}
	        try { if (stmt != null) stmt.close(); } catch (Exception e) {}
	        try { if (conn != null) conn.close(); } catch (Exception e) {}
	    }
	    
	    return requests;
	}

	
	@Override
	public List<EnrollmentRequest> getEnrollmentRequestsForUserByRole(User u, String role) {
	    List<EnrollmentRequest> requests = new ArrayList<>();
	    Connection conn = null;
	    PreparedStatement stmt = null;
	    ResultSet rs = null;
	    
	    try {
	        conn = DatabaseConnection.getConnection();
	        String currentUserRole = u.getRole();
	        
	        // Case 1: Admin or Principal see all requests for the specified role
	        if (currentUserRole.equals("Admin") || currentUserRole.equals("Principal")) {
	            String query = "SELECT er.* " +
	                           "FROM EnrollmentRequests er " +
	                           "JOIN Users u2 ON er.user_id = u2.user_id " +
	                           "WHERE u2.role = ?";
	            stmt = conn.prepareStatement(query);
	            stmt.setString(1, role);
	        } 
	        // Case 2: HOD – the specified role must not be Admin/Principal/HOD
	        else if (currentUserRole.equals("HOD")) {
	            if (role.equals("Admin") || role.equals("Principal") || role.equals("HOD")) {
	                // HOD cannot see enrollment requests for Admin/Principal/HOD
	                return requests;
	            }
	            // Get the department_id for the HOD
	            int departmentId = -1;
	            String deptQuery = "SELECT department_id FROM Departments WHERE hod_id = ?";
	            try (PreparedStatement deptStmt = conn.prepareStatement(deptQuery)) {
	                deptStmt.setInt(1, u.getUserId());
	                try (ResultSet deptRs = deptStmt.executeQuery()) {
	                    if (deptRs.next()) {
	                        departmentId = deptRs.getInt("department_id");
	                    } else {
	                        return requests; // No department found; return empty
	                    }
	                }
	            }
	            String query = "SELECT er.* " +
	                           "FROM EnrollmentRequests er " +
	                           "JOIN Users u2 ON er.user_id = u2.user_id " +
	                           "JOIN Classes c ON er.class_id = c.class_id " +
	                           "WHERE u2.role = ? AND c.department_id = ?";
	            stmt = conn.prepareStatement(query);
	            stmt.setString(1, role);
	            stmt.setInt(2, departmentId);
	        } 
	        // Case 3: Teacher – specified role must be "Student"
	        else if (currentUserRole.equals("Teacher")) {
	            if (!role.equals("Student")) {
	                // Teacher can only view student enrollment requests
	                return requests;
	            }
	            // Check which classes the teacher is assigned as class teacher
	            String classQuery = "SELECT class_id FROM Classes WHERE class_teacher_id = ?";
	            List<Integer> teacherClassIds = new ArrayList<>();
	            try (PreparedStatement classStmt = conn.prepareStatement(classQuery)) {
	                classStmt.setInt(1, u.getUserId());
	                try (ResultSet classRs = classStmt.executeQuery()) {
	                    while (classRs.next()) {
	                        teacherClassIds.add(classRs.getInt("class_id"));
	                    }
	                }
	            }
	            if (teacherClassIds.isEmpty()) {
	                // Teacher is not assigned as a class teacher; nothing to return
	                return requests;
	            }
	            // Build the query using an IN clause for the teacher's class IDs
	            StringBuilder query = new StringBuilder("SELECT er.* " +
	                "FROM EnrollmentRequests er " +
	                "JOIN Users u2 ON er.user_id = u2.user_id " +
	                "WHERE u2.role = 'Student' AND er.class_id IN (");
	            for (int i = 0; i < teacherClassIds.size(); i++) {
	                query.append("?");
	                if (i < teacherClassIds.size() - 1) {
	                    query.append(",");
	                }
	            }
	            query.append(")");
	            stmt = conn.prepareStatement(query.toString());
	            int index = 1;
	            for (Integer classId : teacherClassIds) {
	                stmt.setInt(index++, classId);
	            }
	        } 
	        // Any other user role: return empty list
	        else {
	            return requests;
	        }
	        
	        // Execute the query and map the result set to EnrollmentRequest objects
	        rs = stmt.executeQuery();
	        while (rs.next()) {
	            // Use your existing mapping method to map a ResultSet row to an EnrollmentRequest object.
	            EnrollmentRequest er = mapResultSetToEnrollmentRequest(rs);
	            requests.add(er);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace(); // Replace with proper logging
	    } finally {
	        try { if (rs != null) rs.close(); } catch (Exception e) {}
	        try { if (stmt != null) stmt.close(); } catch (Exception e) {}
	        try { if (conn != null) conn.close(); } catch (Exception e) {}
	    }
	    
	    return requests;
	}

	
	
	@Override
	public boolean isApproved(int userId) {
	    String sql = "SELECT COUNT(*) FROM EnrollmentRequests WHERE user_id = ? AND request_status = 'Approved'";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, userId);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return rs.getInt(1) > 0;
	            }
	        }
	    } catch (SQLException e) {
	        // On error, return false.
	        return false;
	    }
	    
	    return false;
	}

	
	@Override
	public EnrollmentRequest getEnrollmentRequestById(int requestId) {
	    String sql = "SELECT * FROM EnrollmentRequests WHERE request_id = ?";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, requestId);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return mapResultSetToEnrollmentRequest(rs);
	            }
	        }
	    } catch (SQLException e) {
	        // Return null in case of any SQL error
	        return null;
	    }
	    
	    // Return null if no enrollment request is found
	    return null;
	}


	
    @Override
    public EnrollmentRequest getEnrollmentReqiestByUser(int userId) {
        List<EnrollmentRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM EnrollmentRequests WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Bind the user ID parameter
            stmt.setInt(1, userId);

            // Execute the query and collect all enrollment requests for the user
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToEnrollmentRequest(rs));
                }
            }
        } catch (SQLException e) {
            // If an SQL exception occurs, return null
            return null;
        }

        // Return the first enrollment request found, or null if none exist
        return requests.isEmpty() ? null : requests.get(0);
    }



    @Override
    public List<EnrollmentRequest> getByAcademicYear(String academicYear) {
        List<EnrollmentRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM EnrollmentRequests WHERE academic_year = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, academicYear);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToEnrollmentRequest(rs));
                }
            }
        } catch (SQLException e) {
            // Return null if an exception occurs
            return null;
        }

        return requests;
    }




    @Override
    public List<EnrollmentRequest> getByApprover(int approverId) {
        List<EnrollmentRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM EnrollmentRequests WHERE approved_by = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, approverId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToEnrollmentRequest(rs));
                }
            }
        } catch (SQLException e) {
            return null;
        }
        
        return requests;
    }


    

    @Override
    public boolean updateStatusWithComment(int requestId, String status, int approverId, String comments) {
        String sql = "UPDATE EnrollmentRequests SET request_status = ?, approved_by = ?, reviewed_at = CURRENT_DATE, " +
                     "remarks = ? WHERE request_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, approverId);
            stmt.setString(3, comments);
            stmt.setInt(4, requestId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public EnrollmentRequest getRequestById(int requestId) {
        String sql = "SELECT * FROM EnrollmentRequests WHERE request_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, requestId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEnrollmentRequest(rs);
                }
            }
        } catch (SQLException e) {
            // In this implementation, we simply return null in case of an error.
            return null;
        }
        
        return null;
    }

    @Override
    public boolean updateRequestStatus(int requestId, String status, int approverId) {
        String sql = "UPDATE EnrollmentRequests SET request_status = ?, approved_by = ?, reviewed_at = CURRENT_DATE WHERE request_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, approverId);
            stmt.setInt(3, requestId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    
    @Override
    public List<EnrollmentRequest> getPendingRequestsForVerifier(String verifierRole, Integer departmentId) {
        List<EnrollmentRequest> requests = new ArrayList<>();
        String sql;
        
        if (departmentId == null) {
            // For admin/principal: get all pending requests
            sql = "SELECT * FROM EnrollmentRequests WHERE request_status = 'Pending'";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    requests.add(mapResultSetToEnrollmentRequest(rs));
                }
            } catch (SQLException e) {
                return new ArrayList<>(); // Return empty list on error
            }
        } else {
            // For HOD/ClassTeacher: only see pending requests for their department.
            sql = "SELECT er.* FROM EnrollmentRequests er " +
                  "JOIN classes c ON er.class_id = c.class_id " +
                  "WHERE er.request_status = 'Pending' AND c.department_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, departmentId);
                
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        requests.add(mapResultSetToEnrollmentRequest(rs));
                    }
                }
            } catch (SQLException e) {
                return new ArrayList<>(); // Return empty list on error
            }
        }
        
        return requests;
    }

    
   
    @Override
    public int createEnrollmentRequest(EnrollmentRequest request) {
        String sql = "INSERT INTO EnrollmentRequests (user_id, academic_year, class_id, request_status, requested_at) " +
                     "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP) RETURNING request_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, request.getUserId());
            stmt.setString(2, request.getAcademicYear());
            stmt.setInt(3, request.getClassId());
            stmt.setString(4, request.getRequestStatus() != null ? request.getRequestStatus() : "Pending");

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int newId = rs.getInt("request_id");
                    request.setRequestId(newId);
                    return newId;
                } else {
                    throw new SQLException("Creating enrollment request failed, no ID obtained.");
                }
            }
        } catch (Exception e) {
            // Optionally, you can print the exception details here.
            return -1;
        }
    }


    
    @Override
    public List<EnrollmentRequest> getEnrollmentRequestsByStudentId(int studentId) {
        List<EnrollmentRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM EnrollmentRequests WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToEnrollmentRequest(rs));
                }
            }
        } catch (SQLException e) {
            // Return empty list if there is an error.
            return new ArrayList<>();
        }

        return requests;
    }

    
    @Override
    public List<EnrollmentRequest> getEnrollmentRequestsByClassId(int classId) {
        List<EnrollmentRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM EnrollmentRequests WHERE class_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, classId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToEnrollmentRequest(rs));
                }
            }
        } catch (SQLException e) {
            // In case of error, return an empty list.
            return new ArrayList<>();
        }

        return requests;
    }

    
    @Override
    public List<EnrollmentRequest> getEnrollmentRequestsByStatus(String status) {
        List<EnrollmentRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM EnrollmentRequests WHERE request_status = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToEnrollmentRequest(rs));
                }
            }
        } catch (SQLException e) {
            // In case of an error, return an empty list.
            return new ArrayList<>();
        }

        return requests;
    }

    
    @Override
    public boolean updateEnrollmentRequest(EnrollmentRequest request) {
        String sql = "UPDATE EnrollmentRequests SET request_status = ?, reviewed_at = ?, approved_by = ?, remarks = ? WHERE request_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Bind the new request status.
            stmt.setString(1, request.getRequestStatus());
            
            // Set reviewed_at to the provided timestamp or current timestamp if null.
            Timestamp reviewedAt = (request.getReviewedAt() != null) 
                                    ? Timestamp.valueOf(request.getReviewedAt()) 
                                    : new Timestamp(System.currentTimeMillis());
            stmt.setTimestamp(2, reviewedAt);
            
            // Bind approved_by or set it to SQL NULL if not provided.
            if (request.getApprovedBy() != null) {
                stmt.setInt(3, request.getApprovedBy());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            
            // Bind the remarks.
            stmt.setString(4, request.getRemarks());
            
            // Bind the request ID in the WHERE clause.
            stmt.setInt(5, request.getRequestId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            // In this implementation, we simply return false if an error occurs.
            return false;
        }
    }

    @Override
    public boolean deleteEnrollmentRequest(int requestId) {
        String sql = "DELETE FROM EnrollmentRequests WHERE request_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, requestId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            // Return false if an exception occurs
            return false;
        }
    }

    
    @Override
    public List<EnrollmentRequest> getAllEnrollmentRequests() {
        List<EnrollmentRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM EnrollmentRequests ORDER BY requested_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                requests.add(mapResultSetToEnrollmentRequest(rs));
            }
        } catch (SQLException e) {
            // Return an empty list in case of an error
            return new ArrayList<>();
        }
        
        return requests;
    }

    
    @Override
    public boolean approveEnrollmentRequest(int requestId, int approverUserId) {
        return updateRequestStatus(requestId, Status.APPROVED, approverUserId);
    }
    
    @Override
    public boolean rejectEnrollmentRequest(int requestId, int approverUserId, String reason) {
        try {
            EnrollmentRequest request = getEnrollmentRequestById(requestId);
            if (request != null) {
                request.setRequestStatus(Status.REJECTED);
                request.setApprovedBy(approverUserId);
                request.setRemarks(reason);
                return updateEnrollmentRequest(request); // Returns true if update is successful.
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    
    @Override
    public List<EnrollmentRequest> getPendingEnrollmentRequestsByDepartmentId(int departmentId) {
        List<EnrollmentRequest> requests = new ArrayList<>();
        String sql = """
            SELECT er.* 
            FROM EnrollmentRequests er
            JOIN classes c ON er.class_id = c.class_id
            WHERE er.request_status = 'Pending' AND c.department_id = ?
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, departmentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToEnrollmentRequest(rs));
                }
            }
        } catch (SQLException e) {
            // Return empty list on error
            return new ArrayList<>();
        }
        
        return requests;
    }
    
    @Override
    public List<EnrollmentRequest> getPendingRequestsForClassTeacher(int classTeacherId) {
        List<EnrollmentRequest> requests = new ArrayList<>();
        String sql = """
            SELECT er.* 
            FROM EnrollmentRequests er
            JOIN classes c ON er.class_id = c.class_id
            JOIN users u ON er.user_id = u.user_id
            WHERE er.request_status = 'Pending'
              AND c.class_teacher_id = ?
              AND u.role = 'Student'
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, classTeacherId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToEnrollmentRequest(rs));
                }
            }
        } catch (SQLException e) {
            return new ArrayList<>();
        }
        
        return requests;
    }


    @Override
    public List<EnrollmentRequest> getAllPendingHODs() {
        List<EnrollmentRequest> requests = new ArrayList<>();
        String sql = """
            SELECT er.* 
            FROM EnrollmentRequests er
            JOIN users u ON er.user_id = u.user_id
            WHERE er.request_status = 'Pending' AND u.role = 'HOD'
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapResultSetToEnrollmentRequest(rs));
                }
            }
        } catch (SQLException e) {
            // Return an empty list on error
            return new ArrayList<>();
        }
        
        return requests;
    }

    
    /**
     * Helper method to map a ResultSet row to an EnrollmentRequest object.
     *
     * @param rs the ResultSet positioned at the current row.
     * @return a populated EnrollmentRequest object.
     * @throws SQLException if a database error occurs.
     */
    private EnrollmentRequest mapResultSetToEnrollmentRequest(ResultSet rs) throws SQLException {
        EnrollmentRequest request = new EnrollmentRequest();
        request.setRequestId(rs.getInt("request_id"));
        request.setUserId(rs.getInt("user_id"));
        request.setAcademicYear(rs.getString("academic_year"));
        request.setClassId(rs.getInt("class_id"));
        request.setRequestStatus(rs.getString("request_status"));
        
        Timestamp requestedAt = rs.getTimestamp("requested_at");
        if (requestedAt != null) {
            request.setRequestedAt(requestedAt.toLocalDateTime());
        }
        
        Timestamp reviewedAt = rs.getTimestamp("reviewed_at");
        if (reviewedAt != null) {
            request.setReviewedAt(reviewedAt.toLocalDateTime());
        }
        
        // Map the new 'approved_by' column (it can be null)
        int approvedBy = rs.getInt("approved_by");
        if (!rs.wasNull()) {
            request.setApprovedBy(approvedBy);
        }
        
        // Map the new 'remarks' column
        request.setRemarks(rs.getString("remarks"));
        
        return request;
    }

}