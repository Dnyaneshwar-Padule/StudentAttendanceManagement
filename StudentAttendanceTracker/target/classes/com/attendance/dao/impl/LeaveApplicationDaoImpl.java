package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.LeaveApplicationDao;
import com.attendance.models.LeaveApplication;
import com.attendance.utils.DatabaseConnection;

/**
 * Implementation of LeaveApplicationDao interface for database operations
 */
public class LeaveApplicationDaoImpl implements LeaveApplicationDao {
 
	@Override
	public boolean canApplyForLeave(int studentId) throws SQLException {
	    try (Connection conn = DatabaseConnection.getConnection()) {

	        // 1. If any leave exists whose end_date >= today -> not allowed
	        String query1 = "SELECT 1 FROM LeaveApplications " +
	                        "WHERE student_id = ? AND end_date >= CURRENT_DATE";
	        try (PreparedStatement stmt1 = conn.prepareStatement(query1)) {
	            stmt1.setInt(1, studentId);
	            ResultSet rs1 = stmt1.executeQuery();
	            if (rs1.next()) return false;
	        }

	        // 2. Check the latest leave request (by created_at or leave_id)
	        String latestLeaveQuery = "SELECT status, end_date FROM LeaveApplications " +
	                                  "WHERE student_id = ? " +
	                                  "ORDER BY created_at DESC LIMIT 1";
	        try (PreparedStatement stmt2 = conn.prepareStatement(latestLeaveQuery)) {
	            stmt2.setInt(1, studentId);
	            ResultSet rs2 = stmt2.executeQuery();
	            if (rs2.next()) {
	                String status = rs2.getString("status");
	                Date endDate = rs2.getDate("end_date");

	                LocalDate end = endDate.toLocalDate();
	                LocalDate today = LocalDate.now();

	                if ("REJECTED".equalsIgnoreCase(status)) {
	                    if (!today.isAfter(end.plusDays(3))) return false;
	                } else if ("APPROVED".equalsIgnoreCase(status)) {
	                    if (!today.isAfter(end.plusDays(5))) return false;
	                }
	            }
	        }

	        return true; // All conditions passed
	    }
	}

	@Override
	public String checkEligibilityReason(int studentId) throws SQLException {
	    try (Connection conn = DatabaseConnection.getConnection()) {

	        // 1. If any leave exists whose end_date >= today → not eligible
	        String query1 = "SELECT status FROM LeaveApplications " +
	                        "WHERE student_id = ? AND end_date >= CURRENT_DATE " +
	                        "ORDER BY end_date DESC LIMIT 1";
	        try (PreparedStatement stmt1 = conn.prepareStatement(query1)) {
	            stmt1.setInt(1, studentId);
	            ResultSet rs1 = stmt1.executeQuery();
	            if (rs1.next()) {
	                String status = rs1.getString("status");
	                if ("APPROVED".equalsIgnoreCase(status)) {
	                    return "You already have an active approved leave.";
	                } else if ("PENDING".equalsIgnoreCase(status)) {
	                    return "You already have a pending leave request.";
	                } else {
	                    return "You already have a leave request with end date in the future.";
	                }
	            }
	        }

	        // 2. Get latest leave request (by created_at or leave_id)
	        String latestLeaveQuery = "SELECT status, end_date FROM LeaveApplications " +
	                                  "WHERE student_id = ? " +
	                                  "ORDER BY created_at DESC LIMIT 1";
	        try (PreparedStatement stmt2 = conn.prepareStatement(latestLeaveQuery)) {
	            stmt2.setInt(1, studentId);
	            ResultSet rs2 = stmt2.executeQuery();
	            if (rs2.next()) {
	                String status = rs2.getString("status");
	                Date endDate = rs2.getDate("end_date");

	                LocalDate end = endDate.toLocalDate();
	                LocalDate today = LocalDate.now();

	                if ("REJECTED".equalsIgnoreCase(status)) {
	                    if (!today.isAfter(end.plusDays(3))) {
	                        return "You must wait 3 days after a rejected leave request.";
	                    }
	                } else if ("APPROVED".equalsIgnoreCase(status)) {
	                    if (!today.isAfter(end.plusDays(5))) {
	                        return "You must wait 5 days after your last approved leave.";
	                    }
	                }
	            }
	        }

	        return null; // Eligible
	    }
	}


	
	@Override
	public LeaveApplication getLatestLeaveOfStudent(int studentId) throws SQLException {
	    String sql = "SELECT * FROM LeaveApplications " +
	                 "WHERE student_id = ? " +
	                 "ORDER BY created_at DESC LIMIT 1";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setInt(1, studentId);

	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
                    return mapResultSetToLeaveApplication(rs);
	            }
	        }
	    }

	    return null; // No leave found
	}

	
    @Override
    public LeaveApplication findById(Integer leaveId) throws SQLException {
        String sql = "SELECT * FROM LeaveApplications WHERE leave_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, leaveId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToLeaveApplication(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding leave application by ID: " + leaveId + " : " + e.getMessage());
            throw e;
        }
        
        return null;
    }


    @Override
    public List<LeaveApplication> findAll() throws SQLException {
        List<LeaveApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM LeaveApplications";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                applications.add(mapResultSetToLeaveApplication(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error finding all leave applications : " + e.getMessage());
            throw e;
        }
        
        return applications;
    }


    @Override
    public LeaveApplication save(LeaveApplication application) throws SQLException {
        String sql = "INSERT INTO LeaveApplications (student_id, class_id, reason, start_date, end_date, status, " +
                     "approved_by, approval_date, remarks) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING leave_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, application.getStudentId());
            stmt.setInt(2, application.getClassId());
            stmt.setString(3, application.getReason());
            stmt.setDate(4, java.sql.Date.valueOf(application.getStartDate()));
            stmt.setDate(5, java.sql.Date.valueOf(application.getEndDate()));
            stmt.setString(6, application.getStatus());

            // approved_by (nullable)
            if (application.getApprovedBy() != null && application.getApprovedBy() != 0) {
                stmt.setInt(7, application.getApprovedBy());
            } else {
                stmt.setNull(7, java.sql.Types.INTEGER);
            }

            // approval_date (nullable)
            if (application.getApprovalDate() != null) {
                stmt.setTimestamp(8, java.sql.Timestamp.valueOf(application.getApprovalDate()));
            } else {
                stmt.setNull(8, java.sql.Types.TIMESTAMP);
            }

            // remarks (nullable)
            stmt.setString(9, application.getRemarks());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    application.setLeaveId(rs.getInt(1));
                    return application;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error saving leave application: " + application + " : " + e.getMessage());
            throw e;
        }

        return null;
    }


    @Override
    public LeaveApplication update(LeaveApplication application) throws SQLException {
        String sql = "UPDATE LeaveApplications SET student_id = ?, class_id = ?, reason = ?, start_date = ?, end_date = ?, " +
                     "status = ?, approved_by = ?, approval_date = ?, remarks = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE leave_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, application.getStudentId());
            stmt.setInt(2, application.getClassId());
            stmt.setString(3, application.getReason());

            // LocalDate -> java.sql.Date
            stmt.setDate(4, java.sql.Date.valueOf(application.getStartDate()));
            stmt.setDate(5, java.sql.Date.valueOf(application.getEndDate()));

            stmt.setString(6, application.getStatus());

            // approved_by (nullable)
            if (application.getApprovedBy() != null) {
                stmt.setInt(7, application.getApprovedBy());
            } else {
                stmt.setNull(7, java.sql.Types.INTEGER);
            }

            // approval_date (nullable) — LocalDateTime -> java.sql.Timestamp
            if (application.getApprovalDate() != null) {
                stmt.setTimestamp(8, java.sql.Timestamp.valueOf(application.getApprovalDate()));
            } else {
                stmt.setNull(8, java.sql.Types.TIMESTAMP);
            }

            // remarks (nullable)
            stmt.setString(9, application.getRemarks());

            // WHERE leave_id
            stmt.setInt(10, application.getLeaveId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                return application;
            }
        } catch (SQLException e) {
            System.out.println("Error updating leave application: " + application + " : " + e.getMessage());
            throw e;
        }

        return null;
    }


    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM LeaveApplications WHERE leave_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting leave application with ID: " + id + " : " + e.getMessage());
            throw e;
        }
    }


    @Override
    public List<LeaveApplication> findByStudent(int studentId) throws SQLException {
        List<LeaveApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM LeaveApplications WHERE student_id = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapResultSetToLeaveApplication(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding leave applications by student ID: " + studentId + " : " + e.getMessage());
            throw e;
        }

        return applications;
    }

    @Override
    public List<LeaveApplication> findLeaveApplicationsForTeacher(int teacherId) throws SQLException {
        List<LeaveApplication> leaveList = new ArrayList<>();

        String sql = "SELECT la.* FROM LeaveApplications la " +
                     "JOIN Classes c ON la.class_id = c.class_id " +
                     "WHERE c.class_teacher_id = ? " +
                     "AND la.status = 'Pending' " +
                     "AND la.end_date > CURRENT_DATE " +
                     "ORDER BY la.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, teacherId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                LeaveApplication leave = mapResultSetToLeaveApplication(rs);
                leaveList.add(leave);
            }
        }

        return leaveList;
    }

    public List<LeaveApplication> findLeaveApplicationsForTeacherByStatus(int teacherId, String status) throws SQLException {
    	List<LeaveApplication> leaveList = new ArrayList<>();
    	
    	String sql = "SELECT la.* FROM LeaveApplications la " +
    			"JOIN Classes c ON la.class_id = c.class_id " +
    			"WHERE c.class_teacher_id = ? " +
    			"AND la.status = ? " +
    			"AND la.end_date > CURRENT_DATE " +
    			"ORDER BY la.created_at DESC";
    	
    	try (Connection conn = DatabaseConnection.getConnection();
    			PreparedStatement stmt = conn.prepareStatement(sql)) {
    		
    		stmt.setInt(1, teacherId);
    		stmt.setString(2, status);
    		ResultSet rs = stmt.executeQuery();
    		
    		while (rs.next()) {
    			LeaveApplication leave = mapResultSetToLeaveApplication(rs);
    			leaveList.add(leave);
    		}
    	}
    	
    	return leaveList;
    }

    @Override
    public List<LeaveApplication> findLeaveApplicationsForHOD(int hodId) throws SQLException {
        List<LeaveApplication> leaveList = new ArrayList<>();

        String sql = "SELECT la.* FROM LeaveApplications la " +
                     "JOIN Classes c ON la.class_id = c.class_id " +
                     "JOIN Departments d ON c.department_id = d.department_id " +
                     "WHERE d.hod_id = ? " +
                     "AND la.status = 'Pending' " +
                     "AND la.end_date > CURRENT_DATE " +
                     "ORDER BY la.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, hodId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                LeaveApplication leave = mapResultSetToLeaveApplication(rs);
                leaveList.add(leave);
            }
        }

        return leaveList;
    }
    
    @Override
    public List<LeaveApplication> findLeaveApplicationsForHODByStatus(int hodId, String status) throws SQLException {
    	List<LeaveApplication> leaveList = new ArrayList<>();
    	
    	String sql = "SELECT la.* FROM LeaveApplications la " +
    			"JOIN Classes c ON la.class_id = c.class_id " +
    			"JOIN Departments d ON c.department_id = d.department_id " +
    			"WHERE d.hod_id = ? " +
    			"AND la.status = ? " +
    			"AND la.end_date > CURRENT_DATE " +
    			"ORDER BY la.created_at DESC";
    	
    	try (Connection conn = DatabaseConnection.getConnection();
    			PreparedStatement stmt = conn.prepareStatement(sql)) {
    		
    		stmt.setInt(1, hodId);
    		stmt.setString(2, status);
    		ResultSet rs = stmt.executeQuery();
    		
    		while (rs.next()) {
    			LeaveApplication leave = mapResultSetToLeaveApplication(rs);
    			leaveList.add(leave);
    		}
    	}
    	
    	return leaveList;
    }

    
    @Override
    public List<LeaveApplication> findByTeacher(int teacherId) throws SQLException {
        List<LeaveApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM LeaveApplications WHERE approved_by = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, teacherId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapResultSetToLeaveApplication(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding leave applications by approver (teacher) ID: " + teacherId + " : " + e.getMessage());
            throw e;
        }

        return applications;
    }


    @Override
    public List<LeaveApplication> findByStatus(String status) throws SQLException {
        List<LeaveApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM LeaveApplications WHERE status = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapResultSetToLeaveApplication(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding leave applications by status: " + status + " : " + e.getMessage());
            throw e;
        }

        return applications;
    }


    @Override
    public List<LeaveApplication> findActiveByDate(LocalDate date) throws SQLException {
        List<LeaveApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM LeaveApplications WHERE status = 'APPROVED' " +
                     "AND ? BETWEEN start_date AND end_date";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, java.sql.Date.valueOf(date));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapResultSetToLeaveApplication(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding active leave applications by date: " + date + " : " + e.getMessage());
            throw e;
        }

        return applications;
    }


    @Override
    public List<LeaveApplication> findActiveByStudentAndDate(int studentId, LocalDate date) throws SQLException {
        List<LeaveApplication> applications = new ArrayList<>();
        String sql = "SELECT * FROM LeaveApplications WHERE student_id = ? AND status = 'APPROVED' " +
                     "AND ? BETWEEN start_date AND end_date";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.setDate(2, java.sql.Date.valueOf(date));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapResultSetToLeaveApplication(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding active leave applications by student and date: " + e.getMessage());
            throw e;
        }

        return applications;
    }


    @Override
    public boolean updateStatus(int leaveId, String status, int approverId, String remarks) throws SQLException {
        String sql = "UPDATE LeaveApplications SET status = ?, approved_by = ?, approval_date = CURRENT_TIMESTAMP, " +
                     "remarks = ?, updated_at = CURRENT_TIMESTAMP WHERE leave_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, approverId);
            stmt.setString(3, remarks);
            stmt.setInt(4, leaveId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error updating leave application status: " + leaveId + " : " + e.getMessage());
            throw e;
        }
    }


    @Override
    public boolean hasActiveLeave(int studentId, LocalDate date) throws SQLException {
        String sql = "SELECT COUNT(*) FROM LeaveApplications WHERE student_id = ? " +
                     "AND status = 'Approved' AND ? BETWEEN start_date AND end_date";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.setDate(2, Date.valueOf(date)); // Convert LocalDate to java.sql.Date

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error checking active leave for student: " + studentId + " : " + e.getMessage());
            throw e;
        }

        return false;
    }

    
    /**
     * Maps a database result set to a LeaveApplication object
     * @param rs The result set positioned at the current row
     * @return A populated LeaveApplication object
     * @throws SQLException If a database error occurs
     */
    private LeaveApplication mapResultSetToLeaveApplication(ResultSet rs) throws SQLException {
        LeaveApplication application = new LeaveApplication();

        application.setLeaveId(rs.getInt("leave_id"));
        application.setStudentId(rs.getInt("student_id"));
        application.setClassId(rs.getInt("class_id"));
        application.setReason(rs.getString("reason"));
        application.setStartDate(rs.getDate("start_date").toLocalDate());
        application.setEndDate(rs.getDate("end_date").toLocalDate());
        application.setStatus(rs.getString("status"));

        int approvedBy = rs.getInt("approved_by");
        if (!rs.wasNull()) {
            application.setApprovedBy(approvedBy);
        }

        Timestamp approvalTimestamp = rs.getTimestamp("approval_date");
        if (approvalTimestamp != null) {
            application.setApprovalDate(approvalTimestamp.toLocalDateTime());
        }

        application.setRemarks(rs.getString("remarks"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            application.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            application.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return application;
    }


	@Override
	public LeaveApplication getById(Integer id) throws SQLException {
		return findById(id);
	}

	@Override
	public List<LeaveApplication> getAll() throws SQLException {
		return findAll();
	}
}