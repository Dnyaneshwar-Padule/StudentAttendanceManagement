package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.DepartmentSubjectDao;
import com.attendance.models.Department;
import com.attendance.models.DepartmentSubject;
import com.attendance.utils.DatabaseConnection;

/**
 * Implementation of DepartmentSubjectDao interface for database operations
 */
public class DepartmentSubjectDaoImpl implements DepartmentSubjectDao {

	@Override
	public List<Department> getDepartmentsBySubjectCode(String subjectCode) {
	    List<Department> departmentList = new ArrayList<>();
	    String sql = "SELECT DISTINCT d.department_id, d.department_name " +
	                 "FROM departmentsubjects ds " +
	                 "JOIN departments d ON ds.department_id = d.department_id " +
	                 "WHERE ds.subject_code = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, subjectCode);
	        ResultSet rs = stmt.executeQuery();

	        while (rs.next()) {
	            Department department = new Department();
	            department.setDepartmentId(rs.getInt("department_id"));
	            department.setDepartmentName(rs.getString("department_name"));
	            departmentList.add(department);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return departmentList;
	}


	
	@Override
	public boolean updateDepartmentSubject(String subjectCode, int newDepartmentId, String newSemester) {
	    String deleteSQL = "DELETE FROM departmentsubjects WHERE subject_code = ?";
	    String insertSQL = "INSERT INTO departmentsubjects (department_id, subject_code, semester) VALUES (?, ?, ?)";

	    try (Connection conn = DatabaseConnection.getConnection()) {
	        conn.setAutoCommit(false); // Start transaction

	        // Step 1: Delete old mapping(s)
	        try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSQL)) {
	            deleteStmt.setString(1, subjectCode);
	            deleteStmt.executeUpdate();
	        }

	        // Step 2: Insert updated mapping
	        try (PreparedStatement insertStmt = conn.prepareStatement(insertSQL)) {
	            insertStmt.setInt(1, newDepartmentId);
	            insertStmt.setString(2, subjectCode);
	            insertStmt.setString(3, newSemester);
	            insertStmt.executeUpdate();
	        }

	        conn.commit();
	        return true;

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return false;
	}


	
	@Override
	public int getDepartmentIdBySubjectCode(String subjectCode) {
	    int departmentId = -1;  // Default value in case no match is found

	    String sql = "SELECT department_id FROM departmentsubjects WHERE subject_code = ? LIMIT 1";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, subjectCode);
	        ResultSet rs = stmt.executeQuery();

	        if (rs.next()) {
	            departmentId = rs.getInt("department_id");
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return departmentId;
	}

	
	@Override
	public String getSemesterBySubjectCode(String subjectCode) {
	    String semester = null;

	    String sql = "SELECT semester FROM departmentsubjects WHERE subject_code = ? LIMIT 1";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, subjectCode);
	        ResultSet rs = stmt.executeQuery();

	        if (rs.next()) {
	            semester = rs.getString("semester");
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return semester;
	}

	
    @Override
    public DepartmentSubject findByDepartmentAndSubject(int departmentId, String subjectCode) throws SQLException {
        // SQL query to find the mapping by department and subject code
        String sql = "SELECT * FROM DepartmentSubjects WHERE department_id = ? AND subject_code = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Bind parameters for department_id and subject_code
            stmt.setInt(1, departmentId);
            stmt.setString(2, subjectCode);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Map the result set to a DepartmentSubject object using the helper method
                    return mapResultSetToDepartmentSubject(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding department subject by department and subject: " + e.getMessage());
            throw e;
        }
        
        // Return null if no record is found
        return null;
    }


    @Override
    public List<DepartmentSubject> findAll() throws SQLException {
        List<DepartmentSubject> departmentSubjects = new ArrayList<>();
        // SQL query to retrieve all records from the DepartmentSubjects table
        String sql = "SELECT * FROM DepartmentSubjects";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            // Iterate through the result set and map each row to a DepartmentSubject object
            while (rs.next()) {
                departmentSubjects.add(mapResultSetToDepartmentSubject(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error finding all department subjects: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return departmentSubjects;
    }


    @Override
    public List<DepartmentSubject> findByDepartment(int departmentId) throws SQLException {
        List<DepartmentSubject> departmentSubjects = new ArrayList<>();
        // SQL query to retrieve all DepartmentSubjects for a given department_id.
        String sql = "SELECT * FROM DepartmentSubjects WHERE department_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            // Bind the departmentId parameter.
            stmt.setInt(1, departmentId);
            
            // Execute the query and process the ResultSet.
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    departmentSubjects.add(mapResultSetToDepartmentSubject(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding department subjects by department ID: " 
                               + departmentId + " : " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return departmentSubjects;
    }


    @Override
    public List<DepartmentSubject> findBySubjectCode(String subjectCode) throws SQLException {
        List<DepartmentSubject> departmentSubjects = new ArrayList<>();
        // SQL query to retrieve all records from DepartmentSubjects with the given subject_code.
        String sql = "SELECT * FROM DepartmentSubjects WHERE subject_code = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Set the subject_code parameter
            stmt.setString(1, subjectCode);
            
            // Execute query and process the result set
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // Map each row to a DepartmentSubject object and add it to the list
                    departmentSubjects.add(mapResultSetToDepartmentSubject(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding department subjects by subject code: " + subjectCode + " : " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return departmentSubjects;
    }


    @Override
    public List<DepartmentSubject> findBySemester(String semester) throws SQLException {
        List<DepartmentSubject> departmentSubjects = new ArrayList<>();
        // SQL query to retrieve all DepartmentSubjects with the given semester value.
        String sql = "SELECT * FROM DepartmentSubjects WHERE semester = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
             // Set the semester parameter in the prepared statement.
             stmt.setString(1, semester);
             
             // Execute the query and process the ResultSet.
             try (ResultSet rs = stmt.executeQuery()) {
                 while (rs.next()) {
                     departmentSubjects.add(mapResultSetToDepartmentSubject(rs));
                 }
             }
        } catch (SQLException e) {
             System.out.println("Error finding department subjects by semester: " + semester + " : " + e.getMessage());
             e.printStackTrace();
             throw e;
        }
        
        return departmentSubjects;
    }


    @Override
    public List<DepartmentSubject> findByDepartmentAndSemester(int departmentId, String semester) throws SQLException {
        List<DepartmentSubject> departmentSubjects = new ArrayList<>();
        String sql = "SELECT * FROM DepartmentSubjects WHERE department_id = ? AND semester = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Bind parameters
            stmt.setInt(1, departmentId);
            stmt.setString(2, semester);
            
            // Execute the query and process the results
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    departmentSubjects.add(mapResultSetToDepartmentSubject(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding department subjects by department and semester: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return departmentSubjects;
    }


    @Override
    public DepartmentSubject save(DepartmentSubject departmentSubject) throws SQLException {
        // Updated SQL: Removed year_of_study column as per new schema.
        String sql = "INSERT INTO DepartmentSubjects (department_id, subject_code, semester) " +
                     "VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             // Use RETURN_GENERATED_KEYS to get the auto-generated primary key.
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            // Set the parameters from the departmentSubject object.
            stmt.setInt(1, departmentSubject.getDepartmentId());
            stmt.setString(2, departmentSubject.getSubjectCode());
            stmt.setString(3, departmentSubject.getSemester());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                // Retrieve the generated key (department_subject_id)
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        departmentSubject.setId(generatedKeys.getInt(1));
                    }
                }
                return departmentSubject;
            }
        } catch (SQLException e) {
            System.out.println("Error saving department subject: " + departmentSubject + " : " + e.getMessage());
            throw e;
        }
        
        return null;
    }


    @Override
    public DepartmentSubject update(DepartmentSubject departmentSubject) throws SQLException {
        // Updated SQL: Removed year_of_study and added updated_at update.
        String sql = "UPDATE DepartmentSubjects SET semester = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE department_id = ? AND subject_code = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Bind parameters for semester, department_id, and subject_code.
            stmt.setString(1, departmentSubject.getSemester());
            stmt.setInt(2, departmentSubject.getDepartmentId());
            stmt.setString(3, departmentSubject.getSubjectCode());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                return departmentSubject;
            }
        } catch (SQLException e) {
            System.out.println("Error updating department subject: " + departmentSubject + " : " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return null;
    }


    @Override
    public boolean delete(int departmentId, String subjectCode) throws SQLException {
        String sql = "DELETE FROM DepartmentSubjects WHERE department_id = ? AND subject_code = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, departmentId);
            stmt.setString(2, subjectCode);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting department subject: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Maps a ResultSet row to a DepartmentSubject object based on the final schema.
     * 
     * @param rs The ResultSet positioned at the current row.
     * @return A populated DepartmentSubject object.
     * @throws SQLException If a database access error occurs.
     */
    private DepartmentSubject mapResultSetToDepartmentSubject(ResultSet rs) throws SQLException {
        DepartmentSubject departmentSubject = new DepartmentSubject();
        
        // Set the primary key from the department_subject_id column
        departmentSubject.setId(rs.getInt("department_subject_id"));
        
        // Set the department ID and subject code
        departmentSubject.setDepartmentId(rs.getInt("department_id"));
        departmentSubject.setSubjectCode(rs.getString("subject_code"));
        
        // Set the semester (e.g., "FY", "SY", "TY")
        departmentSubject.setSemester(rs.getString("semester"));
        
        // Optionally, map timestamps if needed
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            departmentSubject.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            departmentSubject.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return departmentSubject;
    }

}