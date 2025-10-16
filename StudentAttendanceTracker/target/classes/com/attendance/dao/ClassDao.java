package com.attendance.dao;

import java.sql.SQLException;
import java.util.List;

import com.attendance.models.ClassEntity;

/**
 * Data Access Object interface for Class entity
 */
public interface ClassDao {
    
    /**
     * Create a new class in the database
     * 
     * @param classObj The class to create
     * @return The ID of the created class
     */
    int createClass(ClassEntity classObj);
    
    /**
     * Get a class by ID
     * 
     * @param classId The ID of the class
     * @return The class, or null if not found
     */
    ClassEntity getClassById(int classId);
    
    /**
     * Get classes by department ID
     * 
     * @param departmentId The ID of the department
     * @return List of classes in the specified department
     */
    List<ClassEntity> getClassesByDepartmentId(int departmentId);
    
    /**
     * Alias for getClassesByDepartmentId() to maintain compatibility with existing code
     * 
     * @param departmentId The ID of the department
     * @return List of classes in the specified department
     */
    List<ClassEntity> getClassesByDepartment(int departmentId);
    
    /**
     * Get classes by class teacher ID
     * 
     * @param classTeacherId The ID of the class teacher
     * @return List of classes taught by the specified teacher
     */
    List<ClassEntity> getClassesByClassTeacherId(int classTeacherId);
    
    /**
     * Get classes by academic year
     * 
     * @param academicYear The academic year (e.g., "2023-24")
     * @return List of classes for the specified academic year
     */
    List<ClassEntity> getClassesByAcademicYear(String academicYear);
    
    /**
     * Get classes by year
     * 
     * @param year The year (e.g., "FY", "SY", "TY")
     * @return List of classes for the specified year
     */
    List<ClassEntity> getClassesByYear(String year);
    
    /**
     * Get classes by semester
     * 
     * @param semester The semester (1-6)
     * @return List of classes for the specified semester
     */
    List<ClassEntity> getClassesBySemester(int semester);
    
    /**
     * Update an existing class
     * 
     * @param classObj The class with updated information
     * @return true if successful, false otherwise
     */
    boolean updateClass(ClassEntity classObj);
    
    /**
     * Delete a class by ID
     * 
     * @param classId The ID of the class to delete
     * @return true if successful, false otherwise
     */
    boolean deleteClass(int classId);
    
    /**
     * Get all classes
     * 
     * @return List of all classes
     */
    List<ClassEntity> getAllClasses();
    
    /**
     * Get classes by department ID and academic year
     * 
     * @param departmentId The ID of the department
     * @param academicYear The academic year (e.g., "2023-24")
     * @return List of classes in the specified department for the specified academic year
     */
    List<ClassEntity> getClassesByDepartmentIdAndAcademicYear(int departmentId, String academicYear);

    /**
     * gets Department Id of a class
     * @param classId
     * @return department Id
     * @throws SQLException
     */
	int getDepartmentId(int classId) throws SQLException;

	/**
	 * Gives class by Subject ID
	 * 
	 * @param subjectID
	 * @return List of ClassEntity
	 * @throws SQLException
	 */
	List<ClassEntity> getClassBySubjectID(String subjectID) throws SQLException;

	/**
	 * Gives ClassEntity by SubjectId and DepartmentId
	 * 
	 * @param subjectId
	 * @param departmentId
	 * @return Integer 
	 * @throws SQLException
	 */
	Integer getClassIdBySubjectAndDepartment(String subjectCode, String departmentId) throws SQLException;

	
	/**
	 * Checks if a teacher is assigned as a class teacher to any class
	 * @param teacherId, the id of the teacher (user_id)
	 * @return true if the teacher is assigned to a class, false otherwise
	 */
	boolean isClassTeacher(int teacherId);

	/**
	 * Assigns a teacher to a class as a class teacher of that class
	 * @param classId, the id of the class to assign the teacher
	 * @param teacherId, the id of the teacher (user_id)
	 * @return true on success, false otherwise
	 */
	boolean assignClassTeacher(int classId, int teacherId);
}