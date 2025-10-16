package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.models.StudentEnrollment;
import com.attendance.models.User;
import com.attendance.utils.DatabaseConnection;

public class StudentEnrollmentDaoImpl implements StudentEnrollmentDao {

	@Override
	 public StudentEnrollment getStudentEnrollmentByClassIdRollNumberAndAcademicYear(int classId, int rollNumber, String academicYear) {
	        StudentEnrollment enrollment = null;
	        String sql = "SELECT * FROM StudentEnrollments WHERE class_id = ? AND roll_number = ? AND academic_year = ?";

	        try (Connection conn = DatabaseConnection.getConnection();
		             PreparedStatement stmt = conn.prepareStatement(sql)) {
	            stmt.setInt(1, classId);
	            stmt.setInt(2, rollNumber);
	            stmt.setString(3, academicYear);

	            ResultSet rs = stmt.executeQuery();
	            if (rs.next()) {
	                enrollment = new StudentEnrollment();
	               enrollment = mapResultSetToStudentEnrollment(rs);
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	        return enrollment;
	    }
	
	 @Override
	    public List<String> getAllAcademicYears() {
	        List<String> academicYears = new ArrayList<>();
	        String sql = "SELECT DISTINCT academic_year FROM studentenrollments ORDER BY academic_year DESC";

	        try (Connection conn = DatabaseConnection.getConnection();
	             PreparedStatement stmt = conn.prepareStatement(sql);
	             ResultSet rs = stmt.executeQuery()) {

	            while (rs.next()) {
	                academicYears.add(rs.getString("academic_year"));
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }

	        return academicYears;
	    }
	
	@Override
	public StudentEnrollment getByEnrollmentNumber(String id) throws SQLException {
	    String sql = "SELECT * FROM StudentEnrollments WHERE enrollment_id = ?";
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	         
	         stmt.setString(1, id);
	         
	         try (ResultSet rs = stmt.executeQuery()) {
	             if (rs.next()) {
	                 return mapResultSetToStudentEnrollment(rs);
	             }
	         }
	    }
	    return null;
	}



	@Override
	public List<StudentEnrollment> getAll() throws SQLException {
	    List<StudentEnrollment> enrollments = new ArrayList<>();
	    String sql = "SELECT * FROM StudentEnrollments ORDER BY enrollment_date DESC";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         Statement stmt = conn.createStatement();
	         ResultSet rs = stmt.executeQuery(sql)) {
	        
	        while (rs.next()) {
	            enrollments.add(mapResultSetToStudentEnrollment(rs));
	        }
	    }
	    
	    return enrollments;
	}

	@Override
	public List<StudentEnrollment> getAllByStatus(String status) throws SQLException {
	    List<StudentEnrollment> enrollments = new ArrayList<>();
	    String sql = "SELECT * FROM StudentEnrollments WHERE status = ? ORDER BY enrollment_date DESC";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setString(1, status);
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                enrollments.add(mapResultSetToStudentEnrollment(rs));
	            }
	        }
	    }
	    
	    return enrollments;
	}

	@Override
	public List<StudentEnrollment> getAllStudentsByStatusDepartmentAndAcademicYear(String status, int departmentId, String academicYear) throws SQLException {
	    List<StudentEnrollment> enrollments = new ArrayList<>();
	    String sql = "SELECT se.* FROM StudentEnrollments se " +
	                 "JOIN Classes c ON se.class_id = c.class_id " +
	                 "WHERE c.department_id = ? AND se.academic_year = ? AND se.status = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, departmentId);
	        stmt.setString(2, academicYear);
	        stmt.setString(3, status);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                enrollments.add(mapResultSetToStudentEnrollment(rs));
	            }
	        }
	    }

	    return enrollments;
	}


	@Override
	public StudentEnrollment save(StudentEnrollment entity) throws SQLException {
	    // Note: enrollment_id must be provided in the entity before calling this method,
	    // since it is now of type VARCHAR(24) and not auto-generated.
	    String sql = "INSERT INTO StudentEnrollments (enrollment_id, student_id, class_id, semester, academic_year, status, roll_number, enrollment_date, created_at) " +
	                 "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_DATE, CURRENT_TIMESTAMP) RETURNING enrollment_id";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        // Bind the enrollment_id, which must be set in the entity beforehand.
	        stmt.setString(1, entity.getEnrollmentId());
	        stmt.setInt(2, entity.getStudentId());
	        stmt.setInt(3, entity.getClassId());
	        stmt.setString(4, entity.getSemester());
	        stmt.setString(5, entity.getAcademicYear());
	        stmt.setString(6, entity.getStatus() != null ? entity.getStatus() : "Active");
	        stmt.setInt(7, entity.getRollNumber());
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                // Retrieve the enrollment_id as a String.
	                String newId = rs.getString("enrollment_id");
	                entity.setEnrollmentId(newId);
	                return entity;
	            } else {
	                throw new SQLException("Creating enrollment failed, no ID obtained.");
	            }
	        }
	    }
	}


	@Override
	public StudentEnrollment update(StudentEnrollment entity) throws SQLException {
	    String sql = "UPDATE StudentEnrollments " +
	                 "SET class_id = ?, semester = ?, academic_year = ?, status = ?, roll_number = ?, updated_at = CURRENT_TIMESTAMP " +
	                 "WHERE enrollment_id = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, entity.getClassId());
	        stmt.setString(2, entity.getSemester());
	        stmt.setString(3, entity.getAcademicYear());
	        stmt.setString(4, entity.getStatus());
	        stmt.setInt(5, entity.getRollNumber());  // Added roll_number update
	        stmt.setString(6, entity.getEnrollmentId()); // Using String type for enrollment_id

	        int rowsAffected = stmt.executeUpdate();
	        if (rowsAffected > 0) {
	            entity.setUpdatedAt(LocalDateTime.now()); // Corrected timestamp setting
	            return entity;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace(); // Log the exception for debugging
	    }

	    return null; // Return null if update fails
	}



	@Override
	public boolean delete(String id) throws SQLException {
	    String sql = "DELETE FROM StudentEnrollments WHERE enrollment_id = ?";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setString(1, id);
	        int rowsAffected = stmt.executeUpdate();
	        return rowsAffected > 0;
	    }
	}


	@Override
	public StudentEnrollment findByStudent(int studentId) throws SQLException {
	    String sql = "SELECT * FROM StudentEnrollments WHERE student_id = ? ORDER BY enrollment_date DESC";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, studentId);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                return mapResultSetToStudentEnrollment(rs);
	            }
	        }
	    } catch (SQLException e) {
	        throw e;
	    }
	    
	    return null;
	}


	@Override
	public List<StudentEnrollment> findByClass(int classId) throws SQLException {
	    List<StudentEnrollment> enrollments = new ArrayList<>();
	    String sql = "SELECT * FROM StudentEnrollments WHERE class_id = ? ORDER BY enrollment_date DESC";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, classId);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                enrollments.add(mapResultSetToStudentEnrollment(rs));
	            }
	        }
	    } catch (SQLException e) {
	        throw e;
	    }
	    
	    return enrollments;
	}


	@Override
	public List<StudentEnrollment> findByAcademicYear(String academicYear) throws SQLException {
	    List<StudentEnrollment> enrollments = new ArrayList<>();
	    String sql = "SELECT * FROM StudentEnrollments WHERE academic_year = ? ORDER BY enrollment_date DESC";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setString(1, academicYear);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                enrollments.add(mapResultSetToStudentEnrollment(rs));
	            }
	        }
	    }
	    
	    return enrollments;
	}

	@Override
	public List<StudentEnrollment> findActiveStudentsEnrollmentsByAcademicYear(String academicYear) throws SQLException {
		List<StudentEnrollment> enrollments = new ArrayList<>();
		String sql = "SELECT * FROM StudentEnrollments WHERE academic_year = ? and status = 'Active' ORDER BY enrollment_date DESC";
		
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setString(1, academicYear);
			
			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					enrollments.add(mapResultSetToStudentEnrollment(rs));
				}
			}
		}
		
		return enrollments;
	}


	@Override
	public StudentEnrollment findByStudentClassAndYear(int studentId, int classId, String academicYear) throws SQLException {
	    String sql = "SELECT * FROM StudentEnrollments WHERE student_id = ? AND class_id = ? AND academic_year = ?";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, studentId);
	        stmt.setInt(2, classId);
	        stmt.setString(3, academicYear);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return mapResultSetToStudentEnrollment(rs);
	            }
	        }
	    }
	    
	    return null;
	}


	@Override
	public StudentEnrollment findCurrentEnrollment(int studentId) throws SQLException {
	    // We assume the current enrollment is the one with status 'Active'
	    // and the latest enrollment_date.
	    String sql = "SELECT * FROM StudentEnrollments WHERE student_id = ? AND status = 'Active' " +
	                 "ORDER BY enrollment_date DESC LIMIT 1";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, studentId);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return mapResultSetToStudentEnrollment(rs);
	            }
	        }
	    }
	    
	    return null;
	}

	@Override
	public List<User> findStudentsByClass(int classId, String academicYear) throws SQLException {
	    List<User> students = new ArrayList<>();
	    String sql = "SELECT u.* FROM Users u " +
	                 "JOIN StudentEnrollments se ON u.user_id = se.student_id " +
	                 "WHERE se.class_id = ? AND se.academic_year = ? AND u.role = 'Student'";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, classId);
	        stmt.setString(2, academicYear);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                students.add(mapResultSetToUser(rs));
	            }
	        }
	    } catch (SQLException e) {
	        throw e;
	    }
	    
	    return students;
	}



	@Override
	public List<StudentEnrollment> findByStudentId(int studentId) throws SQLException {
	    List<StudentEnrollment> enrollments = new ArrayList<>();
	    String sql = "SELECT * FROM StudentEnrollments WHERE student_id = ? ORDER BY enrollment_date DESC";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, studentId);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                enrollments.add(mapResultSetToStudentEnrollment(rs));
	            }
	        }
	    }
	    
	    return enrollments;
	}

	
	/**
	 * Maps Result set With StudentEnrollment model
	 * 
	 * @param rs, result set, raw data from database 
	 * @return return StudentEnrollment Object by mapping result set to it
	 * @throws SQLException
	 */
	
	private StudentEnrollment mapResultSetToStudentEnrollment(ResultSet rs) throws SQLException {
	    StudentEnrollment enrollment = new StudentEnrollment();
	    
	    // Map the primary key as String
	    enrollment.setEnrollmentId(rs.getString("enrollment_id"));
	    
	    // Map foreign keys and basic fields
	    enrollment.setStudentId(rs.getInt("student_id"));
	    enrollment.setClassId(rs.getInt("class_id"));
	    enrollment.setSemester(rs.getString("semester"));
	    enrollment.setAcademicYear(rs.getString("academic_year"));
	    enrollment.setStatus(rs.getString("status"));
	    
	    // Map the roll_number field (if available)
	    int roll = rs.getInt("roll_number");
	    if (!rs.wasNull()) {
	        enrollment.setRollNumber(roll);
	    }
	    
	    // Map the enrollment_date field (convert SQL Date to LocalDate)
	    Date enrollmentDate = rs.getDate("enrollment_date");
	    if (enrollmentDate != null) {
	        enrollment.setEnrollmentDate(enrollmentDate.toLocalDate());
	    }
	    
	    // Map the created_at timestamp (convert SQL Timestamp to LocalDateTime)
	    Timestamp createdAt = rs.getTimestamp("created_at");
	    if (createdAt != null) {
	        enrollment.setCreatedAt(createdAt.toLocalDateTime());
	    }
	    
	    // Map the updated_at timestamp (if available)
	    Timestamp updatedAt = rs.getTimestamp("updated_at");
	    if (updatedAt != null) {
	        enrollment.setUpdatedAt(updatedAt.toLocalDateTime());
	    }
	    
	    return enrollment;
	}

	
	/**
	 * Maps a database result set to a User object.
	 * 
	 * @param rs The result set positioned at the current row.
	 * @return A populated User object.
	 * @throws SQLException If a database error occurs.
	 */
	private User mapResultSetToUser(ResultSet rs) throws SQLException {
		User user = new User();
		user.setUserId(rs.getInt("user_id"));
		user.setFullName(rs.getString("full_name"));
		user.setEmail(rs.getString("email"));
		user.setPassword(rs.getString("password")); // This would be the hashed password
		user.setPhone(rs.getString("phone"));
		user.setAddress(rs.getString("address"));
		user.setRole(rs.getString("role"));
		user.setStatus(rs.getString("status"));

		Timestamp createdAtTs = rs.getTimestamp("created_at");
		if (createdAtTs != null) {
			user.setCreatedAt(createdAtTs.toLocalDateTime());
		}

		Timestamp updatedAtTs = rs.getTimestamp("updated_at");
		if (updatedAtTs != null) {
			user.setUpdatedAt(updatedAtTs.toLocalDateTime());
		}
 
		return user;
	}



	@Override
	public StudentEnrollment getByStudentEnrollmentNumber(Integer studentId) throws SQLException {
		return (StudentEnrollment)findByStudent(studentId);
	}



	@Override
	public StudentEnrollment getById(String id) throws SQLException {
		try {
			return findByStudent(Integer.parseInt(id) ); 			
		}catch(Exception e) {
			return null;
		}
	}


}
