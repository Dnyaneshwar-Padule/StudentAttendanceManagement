package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.UserDao;
import com.attendance.models.TeacherAssignment;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.DatabaseConnection;

/**
 * Implementation of TeacherAssignmentDao interface for database operations
 */
public class TeacherAssignmentDaoImpl implements TeacherAssignmentDao {
    private UserDao userDao = new UserDaoImpl();

    /**
     * Retrieves all teacher assignments for a given teacher ID in the current academic year.
     *
     * @param teacherId the teacher's user ID
     * @return a list of TeacherAssignment objects (could be empty if none found)
     * @throws SQLException if a database access error occurs.
     */
    @Override
    public List<TeacherAssignment> findByTeacherIdAndCurrentAcademicYear(int teacherId) throws SQLException {
        List<TeacherAssignment> assignments = new ArrayList<>();
        String academicYear = AcademicUtil.getCurrentAcademicYear();
        
        String sql = "SELECT * FROM TeacherAssignments WHERE teacher_id = ? AND academic_year = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, teacherId);
            stmt.setString(2, academicYear);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    TeacherAssignment ta = mapResultSetToTeacherAssignment(rs);
                    assignments.add(ta);
                }
            }
        }
        
        return assignments;
    }

    @Override
    public List<TeacherAssignment> findAllTeachers() {
        List<TeacherAssignment> assignments = new ArrayList<>();
        
        String sql = "SELECT ta.* FROM teacherassignments ta " +
                     "JOIN users u ON ta.teacher_id = u.user_id " +
                     "WHERE u.role = 'Teacher'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                TeacherAssignment ta = new TeacherAssignment();
                ta.setAssignmentId(rs.getInt("assignment_id"));
                ta.setTeacherId(rs.getInt("teacher_id"));
                ta.setSubjectCode(rs.getString("subject_code"));
                ta.setClassId(rs.getInt("class_id"));
                ta.setAcademicYear(rs.getString("academic_year"));
                ta.setStatus(rs.getString("status"));

                Timestamp createdTs = rs.getTimestamp("created_at");
                if (createdTs != null) {
                    ta.setCreatedAt(createdTs.toLocalDateTime());
                }

                Timestamp updatedTs = rs.getTimestamp("updated_at");
                if (updatedTs != null) {
                    ta.setUpdatedAt(updatedTs.toLocalDateTime());
                }

                assignments.add(ta);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return assignments;
    }

    @Override
    public List<TeacherAssignment> findAllHODs() {
        List<TeacherAssignment> assignments = new ArrayList<>();
        
        String sql = "SELECT ta.* FROM teacherassignments ta " +
                     "JOIN users u ON ta.teacher_id = u.user_id " +
                     "WHERE u.role = 'HOD'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                TeacherAssignment ta = new TeacherAssignment();
                ta.setAssignmentId(rs.getInt("assignment_id"));
                ta.setTeacherId(rs.getInt("teacher_id"));
                ta.setSubjectCode(rs.getString("subject_code"));
                ta.setClassId(rs.getInt("class_id"));
                ta.setAcademicYear(rs.getString("academic_year"));
                ta.setStatus(rs.getString("status"));

                Timestamp createdTs = rs.getTimestamp("created_at");
                if (createdTs != null) {
                    ta.setCreatedAt(createdTs.toLocalDateTime());
                }

                Timestamp updatedTs = rs.getTimestamp("updated_at");
                if (updatedTs != null) {
                    ta.setUpdatedAt(updatedTs.toLocalDateTime());
                }

                assignments.add(ta);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return assignments;
    }

    @Override
    public List<TeacherAssignment> findAllTeachersByStatus(String status) {
        List<TeacherAssignment> assignments = new ArrayList<>();

        String sql = "SELECT ta.* FROM teacherassignments ta " +
                     "JOIN users u ON ta.teacher_id = u.user_id " +
                     "WHERE u.role = 'Teacher' AND ta.status = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    TeacherAssignment ta = new TeacherAssignment();
                    ta.setAssignmentId(rs.getInt("assignment_id"));
                    ta.setTeacherId(rs.getInt("teacher_id"));
                    ta.setSubjectCode(rs.getString("subject_code"));
                    ta.setClassId(rs.getInt("class_id"));
                    ta.setAcademicYear(rs.getString("academic_year"));
                    ta.setStatus(rs.getString("status"));

                    Timestamp createdTs = rs.getTimestamp("created_at");
                    if (createdTs != null) {
                        ta.setCreatedAt(createdTs.toLocalDateTime());
                    }

                    Timestamp updatedTs = rs.getTimestamp("updated_at");
                    if (updatedTs != null) {
                        ta.setUpdatedAt(updatedTs.toLocalDateTime());
                    }

                    assignments.add(ta);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return assignments;
    }
    @Override
    public List<TeacherAssignment> findAllHODsByStatus(String status) {
    	List<TeacherAssignment> assignments = new ArrayList<>();
    	
    	String sql = "SELECT ta.* FROM teacherassignments ta " +
    			"JOIN users u ON ta.teacher_id = u.user_id " +
    			"WHERE u.role = 'HOD' AND ta.status = ?";
    	
    	try (Connection conn = DatabaseConnection.getConnection();
    			PreparedStatement stmt = conn.prepareStatement(sql)) {
    		
    		stmt.setString(1, status);
    		try (ResultSet rs = stmt.executeQuery()) {
    			while (rs.next()) {
    				TeacherAssignment ta = new TeacherAssignment();
    				ta.setAssignmentId(rs.getInt("assignment_id"));
    				ta.setTeacherId(rs.getInt("teacher_id"));
    				ta.setSubjectCode(rs.getString("subject_code"));
    				ta.setClassId(rs.getInt("class_id"));
    				ta.setAcademicYear(rs.getString("academic_year"));
    				ta.setStatus(rs.getString("status"));
    				
    				Timestamp createdTs = rs.getTimestamp("created_at");
    				if (createdTs != null) {
    					ta.setCreatedAt(createdTs.toLocalDateTime());
    				}
    				
    				Timestamp updatedTs = rs.getTimestamp("updated_at");
    				if (updatedTs != null) {
    					ta.setUpdatedAt(updatedTs.toLocalDateTime());
    				}
    				
    				assignments.add(ta);
    			}
    		}
    		
    	} catch (SQLException e) {
    		e.printStackTrace();
    	}
    	
    	return assignments;
    }

    
    @Override
    public TeacherAssignment findByTeacherSubjectAndClass(int teacherId, String subjectCode, int classId) throws SQLException {
        // SQL query to retrieve the teacher assignment matching the given teacher, subject, and class.
        String sql = "SELECT * FROM TeacherAssignments WHERE teacher_id = ? AND subject_code = ? AND class_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Bind parameters
            stmt.setInt(1, teacherId);
            stmt.setString(2, subjectCode);
            stmt.setInt(3, classId);
            
            // Execute query and process the result set
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Map the current row to a TeacherAssignment object
                    return mapResultSetToTeacherAssignment(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding teacher assignment by teacher, subject, and class" +  e.getMessage());
            throw e;
        }
        
        // Return null if no matching record is found
        return null;
    }

    @Override
    public List<TeacherAssignment> findAll() throws SQLException {
        List<TeacherAssignment> teacherAssignments = new ArrayList<>();
        // SQL query to retrieve all records from the TeacherAssignments table.
        String sql = "SELECT * FROM TeacherAssignments";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            // Iterate over the ResultSet and map each row to a TeacherAssignment object.
            while (rs.next()) {
                teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error finding all teacher assignments: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return teacherAssignments;
    }


    @Override
    public List<TeacherAssignment> findByTeacher(int teacherId) throws SQLException {
        List<TeacherAssignment> teacherAssignments = new ArrayList<>();
        // SQL query to select teacher assignments for the specified teacher_id
        String sql = "SELECT * FROM TeacherAssignments WHERE teacher_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Bind teacherId parameter
            stmt.setInt(1, teacherId);
            
            // Execute the query and process the ResultSet
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding teacher assignments by teacher ID: " + teacherId + " : " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return teacherAssignments;
    }
    
    @Override
    public List<TeacherAssignment> findDistinctByTeacher(int teacherId) throws SQLException {
    	List<TeacherAssignment> teacherAssignments = new ArrayList<>();
    	// SQL query to select teacher assignments for the specified teacher_id
    	String sql = "SELECT * FROM TeacherAssignments WHERE teacher_id = ? order by updated_at desc LIMIT 1";
    	
    	try (Connection conn = DatabaseConnection.getConnection();
    			PreparedStatement stmt = conn.prepareStatement(sql)) {
    		
    		// Bind teacherId parameter
    		stmt.setInt(1, teacherId);
    		
    		// Execute the query and process the ResultSet
    		try (ResultSet rs = stmt.executeQuery()) {
    			while (rs.next()) {
    				teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
    			}
    		}
    	} catch (SQLException e) {
    		System.out.println("Error finding teacher assignments by teacher ID: " + teacherId + " : " + e.getMessage());
    		e.printStackTrace();
    		throw e;
    	}
    	
    	return teacherAssignments;
    }

    @Override
    public List<TeacherAssignment> findByTeacherId(int teacherId) throws SQLException {
        // This method is the same as findByTeacher, added for API compatibility
        return findByTeacher(teacherId);
    }

    @Override
    public boolean assignTeacherToSubject(int teacherId, String subjectCode, int classId, String academicYear) {
        String sql = "INSERT INTO teacherassignments (teacher_id, subject_code, class_id, academic_year, status, created_at) " +
                     "VALUES (?, ?, ?, ?, 'Active', CURRENT_TIMESTAMP) " +
                     "ON CONFLICT (teacher_id, subject_code, class_id, academic_year) DO UPDATE " +
                     "SET status = 'Active', updated_at = CURRENT_TIMESTAMP";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, teacherId);
            stmt.setString(2, subjectCode);
            stmt.setInt(3, classId);
            stmt.setString(4, academicYear);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    
    @Override
    public TeacherAssignment findBySubject(String subjectCode) throws SQLException {
        // SQL query to retrieve all teacher assignments for the given subject code.
        String sql = "SELECT * FROM TeacherAssignments WHERE subject_code = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            // Bind the subjectCode parameter to the query.
            stmt.setString(1, subjectCode);
            
            // Execute the query and process the result set.
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    return (mapResultSetToTeacherAssignment(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding teacher assignments by subject code: " 
                               + subjectCode + " : " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return null;
    }


    @Override
    public List<TeacherAssignment> findByClass(int classId) throws SQLException {
        List<TeacherAssignment> teacherAssignments = new ArrayList<>();
        // SQL query to retrieve all teacher assignments for the given class_id.
        String sql = "SELECT * FROM TeacherAssignments WHERE class_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            // Bind the classId parameter
            stmt.setInt(1, classId);
            
            // Execute the query and process the result set.
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding teacher assignments by class ID: " 
                               + classId + " : " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return teacherAssignments;
    }

    @Override
    public List<TeacherAssignment> findByClassAndSubjectAndAcademicYear(int classId, String subjectCode, String academicYear) throws SQLException {
        List<TeacherAssignment> teacherAssignments = new ArrayList<>();
        // SQL query to retrieve teacher assignments for a given class and subject.
        String sql = "SELECT * FROM TeacherAssignments WHERE class_id = ? AND subject_code = ? AND academic_year = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
             // Bind the classId and subjectCode parameters
             stmt.setInt(1, classId);
             stmt.setString(2, subjectCode);
             stmt.setString(3, academicYear);
             
             // Execute the query and process the ResultSet
             try (ResultSet rs = stmt.executeQuery()) {
                 while (rs.next()) {
                     teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
                 }
             }
        } catch (SQLException e) {
            System.out.println("Error finding teacher assignments by class ID and subject code: " 
                               + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return teacherAssignments;
    }

    @Override
    public List<TeacherAssignment> findByClassAndSubject(int classId, String subjectCode) throws SQLException {
        List<TeacherAssignment> teacherAssignments = new ArrayList<>();
        // SQL query to retrieve teacher assignments for a given class and subject.
        String sql = "SELECT * FROM TeacherAssignments WHERE class_id = ? AND subject_code = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
             // Bind the classId and subjectCode parameters
             stmt.setInt(1, classId);
             stmt.setString(2, subjectCode);
             
             // Execute the query and process the ResultSet
             try (ResultSet rs = stmt.executeQuery()) {
                 while (rs.next()) {
                     teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
                 }
             }
        } catch (SQLException e) {
            System.out.println("Error finding teacher assignments by class ID and subject code: " 
                               + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return teacherAssignments;
    }


    @Override
    public TeacherAssignment save(TeacherAssignment teacherAssignment) throws SQLException {
        // Updated SQL: Insert teacher_id, subject_code, class_id, academic_year, and status.
        String sql = "INSERT INTO TeacherAssignments (teacher_id, subject_code, class_id, academic_year, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            // Bind parameters
            stmt.setInt(1, teacherAssignment.getTeacherId());
            stmt.setString(2, teacherAssignment.getSubjectCode());
            stmt.setInt(3, teacherAssignment.getClassId());
            stmt.setString(4, teacherAssignment.getAcademicYear());
            stmt.setString(5, teacherAssignment.getStatus());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedId = generatedKeys.getInt(1);
                        teacherAssignment.setAssignmentId(generatedId);
                    } else {
                        throw new SQLException("Creating teacher assignment failed, no ID obtained.");
                    }
                }
                return teacherAssignment;
            }
        } catch (SQLException e) {
            System.out.println("Error saving teacher assignment: " + teacherAssignment + " : " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return null;
    }



    @Override
    public TeacherAssignment update(TeacherAssignment teacherAssignment) throws SQLException {
        // Updated SQL: Update the status column (instead of assignment_type)
        String sql = "UPDATE TeacherAssignments SET status = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE teacher_id = ? AND subject_code = ? AND class_id = ? AND academic_year = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Bind parameters from the teacherAssignment object.
            stmt.setString(1, teacherAssignment.getStatus()); // Use status field instead of assignment_type
            stmt.setInt(2, teacherAssignment.getTeacherId());
            stmt.setString(3, teacherAssignment.getSubjectCode());
            stmt.setInt(4, teacherAssignment.getClassId());
            stmt.setString(5, teacherAssignment.getAcademicYear());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                return teacherAssignment;
            }
        } catch (SQLException e) {
            System.out.println("Error updating teacher assignment: " + teacherAssignment + " : " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return null;
    }

    @Override
    public boolean updateTeacherAssignmentStatus(int teacherId, String status) throws SQLException {
        String sql = "UPDATE TeacherAssignments " +
                     "SET status = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE teacher_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, teacherId);

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0; // Return true if at least one row was updated
        } catch (SQLException e) {
            System.out.println("Error updating teacher assignment status: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public boolean delete(int teacherId, String subjectCode, int classId, String academicYear) throws SQLException {
        String sql = "DELETE FROM TeacherAssignments WHERE teacher_id = ? AND subject_code = ? AND class_id = ? AND academic_year = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, teacherId);
            stmt.setString(2, subjectCode);
            stmt.setInt(3, classId);
            stmt.setString(4, academicYear);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting teacher assignment: " + e.getMessage());
            throw e;
        }
    }

    
    
    
    @Override
    public User getClassTeacher(int classId) throws SQLException {
        String sql = "SELECT class_teacher_id FROM Classes WHERE class_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, classId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int teacherId = rs.getInt("class_teacher_id");
                    // Assuming userDao is available to retrieve the user by ID
                    return userDao.findById(teacherId);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding class teacher for class ID: " + classId + " : " + e.getMessage());
            throw e;
        }
        
        return null;
    }

    
     
    @Override
    public boolean assignTeacher(TeacherAssignment assignment) throws SQLException {
        return save(assignment) != null;
    }
    
    @Override
    public boolean updateAssignment(TeacherAssignment assignment) throws SQLException {
        return update(assignment) != null;
    }
    
    @Override
    public boolean removeAssignment(int teacherId, String subjectCode, int classId, String academicYear) throws SQLException {
        return delete(teacherId, subjectCode, classId, academicYear);
    }

    
    @Override
    public List<TeacherAssignment> findByTeacherIdAndType(int teacherId, String type) throws SQLException {
        List<TeacherAssignment> teacherAssignments = new ArrayList<>();
        // Use the "status" column instead of "assignment_type"
        String sql = "SELECT * FROM TeacherAssignments WHERE teacher_id = ? AND status = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, teacherId);
            stmt.setString(2, type);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding teacher assignments by teacher ID and type: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return teacherAssignments;
    }

    
    @Override
    public TeacherAssignment findBySubjectCode(String subjectCode) throws SQLException {
        // This method is the same as findBySubject, added for API compatibility
        return findBySubject(subjectCode);
    }
    
    @Override
    public List<TeacherAssignment> findByClassIdAndType(int classId, String type) throws SQLException {
        List<TeacherAssignment> teacherAssignments = new ArrayList<>();
        // Update query: use "status" column instead of "assignment_type"
        String sql = "SELECT * FROM TeacherAssignments WHERE class_id = ? AND status = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setInt(1, classId);
            stmt.setString(2, type);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding teacher assignments by class ID and type: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return teacherAssignments;
    }

 
    @Override
    public List<TeacherAssignment> findByStatus(String status) throws SQLException {
        List<TeacherAssignment> teacherAssignments = new ArrayList<>();
        // SQL query to retrieve all teacher assignments with the given status.
        String sql = "SELECT * FROM TeacherAssignments WHERE status = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Bind the status parameter.
            stmt.setString(1, status);
            
            // Execute the query and iterate through the result set.
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding teacher assignments by status: " + status + " : " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return teacherAssignments;
    }

    @Override
    public List<TeacherAssignment> findAllUnassignedHODs() {
    	List<TeacherAssignment> unassignedHODs = new ArrayList<>();
    	String sql = "SELECT ta.* FROM teacherassignments ta " +
    			"JOIN users u ON ta.teacher_id = u.user_id " +
    			"JOIN enrollmentrequests er ON u.user_id = er.user_id " +
    			"LEFT JOIN departments d ON d.hod_id = ta.teacher_id " +
    			"WHERE u.status = 'Active' " +
    			"AND u.role = 'HOD' " +
    			"AND ta.status = 'Active' " +
    			"AND er.request_status = 'Approved' " +
    			"AND d.hod_id IS NULL";

    	try (Connection conn = DatabaseConnection.getConnection();
    			PreparedStatement ps = conn.prepareStatement(sql);
    			ResultSet rs = ps.executeQuery()) {

    		while (rs.next()) {
    			unassignedHODs.add(mapResultSetToTeacherAssignment(rs));
    		}

    	} catch (SQLException e) {
    		e.printStackTrace();
    	}

    	return unassignedHODs;
    }

    
    /**
     * Maps a database result set to a TeacherAssignment object
     * @param rs The result set positioned at the current row
     * @return A populated TeacherAssignment object
     * @throws SQLException If a database error occurs
     */
    private TeacherAssignment mapResultSetToTeacherAssignment(ResultSet rs) throws SQLException {
        TeacherAssignment teacherAssignment = new TeacherAssignment();
        teacherAssignment.setAssignmentId(rs.getInt("assignment_id"));
        teacherAssignment.setTeacherId(rs.getInt("teacher_id"));
        teacherAssignment.setSubjectCode(rs.getString("subject_code"));
        teacherAssignment.setClassId(rs.getInt("class_id"));
        teacherAssignment.setAcademicYear(rs.getString("academic_year")); // New field
        teacherAssignment.setStatus(rs.getString("status"));

        Timestamp t = rs.getTimestamp("created_at");
        if(t != null) {
        	teacherAssignment.setCreatedAt(t.toLocalDateTime());        	
        }
        
        t = rs.getTimestamp("updated_at");       
        if(t != null) {
        	teacherAssignment.setUpdatedAt(t.toLocalDateTime());
        }
 
        return teacherAssignment;
    }

	@Override
	public List<TeacherAssignment> findClassTeachersByDepartment(int departmentId) throws SQLException {
	    List<TeacherAssignment> teacherAssignments = new ArrayList<>();
	    
	    // This query joins teacher_assignments (ta) with classes (c)
	    // to ensure that the teacher is the designated class teacher for that class.
	    // We filter classes by department_id.
	    String sql = "SELECT ta.* FROM TeacherAssignments ta " +
	                 "JOIN classes c ON ta.class_id = c.class_id " +
	                 "  AND ta.teacher_id = c.class_teacher_id " +
	                 "WHERE c.department_id = ?";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, departmentId);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
	            }
	        }
	    } catch (SQLException e) {
	        System.out.println("Error finding class teachers by department: " + e.getMessage());
	        throw e;
	    }
	    
	    return teacherAssignments;
	}


	@Override
	public TeacherAssignment findTeacherByClass(int classId) throws SQLException {
	    String sql = "SELECT ta.* " +
	                 "FROM TeacherAssignments ta " +
	                 "JOIN classes c ON ta.class_id = c.class_id " +
	                 "WHERE c.class_id = ? AND ta.teacher_id = c.class_teacher_id";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, classId);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return mapResultSetToTeacherAssignment(rs);
	            }
	        }
	    } catch (SQLException e) {
	        System.out.println("Error finding teacher by class with classId " + classId + ": " + e.getMessage());
	        throw e;
	    }
	    
	    return null;
	}


	@Override
	public List<TeacherAssignment> findTeachersByClass(int classId) throws SQLException {
	    List<TeacherAssignment> teacherAssignments = new ArrayList<>();
	    // SQL query: select all teacher assignments for the given class_id.
	    String sql = "SELECT * FROM TeacherAssignments WHERE class_id = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, classId);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
	            }
	        }
	    } catch (SQLException e) {
	        System.out.println("Error finding teachers by class ID: " + classId + " : " + e.getMessage());
	        e.printStackTrace();
	        throw e;
	    }

	    return teacherAssignments;
	}


	@Override
	public List<TeacherAssignment> findAllTeacherByDepartment(int departmentId) throws SQLException {
	    List<TeacherAssignment> teacherAssignments = new ArrayList<>();
	    // Join teacher_assignments with classes to filter by department_id.
	    String sql = "SELECT ta.* " +
	                 "FROM TeacherAssignments ta " +
	                 "JOIN classes c ON ta.class_id = c.class_id " +
	                 "WHERE c.department_id = ?";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, departmentId);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
	            }
	        }
	    } catch (SQLException e) {
	        System.out.println("Error finding teacher assignments by department: " + e.getMessage());
	        e.printStackTrace();
	        throw e;
	    }
	    
	    return teacherAssignments;
	}

	@Override
	public List<TeacherAssignment> getAllTeachersByStatusDepartmentAndAcademicYear(String status, int departmentId, String academicYear) throws SQLException {
	    List<TeacherAssignment> teacherAssignments = new ArrayList<>();
	    String sql = "SELECT ta.* " +
	                 "FROM TeacherAssignments ta " +
	                 "JOIN Classes c ON ta.class_id = c.class_id " +
	                 "JOIN Users u ON ta.teacher_id = u.user_id " +
	                 "WHERE c.department_id = ? AND ta.academic_year = ? AND ta.status = ? " +
	                 "AND u.role = 'Teacher'";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, departmentId);
	        stmt.setString(2, academicYear);
	        stmt.setString(3, status);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                teacherAssignments.add(mapResultSetToTeacherAssignment(rs));
	            }
	        }
	    } catch (SQLException e) {
	        System.out.println("Error finding teacher assignments: " + e.getMessage());
	        e.printStackTrace();
	        throw e;
	    }

	    return teacherAssignments;
	}



}