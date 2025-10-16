package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.DepartmentDao;
import com.attendance.models.Department;
import com.attendance.utils.DatabaseConnection;

/**
 * Implementation of DepartmentDAO interface
 */
public class DepartmentDaoImpl implements DepartmentDao {
    
	@Override
	public int getCntOfDepartmentsWithHODAssigned() {
	    int count = 0;
	    String query = "SELECT COUNT(*) FROM departments WHERE hod_id IS NOT NULL AND hod_id <> 0";
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query);
	         ResultSet rs = stmt.executeQuery()) {
	        if (rs.next()) {
	            count = rs.getInt(1);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace(); // Replace with proper logging in production
	    }
	    return count;
	}

	
	/**
	 * Retrieves the HOD (Head of Department) ID for the specified department.
	 * If no HOD is set (i.e. hod_id is NULL), the method returns 0.
	 *
	 * @param departmentId The ID of the department.
	 * @return The HOD's user ID if set, or 0 if not.
	 * @throws SQLException If a database error occurs.
	 */
	@Override
	public int getHODIdByDepartment(int departmentId) throws SQLException {
	    String sql = "SELECT hod_id FROM Departments WHERE department_id = ?";
	    int hodId = 0; // Default value if no HOD is assigned

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	         
	        stmt.setInt(1, departmentId);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                // Use getInt; if the column is SQL NULL, getInt returns 0 and rs.wasNull() returns true.
	                hodId = rs.getInt("hod_id");
	            }
	        }
	    }
	    
	    return hodId;
	}

	
    /**
     * Create a new department in the database
     */
    @Override
    public int createDepartment(Department department) {
        // Use the correct table name and column name based on your final schema.
        String sql = "INSERT INTO Departments (department_name) VALUES (?)";
        String sqlForClasses = "INSERT INTO Classes(class_name, department_id) VALUES(?, ?)";
        
        String ClassFY = "FY - " + department.getDepartmentName();
        String ClassSY = "SY - " + department.getDepartmentName();
        String ClassTY = "TY - " + department.getDepartmentName();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int departmentId = 0;
            // Use getDepartmentName() to retrieve the department name from your model.
            pstmt.setString(1, department.getDepartmentName());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating department failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                	departmentId =  generatedKeys.getInt(1);
                	
                	try(PreparedStatement ps = conn.prepareStatement(sqlForClasses)){
                		ps.setString(1, ClassFY);
                		ps.setInt(2, departmentId);
                		ps.executeUpdate();

                		ps.setString(1, ClassSY);
                		ps.setInt(2, departmentId);
                		ps.executeUpdate();
                		
                		ps.setString(1, ClassTY);
                		ps.setInt(2, departmentId);
                		ps.executeUpdate();
                		
                		return departmentId;
                	}
                	
                } else {
                    throw new SQLException("Creating department failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error creating department: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    
    /**
     * Get a department by ID
     */
    @Override
    public Department getDepartmentById(int departmentId) {
        String sql = "SELECT * FROM Departments WHERE department_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, departmentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDepartment(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving department by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Get a department by name
     */
    @Override
    public Department getDepartmentByName(String name) {
        String sql = "SELECT * FROM Departments WHERE department_name = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // Set the parameter before executing the query
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Department department = new Department();
                    department.setDepartmentId(rs.getInt("department_id"));
                    department.setDepartmentName(rs.getString("department_name"));
                    
                    // Retrieve and set the HOD id; handle null if necessary
                    int hodId = rs.getInt("hod_id");
                    if (rs.wasNull()) {
                        department.setHodId(null);
                    } else {
                        department.setHodId(hodId);
                    }
                    
                    return department;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving department by name: " + name + " : " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }


    
    /**
     * Update an existing department
     */
    @Override
    public boolean updateDepartment(Department department) {
        String sql = "UPDATE Departments SET department_name = ? WHERE department_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
             pstmt.setString(1, department.getDepartmentName());
             pstmt.setInt(2, department.getDepartmentId());
             
             int affectedRows = pstmt.executeUpdate();
             return affectedRows > 0;
        } catch (SQLException e) {
             System.out.println("Error updating department: " + department.getDepartmentId() + " : " + e.getMessage());
             e.printStackTrace();
             return false;
        }
    }

    
    /**
     * Delete a department by ID
     */
    @Override
    public boolean deleteDepartment(int departmentId) {
    	String sqlForClassesDeletion = "DELETE FROM classes WHERE department_id = ?";
        String sql = "DELETE FROM Departments WHERE department_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlForClassesDeletion)) {
            
            pstmt.setInt(1, departmentId);
            pstmt.executeUpdate();            
            try(PreparedStatement ps = conn.prepareStatement(sql)){
            	ps.setInt(1, departmentId);
            	int affectedRows = ps.executeUpdate();
            	return affectedRows > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error deleting department: " + departmentId + " : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    
 // Assign an HOD to a Department
    @Override
    public void assignHOD(int departmentId, int hodId) throws SQLException {
        String sql = "UPDATE departments SET hod_id = ? WHERE department_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, hodId);
            stmt.setInt(2, departmentId);
            stmt.executeUpdate();
        }
    }

    @Override
    // Remove HOD from a Department
    public void removeHOD(int departmentId) throws SQLException {
        String sql = "UPDATE departments SET hod_id = NULL WHERE department_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, departmentId);
            stmt.executeUpdate();
        }
    }

    
    /**
     * Get all departments
     */
    @Override
    public List<Department> getAllDepartments() throws SQLException {
        List<Department> departments = new ArrayList<>();
        String sql = "SELECT * FROM Departments ORDER BY department_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Department department = new Department();
                department.setDepartmentId(rs.getInt("department_id"));
                department.setDepartmentName(rs.getString("department_name"));
                
                // Retrieve hod_id; check if it's null
                int hodId = rs.getInt("hod_id");
                if (rs.wasNull()) {
                    department.setHodId(null);
                } else {
                    department.setHodId(hodId);
                }
                
                departments.add(department);
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving all departments: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        return departments;
    }

    
    /**
     * Get departments by HOD ID
     * Note: In the new schema, we need to join with Users table to find HOD-department associations
     */
    @Override
    public Department getDepartmentsByHodId(int hodId) {
        // Use the final table name "Departments" and filter by hod_id directly.
        String sql = "SELECT * FROM Departments WHERE hod_id = ? ORDER BY department_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, hodId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Department department = new Department();
                    department.setDepartmentId(rs.getInt("department_id"));
                    department.setDepartmentName(rs.getString("department_name"));
                    
                    // Retrieve and set hod_id, if needed.
                    int retrievedHodId = rs.getInt("hod_id");
                    if (rs.wasNull()) {
                        department.setHodId(null);
                    } else {
                        department.setHodId(retrievedHodId);
                    }
                    
                    return department;
                }
                
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving departments by HOD ID: " + hodId + " : " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    
    /**
     * Maps a ResultSet row to a Department object.
     * @param rs The ResultSet from a query.
     * @return A Department object.
     * @throws SQLException if a database access error occurs.
     */
    private Department mapResultSetToDepartment(ResultSet rs) throws SQLException {
        Department dept = new Department();
        
        // Set the department ID and name.
        dept.setDepartmentId(rs.getInt("department_id"));
        dept.setDepartmentName(rs.getString("department_name"));
        
        
        // Retrieve and set hod_id, handling possible null.
        int hodId = rs.getInt("hod_id");
        if (rs.wasNull()) {
            dept.setHodId(0);
        } else {
            dept.setHodId(hodId);
        }
        
        // Optionally, map timestamps if needed.
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (createdAt != null) {
            dept.setCreatedAt(createdAt.toLocalDateTime());
        }
        if (updatedAt != null) {
            dept.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return dept;
    }

}