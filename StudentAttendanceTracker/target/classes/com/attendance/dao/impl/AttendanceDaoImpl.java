package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.attendance.dao.AttendanceDao;
import com.attendance.dao.ClassDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.SubjectDao;
import com.attendance.models.Attendance;
import com.attendance.models.ClassEntity;
import com.attendance.models.StudentEnrollment;
import com.attendance.models.Subject;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.DatabaseConnection;
//import com.attendance.dao.LeaveApplicationDao;

/**
 * Implementation of AttendanceDao and AttendanceDAO interfaces for database operations.
 * 
 * This class implements both interfaces to provide a unified implementation during
 * the standardization process. The long-term goal is to standardize on the AttendanceDao
 * interface, but this dual implementation approach ensures backward compatibility.
 */


public class AttendanceDaoImpl implements AttendanceDao {
	
	private StudentEnrollmentDao studentEnrollmentDao;
	private ClassDao classDao;
	private SubjectDao subjectDao;
	
	public AttendanceDaoImpl() {
		subjectDao = new SubjectDaoImpl();
		classDao = new ClassDaoImpl();
		studentEnrollmentDao = new StudentEnrollmentDaoImpl();
	}
	
	@Override
	public List<Attendance> getAttendanceByStudentAndSubject(int studentId, String subjectCode) {
	    List<Attendance> records = new ArrayList<>();
	    String sql = "SELECT * FROM attendance " +
	                 "WHERE student_id = ? AND subject_code = ? ORDER BY attendance_date ASC";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, studentId);
	        stmt.setString(2, subjectCode);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                records.add(mapResultSetToAttendance(rs));
	            }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return records;
	}

	
	@Override
    public int getPresentCountForStudentInSubject(int studentId, String subjectCode) {
        int count = 0;
        String query = "SELECT COUNT(*) FROM attendance " +
                       "WHERE student_id = ? AND subject_code = ? AND status = 'Present'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, studentId);
            ps.setString(2, subjectCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) count = rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return count;
    }
	
	@Override
    public int getLeaveCountForStudentInSubject(int studentId, String subjectCode) {
        int count = 0;
        String query = "SELECT COUNT(*) FROM attendance " +
                       "WHERE student_id = ? AND subject_code = ? AND status = 'On Leave'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, studentId);
            ps.setString(2, subjectCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) count = rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return count;
    }


    @Override
    public int getTotalClassesForStudentInSubject(int studentId, String subjectCode) {
        int count = 0;
        String query = "SELECT COUNT(*) FROM attendance " +
                       "WHERE student_id = ? AND subject_code = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, studentId);
            ps.setString(2, subjectCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) count = rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return count;
    }
	
	@Override
	public boolean hasAttendanceForSubjectInAcademicYear(String subjectCode, String academicYear) {
	    String sql = "SELECT 1 FROM Attendance " +
	                 "WHERE subject_code = ? AND academic_year = ? " +
	                 "LIMIT 1";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setString(1, subjectCode);
	        ps.setString(2, academicYear);

	        try (ResultSet rs = ps.executeQuery()) {
	            return rs.next(); // true if at least one record exists
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return false;
	}

	@Override
	public int getAttendanceCountByStatus(int studentId, String subjectCode, String status, String academicYear) {
	    String sql = "SELECT COUNT(*) FROM Attendance " +
	                 "WHERE student_id = ? AND subject_code = ? AND status = ? AND academic_year = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setInt(1, studentId);
	        ps.setString(2, subjectCode);
	        ps.setString(3, status);
	        ps.setString(4, academicYear);

	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                return rs.getInt(1);
	            }
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return 0;
	}

	
	@Override
	public Map<String, String> getTodaysAttendanceSummaryForStudent(int studentId) throws SQLException {
	    Map<String, String> summary = new LinkedHashMap<>();

	    LocalDate today = LocalDate.now();
	    String sql = "SELECT subject_code, status FROM attendance " +
	                 "WHERE student_id = ? AND attendance_date = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setInt(1, studentId);
	        ps.setDate(2, Date.valueOf(today));

	        try (ResultSet rs = ps.executeQuery()) {
	            while (rs.next()) {
	                String subjectCode = rs.getString("subject_code");
	                String status = rs.getString("status");

	                // Get subject name using DAO
	                Subject subject = subjectDao.getSubjectByCode(subjectCode);
	                String subjectName = subject != null ? subject.getSubjectName() : subjectCode;

	                summary.put(subjectName, status);
	            }
	        }
	    }

	    return summary;
	}

	
	@Override
	public int getStudentAttendanceRankInClassInCurrentAcademicYear(int studentId) throws SQLException {
	    StudentEnrollment enrollment = studentEnrollmentDao.findByStudent(studentId);
	    if (enrollment == null) return -1;

	    ClassEntity classEntity =  classDao.getClassById(enrollment.getClassId());
	    String academicYear = AcademicUtil.getCurrentAcademicYear();
	    String semester  = String.valueOf( AcademicUtil.getCurrentSemesterByClass(classEntity) ); // Your mapping logic

	    List<User> enrollments = studentEnrollmentDao.findStudentsByClass(classEntity.getId(), academicYear);

	    Map<Integer, Double> studentAttendanceMap = new HashMap<>();

	    for (User se : enrollments) {
	        double percentage = getAttendancePercentageOfStudentForCurrentSemester(se.getUserId(), semester);
	        studentAttendanceMap.put(se.getUserId(), percentage);
	    }

	    // Sort by percentage descending
	    List<Map.Entry<Integer, Double>> sorted = studentAttendanceMap.entrySet()
	        .stream()
	        .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
	        .collect(Collectors.toList());

	    // Find rank (1-based)
	    for (int i = 0; i < sorted.size(); i++) {
	        if (sorted.get(i).getKey() == studentId) {
	            return i + 1;
	        }
	    }

	    return -1; // Not found
	}

	
	
	@Override
	public double getAttendancePercentageOfStudentForCurrentSemester(int studentId, String semester) {
	    try {
	        // Step 1: Get student enrollment details
	        StudentEnrollment enrollment = studentEnrollmentDao.findByStudent(studentId);
	        if (enrollment == null) return 0.0;

	        int classId = enrollment.getClassId();
	        String academicYear = AcademicUtil.getCurrentAcademicYear();

	        // Step 2: Get department ID using class ID
	        int departmentId = classDao.getDepartmentId(classId);

	        // Step 3: Get all subjects for this class and department (semester-specific)
	        List<Subject> subjects = subjectDao.getSubjectsByDepartmentIdAndClassId(departmentId, classId);

	        if (subjects == null || subjects.isEmpty()) return 0.0;

	        int totalSubjectsWithAttendance = 0;
	        double totalPercentage = 0.0;

	        for (Subject subject : subjects) {
	            String subjectCode = subject.getSubjectCode();

	            int totalDays = getTotalAttendanceDays(subjectCode, academicYear);
	            if (totalDays == 0) continue; // skip subjects with no attendance

	            int presentDays = getPresentOrLeaveDays(studentId, subjectCode, academicYear);
	            double subjectPercentage = (presentDays * 100.0) / totalDays;

	            totalPercentage += subjectPercentage;
	            totalSubjectsWithAttendance++;
	        }

	        if (totalSubjectsWithAttendance == 0) return 0.0;

	        return totalPercentage / totalSubjectsWithAttendance;

	    } catch (Exception e) {
	        e.printStackTrace();
	        return 0.0;
	    }
	}

	@Override
	public int getTotalAttendanceDays(String subjectCode, String academicYear) {
	    String sql = "SELECT COUNT(DISTINCT attendance_date) FROM attendance WHERE subject_code = ? AND academic_year = ?";
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        stmt.setString(1, subjectCode);
	        stmt.setString(2, academicYear);
	        ResultSet rs = stmt.executeQuery();
	        if (rs.next()) {
	            return rs.getInt(1);
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return 0;
	}

	@Override
	public int getPresentOrLeaveDays(int studentId, String subjectCode, String academicYear) {
	    String sql = "SELECT COUNT(*) FROM attendance WHERE student_id = ? AND subject_code = ? AND academic_year = ? AND status IN ('Present', 'Leave')";
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        stmt.setInt(1, studentId);
	        stmt.setString(2, subjectCode);
	        stmt.setString(3, academicYear);
	        ResultSet rs = stmt.executeQuery();
	        if (rs.next()) {
	            return rs.getInt(1);
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return 0;
	}

	
	
	@Override
	public List<String> getAllDatesWhereAttendanceIsTakenForSubjectInCurrentAcademicYear(String subjectCode, int departmentId, String academicYear) {
	    List<String> dates = new ArrayList<>();

	    // SQL query to get unique attendance dates for a specific subject, department, and academic year
	    String sql = "SELECT DISTINCT attendance_date FROM Attendance WHERE subject_code = ? AND department_id = ? AND academic_year = ? ORDER BY attendance_date DESC";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        // Set parameters for subjectCode, departmentId, and academicYear
	        stmt.setString(1, subjectCode);
	        stmt.setInt(2, departmentId);
	        stmt.setString(3, academicYear);

	        // Execute query and fetch attendance dates
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                dates.add(rs.getDate("attendance_date").toString()); // Convert Date to String format
	            }
	        }
	    } catch (Exception e) {
	        e.printStackTrace(); // Log any exception that occurs
	    }

	    return dates; // Return the list of unique attendance dates
	}


	
	/**
	 * Retrieves all unique dates where attendance has been recorded for a given subject 
	 * in the current academic year and department.
	 *
	 * @param subjectCode The unique code of the subject.
	 * @param departmentId The ID of the department associated with the subject.
	 * @return A list of distinct attendance dates in descending order.
	 */
	@Override
	public List<Date> getAllDatesWhereAttendanceIsTakenForSubjectInCurrentAcademicYear(String subjectCode, int departmentId) {
	    List<Date> dates = new ArrayList<>();
	    String currentAcademicYear = AcademicUtil.getCurrentAcademicYear(); // Fetch current academic year

	    String sql = "SELECT DISTINCT attendance_date FROM Attendance " +
	                 "WHERE subject_code = ? AND academic_year = ? AND department_id = ? " +
	                 "ORDER BY attendance_date DESC";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setString(1, subjectCode);
	        stmt.setString(2, currentAcademicYear);
	        stmt.setInt(3, departmentId);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                dates.add(rs.getDate("attendance_date"));
	            }
	        }
	    } catch (Exception e) {
	        e.printStackTrace(); // Log the error for debugging
	    }
	    
	    return dates;
	}
	
	/**
	 * Checks whether attendance has already been recorded for a given subject 
	 * in the specified department for today's date.
	 *
	 * @param subjectCode The unique code of the subject.
	 * @param departmentId The ID of the department associated with the subject.
	 * @return true if attendance has been taken today for the given subject and department, false otherwise.
	 */
	@Override
	public boolean isTodaysAttendanceTakenForSubject(String subjectCode, int departmentId) {
	    boolean isTaken = false;
	    String sql = "SELECT COUNT(*) FROM Attendance " +
	                 "WHERE subject_code = ? AND department_id = ? AND attendance_date = ?";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setString(1, subjectCode);
	        stmt.setInt(2, departmentId);
	        stmt.setDate(3, Date.valueOf(LocalDate.now())); // Today's date
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next() && rs.getInt(1) > 0) {
	                isTaken = true;
	            }
	        }
	    } catch (Exception e) {
	        e.printStackTrace(); // Log the exception for debugging
	    }
	    
	    return isTaken;
	}
	
	/*
    private LeaveApplicationDao leaveApplicationDao;
    
    /**
     * Default constructor
     *
    public AttendanceDaoImpl() {
       // leaveApplicationDao = new LeaveApplicationDaoImpl();
    }
    
    **
     * Constructor with LeaveApplicationDao dependency
     * @param leaveApplicationDao The LeaveApplicationDao implementation
     *
    public AttendanceDaoImpl(LeaveApplicationDao leaveApplicationDao) {
        this.leaveApplicationDao = leaveApplicationDao;
    } 
    
    */
    
	
	
	
    /**
     * Calculate attendance percentage for a student in a subject
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @param semester The semester
     * @param academicYear The academic year
     * @return Attendance percentage (0-100)
     * @throws SQLException If a database error occurs
     */
    @Override
    public double calculateAttendancePercentage(int studentId, String subjectCode, String semester, String academicYear) throws SQLException {
        String sql = "SELECT COUNT(*) AS total, " +
                     "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, " +
                     "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " +
                     "FROM Attendance " +
                     "WHERE student_id = ? AND subject_code = ? AND semester = ? AND academic_year = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            stmt.setString(2, subjectCode);
            stmt.setString(3, semester);
            stmt.setString(4, academicYear);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int present = rs.getInt("present");
                    int onLeave = rs.getInt("on_leave");
                    
                    // Calculate effective total by subtracting days marked as "On Leave"
                    int effectiveTotal = total - onLeave;
                    
                    if (effectiveTotal > 0) {
                        return (double) present / effectiveTotal * 100;
                    } else if (total > 0 && effectiveTotal == 0) {
                        // If all days are "On Leave", we treat the attendance as 100%
                        return 100.0;
                    }
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return 0.0;
    }

    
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
    @Override
    public int markAttendance(String subjectCode, Date date, String semester, 
                              String academicYear, int departmentId, 
                              Map<Integer, String> studentAttendance) throws SQLException {
        
        String sql = "INSERT INTO Attendance (student_id, subject_code, department_id, attendance_date, status, " +
                     "semester, academic_year, marked_by, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";

        int markedCount = 0;
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            pstmt = conn.prepareStatement(sql);

            // Loop through the provided attendance map: key is studentId, value is status.
            for (Map.Entry<Integer, String> entry : studentAttendance.entrySet()) {
                int studentId = entry.getKey();
                String status = entry.getValue();

                pstmt.setInt(1, studentId);
                pstmt.setString(2, subjectCode);
                pstmt.setInt(3, departmentId);
                pstmt.setDate(4, date);
                pstmt.setString(5, status);
                pstmt.setString(6, semester);
                pstmt.setString(7, academicYear);
                pstmt.setString(8, "1"); // Placeholder for "marked_by"

                pstmt.addBatch();
                markedCount++;
            }

            pstmt.executeBatch();
            conn.commit();
            return markedCount;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw ex;
                }
            }
            throw e;

        } finally {
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    throw e;
                }
            }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    throw e;
                }
            }
        }
    }

    @Override
    public Map<String, Double> getMonthlyAttendanceTrend(String academicYear) throws SQLException {
        Map<String, Double> monthlyTrend = new HashMap<>();
        String sql = "SELECT TRIM(TO_CHAR(attendance_date, 'Month')) AS month, " +
                     "COUNT(*) AS total, " +
                     "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, " +
                     "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " +
                     "FROM Attendance " +
                     "WHERE academic_year = ? " +
                     "GROUP BY TRIM(TO_CHAR(attendance_date, 'Month')) " +
                     "ORDER BY MIN(attendance_date)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, academicYear);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String month = rs.getString("month");
                    int total = rs.getInt("total");
                    int present = rs.getInt("present");
                    int onLeave = rs.getInt("on_leave");
                    
                    // Calculate effective total: days not marked as "On Leave"
                    int effectiveTotal = total - onLeave;
                    double attendancePercentage = 0.0;
                    
                    if (effectiveTotal > 0) {
                        attendancePercentage = (double) present / effectiveTotal * 100;
                    } else if (total > 0 && effectiveTotal == 0) {
                        // If all days are "On Leave", treat attendance as 100%
                        attendancePercentage = 100.0;
                    }
                    
                    monthlyTrend.put(month, attendancePercentage);
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return monthlyTrend;
    }

    
    @Override
    public Map<String, Double> getSemesterAttendanceTrend(String academicYear) throws SQLException {
        Map<String, Double> semesterTrend = new HashMap<>();
        String sql = "SELECT semester, " +
                     "COUNT(*) AS total, " +
                     "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, " +
                     "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " +
                     "FROM Attendance " +
                     "WHERE academic_year = ? " +
                     "GROUP BY semester";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, academicYear);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String semester = rs.getString("semester");
                    int total = rs.getInt("total");
                    int present = rs.getInt("present");
                    int onLeave = rs.getInt("on_leave");
                    
                    // Calculate the effective total days by subtracting on_leave days.
                    int effectiveTotal = total - onLeave;
                    double attendancePercentage;
                    
                    if (effectiveTotal > 0) {
                        attendancePercentage = (double) present / effectiveTotal * 100;
                    } else if (total > 0 && effectiveTotal == 0) {
                        // If all days are on leave, treat attendance as 100%.
                        attendancePercentage = 100.0;
                    } else {
                        attendancePercentage = 0.0;
                    }
                    
                    semesterTrend.put(semester, attendancePercentage);
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return semesterTrend;
    }

    @Override
    public double calculateInstitutionAttendancePercentage(String academicYear, String semester, String month) throws SQLException {
        StringBuilder sqlBuilder = new StringBuilder(
            "SELECT COUNT(*) AS total, " +
            "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, " +
            "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " +
            "FROM Attendance " +
            "WHERE academic_year = ? AND semester = ?"
        );
        
        // If a month filter is provided, add an additional condition using EXTRACT(MONTH FROM attendance_date)
        if (month != null && !month.isEmpty()) {
            sqlBuilder.append(" AND EXTRACT(MONTH FROM attendance_date) = ?");
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {
            
            int paramIndex = 1;
            stmt.setString(paramIndex++, academicYear);
            stmt.setString(paramIndex++, semester);
            
            if (month != null && !month.isEmpty()) {
                // Convert the month string to an integer
                stmt.setInt(paramIndex, Integer.parseInt(month));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int present = rs.getInt("present");
                    int onLeave = rs.getInt("on_leave");
                    
                    // Exclude on-leave days from the effective total
                    int effectiveTotal = total - onLeave;
                    
                    if (effectiveTotal > 0) {
                        return (double) present / effectiveTotal * 100;
                    } else if (total > 0 && effectiveTotal == 0) {
                        // All days are marked as "On Leave", assume 100% attendance
                        return 100.0;
                    }
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return 0.0;
    }

    /**
     * Calculates the attendance percentage for a given department in a specific academic year and semester.
     *
     * @param departmentId The department ID for which attendance is calculated.
     * @param academicYear The academic year to filter attendance records.
     * @param semester The semester to filter attendance records.
     * @param month (Optional) The month filter (if provided, attendance is calculated for that month only).
     * @return The department's attendance percentage, excluding "On Leave" cases.
     * @throws SQLException If a database error occurs.
     */
    @Override
    public double calculateDepartmentAttendancePercentage(int departmentId, String academicYear, String semester, String month) throws SQLException {
        // SQL query to count attendance records for the department
        StringBuilder sqlBuilder = new StringBuilder(
            "SELECT COUNT(*) AS total, " +
            "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, " +
            "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " +
            "FROM Attendance " +
            "WHERE department_id = ? AND academic_year = ? AND semester = ?"
        );

        // Optionally filter by month if provided
        if (month != null && !month.isEmpty()) {
            sqlBuilder.append(" AND EXTRACT(MONTH FROM attendance_date) = ?");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {

            int paramIndex = 1;
            stmt.setInt(paramIndex++, departmentId);
            stmt.setString(paramIndex++, academicYear);
            stmt.setString(paramIndex++, semester);

            if (month != null && !month.isEmpty()) {
                stmt.setInt(paramIndex, Integer.parseInt(month));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int present = rs.getInt("present");
                    int onLeave = rs.getInt("on_leave");

                    // Exclude "On Leave" days from total count for percentage calculation.
                    int effectiveTotal = total - onLeave;

                    if (effectiveTotal > 0) {
                        return (double) present / effectiveTotal * 100;
                    } else if (total > 0 && effectiveTotal == 0) {
                        // If all records are "On Leave", return 100%
                        return 100.0;
                    }
                }
            }
        }

        return 0.0; // Default return value if no data is found
    }
    
    @Override
    public double calculateSubjectClassAttendancePercentage(int classId, String subjectCode, String academicYear, String semester) throws SQLException {
        String sql = "SELECT COUNT(*) AS total, " +
                     "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present, " +
                     "SUM(CASE WHEN a.status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " +
                     "FROM Attendance a " +
                     "JOIN StudentEnrollments se ON a.student_id = se.student_id " +
                     "  AND a.class_id = se.class_id " +
                     "  AND a.academic_year = se.academic_year " +
                     "WHERE a.subject_code = ? AND a.academic_year = ? AND a.semester = ? AND a.class_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, subjectCode);
            stmt.setString(2, academicYear);
            stmt.setString(3, semester);
            stmt.setInt(4, classId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int present = rs.getInt("present");
                    int onLeave = rs.getInt("on_leave");

                    int effectiveTotal = total - onLeave;

                    if (effectiveTotal > 0) {
                        return (double) present / effectiveTotal * 100;
                    } else if (total > 0 && effectiveTotal == 0) {
                        return 100.0;
                    }
                }
            }
        } catch (SQLException e) {
            throw e;
        }

        return 0.0;
    }

    @Override
    public double calculateClassAttendancePercentage(int classId, String academicYear, String semester, String month) throws SQLException {
        StringBuilder sqlBuilder = new StringBuilder(
            "SELECT COUNT(*) AS total, " +
            "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present, " +
            "SUM(CASE WHEN a.status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " +
            "FROM Attendance a " +
            "JOIN StudentEnrollments se ON a.student_id = se.student_id " +
            "  AND a.class_id = se.class_id " +
            "  AND a.academic_year = se.academic_year " +
            "WHERE a.class_id = ? AND a.academic_year = ? AND a.semester = ?"
        );

        if (month != null && !month.isEmpty()) {
            sqlBuilder.append(" AND EXTRACT(MONTH FROM a.attendance_date) = ?");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {

            int paramIndex = 1;
            stmt.setInt(paramIndex++, classId);
            stmt.setString(paramIndex++, academicYear);
            stmt.setString(paramIndex++, semester);

            if (month != null && !month.isEmpty()) {
                stmt.setInt(paramIndex, Integer.parseInt(month));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int present = rs.getInt("present");
                    int onLeave = rs.getInt("on_leave");

                    int effectiveTotal = total - onLeave;

                    if (effectiveTotal > 0) {
                        return (double) present / effectiveTotal * 100;
                    } else if (total > 0 && effectiveTotal == 0) {
                        return 100.0;
                    }
                }
            }
        } catch (SQLException e) {
            throw e;
        }

        return 0.0;
    }

    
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
	@Override
	public double calculateDepartmentOverallAttendancePercentage(int departmentId, String academicYear, String semester)
			throws SQLException {
		// SQL query to get attendance summary for the given department
		String sql = "SELECT COUNT(*) AS total, " + "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, "
				+ "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " + "FROM Attendance "
				+ "WHERE department_id = ? AND academic_year = ? AND semester = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, departmentId);
			stmt.setString(2, academicYear);
			stmt.setString(3, semester);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					int total = rs.getInt("total");
					int present = rs.getInt("present");
					int onLeave = rs.getInt("on_leave");

					// Exclude "On Leave" cases from total when calculating attendance percentage
					int effectiveTotal = total - onLeave;

					if (effectiveTotal > 0) {
						return (double) present / effectiveTotal * 100;
					} else if (total > 0 && effectiveTotal == 0) {
						// If all days are "On Leave", return 100% attendance
						return 100.0;
					}
				}
			}
		}

		return 0.0; // Default return value if no attendance data is found
	}
	
	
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
	@Override
	public double calculateSubjectOverallAttendancePercentage(String subjectCode, int departmentId, String academicYear, String semester) throws SQLException {
	    // SQL query to calculate subject attendance within a specific department
	    String sql = "SELECT COUNT(*) AS total, " +
	                 "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, " +
	                 "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " +
	                 "FROM Attendance " +
	                 "WHERE subject_code = ? AND department_id = ? AND academic_year = ? AND semester = ?";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setString(1, subjectCode);
	        stmt.setInt(2, departmentId);
	        stmt.setString(3, academicYear);
	        stmt.setString(4, semester);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                int total = rs.getInt("total");
	                int present = rs.getInt("present");
	                int onLeave = rs.getInt("on_leave");

	                // Exclude "On Leave" cases from total when calculating attendance percentage
	                int effectiveTotal = total - onLeave;

	                if (effectiveTotal > 0) {
	                    return (double) present / effectiveTotal * 100;
	                } else if (total > 0 && effectiveTotal == 0) {
	                    // If all days are "On Leave", return 100% attendance
	                    return 100.0;
	                }
	            }
	        }
	    }

	    return 0.0; // Default return value if no attendance data is found
	}
	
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
	@Override
	public double calculateSubjectAttendancePercentage(int studentId, String subjectCode, int departmentId, String academicYear, String semester) throws SQLException {
	    // SQL query to filter attendance by student, subject, department, academic year, and semester.
	    String sql = "SELECT COUNT(*) AS total, " +
	                 "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, " +
	                 "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " +
	                 "FROM Attendance " +
	                 "WHERE student_id = ? AND subject_code = ? AND department_id = ? " +
	                 "AND academic_year = ? AND semester = ?";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, studentId);
	        stmt.setString(2, subjectCode);
	        stmt.setInt(3, departmentId);
	        stmt.setString(4, academicYear);
	        stmt.setString(5, semester);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                int total = rs.getInt("total");
	                int present = rs.getInt("present");
	                int onLeave = rs.getInt("on_leave");

	                // Exclude "On Leave" cases from total when calculating attendance percentage
	                int effectiveTotal = total - onLeave;

	                if (effectiveTotal > 0) {
	                    return (double) present / effectiveTotal * 100;
	                } else if (total > 0 && effectiveTotal == 0) {
	                    // If all days are marked as "On Leave", return 100% attendance
	                    return 100.0;
	                }
	            }
	        }
	    }

	    return 0.0; // Default return value if no attendance data is found
	}
 
    
    @Override
    public Map<String, Integer> getTeacherMarkedAttendanceSummary(int teacherId, String academicYear, 
                                                               String semester, String month) throws SQLException {
        Map<String, Integer> summary = new HashMap<>();
        StringBuilder sqlBuilder = new StringBuilder(
            "SELECT COUNT(*) AS total_records, " +
            "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present_count, " +
            "SUM(CASE WHEN status = 'Absent' THEN 1 ELSE 0 END) AS absent_count, " +
            "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS leave_count " +
            "FROM Attendance " +
            "WHERE marked_by = ? AND academic_year = ? AND semester = ?");
        
        if (month != null && !month.isEmpty()) {
            sqlBuilder.append(" AND EXTRACT(MONTH FROM attendance_date) = ?");
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {
            
            int paramIndex = 1;
            stmt.setInt(paramIndex++, teacherId);
            stmt.setString(paramIndex++, academicYear);
            stmt.setString(paramIndex++, semester);
            
            if (month != null && !month.isEmpty()) {
                stmt.setInt(paramIndex, Integer.parseInt(month));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    summary.put("totalRecords", rs.getInt("total_records"));
                    summary.put("presentCount", rs.getInt("present_count"));
                    summary.put("absentCount", rs.getInt("absent_count"));
                    summary.put("leaveCount", rs.getInt("leave_count"));
                } else {
                    summary.put("totalRecords", 0);
                    summary.put("presentCount", 0);
                    summary.put("absentCount", 0);
                    summary.put("leaveCount", 0);
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return summary;
    }

    @Override
    public Attendance findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM Attendance WHERE attendance_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAttendance(rs);
                }
            }
        } catch (SQLException e) {
           throw e;
        }
        
        return null;
    }

    @Override
    public List<Attendance> findAll() throws SQLException {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT * FROM Attendance";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                attendanceList.add(mapResultSetToAttendance(rs));
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return attendanceList;
    }

	/**
	 * Retrieves all attendance records for a specific department.
	 *
	 * @param departmentId The department ID.
	 * @return A list of Attendance records for the given department.
	 * @throws SQLException If a database error occurs.
	 */
    @Override
	public List<Attendance> findAllByDepartmentId(int departmentId) throws SQLException {
		List<Attendance> attendanceList = new ArrayList<>();
		String sql = "SELECT * FROM Attendance WHERE department_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, departmentId);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					attendanceList.add(mapResultSetToAttendance(rs));
				}
			}
		}

		return attendanceList;
	}
    
    @Override
    public Attendance save(Attendance attendance) throws SQLException {
        String sql = "INSERT INTO Attendance (attendance_date, subject_code, student_id, semester, academic_year, status, marked_by, department_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING attendance_id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Convert LocalDate to java.sql.Date for attendance_date.
            stmt.setDate(1, java.sql.Date.valueOf(attendance.getAttendanceDate()));
            stmt.setString(2, attendance.getSubjectCode());
            stmt.setInt(3, attendance.getStudentId());
            stmt.setString(4, String.valueOf(attendance.getSemester()));  // Ensure it matches VARCHAR(10)
            stmt.setString(5, attendance.getAcademicYear());
            stmt.setString(6, attendance.getStatus());
            stmt.setString(7, attendance.getMarkedBy());
            stmt.setInt(8, attendance.getDepartmentId()); // Saving department_id
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Retrieve and set the generated attendance_id
                    attendance.setAttendanceId(rs.getInt(1));
                    return attendance;
                } else {
                    throw new SQLException("Creating attendance failed, no ID obtained.");
                }
            }
        }
    }



    @Override
    public Attendance update(Attendance attendance) throws SQLException {
        String sql = "UPDATE Attendance SET attendance_date = ?, subject_code = ?, student_id = ?, " +
                     "semester = ?, academic_year = ?, status = ?, marked_by = ?, remarks = ?, " +
                     "department_id = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE attendance_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Convert LocalDate to java.sql.Date for attendance_date.
            stmt.setDate(1, java.sql.Date.valueOf(attendance.getAttendanceDate()));
            stmt.setString(2, attendance.getSubjectCode());
            stmt.setInt(3, attendance.getStudentId());
            stmt.setString(4, String.valueOf(attendance.getSemester())); // Ensure it matches VARCHAR(10)
            stmt.setString(5, attendance.getAcademicYear());
            stmt.setString(6, attendance.getStatus());
            stmt.setString(7, attendance.getMarkedBy());
            stmt.setString(8, attendance.getRemarks());
            stmt.setInt(9, attendance.getDepartmentId()); // Added department_id
            stmt.setInt(10, attendance.getAttendanceId());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                // Optionally update the updatedAt field in your entity if needed
                attendance.setUpdatedAt(LocalDateTime.now());
                return attendance;
            }
        }
        
        return null;
    }


    @Override
    public boolean updateByDateSubjectCodeAndDepartment(Attendance attendance) throws SQLException {
        String sql = "UPDATE Attendance SET status = ?, remarks = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE attendance_date = ? AND subject_code = ? AND student_id = ? AND department_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, attendance.getStatus());
            stmt.setString(2, attendance.getRemarks()); // You can skip this if not updating remarks
            stmt.setDate(3, java.sql.Date.valueOf(attendance.getAttendanceDate()));
            stmt.setString(4, attendance.getSubjectCode());
            stmt.setInt(5, attendance.getStudentId());
            stmt.setInt(6, attendance.getDepartmentId());

            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }

    
    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM Attendance WHERE attendance_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Bind the attendance_id (an integer) to the query
            stmt.setInt(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw e;
        }
    }


    @Override
    public List<Attendance> findByStudent(int studentId) throws SQLException {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT * FROM Attendance WHERE student_id = ? ORDER BY attendance_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return attendanceList;
    }

    
    @Override
    public List<Attendance> findByStudent(int studentId, String academicYear, String semester, String month) throws SQLException {
        List<Attendance> attendanceList = new ArrayList<>();
        
        // Start building the SQL query dynamically.
        StringBuilder sqlBuilder = new StringBuilder("SELECT * FROM Attendance WHERE student_id = ?");
        
        // Add academic_year filter if provided.
        if (academicYear != null && !academicYear.isEmpty()) {
            sqlBuilder.append(" AND academic_year = ?");
        }
        
        // Add semester filter if provided.
        if (semester != null && !semester.isEmpty()) {
            sqlBuilder.append(" AND semester = ?");
        }
        
        // Add month filter using EXTRACT if provided.
        if (month != null && !month.isEmpty()) {
            sqlBuilder.append(" AND EXTRACT(MONTH FROM attendance_date) = ?");
        }
        
        // Order the results by attendance_date descending.
        sqlBuilder.append(" ORDER BY attendance_date DESC");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {
            
            int paramIndex = 1;
            // Bind student_id.
            stmt.setInt(paramIndex++, studentId);
            
            // Bind academic_year if applicable.
            if (academicYear != null && !academicYear.isEmpty()) {
                stmt.setString(paramIndex++, academicYear);
            }
            
            // Bind semester if applicable.
            if (semester != null && !semester.isEmpty()) {
                stmt.setString(paramIndex++, semester);
            }
            
            // Bind month if applicable.
            if (month != null && !month.isEmpty()) {
                stmt.setInt(paramIndex++, Integer.parseInt(month));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return attendanceList;
    }


    /**
     * Retrieves a list of attendance records for a specific subject and department.
     *
     * @param subjectCode   The code of the subject for which attendance is to be retrieved.
     * @param departmentId  The ID of the department associated with the attendance records.
     * @return A list of Attendance objects matching the given subject and department.
     * @throws SQLException If a database access error occurs.
     */
    @Override
    public List<Attendance> findBySubjectAndDepartmentId(String subjectCode, int departmentId) throws SQLException {
        List<Attendance> attendanceList = new ArrayList<>();

        // SQL query to fetch attendance records based on subject and department
        String sql = "SELECT * FROM Attendance WHERE subject_code = ? AND department_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Set query parameters
            stmt.setString(1, subjectCode);
            stmt.setInt(2, departmentId);

            // Execute the query and process the result set
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // Convert result set row to Attendance object and add to the list
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        }

        // Return the list of matching attendance records
        return attendanceList;
    }


    
    @Override
    public Map<String, Double> getAttendanceSummary(int studentId, String semester, String academicYear) throws SQLException {
        Map<String, Double> summary = new HashMap<>();
        String sql = "SELECT subject_code, " +
                     "COUNT(*) AS total, " +
                     "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, " +
                     "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " +
                     "FROM Attendance " +
                     "WHERE student_id = ? AND semester = ? AND academic_year = ? " +
                     "GROUP BY subject_code";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            stmt.setString(2, semester);
            stmt.setString(3, academicYear);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String subjectCode = rs.getString("subject_code");
                    int total = rs.getInt("total");
                    int present = rs.getInt("present");
                    int onLeave = rs.getInt("on_leave");
                    
                    // Calculate the effective total days (excluding "On Leave" days)
                    int effectiveTotal = total - onLeave;
                    double attendancePercentage = 0.0;
                    
                    if (effectiveTotal > 0) {
                        attendancePercentage = (double) present / effectiveTotal * 100;
                    } else if (total > 0 && effectiveTotal == 0) {
                        // If every record is "On Leave", consider attendance as 100%
                        attendancePercentage = 100.0;
                    }
                    
                    summary.put(subjectCode, attendancePercentage);
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return summary;
    }

    @Override
    public List<Attendance> findByDate(Date date) throws SQLException {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT * FROM Attendance WHERE attendance_date = ? ORDER BY student_id ";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Bind the provided date to the query
            stmt.setDate(1, date);
            
            // Execute the query and process the ResultSet
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return attendanceList;
    }


    // Helper method to map ResultSet to Attendance object
    private Attendance mapResultSetToAttendance(ResultSet rs) throws SQLException {
        Attendance attendance = new Attendance();
        
        // Map primary key (attendance_id)
        attendance.setAttendanceId(rs.getInt("attendance_id"));
        
        // Map foreign key: student_id
        attendance.setStudentId(rs.getInt("student_id"));
        
        //Map foreign key : department_id
        attendance.setDepartmentId( rs.getInt("department_id") );

        // Map subject_code (as String)
        attendance.setSubjectCode(rs.getString("subject_code"));
        
        // Map semester (stored as VARCHAR(10))
        attendance.setSemester(rs.getString("semester"));
        
        // Map academic_year
        attendance.setAcademicYear(rs.getString("academic_year"));
        
        
        // Map attendance_date (convert SQL Date to LocalDate)
        Date date = rs.getDate("attendance_date");
        if (date != null) {
            attendance.setAttendanceDate(date.toLocalDate());
        }
        
        // Map status
        attendance.setStatus(rs.getString("status"));
        
        // Map marked_by and remarks (optional)
        attendance.setMarkedBy(rs.getString("marked_by"));
        attendance.setRemarks(rs.getString("remarks"));
        
        // Map created_at timestamp (convert to LocalDateTime)
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            attendance.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        // Map updated_at timestamp (if available)
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            attendance.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return attendance;
    }

    
    @Override
    public Map<String, Double> getMonthlyDepartmentAttendanceTrend(int departmentId, String academicYear) throws SQLException {
        Map<String, Double> monthlyTrend = new HashMap<>();
        String sql = """
            SELECT TRIM(TO_CHAR(a.attendance_date, 'Month')) AS month,
                   COUNT(*) AS total,
                   SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present,
                   SUM(CASE WHEN a.status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave
            FROM Attendance a
            JOIN StudentEnrollments se ON a.student_id = se.student_id AND a.academic_year = se.academic_year
            JOIN Classes c ON se.class_id = c.class_id
            WHERE c.department_id = ? AND a.academic_year = ?
            GROUP BY TRIM(TO_CHAR(a.attendance_date, 'Month'))
            ORDER BY MIN(a.attendance_date)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, departmentId);
            stmt.setString(2, academicYear);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String month = rs.getString("month");
                    int total = rs.getInt("total");
                    int present = rs.getInt("present");
                    int onLeave = rs.getInt("on_leave");

                    // Calculate effective total by subtracting on_leave days.
                    int effectiveTotal = total - onLeave;
                    double attendancePercentage;
                    if (effectiveTotal > 0) {
                        attendancePercentage = (double) present / effectiveTotal * 100;
                    } else if (total > 0) {
                        // If all days are "On Leave"
                        attendancePercentage = 100.0;
                    } else {
                        attendancePercentage = 0.0;
                    }
                    monthlyTrend.put(month, attendancePercentage);
                }
            }
        } catch (SQLException e) {
            // Return an empty map in case of an error.
            return new HashMap<>();
        }
        
        return monthlyTrend;
    }

    /**
     * Retrieves the attendance percentage trend for each semester in a specific department and academic year.
     *
     * @param departmentId  The ID of the department for which attendance trends are calculated.
     * @param academicYear  The academic year for which attendance data is analyzed.
     * @return A map where the key is the semester, and the value is the attendance percentage.
     * @throws SQLException If a database access error occurs.
     */
    @Override
    public Map<String, Double> getSemesterDepartmentAttendanceTrend(int departmentId, String academicYear) throws SQLException {
        Map<String, Double> semesterTrend = new HashMap<>();

        // Optimized SQL query: Directly filtering by department_id from the Attendance table.
        String sql = "SELECT semester, " +
                     "COUNT(*) AS total, " +
                     "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, " +
                     "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS on_leave " +
                     "FROM Attendance " +
                     "WHERE department_id = ? AND academic_year = ? " +
                     "GROUP BY semester " +
                     "ORDER BY semester";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Set query parameters
            stmt.setInt(1, departmentId);
            stmt.setString(2, academicYear);

            // Execute the query and process the result set
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String semester = rs.getString("semester");
                    int total = rs.getInt("total");
                    int present = rs.getInt("present");
                    int onLeave = rs.getInt("on_leave");

                    // Calculate effective total excluding "On Leave" days.
                    int effectiveTotal = total - onLeave;
                    double percentage;

                    if (effectiveTotal > 0) {
                        percentage = (double) present / effectiveTotal * 100;
                    } else if (total > 0 && effectiveTotal == 0) {
                        // If all days are marked as "On Leave", consider attendance as 100%
                        percentage = 100.0;
                    } else {
                        percentage = 0.0;
                    }

                    semesterTrend.put(semester, percentage);
                }
            }
        }

        return semesterTrend;
    }


    
    /**
     * Find attendance records by class and date
     * @param classId The class ID
     * @param date The attendance date
     * @return List of attendance records for the specified class and date
     * @throws SQLException If a database error occurs
     */
    @Override
    public List<Attendance> findByClassAndDate(int classId, Date date) throws SQLException {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT a.* FROM Attendance a " +
                     "JOIN StudentEnrollments se ON a.student_id = se.student_id " +
                     "WHERE se.class_id = ? AND se.academic_year = ? AND a.attendance_date = ?";
        
        LocalDate localDate = date.toLocalDate();
        String academicYear = getAcademicYear(localDate); // Your custom logic
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, classId);
            stmt.setString(2, academicYear);
            stmt.setDate(3, date);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return attendanceList;
    }

    
    private String getAcademicYear(LocalDate date) {
        int year = date.getYear();
        int month = date.getMonthValue();
        int day = date.getDayOfMonth();
        
        if (month > 6 || (month == 6 && day >= 15)) {
            return year + "-" + (year + 1);
        } else {
            return (year - 1) + "-" + year;
        }
    }

    
    /**
     * Find attendance records by class, subject, and date
     * @param classId The class ID
     * @param subjectCode The subject code
     * @param date The attendance date
     * @return List of attendance records for the specified class, subject, and date
     * @throws SQLException If a database error occurs
     */
    @Override
    public List<Attendance> findByClassAndSubjectAndDate(int classId, String subjectCode, Date date) throws SQLException {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT a.* FROM Attendance a " +
                     "JOIN StudentEnrollments se ON a.student_id = se.student_id " +
                     "WHERE se.class_id = ? AND se.academic_year = ? AND a.subject_code = ? AND a.attendance_date = ?";

        LocalDate localDate = date.toLocalDate();
        String academicYear = getAcademicYear(localDate); // Use your utility logic here

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, classId);
            stmt.setString(2, academicYear);
            stmt.setString(3, subjectCode);
            stmt.setDate(4, date);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw e;
        }

        return attendanceList;
    }

    
    /**
     * Find recent attendance records for a student
     * @param studentId The student ID
     * @param limit Maximum number of records to return
     * @return List of recent attendance records for the student
     * @throws SQLException If a database error occurs
     */
    @Override
    public List<Attendance> findRecentByStudent(int studentId, int limit) throws SQLException {
    	if (limit <= 0) {
    	    return new ArrayList<>();
    	}

        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT * FROM Attendance WHERE student_id = ? " +
                    "ORDER BY attendance_date DESC LIMIT ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            stmt.setInt(2, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return attendanceList;
    }
    
    /**
     * Find attendance records by student, subject, semester, and academic year
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @param semester The semester (e.g., "1", "2")
     * @param academicYear The academic year (e.g., "2024-2025")
     * @return List of attendance records for the specified student, subject, semester, and academic year
     * @throws SQLException If a database error occurs
     */
    @Override
    public List<Attendance> findByStudentSubjectSemesterAndYear(int studentId, String subjectCode, 
    		String semester, String academicYear) throws SQLException {
    	List<Attendance> attendanceList = new ArrayList<>();
    	String sql = "SELECT * FROM Attendance " +
    			"WHERE student_id = ? AND subject_code = ? " +
    			"AND semester = ? AND academic_year = ?";

    	try (Connection conn = DatabaseConnection.getConnection();
    			PreparedStatement stmt = conn.prepareStatement(sql)) {

    		stmt.setInt(1, studentId);
    		stmt.setString(2, subjectCode);
    		stmt.setString(3, semester);
    		stmt.setString(4, academicYear);

    		try (ResultSet rs = stmt.executeQuery()) {
    			while (rs.next()) {
    				attendanceList.add(mapResultSetToAttendance(rs));
    			}
    		}
    	} catch (SQLException e) {
    		throw e;
    	}

    	return attendanceList;
    }

    
    /**
     * Find attendance records by student and subject
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @return List of attendance records for the specified student and subject
     * @throws SQLException If a database error occurs
     */
    @Override
    public List<Attendance> findByStudentAndSubject(int studentId, String subjectCode) throws SQLException {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT * FROM Attendance WHERE student_id = ? AND subject_code = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            stmt.setString(2, subjectCode);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        
        return attendanceList;
    }
    
    /**
     * Find attendance records by student and subject with filters for academic year, semester, and month
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @param academicYear The academic year (e.g., "2024-2025")
     * @param semester The semester (e.g., "1", "2")
     * @param month The month (e.g., "01" for January)
     * @return List of attendance records for the specified criteria
     * @throws SQLException If a database error occurs
     */
    @Override
    public List<Attendance> findByStudentAndSubject(int studentId, String subjectCode, 
    		String academicYear, String semester, String month) throws SQLException {
    	List<Attendance> attendanceList = new ArrayList<>();
    	StringBuilder sqlBuilder = new StringBuilder();
    	sqlBuilder.append("SELECT a.* FROM Attendance a ")
    	.append("JOIN StudentEnrollments se ON a.student_id = se.student_id ")
    	.append("WHERE a.student_id = ? AND a.subject_code = ?");

    	// Add optional filters
    	if (academicYear != null && !academicYear.isEmpty()) {
    		sqlBuilder.append(" AND se.academic_year = ?");
    	}
    	if (semester != null && !semester.isEmpty()) {
    		sqlBuilder.append(" AND a.semester = ?");
    	}
    	if (month != null && !month.isEmpty()) {
    		sqlBuilder.append(" AND EXTRACT(MONTH FROM a.attendance_date) = ?");
    	}

    	try (Connection conn = DatabaseConnection.getConnection();
    			PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {

    		int paramIndex = 1;
    		stmt.setInt(paramIndex++, studentId);
    		stmt.setString(paramIndex++, subjectCode);

    		if (academicYear != null && !academicYear.isEmpty()) {
    			stmt.setString(paramIndex++, academicYear);
    		}
    		if (semester != null && !semester.isEmpty()) {
    			stmt.setString(paramIndex++, semester);
    		}
    		if (month != null && !month.isEmpty()) {
    			stmt.setInt(paramIndex++, Integer.parseInt(month));
    		}

    		try (ResultSet rs = stmt.executeQuery()) {
    			while (rs.next()) {
    				attendanceList.add(mapResultSetToAttendance(rs));
    			}
    		}
    	} catch (SQLException e) {
    		throw e;
    	}

    	return attendanceList;
    }

    
    /**
     * Find attendance records by student, subject, and semester
     * @param studentId The student ID
     * @param subjectCode The subject code
     * @param semester The semester (e.g., "1", "2")
     * @return List of attendance records for the specified student, subject, and semester
     * @throws SQLException If a database error occurs
     */
    @Override
    public List<Attendance> findByStudentSubjectAndSemester(int studentId, String subjectCode, String semester) throws SQLException {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT a.* FROM Attendance a " +
                     "JOIN StudentEnrollments se ON a.student_id = se.student_id " +
                     "WHERE a.student_id = ? AND a.subject_code = ? AND a.semester = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.setString(2, subjectCode);
            stmt.setString(3, semester);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw e;
        }

        return attendanceList;
    }

    
    /**
     * Find attendance records by subject, date, and semester
     * @param subjectCode The subject code
     * @param date The attendance date
     * @param semester The semester (e.g., "1", "2")
     * @return List of attendance records for the specified subject, date, and semester
     * @throws SQLException If a database error occurs
     */
    @Override
    public List<Attendance> findBySubjectDateAndSemester(String subjectCode, Date date, String semester) throws SQLException {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT a.* FROM Attendance a " +
                     "JOIN StudentEnrollments se ON a.student_id = se.student_id " +
                     "WHERE a.subject_code = ? AND a.attendance_date = ? AND a.semester = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, subjectCode);
            stmt.setDate(2, date);
            stmt.setString(3, semester);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw e;
        }

        return attendanceList;
    }

    
    /**
     * Get weekly attendance summary for a teacher's classes
     * @param teacherId The teacher ID
     * @return Map summarizing weekly attendance
     * @throws SQLException If a database error occurs
     */
    @Override
    public Map<String, Object> getWeeklyAttendanceSummary(int teacherId) throws SQLException {
        Map<String, Object> summary = new HashMap<>();

        // Get current date and date one week ago
        LocalDate currentDate = LocalDate.now();
        LocalDate weekAgoDate = currentDate.minusDays(7);

        // Convert to SQL Date
        Date currentSqlDate = Date.valueOf(currentDate);
        Date weekAgoSqlDate = Date.valueOf(weekAgoDate);

        String sql = "SELECT c.class_name, s.subject_code, s.subject_name, " +
                     "COUNT(*) AS total_records, " +
                     "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present_count, " +
                     "SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END) AS absent_count, " +
                     "SUM(CASE WHEN a.status = 'On Leave' THEN 1 ELSE 0 END) AS leave_count " +
                     "FROM attendance a " +
                     "JOIN teacher_assignments ta ON a.subject_code = ta.subject_code " +
                     "JOIN subjects s ON a.subject_code = s.subject_code " +
                     "JOIN classes c ON ta.class_id = c.class_id " +
                     "WHERE ta.teacher_id = ? " +
                     "AND a.attendance_date BETWEEN ? AND ? " +
                     "GROUP BY c.class_name, s.subject_code, s.subject_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, teacherId);
            stmt.setDate(2, weekAgoSqlDate);
            stmt.setDate(3, currentSqlDate);

            List<Map<String, Object>> classSummaries = new ArrayList<>();

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> classSummary = new HashMap<>();

                    String className = rs.getString("class_name");
                    String subjectCode = rs.getString("subject_code");
                    String subjectName = rs.getString("subject_name");
                    int totalRecords = rs.getInt("total_records");
                    int presentCount = rs.getInt("present_count");
                    int absentCount = rs.getInt("absent_count");
                    int leaveCount = rs.getInt("leave_count");

                    // Calculate present percentage excluding leaves
                    double presentPercentage = 0;
                    int effectiveTotal = totalRecords - leaveCount;

                    if (effectiveTotal > 0) {
                        presentPercentage = (double) presentCount / effectiveTotal * 100;
                    } else if (leaveCount == totalRecords) {
                        // If all are leave, assume 100%
                        presentPercentage = 100;
                    }

                    classSummary.put("className", className);
                    classSummary.put("subjectCode", subjectCode);
                    classSummary.put("subjectName", subjectName);
                    classSummary.put("totalRecords", totalRecords);
                    classSummary.put("presentCount", presentCount);
                    classSummary.put("absentCount", absentCount);
                    classSummary.put("leaveCount", leaveCount);
                    classSummary.put("presentPercentage", presentPercentage);

                    classSummaries.add(classSummary);
                }
            }

            // Aggregate totals
            int totalRecords = 0, totalPresent = 0, totalAbsent = 0, totalLeave = 0;
            for (Map<String, Object> classSummary : classSummaries) {
                totalRecords += (int) classSummary.get("totalRecords");
                totalPresent += (int) classSummary.get("presentCount");
                totalAbsent += (int) classSummary.get("absentCount");
                totalLeave += (int) classSummary.get("leaveCount");
            }

            // Overall present percentage
            double overallPercentage = 0;
            int effectiveTotal = totalRecords - totalLeave;
            if (effectiveTotal > 0) {
                overallPercentage = (double) totalPresent / effectiveTotal * 100;
            } else if (totalLeave == totalRecords) {
                overallPercentage = 100;
            }

            summary.put("classSummaries", classSummaries);
            summary.put("totalRecords", totalRecords);
            summary.put("totalPresent", totalPresent);
            summary.put("totalAbsent", totalAbsent);
            summary.put("totalLeave", totalLeave);
            summary.put("overallPercentage", overallPercentage);
            summary.put("startDate", weekAgoDate);
            summary.put("endDate", currentDate);

        } catch (SQLException e) {
            throw e;
        }

        return summary;
    }

    
    
    /**
     * Get attendance records by student ID and date range
     * 
     * @param studentId The ID of the student
     * @param startDate The start date (inclusive)
     * @param endDate The end date (inclusive)
     * @return List of attendance records for the student within the date range
     */
    @Override
    public List<Attendance> getAttendanceByStudentIdAndDateRange(int studentId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT * FROM Attendance WHERE student_id = ? AND attendance_date BETWEEN ? AND ? ORDER BY attendance_date";
        List<Attendance> attendanceList = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            pstmt.setDate(2, Date.valueOf(startDate));
            pstmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // <-- at minimum, log the error
        }
        
        return attendanceList;
    }

    
    /**
     * Get attendance records by class ID
     * 
     * @param classId The ID of the class
     * @return List of attendance records for the class
     */
    @Override
    public List<Attendance> getAttendanceByClassId(int classId) {
        String sql = "SELECT a.* FROM Attendance a " +
                     "JOIN StudentEnrollments se ON a.student_id = se.student_id " +
                     "JOIN Users u ON se.student_id = u.user_id " +
                     "WHERE se.class_id = ? " +
                     "ORDER BY a.attendance_date DESC, u.last_name, u.first_name";
        
        List<Attendance> attendanceList = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, classId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Important for debugging
        }
        
        return attendanceList;
    }

    
 
    /**
     * Retrieves attendance records for a specific subject and department.
     *
     * @param subjectId    The ID of the subject.
     * @param departmentId The ID of the department.
     * @return A list of attendance records for the given subject and department.
     */
    @Override
    public List<Attendance> getAttendanceBySubjectIdAndDepartmentId(int subjectId, int departmentId) {
        String sql = "SELECT * FROM Attendance " +
                     "WHERE subject_id = ? AND department_id = ? " +
                     "ORDER BY attendance_date DESC, student_id";

        List<Attendance> attendanceList = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, subjectId);
            pstmt.setInt(2, departmentId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Log the error
        }

        return attendanceList;
    }


   
    /**
     * Get attendance records by class ID and date range
     * 
     * @param classId The ID of the class
     * @param startDate The start date (inclusive)
     * @param endDate The end date (inclusive)
     * @return List of attendance records for the class within the date range
     */
    @Override
    public List<Attendance> getAttendanceByClassIdAndDateRange(int classId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT a.* FROM Attendance a " +
                     "JOIN StudentEnrollments se ON a.student_id = se.student_id " +
                     "JOIN Users u ON a.student_id = u.user_id " +
                     "WHERE se.class_id = ? AND a.attendance_date BETWEEN ? AND ? " +
                     "ORDER BY a.attendance_date, u.last_name, u.first_name";

        List<Attendance> attendanceList = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, classId);
            pstmt.setDate(2, Date.valueOf(startDate));
            pstmt.setDate(3, Date.valueOf(endDate));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attendanceList.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // or log
        }

        return attendanceList;
    }

    
    /**
     * Get attendance summary by student ID
     * 
     * @param studentId The ID of the student
     * @return Map containing attendance summary (present, absent, leave, total)
     */
    @Override
    public Map<String, Integer> getAttendanceSummaryByStudentId(int studentId) {
        String sql = "SELECT " +
                     "COUNT(*) AS total, " +
                     "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, " +
                     "SUM(CASE WHEN status = 'Absent' THEN 1 ELSE 0 END) AS absent, " +
                     "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS onleave " +
                     "FROM Attendance WHERE student_id = ?";
        
        Map<String, Integer> summary = new HashMap<>();
        summary.put("present", 0);
        summary.put("absent", 0);
        summary.put("leave", 0);   // Key is 'leave', value comes from 'onleave' alias in SQL
        summary.put("total", 0);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    summary.put("total", rs.getInt("total"));
                    summary.put("present", rs.getInt("present"));
                    summary.put("absent", rs.getInt("absent"));
                    summary.put("leave", rs.getInt("onleave"));  // Matching SQL alias
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Always good to log
        }
        
        return summary;
    }

    
    /**
     * Get attendance summary by student ID and date range
     * 
     * @param studentId The ID of the student
     * @param startDate The start date (inclusive)
     * @param endDate The end date (inclusive)
     * @return Map containing attendance summary (present, absent, leave, total)
     */
    @Override
    public Map<String, Integer> getAttendanceSummaryByStudentIdAndDateRange(int studentId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT " +
                     "COUNT(*) AS total, " +
                     "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present, " +
                     "SUM(CASE WHEN status = 'Absent' THEN 1 ELSE 0 END) AS absent, " +
                     "SUM(CASE WHEN status = 'On Leave' THEN 1 ELSE 0 END) AS onleave " +
                     "FROM Attendance WHERE student_id = ? AND attendance_date BETWEEN ? AND ?";
        
        Map<String, Integer> summary = new HashMap<>();
        summary.put("present", 0);
        summary.put("absent", 0);
        summary.put("leave", 0);
        summary.put("total", 0);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            pstmt.setDate(2, Date.valueOf(startDate));
            pstmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    summary.put("total", rs.getInt("total"));
                    summary.put("present", rs.getInt("present"));
                    summary.put("absent", rs.getInt("absent"));
                    summary.put("leave", rs.getInt("onleave"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Recommended for debugging
        }
        
        return summary;
    }

    
    /**
     * Get attendance summary by class ID
     * 
     * @param classId The ID of the class
     * @return Map containing attendance summary (present, absent, leave, total)
     */
    @Override
    public Map<String, Integer> getAttendanceSummaryByClassId(int classId) {
        String sql = "SELECT " +
                     "COUNT(*) AS total, " +
                     "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present, " +
                     "SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END) AS absent, " +
                     "SUM(CASE WHEN a.status = 'On Leave' THEN 1 ELSE 0 END) AS onleave " +
                     "FROM Attendance a " +
                     "JOIN Users u ON a.student_id = u.user_id " +
                     "WHERE u.class_id = ?";
        
        Map<String, Integer> summary = new HashMap<>();
        summary.put("present", 0);
        summary.put("absent", 0);
        summary.put("leave", 0);
        summary.put("total", 0);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, classId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    summary.put("total", rs.getInt("total"));
                    summary.put("present", rs.getInt("present"));
                    summary.put("absent", rs.getInt("absent"));
                    summary.put("leave", rs.getInt("onleave"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Helpful for debugging
        }
        
        return summary;
    }

    
    /**
     * Get attendance summary by class ID and date range
     * 
     * @param classId The ID of the class
     * @param startDate The start date (inclusive)
     * @param endDate The end date (inclusive)
     * @return Map containing attendance summary (present, absent, leave, total)
     */
    @Override
    public Map<String, Integer> getAttendanceSummaryByClassIdAndDateRange(int classId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT " +
                     "COUNT(*) AS total, " +
                     "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present, " +
                     "SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END) AS absent, " +
                     "SUM(CASE WHEN a.status = 'On Leave' THEN 1 ELSE 0 END) AS leave " +  // Match the key name
                     "FROM Attendance a " +
                     "JOIN Users u ON a.student_id = u.user_id " +
                     "WHERE u.class_id = ? AND a.attendance_date BETWEEN ? AND ?";
        
        Map<String, Integer> summary = new HashMap<>();
        summary.put("present", 0);
        summary.put("absent", 0);
        summary.put("leave", 0);
        summary.put("total", 0);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, classId);
            pstmt.setDate(2, Date.valueOf(startDate));
            pstmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    summary.put("total", rs.getInt("total"));
                    summary.put("present", rs.getInt("present"));
                    summary.put("absent", rs.getInt("absent"));
                    summary.put("leave", rs.getInt("leave")); // Match alias
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Add this for helpful debugging
        }
        
        return summary;
    }

    
    /**
     * Check if an attendance record exists for a student on a specific date
     * 
     * @param studentId The ID of the student
     * @param date The date
     * @return true if an attendance record exists, false otherwise
     */
    @Override
    public boolean attendanceExists(int studentId, LocalDate date) {
        String sql = "SELECT COUNT(*) FROM Attendance WHERE student_id = ? AND attendance_date = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            pstmt.setDate(2, Date.valueOf(date));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Helpful for debugging
        }
        
        return false;
    }

    @Override
    public boolean attendanceExists(int studentId, String subjectCode, LocalDate date) {
        String sql = "SELECT COUNT(*) FROM attendance WHERE student_id = ? AND subject_code = ? AND attendance_date = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            stmt.setString(2, subjectCode);
            stmt.setDate(3, Date.valueOf(date));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                return count > 0; // true if attendance already exists
            }

        } catch (SQLException e) {
            e.printStackTrace(); // Log or handle the exception properly
        }

        return false;
    }

    

	@Override
	public Attendance getById(Integer id) throws SQLException {
		return findById(id);
	}

	@Override
	public List<Attendance> getAll() throws SQLException {
		return findAll();
	}

	@Override
	public Attendance getById(int id) throws SQLException {
		return findById(id);
	}
}