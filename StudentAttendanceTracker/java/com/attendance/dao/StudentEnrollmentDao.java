package com.attendance.dao;

import java.sql.SQLException;
import java.util.List;

import com.attendance.models.StudentEnrollment;
import com.attendance.models.User;

/**
 * DAO interface for StudentEnrollment entities
 */
public interface StudentEnrollmentDao extends BaseDao<StudentEnrollment, String> {
    
    /**
     * Find enrollments by student
     * @param studentId The student ID
     * @return List of enrollments for the specified student
     * @throws SQLException If a database error occurs
     */
    StudentEnrollment findByStudent(int studentId) throws SQLException;
    
    /**
     * Find enrollments by class
     * @param classId The class ID
     * @return List of enrollments for the specified class
     * @throws SQLException If a database error occurs
     */
    List<StudentEnrollment> findByClass(int classId) throws SQLException;
    
    /**
     * Find enrollments by academic year
     * @param academicYear The academic year
     * @return List of enrollments for the specified academic year
     * @throws SQLException If a database error occurs
     */
    List<StudentEnrollment> findByAcademicYear(String academicYear) throws SQLException;
    
    /**
     * Find enrollment by student, class, and academic year
     * @param studentId The student ID
     * @param classId The class ID
     * @param academicYear The academic year
     * @return The enrollment or null if not found
     * @throws SQLException If a database error occurs
     */
    StudentEnrollment findByStudentClassAndYear(int studentId, int classId, String academicYear) throws SQLException;
    
    /**
     * Find current enrollment for a student (latest academic year)
     * @param studentId The student ID
     * @return The current enrollment or null if not found
     * @throws SQLException If a database error occurs
     */
    StudentEnrollment findCurrentEnrollment(int studentId) throws SQLException;
    
    /**
     * Find all students enrolled in a specific class for a given academic year
     * @param classId The class ID
     * @param academicYear The academic year
     * @return List of User objects representing the students enrolled in the class
     * @throws SQLException If a database error occurs
     */
    List<User> findStudentsByClass(int classId, String academicYear) throws SQLException;
    
    /**
     * Find enrollments by student ID
     * @param studentId The student ID
     * @return List of enrollments for the specified student
     * @throws SQLException If a database error occurs
     */
    List<StudentEnrollment> findByStudentId(int studentId) throws SQLException;

    /**
     * Get enrollment by enrollment ID
     * @param id The enrollment ID
     * @return Enrollment for the specified student
     * @throws SQLException If a database error occurs
     */
    StudentEnrollment getByEnrollmentNumber(String id) throws SQLException;

	StudentEnrollment getByStudentEnrollmentNumber(Integer studentId) throws SQLException;

	/**
	 *  gives all StudentEnrollments by status
	 * @param status (Active | Inactive | Completed | Dropped)
	 * @return List of StudentEnrollments
	 * @throws SQLException
	 */
	List<StudentEnrollment> getAllByStatus(String status) throws SQLException;

	List<String> getAllAcademicYears();

	StudentEnrollment getStudentEnrollmentByClassIdRollNumberAndAcademicYear(int classId, int rollNumber,
			String academicYear);

	List<StudentEnrollment> getAllStudentsByStatusDepartmentAndAcademicYear(String status, int departmentId,
			String academicYear) throws SQLException;

	List<StudentEnrollment> findActiveStudentsEnrollmentsByAcademicYear(String academicYear) throws SQLException;

	
}