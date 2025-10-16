package com.attendance.dao;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.attendance.models.Attendance;

/**
 * Advanced DAO interface for Attendance entities.
 * 
 * This interface extends BaseDao and provides comprehensive attendance analytics,
 * reporting, and filtering capabilities. It uses java.sql.Date for date parameters
 * and explicitly throws SQLException for error handling.
 * 
 * IMPORTANT: As part of the DAO standardization process, this is now the primary interface
 * for attendance operations. AttendanceDAO (uppercase) is being maintained for backward 
 * compatibility but will eventually be phased out. All new code should use this interface.
 * 
 * Most controllers in the application already use this interface. In the implementation
 * classes, AttendanceDAO methods delegate to the corresponding methods in this interface.
 */
public interface AttendanceDao extends BaseDao<Attendance, Integer> {
    
    /**
     * Find attendance records by student
     * @param studentId The student ID
     * @return List of attendance records for the specified student
     * @throws SQLException If a database error occurs
     */
    List<Attendance> findByStudent(int studentId) throws SQLException;
    
    /**
     * Find attendance records by student with filters for academic year, semester, and month
     * @param studentId The student ID
     * @param academicYear The academic year
     * @param semester The semester
     * @param month The month (can be null for all months)
     * @return List of attendance records for the specified student with filters
     * @throws SQLException If a database error occurs
     */
    List<Attendance> findByStudent(int studentId, String academicYear, String semester, String month) throws SQLException;
    
    /**
     * Find attendance records by date
     * @param date The attendance date
     * @return List of attendance records for the specified date
     * @throws SQLException If a database error occurs
     */
    List<Attendance> findByDate(Date date) throws SQLException;
    
    /**
     * Find attendance records by student and subject
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @return List of attendance records for the specified student and subject
     * @throws SQLException If a database error occurs
     */
    List<Attendance> findByStudentAndSubject(int studentId, String subjectCode) throws SQLException;
    
    /**
     * Find attendance records by student and subject with filters for academic year, semester, and month
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @param academicYear The academic year
     * @param semester The semester
     * @param month The month (can be null for all months)
     * @return List of attendance records for the specified student and subject with filters
     * @throws SQLException If a database error occurs
     */
    List<Attendance> findByStudentAndSubject(int studentId, String subjectCode, String academicYear, String semester, String month) throws SQLException;
    
    /**
     * Find attendance records by student, subject, and semester
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @param semester The semester
     * @return List of attendance records
     * @throws SQLException If a database error occurs
     */
    List<Attendance> findByStudentSubjectAndSemester(int studentId, String subjectCode, String semester) throws SQLException;
    
    /**
     * Find attendance records by student, subject, semester, and academic year
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @param semester The semester
     * @param academicYear The academic year
     * @return List of attendance records
     * @throws SQLException If a database error occurs
     */
    List<Attendance> findByStudentSubjectSemesterAndYear(int studentId, String subjectCode, 
                                                         String semester, String academicYear) throws SQLException;
    
    /**
     * Find attendance records by subject, date, and semester
     * @param subjectCode The subject code
     * @param date The attendance date
     * @param semester The semester
     * @return List of attendance records
     * @throws SQLException If a database error occurs
     */
    List<Attendance> findBySubjectDateAndSemester(String subjectCode, Date date, String semester) throws SQLException;

    /**
     * Find attendance records by class, subject, and date
     * @param classId The class ID
     * @param subjectCode The subject code
     * @param date The attendance date
     * @return List of attendance records
     * @throws SQLException If a database error occurs
     */
    List<Attendance> findByClassAndSubjectAndDate(int classId, String subjectCode, Date date) throws SQLException;
    
    /**
     * Find recent attendance records for a student
     * @param studentId The student ID
     * @param limit Maximum number of records to return
     * @return List of recent attendance records for the student
     * @throws SQLException If a database error occurs
     */
    List<Attendance> findRecentByStudent(int studentId, int limit) throws SQLException;
    
    /**
     * Get weekly attendance summary for a teacher's classes
     * @param teacherId The teacher ID
     * @return Map summarizing weekly attendance
     * @throws SQLException If a database error occurs
     */
    Map<String, Object> getWeeklyAttendanceSummary(int teacherId) throws SQLException;
    
    /**
     * Find attendance records by class and date
     * @param classId The class ID
     * @param date The attendance date
     * @return List of attendance records for the specified class and date
     * @throws SQLException If a database error occurs
     */
    List<Attendance> findByClassAndDate(int classId, Date date) throws SQLException;
    
    /**
     * Calculate attendance percentage for a student in a subject
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @param semester The semester
     * @param academicYear The academic year
     * @return Attendance percentage (0-100)
     * @throws SQLException If a database error occurs
     */
    double calculateAttendancePercentage(int studentId, String subjectCode, String semester, String academicYear) throws SQLException;


    /**
     * Calculate attendance percentage for a class
     * @param classId The class ID
     * @param academicYear The academic year
     * @param semester The semester
     * @param month The month (null for all months)
     * @return Attendance percentage (0-100)
     * @throws SQLException If a database error occurs
     */
    double calculateClassAttendancePercentage(int classId, String academicYear, String semester, String month) throws SQLException;

    /**
     * Calculate subject attendance percentage for a specific class
     * @param classId The class ID
     * @param subjectCode The subject code
     * @param academicYear The academic year
     * @param semester The semester
     * @return Attendance percentage (0-100)
     * @throws SQLException If a database error occurs
     */
    double calculateSubjectClassAttendancePercentage(int classId, String subjectCode, String academicYear, String semester) throws SQLException;

    /**
     * Calculate attendance percentage for a department
     * @param departmentId The department ID
     * @param academicYear The academic year
     * @param semester The semester
     * @param month The month (null for all months)
     * @return Attendance percentage (0-100)
     * @throws SQLException If a database error occurs
     */
    double calculateDepartmentAttendancePercentage(int departmentId, String academicYear, String semester, String month) throws SQLException;

    /**
     * Get monthly attendance trend for the institution
     * @param academicYear The academic year
     * @return Map of month to attendance percentage
     * @throws SQLException If a database error occurs
     */
    Map<String, Double> getMonthlyAttendanceTrend(String academicYear) throws SQLException;

    /**
     * Get semester attendance trend for the institution
     * @param academicYear The academic year
     * @return Map of semester to attendance percentage
     * @throws SQLException If a database error occurs
     */
    Map<String, Double> getSemesterAttendanceTrend(String academicYear) throws SQLException;

    /**
     * Get monthly attendance trend for a department
     * @param departmentId The department ID
     * @param academicYear The academic year
     * @return Map of month to attendance percentage
     * @throws SQLException If a database error occurs
     */
    Map<String, Double> getMonthlyDepartmentAttendanceTrend(int departmentId, String academicYear) throws SQLException;

    /**
     * Get semester attendance trend for a department
     * @param departmentId The department ID
     * @param academicYear The academic year
     * @return Map of semester to attendance percentage
     * @throws SQLException If a database error occurs
     */
    Map<String, Double> getSemesterDepartmentAttendanceTrend(int departmentId, String academicYear) throws SQLException;
    
    /**
     * Calculate overall attendance percentage for the entire institution
     * @param academicYear The academic year
     * @param semester The semester
     * @param month The month (null for all months)
     * @return Attendance percentage (0-100)
     * @throws SQLException If a database error occurs
     */
    double calculateInstitutionAttendancePercentage(String academicYear, String semester, String month) throws SQLException;
    
    /**
     * Get attendance records marked by a specific teacher
     * @param teacherId The teacher ID
     * @param academicYear The academic year
     * @param semester The semester
     * @param month The month (null for all months)
     * @return Map summarizing attendance marked by the teacher
     * @throws SQLException If a database error occurs
     */
    Map<String, Integer> getTeacherMarkedAttendanceSummary(int teacherId, String academicYear, String semester, String month) throws SQLException;
    
    /**
     * Get attendance summary for a student across all subjects
     * @param studentId The student ID
     * @param semester The semester
     * @param academicYear The academic year
     * @return Map of subject code to attendance percentage
     * @throws SQLException If a database error occurs
     */
    Map<String, Double> getAttendanceSummary(int studentId, String semester, String academicYear) throws SQLException;
    
   
    /**
     * Get attendance percentage for a student (alias for calculateAttendancePercentage)
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @param semester The semester
     * @param academicYear The academic year
     * @return Attendance percentage (0-100)
     * @throws SQLException If a database error occurs
     */
    default double getAttendancePercentage(int studentId, String subjectCode, String semester, String academicYear) throws SQLException {
        return calculateAttendancePercentage(studentId, subjectCode, semester, academicYear);
    }
    
    /**
     * Get attendance by student ID (alias for findByStudent)
     * @param studentId The student ID
     * @return List of attendance records for the specified student
     * @throws SQLException If a database error occurs
     */
    default List<Attendance> getByStudent(int studentId) throws SQLException {
        return findByStudent(studentId);
    }
    
    /**
     * Get attendance by subject code (alias for findBySubject)
     * @param subjectCode The subject code
     * @param departmentId The ID of the Department
     * @return List of attendance records for the specified subject
     * @throws SQLException If a database error occurs
     */
    default List<Attendance> getBySubjectAndDepartmentId(String subjectCode, int departmentId) throws SQLException {
        return findBySubjectAndDepartmentId(subjectCode,departmentId);
    }
    
    /**
     * Get all attendance records (alias for findAll)
     * @return List of all attendance records
     * @throws SQLException If a database error occurs
     */
    List<Attendance> getAll() throws SQLException;
    
    /**
     * Get attendance by student, semester, and academic year
     * @param studentId The student ID
     * @param semester The semester
     * @param academicYear The academic year
     * @return List of attendance records
     * @throws SQLException If a database error occurs
     */
    default List<Attendance> getByStudentSemesterAndYear(int studentId, String semester, String academicYear) throws SQLException {
        return findByStudent(studentId, academicYear, semester, null); // null for month to get all months
    }
    
    /**
     * Get attendance by student, subject, and semester (alias for findByStudentSubjectAndSemester)
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @param semester The semester
     * @return List of attendance records
     * @throws SQLException If a database error occurs
     */
    default List<Attendance> getByStudentSubjectAndSemester(int studentId, String subjectCode, String semester) throws SQLException {
        return findByStudentSubjectAndSemester(studentId, subjectCode, semester);
    }
    
    /**
     * Get attendance by date (alias for findByDate)
     * @param date The attendance date
     * @return List of attendance records for the specified date
     * @throws SQLException If a database error occurs
     */
    default List<Attendance> getByDate(Date date) throws SQLException {
        return findByDate(date);
    }
    
    /**
     * Get attendance by ID (alias for findById)
     * @param id The attendance ID
     * @return The attendance record with the specified ID
     * @throws SQLException If a database error occurs
     */
    Attendance getById(int id) throws SQLException;
    
    /**
     * Mark attendance for multiple students at once
     * @param studentIds List of student IDs
     * @param status Attendance status (Present/Absent/On Leave)
     * @param date Attendance date
     * @param subjectCode Subject code
     * @param semester Semester
     * @param academicYear Academic year
     * @param markedBy ID of the user marking attendance
     * @param departmentId the Id of the department
     * @return Number of attendance records marked
     * @throws SQLException If a database error occurs
     */
    default int markAttendanceBulk(List<Integer> studentIds, String status, Date date, 
                                 String subjectCode, String semester, String academicYear, 
                                 String markedBy, int departmentId) throws SQLException {
        Map<Integer, String> studentAttendance = new HashMap<>();
        for (Integer studentId : studentIds) {
            studentAttendance.put(studentId, status);
        }
        
        return markAttendance(subjectCode, date, semester, academicYear, departmentId, studentAttendance);
    }

	Attendance findById(Integer id) throws SQLException;

	List<Attendance> findAll() throws SQLException;

	/**
	 * Get attendance records by student ID and date range
	 * 
	 * @param studentId The ID of the student
	 * @param startDate The start date (inclusive)
	 * @param endDate The end date (inclusive)
	 * @return List of attendance records for the student within the date range
	 */
	List<Attendance> getAttendanceByStudentIdAndDateRange(int studentId, LocalDate startDate, LocalDate endDate);

	/**
	 * Get attendance records by class ID
	 * 
	 * @param classId The ID of the class
	 * @return List of attendance records for the class
	 */
	List<Attendance> getAttendanceByClassId(int classId);


	/**
	 * Get attendance records by class ID and date range
	 * 
	 * @param classId The ID of the class
	 * @param startDate The start date (inclusive)
	 * @param endDate The end date (inclusive)
	 * @return List of attendance records for the class within the date range
	 */
	List<Attendance> getAttendanceByClassIdAndDateRange(int classId, LocalDate startDate, LocalDate endDate);

	/**
	 * Get attendance summary by student ID
	 * 
	 * @param studentId The ID of the student
	 * @return Map containing attendance summary (present, absent, leave, total)
	 */
	Map<String, Integer> getAttendanceSummaryByStudentId(int studentId);

	/**
	 * Get attendance summary by student ID and date range
	 * 
	 * @param studentId The ID of the student
	 * @param startDate The start date (inclusive)
	 * @param endDate The end date (inclusive)
	 * @return Map containing attendance summary (present, absent, leave, total)
	 */
	Map<String, Integer> getAttendanceSummaryByStudentIdAndDateRange(int studentId, LocalDate startDate,
			LocalDate endDate);

	/**
	 * Get attendance summary by class ID
	 * 
	 * @param classId The ID of the class
	 * @return Map containing attendance summary (present, absent, leave, total)
	 */
	Map<String, Integer> getAttendanceSummaryByClassId(int classId);

	/**
	 * Get attendance summary by class ID and date range
	 * 
	 * @param classId The ID of the class
	 * @param startDate The start date (inclusive)
	 * @param endDate The end date (inclusive)
	 * @return Map containing attendance summary (present, absent, leave, total)
	 */
	Map<String, Integer> getAttendanceSummaryByClassIdAndDateRange(int classId, LocalDate startDate, LocalDate endDate);

	/**
	 * Check if an attendance record exists for a student on a specific date
	 * 
	 * @param studentId The ID of the student
	 * @param date The date
	 * @return true if an attendance record exists, false otherwise
	 */
	boolean attendanceExists(int studentId, LocalDate date);



	/**
	 * Retrieves a list of unique dates where attendance has been taken for a specific subject 
	 * in a given department and academic year.
	 *
	 * @param subjectCode  The code of the subject for which attendance records are to be retrieved.
	 * @param departmentId The ID of the department to ensure subject-specific attendance.
	 * @param academicYear The academic year for which attendance records are needed.
	 * @return A list of unique dates (as Strings) when attendance was marked for the specified subject.
	 */
	List<String> getAllDatesWhereAttendanceIsTakenForSubjectInCurrentAcademicYear(String subjectCode, int departmentId,
			String academicYear);

	/**
	 * Retrieves all unique dates where attendance has been recorded for a given subject 
	 * in the current academic year and department.
	 *
	 * @param subjectCode The unique code of the subject.
	 * @param departmentId The ID of the department associated with the subject.
	 * @return A list of distinct attendance dates in descending order.
	 */
	List<Date> getAllDatesWhereAttendanceIsTakenForSubjectInCurrentAcademicYear(String subjectCode, int departmentId);

	/**
	 * Checks whether attendance has already been recorded for a given subject 
	 * in the specified department for today's date.
	 *
	 * @param subjectCode The unique code of the subject.
	 * @param departmentId The ID of the department associated with the subject.
	 * @return true if attendance has been taken today for the given subject and department, false otherwise.
	 */
	boolean isTodaysAttendanceTakenForSubject(String subjectCode, int departmentId);

	/**
	 * Marks attendance for a given subject in a specific department.
	 *
	 * @param subjectCode The unique code of the subject.
	 * @param date The date on which attendance is recorded.
	 * @param semester The semester for which attendance is being marked.
	 * @param academicYear The academic year during which the attendance is recorded.
	 * @param departmentId The ID of the department associated with the subject.
	 * @param studentAttendance A map containing student IDs as keys and their attendance status as values.
	 * @return The number of students for whom attendance was successfully marked.
	 * @throws SQLException If a database access error occurs.
	 */
	int markAttendance(String subjectCode, Date date, String semester, String academicYear, int departmentId,
			Map<Integer, String> studentAttendance) throws SQLException;

	/**
	 * Calculates the overall attendance percentage for a department in a specific
	 * academic year and semester.
	 *
	 * @param departmentId The department ID for which attendance is calculated.
	 * @param academicYear The academic year to filter attendance records.
	 * @param semester     The semester to filter attendance records.
	 * @return The overall attendance percentage for the department.
	 * @throws SQLException If a database error occurs.
	 */
	double calculateDepartmentOverallAttendancePercentage(int departmentId, String academicYear, String semester)
			throws SQLException;

	/**
	 * Calculates the overall attendance percentage for a subject in a specific department, academic year, and semester.
	 *
	 * @param subjectCode  The subject code for which attendance is calculated.
	 * @param departmentId The department ID to filter attendance records.
	 * @param academicYear The academic year to filter attendance records.
	 * @param semester     The semester to filter attendance records.
	 * @return The overall attendance percentage for the subject in the given department.
	 * @throws SQLException If a database error occurs.
	 */
	double calculateSubjectOverallAttendancePercentage(String subjectCode, int departmentId, String academicYear,
			String semester) throws SQLException;

	/**
	 * Calculates the attendance percentage for a specific student in a particular subject, 
	 * within a given department, academic year, and semester.
	 *
	 * @param studentId    The student's ID.
	 * @param subjectCode  The subject code.
	 * @param departmentId The department ID.
	 * @param academicYear The academic year.
	 * @param semester     The semester.
	 * @return The attendance percentage of the student in the given subject.
	 * @throws SQLException If a database error occurs.
	 */
	double calculateSubjectAttendancePercentage(int studentId, String subjectCode, int departmentId,
			String academicYear, String semester) throws SQLException;

	/**
	 * Retrieves all attendance records for a specific department.
	 *
	 * @param departmentId The department ID.
	 * @return A list of Attendance records for the given department.
	 * @throws SQLException If a database error occurs.
	 */
	List<Attendance> findAllByDepartmentId(int departmentId) throws SQLException;

	/**
	 * Retrieves a list of attendance records for a specific subject and department.
	 *
	 * @param subjectCode   The code of the subject for which attendance is to be retrieved.
	 * @param departmentId  The ID of the department associated with the attendance records.
	 * @return A list of Attendance objects matching the given subject and department.
	 * @throws SQLException If a database access error occurs.
	 */
	List<Attendance> findBySubjectAndDepartmentId(String subjectCode, int departmentId) throws SQLException;

	/**
	 * Retrieves attendance records for a specific subject and department.
	 *
	 * @param subjectId    The ID of the subject.
	 * @param departmentId The ID of the department.
	 * @return A list of attendance records for the given subject and department.
	 */
	List<Attendance> getAttendanceBySubjectIdAndDepartmentId(int subjectId, int departmentId);

	boolean attendanceExists(int studentId, String subjectCode, LocalDate date);

	boolean updateByDateSubjectCodeAndDepartment(Attendance attendance) throws SQLException;

	double getAttendancePercentageOfStudentForCurrentSemester(int studentId, String semester);

	int getTotalAttendanceDays(String subjectCode, String academicYear);

	int getPresentOrLeaveDays(int studentId, String subjectCode, String academicYear);

	int getStudentAttendanceRankInClassInCurrentAcademicYear(int studentId) throws SQLException;

	Map<String, String> getTodaysAttendanceSummaryForStudent(int studentId) throws SQLException;

	boolean hasAttendanceForSubjectInAcademicYear(String subjectCode, String academicYear);

	int getAttendanceCountByStatus(int studentId, String subjectCode, String status, String academicYear);

	int getPresentCountForStudentInSubject(int studentId, String subjectCode);

	int getTotalClassesForStudentInSubject(int studentId, String subjectCode);

	List<Attendance> getAttendanceByStudentAndSubject(int studentId, String subjectCode);

	int getLeaveCountForStudentInSubject(int studentId, String subjectCode);
}