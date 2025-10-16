package com.attendance.dao;

import java.sql.SQLException;
import java.util.List;

import com.attendance.models.TeacherAssignment;
import com.attendance.models.User;

/**
 * DAO interface for TeacherAssignment entities
 */
public interface TeacherAssignmentDao {
    
    /**
     * Find a teacher assignment by teacher ID, subject code, and class ID
     * @param teacherId The teacher ID
     * @param subjectCode The subject code
     * @param classId The class ID
     * @return The teacher assignment or null if not found
     * @throws SQLException If a database error occurs
     */
    TeacherAssignment findByTeacherSubjectAndClass(int teacherId, String subjectCode, int classId) throws SQLException;
    
    /**
     * Find all teacher assignments
     * @return List of all teacher assignments
     * @throws SQLException If a database error occurs
     */
    List<TeacherAssignment> findAll() throws SQLException;
    
    /**
     * Find teacher assignments by teacher
     * @param teacherId The teacher ID
     * @return List of teacher assignments for the specified teacher
     * @throws SQLException If a database error occurs
     */
    List<TeacherAssignment> findByTeacher(int teacherId) throws SQLException;
    
    /**
     * Find teacher assignments by teacher ID
     * @param teacherId The teacher ID
     * @return List of teacher assignments for the specified teacher
     * @throws SQLException If a database error occurs
     */
    List<TeacherAssignment> findByTeacherId(int teacherId) throws SQLException;
    
    /**
     * Find teacher assignments by subject
     * @param subjectCode The subject code
     * @return teacher assignment for the specified subject
     * @throws SQLException If a database error occurs
     */
    TeacherAssignment findBySubject(String subjectCode) throws SQLException;
    
    /**
     * Find teacher assignments by class
     * @param classId The class ID
     * @return List of teacher assignments for the specified class
     * @throws SQLException If a database error occurs
     */
    List<TeacherAssignment> findByClass(int classId) throws SQLException;
    
    /**
     * Find teacher assignments by class ID and assignment type
     * @param classId The class ID
     * @param type The assignment type
     * @return List of teacher assignments for the specified class and type
     * @throws SQLException If a database error occurs
     */
    List<TeacherAssignment> findByClassIdAndType(int classId, String type) throws SQLException;
    
    /**
     * Find teacher assignments by class and subject
     * @param classId The class ID
     * @param subjectCode The subject code
     * @return List of teacher assignments for the specified class and subject
     * @throws SQLException If a database error occurs
     */
    List<TeacherAssignment> findByClassAndSubject(int classId, String subjectCode) throws SQLException;
    
    /**
     * Save a new teacher assignment
     * @param teacherAssignment The teacher assignment to save
     * @return The saved teacher assignment
     * @throws SQLException If a database error occurs
     */
    TeacherAssignment save(TeacherAssignment teacherAssignment) throws SQLException;
    
    /**
     * Update an existing teacher assignment
     * @param teacherAssignment The teacher assignment to update
     * @return The updated teacher assignment
     * @throws SQLException If a database error occurs
     */
    TeacherAssignment update(TeacherAssignment teacherAssignment) throws SQLException;
    
    /**
     * Delete a teacher assignment
     * @param teacherId The teacher ID
     * @param subjectCode The subject code
     * @param classId The class ID
     * @return true if deleted, false otherwise
     * @throws SQLException If a database error occurs
     */ 
    boolean delete(int teacherId, String subjectCode, int classId, String academicYear) throws SQLException;
    
    /**
     * Get the class teacher for a specific class
     * @param classId The class ID
     * @return The class teacher or null if not found
     * @throws SQLException If a database error occurs
     */
    User getClassTeacher(int classId) throws SQLException;
    
    /**
     * Assign a teacher to a subject and class
     * @param assignment The teacher assignment
     * @return true if successful, false otherwise
     * @throws SQLException If a database error occurs
     */
    boolean assignTeacher(TeacherAssignment assignment) throws SQLException;
    
    /**
     * Update an existing teacher assignment
     * @param assignment The teacher assignment to update
     * @return true if successful, false otherwise
     * @throws SQLException If a database error occurs
     */
    boolean updateAssignment(TeacherAssignment assignment) throws SQLException;
    
    /**
     * Remove a teacher assignment
     * @param teacherId The teacher ID
     * @param subjectCode The subject code
     * @param classId The class ID
     * @return true if successful, false otherwise
     * @throws SQLException If a database error occurs
     */
    boolean removeAssignment(int teacherId, String subjectCode, int classId, String academicYear) throws SQLException ;
    
    /**
     * Find teacher assignments by teacher ID and assignment type
     * @param teacherId The teacher ID
     * @param type The assignment type
     * @return List of teacher assignments for the specified teacher and type
     * @throws SQLException If a database error occurs
     */
    List<TeacherAssignment> findByTeacherIdAndType(int teacherId, String type) throws SQLException;
    
    /**
     * Find teacher assignments by subject code
     * @param subjectCode The subject code
     * @return teacher assignment for the specified subject
     * @throws SQLException If a database error occurs
     */
    TeacherAssignment findBySubjectCode(String subjectCode) throws SQLException;
   
    /**
     * Find teacher assignments by status
     * @param status the TeacherAssignment status ('Active' || 'Inactive')
     * @return List of teacher assignments for the specified status
     * @throws SQLException If a database error occurs
     */
    List<TeacherAssignment> findByStatus(String status) throws SQLException;

    /**
     * Find class teachers by department
     * @param departmentId the id of department
     * @return List of teacher assignments for the specified departmentId
     * @throws SQLException If a database error occurs
     */
    List<TeacherAssignment> findClassTeachersByDepartment(int departmentId) throws SQLException;

    /**
     * Find class teacher by class
     * @param classId the id of class
     * @return teacher assignment for the specified departmentId
     * @throws SQLException If a database error occurs
     */
    TeacherAssignment findTeacherByClass(int classId) throws SQLException;
    
    /**
     * Find teachers by class
     * @param classId the id of class
     * @return List of teacher assignments for the specified class
     * @throws SQLException If a database error occurs
     */
    List<TeacherAssignment> findTeachersByClass(int classId) throws SQLException;
    
    /**
     * Find all teachers by department
     * @param departmentId the id of department
     * @return List of teacher assignments for the specified departmentId
     * @throws SQLException If a database error occurs
     */
    List<TeacherAssignment> findAllTeacherByDepartment(int departmentId) throws SQLException;

	List<TeacherAssignment> findByClassAndSubjectAndAcademicYear(int classId, String subjectCode, String academicYear)
			throws SQLException;

	/**
	 * Retrieves all teacher assignments for a given teacher ID in the current academic year.
	 *
	 * @param teacherId the teacher's user ID
	 * @return a list of TeacherAssignment objects (could be empty if none found)
	 * @throws SQLException if a database access error occurs.
	 */
	List<TeacherAssignment> findByTeacherIdAndCurrentAcademicYear(int teacherId) throws SQLException;

	/**
	 * Finds all teachers from TeacherAssignment
	 * 
	 * @return List of TeacherAssignments
	 */
	List<TeacherAssignment> findAllTeachers();

	/**
	 Finds all HODs from TeacherAssignment
	 * 
	 * @return List of TeacherAssignments
	 */
	List<TeacherAssignment> findAllHODs();

	/**
	 * find all teachers by specific status 
	 * 
	 * @param status (Active | Inactive)
	 * @return List of TeacherAssignments
	 */
	List<TeacherAssignment> findAllTeachersByStatus(String status);

	/**
	 * find all HODs by specific status 
	 * 
	 * @param status (Active | Inactive)
	 * @return List of TeacherAssignments
	 */
	List<TeacherAssignment> findAllHODsByStatus(String status);

	List<TeacherAssignment> findAllUnassignedHODs();

	/**
	 * Assigns a Teacher To a Subject
	 * 
	 * @param teacherId the Id of the Teacher (i.e. userId)
	 * @param subjectCode the Unique Subject Code
	 * @param classId the Id of the class
	 * @param academicYear current AcademicYear
	 * @return true on successful TeacherAssignmnet, false otherwise
	 */
	boolean assignTeacherToSubject(int teacherId, String subjectCode, int classId, String academicYear);

	List<TeacherAssignment> getAllTeachersByStatusDepartmentAndAcademicYear(String status, int departmentId,
			String academicYear) throws SQLException;

	boolean updateTeacherAssignmentStatus(int teacherId, String status) throws SQLException;

	List<TeacherAssignment> findDistinctByTeacher(int teacherId) throws SQLException;
    
    
}