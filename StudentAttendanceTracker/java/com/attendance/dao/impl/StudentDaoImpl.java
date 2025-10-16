package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.StudentDao;
import com.attendance.models.Student;
import com.attendance.utils.DatabaseConnection;

public class StudentDaoImpl implements StudentDao{

    private Connection conn;

    public StudentDaoImpl() {
        try {
			this.conn = DatabaseConnection.getConnection();
		} catch (SQLException e) {
			e.printStackTrace();
		}
    }

    /**
     * Fetch a student by user ID
     */
    @Override
    public Student getStudentById(int userId) {
        String query = """
                SELECT u.user_id, u.full_name, u.email, u.phone, u.address, u.status AS user_status, u.role AS user_role,
                       u.created_at AS user_created_date, u.updated_at AS user_updated_date,
                       er.request_id AS enrollment_request_id, er.request_status, er.requested_at, er.reviewed_at, er.approved_by,
                       se.enrollment_id AS student_enrollment_id, se.academic_year, se.class_id, se.semester, 
                       se.created_at AS student_enrollment_date, se.status AS student_enrollment_status, se.roll_number
                FROM Users u
                LEFT JOIN EnrollmentRequests er ON u.user_id = er.user_id
                LEFT JOIN StudentEnrollments se ON u.user_id = se.student_id
                WHERE u.user_id = ?
                AND u.role = 'Student'
                AND se.enrollment_id IS NOT NULL;
                """;

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapResultSetToStudent(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    
    @Override
    public Student getStudentByEnrollmentId(String enrollmentId) {
    	String query = """
                SELECT u.user_id, u.full_name, u.email, u.phone, u.address, u.status AS user_status, u.role AS user_role,
                       u.created_at AS user_created_date, u.updated_at AS user_updated_date,
                       er.request_id AS enrollment_request_id, er.request_status, er.requested_at, er.reviewed_at, er.approved_by,
                       se.enrollment_id AS student_enrollment_id, se.academic_year, se.class_id, se.semester, 
                       se.created_at AS student_enrollment_date, se.status AS student_enrollment_status, se.roll_number
                FROM Users u
                LEFT JOIN EnrollmentRequests er ON u.user_id = er.user_id
                LEFT JOIN StudentEnrollments se ON u.user_id = se.student_id
                WHERE se.enrollment_id = ?
                AND u.role = 'Student';
                """;
    	
    	try (PreparedStatement ps = conn.prepareStatement(query)) {
    		ps.setString(1, enrollmentId);
    		ResultSet rs = ps.executeQuery();
    		
    		if (rs.next()) {
    			return mapResultSetToStudent(rs);
    		}
    	} catch (SQLException e) {
    		e.printStackTrace();
    	}
    	return null;
    }

    /**
     * Search students by name or enrollment ID
     */
    @Override
    public List<Student> searchStudents(String query) {
        List<Student> students = new ArrayList<>();
        String sql = """
                SELECT u.user_id, u.full_name, u.email, u.phone, u.address, u.status AS user_status, u.role AS user_role,
                       u.created_at AS user_created_date, u.updated_at AS user_updated_date,
                       er.request_id AS enrollment_request_id, er.request_status, er.requested_at, er.reviewed_at, er.approved_by,
                       se.enrollment_id AS student_enrollment_id, se.academic_year, se.class_id, se.semester, 
                       se.created_at AS student_enrollment_date, se.status AS student_enrollment_status, se.roll_number
                FROM Users u
                LEFT JOIN EnrollmentRequests er ON u.user_id = er.user_id
                LEFT JOIN StudentEnrollments se ON u.user_id = se.student_id
                WHERE LOWER(u.full_name) LIKE LOWER(?) OR se.enrollment_id LIKE ?
                AND u.role = 'Student'
                AND se.enrollment_id IS NOT NULL;
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + query + "%");
            ps.setString(2, "%" + query + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    @Override
    public List<Student> searchStudentsInDepartmentAndAcademicYear(String query, int departmentId, String academicYear) {
        List<Student> students = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT u.user_id, u.full_name, u.email, u.phone, u.address, 
                       u.status AS user_status, u.role AS user_role, 
                       u.created_at AS user_created_date, u.updated_at AS user_updated_date, 
                       er.request_id AS enrollment_request_id, er.request_status, er.requested_at, 
                       er.reviewed_at, er.approved_by, 
                       c.class_id, c.department_id, 
                       se.enrollment_id AS student_enrollment_id, se.academic_year, 
                       se.class_id, se.semester, se.created_at AS student_enrollment_date, 
                       se.status AS student_enrollment_status, se.roll_number 
                FROM Users u
                LEFT JOIN EnrollmentRequests er ON u.user_id = er.user_id
                LEFT JOIN Classes c ON er.class_id = c.class_id
                LEFT JOIN StudentEnrollments se ON u.user_id = se.student_id
                WHERE (LOWER(u.full_name) LIKE LOWER(?) OR se.enrollment_id::TEXT LIKE ?)
                  AND u.role = 'Student'
                  AND se.enrollment_id IS NOT NULL
                  AND c.department_id = ?
                """);

        if (academicYear != null) {
            sql.append(" AND se.academic_year = ?");
        }

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int index = 1;
            ps.setString(index++, "%" + query + "%");
            ps.setString(index++, "%" + query + "%");
            ps.setInt(index++, departmentId);
            if (academicYear != null) {
                ps.setString(index, academicYear);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    @Override
    public List<Student> getStudentsInClassAndAcademicYear(int classId, String academicYear) {
        List<Student> students = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT u.user_id, u.full_name, u.email, u.phone, u.address, 
                       u.status AS user_status, u.role AS user_role, 
                       u.created_at AS user_created_date, u.updated_at AS user_updated_date, 
                       er.request_id AS enrollment_request_id, er.request_status, er.requested_at, 
                       er.reviewed_at, er.approved_by, 
                       c.class_id, c.class_name, 
                       se.enrollment_id AS student_enrollment_id, se.academic_year, 
                       se.class_id, se.semester, se.created_at AS student_enrollment_date, 
                       se.status AS student_enrollment_status, se.roll_number 
                FROM Users u
                LEFT JOIN EnrollmentRequests er ON u.user_id = er.user_id
                LEFT JOIN Classes c ON er.class_id = c.class_id
                LEFT JOIN StudentEnrollments se ON u.user_id = se.student_id
                WHERE u.role = 'Student'
                  AND se.enrollment_id IS NOT NULL
                  AND c.class_id = ?
                """);

        if (academicYear != null) {
            sql.append(" AND se.academic_year = ?");
        }

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int index = 1;
            ps.setInt(index++, classId);
            if (academicYear != null) {
                ps.setString(index, academicYear);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }


    @Override
    public List<Student> getStudentsInDepartmentAndAcademicYear(int departmentId, String academicYear) {
        List<Student> students = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT u.user_id, u.full_name, u.email, u.phone, u.address, 
                       u.status AS user_status, u.role AS user_role, 
                       u.created_at AS user_created_date, u.updated_at AS user_updated_date, 
                       er.request_id AS enrollment_request_id, er.request_status, er.requested_at, 
                       er.reviewed_at, er.approved_by, 
                       c.class_id, c.class_name, 
                       se.enrollment_id AS student_enrollment_id, se.academic_year, 
                       se.class_id, se.semester, se.created_at AS student_enrollment_date, 
                       se.status AS student_enrollment_status, se.roll_number 
                FROM Users u
                LEFT JOIN EnrollmentRequests er ON u.user_id = er.user_id
                LEFT JOIN Classes c ON er.class_id = c.class_id
                LEFT JOIN StudentEnrollments se ON u.user_id = se.student_id
                WHERE u.role = 'Student'
                  AND se.enrollment_id IS NOT NULL
                  AND c.department_id = ?
                """);

        if (academicYear != null) {
            sql.append(" AND se.academic_year = ?");
        }

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int index = 1;
            ps.setInt(index++, departmentId);
            if (academicYear != null) {
                ps.setString(index, academicYear);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    
    @Override
    public List<Student> searchStudentsInClassAndAcademicYear(String query, int classId, String academicYear) {
        List<Student> students = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT u.user_id, u.full_name, u.email, u.phone, u.address, 
                       u.status AS user_status, u.role AS user_role, 
                       u.created_at AS user_created_date, u.updated_at AS user_updated_date, 
                       er.request_id AS enrollment_request_id, er.request_status, er.requested_at, 
                       er.reviewed_at, er.approved_by, 
                       c.class_id, c.class_name, 
                       se.enrollment_id AS student_enrollment_id, se.academic_year, 
                       se.class_id, se.semester, se.created_at AS student_enrollment_date, 
                       se.status AS student_enrollment_status, se.roll_number 
                FROM Users u
                LEFT JOIN EnrollmentRequests er ON u.user_id = er.user_id
                LEFT JOIN Classes c ON er.class_id = c.class_id
                LEFT JOIN StudentEnrollments se ON u.user_id = se.student_id
                WHERE (LOWER(u.full_name) LIKE LOWER(?) OR se.enrollment_id::TEXT LIKE ?)
                  AND u.role = 'Student'
                  AND se.enrollment_id IS NOT NULL
                  AND c.class_id = ?
                """);

        if (academicYear != null) {
            sql.append(" AND se.academic_year = ?");
        }

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int index = 1;
            ps.setString(index++, "%" + query + "%");
            ps.setString(index++, "%" + query + "%");
            ps.setInt(index++, classId);
            if (academicYear != null) {
                ps.setString(index, academicYear);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }


    
    /**
     * List all students with optional filters
     */
    @Override
    public List<Student> getAllStudents(String academicYear, Integer classId) {
        List<Student> students = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT u.user_id, u.full_name, u.email, u.phone, u.address, u.status AS user_status, u.role AS user_role,
                       u.created_at AS user_created_date, u.updated_at AS user_updated_date,
                       er.request_id AS enrollment_request_id, er.request_status, er.requested_at, er.reviewed_at, er.approved_by,
                       se.enrollment_id AS student_enrollment_id, se.academic_year, se.class_id, se.semester, 
                       se.created_at AS student_enrollment_date, se.status AS student_enrollment_status, se.roll_number
                FROM Users u
                LEFT JOIN EnrollmentRequests er ON u.user_id = er.user_id
                LEFT JOIN StudentEnrollments se ON u.user_id = se.student_id
                WHERE 1=1
                AND u.role = 'Student'
                AND se.enrollment_id IS NOT NULL
                """);

        if (academicYear != null) sql.append(" AND se.academic_year = ?");
        if (classId != null) sql.append(" AND se.class_id = ?");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int index = 1;
            if (academicYear != null) ps.setString(index++, academicYear);
            if (classId != null) ps.setInt(index, classId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    /**
     * Helper method to map ResultSet to Student object
     */
    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setUserId(rs.getInt("user_id"));
        student.setName(rs.getString("full_name"));
        student.setEmail(rs.getString("email"));
        student.setPhone(rs.getString("phone"));
        student.setAddress(rs.getString("address"));
        student.setUserStatus(rs.getString("user_status"));
        student.setUserRole(rs.getString("user_role"));
        student.setUserCreatedDate(rs.getTimestamp("user_created_date"));
        student.setUserUpdatedDate(rs.getTimestamp("user_updated_date"));
        student.setEnrollmentRequestId(rs.getInt("enrollment_request_id"));
        student.setEnrollmentRequestStatus(rs.getString("request_status"));
        student.setEnrollmentRequestRequestedAt(rs.getTimestamp("requested_at"));
        student.setEnrollmentRequestReviewedAt(rs.getTimestamp("reviewed_at"));
        student.setApprovedBy(rs.getObject("approved_by") != null ? rs.getInt("approved_by") : null);
        student.setStudentEnrollmentId(rs.getString("student_enrollment_id"));
        student.setAcademicYear(rs.getString("academic_year"));
        student.setClassId(rs.getInt("class_id"));
        student.setSemester(rs.getString("semester"));
        student.setStudentEnrollmentDate(rs.getTimestamp("student_enrollment_date"));
        student.setStudentEnrollmentStatus(rs.getString("student_enrollment_status"));
        student.setStudentRollNumber(rs.getObject("roll_number") != null ? rs.getInt("roll_number") : null);

        return student;
    }
}
