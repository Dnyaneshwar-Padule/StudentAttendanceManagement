package com.attendance.dao;

import java.util.List;

import com.attendance.models.Student;

public interface StudentDao {

	/**
	 * Fetch a student by user ID
	 * @param userId, id from the users table
	 * @return Student Object
	 */
	Student getStudentById(int userId);

	/**
	 * Search students by name or enrollment ID
	 * @param Query, search query
	 * @return List<Student> List of student objects
	 */
	List<Student> searchStudents(String query);

	/**
	 * List all students with optional filters
	 * @param academicYear
	 * @param classId, Id of a class
	 * @return List<Students>, list of student Objects
	 */
	List<Student> getAllStudents(String academicYear, Integer classId);

	Student getStudentByEnrollmentId(String enrollmentId);

	List<Student> searchStudentsInDepartmentAndAcademicYear(String query, int departmentId, String academicYear);

	List<Student> searchStudentsInClassAndAcademicYear(String query, int classId, String academicYear);

	List<Student> getStudentsInClassAndAcademicYear(int classId, String academicYear);

	List<Student> getStudentsInDepartmentAndAcademicYear(int departmentId, String academicYear);

}
