package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.attendance.dao.SubjectDao;
import com.attendance.models.Subject;
import com.attendance.utils.DatabaseConnection;

/**
 * Implementation of SubjectDAO interface
 */
public class SubjectDaoImpl implements SubjectDao {

	/**
	 * Create a new subject in the database
	 */
	
	@Override
	public List<Subject> findByDepartmentAndClass(int departmentId, int classId) {
	    List<Subject> subjects = new ArrayList<>();
	    String sql = """
	        SELECT s.subject_code, s.subject_name, c.class_id
	        FROM Subjects s
	        JOIN DepartmentSubjects ds ON s.subject_code = ds.subject_code
	        JOIN Departments d ON d.department_id = ds.department_id
	        JOIN Classes c ON c.department_id = d.department_id
	        WHERE d.department_id = ? AND c.class_id = ?
	    """;

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, departmentId);
	        stmt.setInt(2, classId);

	        ResultSet rs = stmt.executeQuery();

	        while (rs.next()) {
	            Subject subject = new Subject();
	            subject.setSubjectCode(rs.getString("subject_code"));
	            subject.setSubjectName(rs.getString("subject_name"));
	            subject.setClassId(rs.getInt("class_id")); // Class ID from Classes table
	            subjects.add(subject);
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return subjects;
	}

	@Override
	public List<Subject> getSubjectsByDepartmentIdAndClassId(int departmentId, int classId) {
	    List<Subject> subjects = new ArrayList<>();

	    String getClassQuery = "SELECT class_name FROM Classes WHERE class_id = ?";
	    String semesterFilter = "";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement classStmt = conn.prepareStatement(getClassQuery)) {

	        classStmt.setInt(1, classId);
	        ResultSet classRs = classStmt.executeQuery();

	        String className = null;
	        if (classRs.next()) {
	            className = classRs.getString("class_name");

	            // Determine semester filter based on className
	            if (className.toUpperCase().contains("FY")) {
	                semesterFilter = "('1', '2')";
	            } else if (className.toUpperCase().contains("SY")) {
	                semesterFilter = "('3', '4')";
	            } else if (className.toUpperCase().contains("TY")) {
	                semesterFilter = "('5', '6')";
	            } else {
	                System.out.println("Unknown class name format: " + className);
	                return subjects; // Return empty if class name is not standard
	            }
	        } else {
	            return subjects; // Class not found
	        }

	        String subjectQuery = """
	            SELECT s.subject_code, s.subject_name
	            FROM Subjects s
	            JOIN DepartmentSubjects ds ON s.subject_code = ds.subject_code
	            WHERE ds.department_id = ? AND ds.semester IN """ + semesterFilter + " ORDER BY s.subject_name";

	        try (PreparedStatement stmt = conn.prepareStatement(subjectQuery)) {
	            stmt.setInt(1, departmentId);

	            ResultSet rs = stmt.executeQuery();
	            while (rs.next()) {
	                Subject subject = new Subject();
	                subject.setSubjectCode(rs.getString("subject_code"));
	                subject.setSubjectName(rs.getString("subject_name"));
	                subject.setClassId(classId); // For UI
	                subjects.add(subject);
	            }
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return subjects;
	}

	
	@Override
	public List<Subject> findByDepartmentAndTerm(int departmentId, String term) throws SQLException {
	    List<Subject> subjects = new ArrayList<>();
	    // Join Subjects with DepartmentSubjects to filter by department
	    String sql = "SELECT s.* " +
	                 "FROM Subjects s " +
	                 "JOIN DepartmentSubjects ds ON s.subject_code = ds.subject_code " +
	                 "WHERE ds.department_id = ? AND LOWER(s.subject_name) LIKE LOWER(?)";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
		         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        stmt.setInt(1, departmentId);
	        stmt.setString(2, "%" + term + "%");
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                Subject subject = new Subject();
	                subject.setSubjectCode(rs.getString("subject_code"));
	                subject.setSubjectName(rs.getString("subject_name"));
	                // Optionally, map created_at and updated_at if needed.
	                subjects.add(subject);
	            }
	        }
	    }
	    return subjects;
	}


	
	@Override
	public List<Subject> searchSubjects(String term) throws SQLException {
	    List<Subject> subjects = new ArrayList<>();
	    // SQL query to search by subject name or subject code, case-insensitive.
	    String sql = "SELECT * FROM Subjects " +
	                 "WHERE LOWER(subject_name) LIKE LOWER(?) " +
	                 "   OR LOWER(subject_code) LIKE LOWER(?)";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        // Prepare the search parameter with wildcards
	        String searchParam = "%" + term + "%";
	        stmt.setString(1, searchParam);
	        stmt.setString(2, searchParam);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                Subject subject = new Subject();
	                subject.setSubjectCode(rs.getString("subject_code"));
	                subject.setSubjectName(rs.getString("subject_name"));
	                // Optionally map additional fields like created_at and updated_at if needed.
	                subjects.add(subject);
	            }
	        }
	    } catch (SQLException e) {
	        // Optionally log or handle the exception here
	        throw e;
	    }
	    
	    return subjects;
	}

	
	@Override
	public boolean createSubject(Subject subject) {
		String sql = "INSERT INTO Subjects (subject_name, subject_code) VALUES (?, ?)";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, subject.getName());
			pstmt.setString(2, subject.getCode());

			int affectedRows = pstmt.executeUpdate();
			if (affectedRows == 0) {
				throw new SQLException("Creating subject failed, no rows affected.");
			}

			// Since we're using subject_code as the primary key, return 1 to indicate
			// success
			// The actual implementation might need to be adjusted based on the application
			// logic
			return true;
		} catch (SQLException e) {
			System.out.println("Error creating subject" + e.getMessage());
		}
		return false;
	}

	/**
	 * Get a subject by ID Note: In the new schema, subjects are identified by their
	 * code rather than an ID
	 */
	@Override
	public Subject getSubjectById(int subjectId) {
		// In the new database schema, subjects don't have numeric IDs
		// This method is implemented for backward compatibility
		// It will attempt to find a subject with a code that matches the ID as a string

		String sql = "SELECT * FROM Subjects WHERE subject_code = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {

			// Convert the ID to string since subject_code is a string in the new schema
			pstmt.setString(1, String.valueOf(subjectId));
			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				Subject subject = new Subject();
				subject.setCode(rs.getString("subject_code"));
				subject.setName(rs.getString("subject_name"));
				return subject;
			}
		} catch (SQLException e) {
			System.out.println("Error retrieving subject by ID converted to code" + e.getMessage());
		}
		return null;
	}

	/**
	 * Get subjects by department ID Note: In the new schema, department-subject
	 * relationships are in Department_Subject table
	 */
	@Override
	public List<Subject> getSubjectsByDepartmentId(int departmentId) {
		List<Subject> subjects = new ArrayList<>();
		String sql = "SELECT s.* FROM Subjects s " + "JOIN DepartmentSubjects ds ON s.subject_code = ds.subject_code "
				+ "WHERE ds.department_id = ? " + "ORDER BY s.subject_name";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, departmentId);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				Subject subject = new Subject();
				subject.setCode(rs.getString("subject_code"));
				subject.setName(rs.getString("subject_name"));
				subjects.add(subject);
			}
		} catch (SQLException e) {
			System.out.println("Error retrieving subjects by department ID" + e.getMessage());
		}
		return subjects;
	}

	/**
	 * Get subjects by class ID
	 */
	@Override
	public List<Subject> getSubjectsByClassId(int classId) {
		return getSubjectsByClass(classId); // Use the alias method
	}

	/**
	 * Alias for getSubjectsByClassId() Note: In the new schema, class-subject
	 * relationships are in Department_Subject table
	 */
	@Override
	public List<Subject> getSubjectsByClass(int classId) {
	    List<Subject> subjects = new ArrayList<>();

	    String sql = """
	        SELECT DISTINCT s.subject_code, s.subject_name
	        FROM Subjects s
	        JOIN DepartmentSubjects ds ON s.subject_code = ds.subject_code
	        JOIN Departments d ON d.department_id = ds.department_id
	        JOIN Classes c ON c.department_id = d.department_id
	        WHERE c.class_id = ?
	        ORDER BY s.subject_name
	    """;

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	        pstmt.setInt(1, classId);
	        ResultSet rs = pstmt.executeQuery();

	        while (rs.next()) {
	            Subject subject = new Subject();
	            subject.setCode(rs.getString("subject_code"));
	            subject.setName(rs.getString("subject_name"));
	            subjects.add(subject);
	        }

	    } catch (SQLException e) {
	        System.out.println("Error retrieving subjects by class ID: " + e.getMessage());
	    }

	    return subjects;
	}

	/**
	 * Get subjects by teacher ID Note: In the new schema, teacher-subject
	 * assignments are in TeacherAssignment table
	 */
	@Override
	public List<Subject> getSubjectsByTeacherId(int teacherId) {
		List<Subject> subjects = new ArrayList<>();
		String sql = "SELECT s.* FROM Subjects s " + "JOIN TeacherAssignments ta ON s.subject_code = ta.subject_code "
				+ "WHERE ta.teacher_id = ? " + "ORDER BY s.subject_name";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, teacherId);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				Subject subject = new Subject();
				subject.setCode(rs.getString("subject_code"));
				subject.setName(rs.getString("subject_name"));
				subjects.add(subject);
			}
		} catch (SQLException e) {
			System.out.println("Error retrieving subjects by teacher ID" + e.getMessage());
		}
		return subjects;
	}

	@Override
	public List<Subject> getSubjectsByTeacherIdAndSemester(int teacherId, String semester) {
	    List<Subject> subjects = new ArrayList<>();
	    String sql = "SELECT DISTINCT s.subject_code, s.subject_name, s.created_at, s.updated_at " +
	                 "FROM subjects s " +
	                 "JOIN departmentsubjects ds ON s.subject_code = ds.subject_code " +
	                 "JOIN teacherassignments ta ON ta.subject_code = s.subject_code " +
	                 "WHERE ta.teacher_id = ? AND ds.semester = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, teacherId);
	        stmt.setString(2, semester);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                Subject subject = new Subject();
	                subject.setSubjectCode(rs.getString("subject_code"));
	                subject.setSubjectName(rs.getString("subject_name"));
	                try {
	                	subject.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
	                	subject.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());	                	
	                }catch(Exception e) {
	                	e.printStackTrace();
	                }
	                subjects.add(subject);
	            }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace(); // Or use a logger
	    }
	    return subjects;
	}

	@Override
	public List<Subject> getSubjectsByTeacherIdAndCurrentSemester(int teacherId) {
	    List<Subject> subjects = new ArrayList<>();
	    String sql = "SELECT DISTINCT s.subject_code, s.subject_name, s.created_at, s.updated_at " +
	                 "FROM subjects s " +
	                 "JOIN departmentsubjects ds ON s.subject_code = ds.subject_code " +
	                 "JOIN teacherassignments ta ON ta.subject_code = s.subject_code " +
	                 "WHERE ta.teacher_id = ? AND ds.semester IN (?, ?, ?)";

	    // Determine semester group based on current date
	    LocalDate today = LocalDate.now();
	    Month month = today.getMonth();
	    int day = today.getDayOfMonth();

	    // Define semester group based on date
	    List<String> semesters;
	    if ((month.getValue() > 6) || (month == Month.JUNE && day >= 15)) {
	        semesters = Arrays.asList("1", "3", "5"); // Odd semesters
	    } else {
	        semesters = Arrays.asList("2", "4", "6"); // Even semesters
	    }

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, teacherId);
	        stmt.setString(2, semesters.get(0));
	        stmt.setString(3, semesters.get(1));
	        stmt.setString(4, semesters.get(2));

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                Subject subject = new Subject();
	                subject.setSubjectCode(rs.getString("subject_code"));
	                subject.setSubjectName(rs.getString("subject_name"));
	                try {
	                	subject.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
	                	subject.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());	                	
	                }catch(Exception e) {
	                	e.printStackTrace();
	                }
	                subjects.add(subject);
	            }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return subjects;
	}

	
	
	/**
	 * Get subjects by semester Note: In the current schema, semester information is
	 * not directly in the Subject table but could be in an association table or
	 * derived from class info
	 */
	@Override
	public List<Subject> getSubjectsBySemester(int semester) {
		List<Subject> subjects = new ArrayList<>();

		// subjects are linked to semesters and departments via the DepartmentSubjects
		// table,
		// which maps department_id, subject_code, and semester

		String sql = "SELECT s.subject_code, s.subject_name " + "FROM Subjects s "
				+ "JOIN DepartmentSubjects ds ON s.subject_code = ds.subject_code " + "WHERE ds.semester = ?";

		try (Connection conn = DatabaseConnection.getConnection()) {
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setString(1, String.valueOf(semester));

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					Subject subject = new Subject();
					subject.setSubjectCode(rs.getString("subject_code"));
					subject.setSubjectName(rs.getString("subject_name"));
					subjects.add(subject);
				}
			} catch (Exception e) {
				System.out.println("Problem while retrieving data : " + e.getMessage());
				e.printStackTrace();
				return subjects;
			}

		} catch (SQLException e) {
			e.printStackTrace();
			return subjects;
		}

		return subjects;
	}

	@Override
	public List<Subject> getSubjectsByClassIdAndSemester(int classId, String semester) {
	    List<Subject> subjects = new ArrayList<>();

	    String sql = "SELECT s.subject_code, s.subject_name, s.created_at, s.updated_at " +
	                 "FROM Subjects s " +
	                 "JOIN DepartmentSubjects ds ON s.subject_code = ds.subject_code " +
	                 "JOIN Classes c ON ds.department_id = c.department_id " +
	                 "WHERE c.class_id = ? AND ds.semester = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, classId);
	        stmt.setString(2, semester);

	        ResultSet rs = stmt.executeQuery();

	        while (rs.next()) {
	            Subject subject = new Subject();
	            subject.setSubjectCode(rs.getString("subject_code"));
	            subject.setSubjectName(rs.getString("subject_name"));
	            try {
	            	subject.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
	            	Timestamp updatedAt = rs.getTimestamp("updated_at");
	            	if (updatedAt != null) {
	            		subject.setUpdatedAt(updatedAt.toLocalDateTime());
	            	}	            	
	            }catch(Exception e) {
	            	e.printStackTrace();
	            }
	            subjects.add(subject);
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return subjects;
	}

	
	/**
	 * Update an existing subject Note: In the new schema, only subject name can be
	 * updated in the base Subject table
	 */
	@Override
	public boolean updateSubject(Subject subject) {
		String query = "UPDATE Subjects SET subject_name = ?, updated_at = CURRENT_TIMESTAMP WHERE subject_code = ?";
		boolean rowUpdated = false;

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(query)) {

			stmt.setString(1, subject.getSubjectName());
			stmt.setString(2, subject.getSubjectCode());

			int rowsAffected = stmt.executeUpdate();
			rowUpdated = rowsAffected > 0;

		} catch (SQLException e) {
			System.out.println("Problem while updating the subject : " + e.getMessage());
			e.printStackTrace();
			return rowUpdated;
		}

		return rowUpdated;

	}

	/**
	 * Delete a subject by ID Note: In the new schema, we need to convert ID to code
	 * since subject_code is the primary key
	 */
	@Override
	public boolean deleteSubject(String subjectCode) {
	    String deleteRelationsSql = "DELETE FROM DepartmentSubjects WHERE subject_code = ?";
	    String deleteTeacherSql = "DELETE FROM TeacherAssignments WHERE subject_code = ?";
	    String deleteAttendanceSql = "DELETE FROM Attendance WHERE subject_code = ?";
	    String deleteSubjectSql = "DELETE FROM Subjects WHERE subject_code = ?";

	    Connection conn = null;
	    boolean result = false;

	    try {
	        conn = DatabaseConnection.getConnection();
	        conn.setAutoCommit(false); // Start transaction

	        // 1. Delete from DepartmentSubjects
	        try (PreparedStatement pstmt = conn.prepareStatement(deleteRelationsSql)) {
	            pstmt.setString(1, subjectCode);
	            pstmt.executeUpdate();
	        }

	        // 2. Delete from TeacherAssignments
	        try (PreparedStatement pstmt = conn.prepareStatement(deleteTeacherSql)) {
	            pstmt.setString(1, subjectCode);
	            pstmt.executeUpdate();
	        }

	        // 3. Delete from Attendance
	        try (PreparedStatement pstmt = conn.prepareStatement(deleteAttendanceSql)) {
	            pstmt.setString(1, subjectCode);
	            pstmt.executeUpdate();
	        }

	        // 4. Delete from Subjects
	        int affectedRows = 0;
	        try (PreparedStatement pstmt = conn.prepareStatement(deleteSubjectSql)) {
	            pstmt.setString(1, subjectCode);
	            affectedRows = pstmt.executeUpdate();
	        }

	        conn.commit();
	        result = affectedRows > 0;
	    } catch (SQLException e) {
	        System.err.println("Error deleting subject with code " + subjectCode + ": " + e.getMessage());
	        if (conn != null) {
	            try {
	                conn.rollback();
	            } catch (SQLException rollbackEx) {
	                System.err.println("Error during rollback: " + rollbackEx.getMessage());
	            }
	        }
	        result = false;
	    } finally {
	        if (conn != null) {
	            try {
	                conn.setAutoCommit(true);
	                conn.close();
	            } catch (SQLException closeEx) {
	                System.err.println("Error closing connection: " + closeEx.getMessage());
	            }
	        }
	    }
	    return result;
	}

	/**
	 * Get all subjects
	 */
	@Override
	public List<Subject> getAllSubjects() {
		List<Subject> subjects = new ArrayList<>();
		String sql = "SELECT * FROM Subjects ORDER BY subject_name";

		try (Connection conn = DatabaseConnection.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				Subject subject = new Subject();
				subject.setCode(rs.getString("subject_code"));
				subject.setName(rs.getString("subject_name"));
				subjects.add(subject);
			}
		} catch (SQLException e) {
			System.out.println("Error retrieving all subjects" + e.getMessage());
		}
		return subjects;
	}

	/**
	 * Get subjects by teacher ID and class ID Note: In the new schema, these
	 * associations are in TeacherAssignment and Department_Subject tables
	 */
	@Override
	public List<Subject> getSubjectsByTeacherIdAndClassId(int teacherId, int classId) {
		List<Subject> subjects = new ArrayList<>();
		String sql = "SELECT s.* FROM Subjects s " +
		             "JOIN TeacherAssignments ta ON s.subject_code = ta.subject_code " +
		             "WHERE ta.teacher_id = ? AND ta.class_id = ? " +
		             "ORDER BY s.subject_name";

		try (Connection conn = DatabaseConnection.getConnection();
		     PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, teacherId);
			pstmt.setInt(2, classId);

			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Subject subject = new Subject();
				subject.setCode(rs.getString("subject_code"));
				subject.setName(rs.getString("subject_name"));
				subjects.add(subject);
			}
		} catch (SQLException e) {
			System.out.println("Error retrieving subjects by teacher ID and class ID: " + e.getMessage());
			e.printStackTrace();
			return subjects;
		}
		return subjects;
	}

	/**
	 * Assign a teacher to a subject Note: In the new schema, teacher-subject
	 * assignments are in TeacherAssignment table
	 */
	@Override
	public boolean assignTeacherToSubject(int subjectId, int teacherId) {
	    // Query to find subject_code based on provided subjectId.
	    // Note: This assumes subjectId is convertible to subject_code (as a string).
	    String findCodeSql = "SELECT subject_code FROM Subjects WHERE subject_code = ?";
	    
	    // Check if an assignment already exists.
	    String checkExistingSql = "SELECT COUNT(*) FROM TeacherAssignments WHERE teacher_id = ? AND subject_code = ?";
	    
	    // Insert a new assignment.
	    String insertSql = "INSERT INTO TeacherAssignments (teacher_id, subject_code, class_id, assignment_type) VALUES (?, ?, ?, ?)";
	    
	    // Update an existing assignment.
	    String updateSql = "UPDATE TeacherAssignments SET class_id = ?, assignment_type = ? WHERE teacher_id = ? AND subject_code = ?";
	    
	    String subjectCode = String.valueOf(subjectId); // Default value, if conversion fails

	    try (Connection conn = DatabaseConnection.getConnection()) {
	        // First, retrieve the actual subject_code.
	        try (PreparedStatement pstmt = conn.prepareStatement(findCodeSql)) {
	            pstmt.setString(1, String.valueOf(subjectId));
	            try (ResultSet rs = pstmt.executeQuery()) {
	                if (rs.next()) {
	                    subjectCode = rs.getString("subject_code");
	                }
	            }
	        }

	        // Check if the assignment already exists.
	        boolean assignmentExists = false;
	        try (PreparedStatement pstmt = conn.prepareStatement(checkExistingSql)) {
	            pstmt.setInt(1, teacherId);
	            pstmt.setString(2, subjectCode);
	            try (ResultSet rs = pstmt.executeQuery()) {
	                if (rs.next()) {
	                    assignmentExists = rs.getInt(1) > 0;
	                }
	            }
	        }

	        // Use try-with-resources for the insert/update statement as well.
	        if (assignmentExists) {
	            try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
	                pstmt.setInt(1, 0); // Default class_id as 0 (update as needed)
	                pstmt.setString(2, "Primary"); // Default assignment type
	                pstmt.setInt(3, teacherId);
	                pstmt.setString(4, subjectCode);
	                return pstmt.executeUpdate() > 0;
	            }
	        } else {
	            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
	                pstmt.setInt(1, teacherId);
	                pstmt.setString(2, subjectCode);
	                pstmt.setInt(3, 0); // Default class_id as 0 (update as needed)
	                pstmt.setString(4, "Primary"); // Default assignment type
	                return pstmt.executeUpdate() > 0;
	            }
	        }
	    } catch (SQLException e) {
	        System.out.println("Error assigning teacher to subject: " + e.getMessage());
	        e.printStackTrace();
	        return false;
	    }
	}


	/**
	 * Get a subject by code
	 */
	@Override
	public Subject getSubjectByCode(String code) {
		try {
			return getSubjectById( Integer.parseInt(code) );			
		}catch(Exception e) {
			return null;
		}
	}

	/**
	 * Check if a subject with the given code exists
	 */
	@Override
	public boolean subjectExistsByCode(String code) {
	    String sql = "SELECT COUNT(*) FROM Subjects WHERE subject_code = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement pstmt = conn.prepareStatement(sql);
	         ResultSet rs = pstmt.executeQuery()) {

	        pstmt.setString(1, code); // Set parameter before executing query

	        // Execute query and check count
	        if (rs.next()) {
	            return rs.getInt(1) > 0;
	        }
	    } catch (SQLException e) {
	        System.out.println("Error checking if subject exists by code: " + e.getMessage());
	        // Optionally, log the full stack trace here
	        e.printStackTrace();
	        return false;
	    }
	    return false;
	}



	/**
	 * Assign a subject to a department and class Note: In the new schema, these
	 * assignments are in Department_Subject table
	 */
	@Override
	public boolean assignSubjectToDepartmentClass(String subjectCode, int departmentId, String semester) {
	    // Check if an assignment for this department, subject, and semester already exists
	    String checkExistingSql = "SELECT COUNT(*) FROM DepartmentSubjects WHERE department_id = ? AND subject_code = ? AND semester = ?";
	    // Insert a new assignment if it doesn't exist
	    String insertSql = "INSERT INTO DepartmentSubjects (department_id, subject_code, semester) VALUES (?, ?, ?)";

	    try (Connection conn = DatabaseConnection.getConnection()) {
	        // Check for existing assignment
	        try (PreparedStatement checkStmt = conn.prepareStatement(checkExistingSql)) {
	            checkStmt.setInt(1, departmentId);
	            checkStmt.setString(2, subjectCode);
	            checkStmt.setString(3, semester);
	            try (ResultSet rs = checkStmt.executeQuery()) {
	                if (rs.next() && rs.getInt(1) > 0) {
	                    // Assignment already exists
	                    return true;
	                }
	            }
	        }

	        // Insert new assignment
	        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
	            insertStmt.setInt(1, departmentId);
	            insertStmt.setString(2, subjectCode);
	            insertStmt.setString(3, semester);
	            int affectedRows = insertStmt.executeUpdate();
	            return affectedRows > 0;
	        }
	    } catch (SQLException e) {
	        System.out.println("Error assigning subject to department: " + e.getMessage());
	        e.printStackTrace();
	        return false;
	    }
	}


	/**
	 * Remove a subject from a department and class Note: In the new schema, these
	 * assignments are in Department_Subject table
	 */
	@Override
	public boolean removeSubjectFromDepartmentSemester(int departmentId, String subjectCode, String semester) {
	    // SQL to delete the assignment
	    String deleteSql = "DELETE FROM DepartmentSubjects WHERE department_id = ? AND subject_code = ? AND semester = ?";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {

	        pstmt.setInt(1, departmentId);
	        pstmt.setString(2, subjectCode);
	        pstmt.setString(3, semester);

	        int affectedRows = pstmt.executeUpdate();
	        return affectedRows > 0;
	    } catch (SQLException e) {
	        System.out.println("Error removing subject from department: " + e.getMessage());
	        e.printStackTrace();
	        return false;
	    }
	}

	/**Gives Subject by Department ID and Semester
	 * 
	 * @param departmentID , ID of Department
	 * @param semester , semester between 1-6
	 * @return subjects ArrayList of Subjects
	 */

	public List<Subject> getSubjectByDepartmentSemester(int departmentID, String semester) {
	    List<Subject> subjects = new ArrayList<>();
	    String sql = "SELECT s.subject_code, s.subject_name " +
	                 "FROM Subjects s " +
	                 "JOIN DepartmentSubjects ds ON s.subject_code = ds.subject_code " +
	                 "WHERE ds.department_id = ? AND ds.semester = ? " +
	                 "ORDER BY s.subject_name";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement pstmt = conn.prepareStatement(sql)) {
	         
	         pstmt.setInt(1, departmentID);
	         pstmt.setString(2, semester);
	         
	         try (ResultSet rs = pstmt.executeQuery()) {
	             while (rs.next()) {
	                 Subject subject = new Subject();
	                 subject.setCode(rs.getString("subject_code"));
	                 subject.setName(rs.getString("subject_name"));
	                 subjects.add(subject);
	             }
	         }
	    } catch (SQLException e) {
	         System.out.println("Error retrieving subjects by department and semester: " + e.getMessage());
	         e.printStackTrace();
	    }
	    
	    return subjects;
	}

}