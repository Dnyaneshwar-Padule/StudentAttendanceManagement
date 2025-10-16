package com.attendance.dao;

import java.sql.SQLException;
import java.util.List;

import com.attendance.models.Department;

/**
 * Data Access Object interface for Department entity
 */
public interface DepartmentDao {
    
    /**
     * Create a new department in the database
     * 
     * @param department The department to create
     * @return The ID of the created department
     */
    int createDepartment(Department department);
    
    /**
     * Get a department by ID
     * 
     * @param departmentId The ID of the department
     * @return The department, or null if not found
     */
    Department getDepartmentById(int departmentId);
    
    /**
     * Get a department by name
     * 
     * @param name The name of the department
     * @return The department, or null if not found
     */
    Department getDepartmentByName(String name);
    
    /**
     * Update an existing department
     * 
     * @param department The department with updated information
     * @return true if successful, false otherwise
     */
    boolean updateDepartment(Department department);
    
    /**
     * Delete a department by ID
     * 
     * @param departmentId The ID of the department to delete
     * @return true if successful, false otherwise
     */
    boolean deleteDepartment(int departmentId);
    
    /**
     * Get all departments
     * 
     * @return List of all departments
     * @throws SQLException 
     */
    List<Department> getAllDepartments() throws SQLException;
    
    /**
     * Get departments by HOD ID
     * 
     * @param hodId The ID of the Head of Department
     * @return List of departments headed by the specified HOD
     */
    Department getDepartmentsByHodId(int hodId);

	/**
	 * Retrieves the HOD (Head of Department) ID for the specified department.
	 * If no HOD is set (i.e. hod_id is NULL), the method returns 0.
	 *
	 * @param departmentId The ID of the department.
	 * @return The HOD's user ID if set, or 0 if not.
	 * @throws SQLException If a database error occurs.
	 */
	int getHODIdByDepartment(int departmentId) throws SQLException;

	/**
	 * assigns a HOD to a  department
	 * 
	 * @param departmentId the id of the department
	 * @param hodId , the Id of the HOD
	 * @throws SQLException
	 */
	void assignHOD(int departmentId, int hodId) throws SQLException;

	/**
	 * Removes HOD assignment for a Department 
	 * 
	 * @param departmentId the id of the department
	 * @throws SQLException
	 */
	void removeHOD(int departmentId) throws SQLException;

	int getCntOfDepartmentsWithHODAssigned();
}