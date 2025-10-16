package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.TeacherDao;
import com.attendance.models.Teacher;
import com.attendance.utils.DatabaseConnection;

public class TeacherDaoImpl implements TeacherDao {

    // 🔹 1️⃣ Fetch All Teachers (Including HODs)
    @Override
    public List<Teacher> getAllTeachers() {
        List<Teacher> teachers = new ArrayList<>();
        String query = "SELECT u.user_id AS teacher_id, u.full_name, u.email, u.phone, u.status, " +
                "d.department_name, (CASE WHEN d.hod_id = u.user_id THEN TRUE ELSE FALSE END) AS is_hod, " +
                "(CASE WHEN c.class_teacher_id = u.user_id THEN TRUE ELSE FALSE END) AS is_class_teacher, " +
                "COALESCE(string_agg(t.subject_code, ', '), '') AS assigned_subjects " +
                "FROM Users u " +
                "LEFT JOIN Departments d ON d.hod_id = u.user_id OR d.department_id IN " +
                "(SELECT department_id FROM Classes WHERE class_teacher_id = u.user_id) " +
                "LEFT JOIN Classes c ON c.class_teacher_id = u.user_id " +
                "LEFT JOIN TeacherAssignments t ON t.teacher_id = u.user_id " +
                "WHERE u.role = 'Teacher' OR u.role = 'HOD' " +
                "GROUP BY u.user_id, u.full_name, u.email, u.phone, u.status, d.department_name, d.hod_id, c.class_teacher_id";
        
        try (Connection conn = DatabaseConnection.getConnection();
        		PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Teacher teacher = mapResultSetToTeacher(rs);
                teachers.add(teacher);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teachers;
    }
    
    @Override
    public List<Teacher> getAllTeachersByDepartment(int departmentId) {
        List<Teacher> teachers = new ArrayList<>();
        String query = """
                SELECT u.user_id AS teacher_id, u.full_name, u.email, u.phone, u.status, 
                       d.department_name, 
                       (CASE WHEN d.hod_id = u.user_id THEN TRUE ELSE FALSE END) AS is_hod, 
                       (CASE WHEN c.class_teacher_id = u.user_id THEN TRUE ELSE FALSE END) AS is_class_teacher, 
                       COALESCE(string_agg(t.subject_code, ', '), '') AS assigned_subjects 
                FROM Users u 
                LEFT JOIN Departments d ON d.department_id = ? 
                LEFT JOIN Classes c ON c.department_id = d.department_id AND c.class_teacher_id = u.user_id
                LEFT JOIN TeacherAssignments t ON t.teacher_id = u.user_id 
                WHERE u.role = 'Teacher'  
                  AND (d.hod_id = u.user_id OR c.class_teacher_id = u.user_id OR t.teacher_id = u.user_id )
                GROUP BY u.user_id, u.full_name, u.email, u.phone, u.status, d.department_name, d.hod_id, c.class_teacher_id
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Teacher teacher = mapResultSetToTeacher(rs);
                    teachers.add(teacher);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teachers;
    }


    // 🔹 2️⃣ Fetch Teacher by ID
    @Override
    public Teacher getTeacherById(int teacherId) {
        String query = "SELECT u.user_id AS teacher_id, u.full_name, u.email, u.phone, u.status, " +
                "d.department_name, (CASE WHEN d.hod_id = u.user_id THEN TRUE ELSE FALSE END) AS is_hod, " +
                "(CASE WHEN c.class_teacher_id = u.user_id THEN TRUE ELSE FALSE END) AS is_class_teacher, " +
                "COALESCE(string_agg(t.subject_code, ', '), '') AS assigned_subjects " +
                "FROM Users u " +
                "LEFT JOIN Departments d ON d.hod_id = u.user_id OR d.department_id IN " +
                "(SELECT department_id FROM Classes WHERE class_teacher_id = u.user_id) " +
                "LEFT JOIN Classes c ON c.class_teacher_id = u.user_id " +
                "LEFT JOIN TeacherAssignments t ON t.teacher_id = u.user_id " +
                "WHERE u.user_id = ? " +
                "GROUP BY u.user_id, u.full_name, u.email, u.phone, u.status, d.department_name, d.hod_id, c.class_teacher_id";
        
        try ( Connection conn = DatabaseConnection.getConnection();
        		PreparedStatement ps = conn.prepareStatement(query);) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTeacher(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 🔹 3️⃣ Search Teacher by Name (Case-Insensitive)
    @Override
    public List<Teacher> searchTeachersByName(String keyword) {
        List<Teacher> teachers = new ArrayList<>();
        String query = "SELECT u.user_id AS teacher_id, u.full_name, u.email, u.phone, u.status, " +
                "d.department_name, (CASE WHEN d.hod_id = u.user_id THEN TRUE ELSE FALSE END) AS is_hod, " +
                "(CASE WHEN c.class_teacher_id = u.user_id THEN TRUE ELSE FALSE END) AS is_class_teacher, " +
                "COALESCE(string_agg(t.subject_code, ', '), '') AS assigned_subjects " +
                "FROM Users u " +
                "LEFT JOIN Departments d ON d.hod_id = u.user_id OR d.department_id IN " +
                "(SELECT department_id FROM Classes WHERE class_teacher_id = u.user_id) " +
                "LEFT JOIN Classes c ON c.class_teacher_id = u.user_id " +
                "LEFT JOIN TeacherAssignments t ON t.teacher_id = u.user_id " +
                "WHERE (u.role = 'Teacher' OR u.role = 'HOD') AND LOWER(u.full_name) LIKE ? " +
                "GROUP BY u.user_id, u.full_name, u.email, u.phone, u.status, d.department_name, d.hod_id, c.class_teacher_id";
       
        try (	Connection conn = DatabaseConnection.getConnection();
        		PreparedStatement ps = conn.prepareStatement(query);) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    teachers.add(mapResultSetToTeacher(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teachers;
    }
    
    @Override
    public List<Teacher> searchTeachersByNameAndDepartment(String keyword, int departmentId) {
        List<Teacher> teachers = new ArrayList<>();
        String query = """
                SELECT u.user_id AS teacher_id, u.full_name, u.email, u.phone, u.status, 
                       d.department_name, 
                       (CASE WHEN d.hod_id = u.user_id THEN TRUE ELSE FALSE END) AS is_hod, 
                       (CASE WHEN c.class_teacher_id = u.user_id THEN TRUE ELSE FALSE END) AS is_class_teacher, 
                       COALESCE(string_agg(t.subject_code, ', '), '') AS assigned_subjects 
                FROM Users u 
                LEFT JOIN Departments d ON d.department_id = ? 
                LEFT JOIN Classes c ON c.department_id = d.department_id AND c.class_teacher_id = u.user_id
                LEFT JOIN TeacherAssignments t ON t.teacher_id = u.user_id 
                WHERE (u.role = 'Teacher' OR u.role = 'HOD') 
                  AND (d.hod_id = u.user_id OR c.class_teacher_id = u.user_id) 
                  AND LOWER(u.full_name) LIKE ?
                GROUP BY u.user_id, u.full_name, u.email, u.phone, u.status, d.department_name, d.hod_id, c.class_teacher_id
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, departmentId);
            ps.setString(2, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    teachers.add(mapResultSetToTeacher(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teachers;
    }


    // 🔹 4️⃣ Activate/Deactivate Teacher Assignment
    @Override
    public boolean updateTeacherAssignmentStatus(int teacherId, String newStatus) {
        String query = "UPDATE TeacherAssignments SET status = ? WHERE teacher_id = ?";

        try (	Connection conn = DatabaseConnection.getConnection();
        		PreparedStatement ps = conn.prepareStatement(query);) {
            ps.setString(1, newStatus);
            ps.setInt(2, teacherId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 🔹 5️⃣ Get All Active Teachers
    @Override
    public List<Teacher> getActiveTeachers() {
        List<Teacher> teachers = new ArrayList<>();
        String query = "SELECT u.user_id AS teacher_id, u.full_name, u.email, u.phone, u.status, " +
                "d.department_name, (CASE WHEN d.hod_id = u.user_id THEN TRUE ELSE FALSE END) AS is_hod, " +
                "(CASE WHEN c.class_teacher_id = u.user_id THEN TRUE ELSE FALSE END) AS is_class_teacher, " +
                "COALESCE(string_agg(t.subject_code, ', '), '') AS assigned_subjects " +
                "FROM Users u " +
                "LEFT JOIN Departments d ON d.hod_id = u.user_id OR d.department_id IN " +
                "(SELECT department_id FROM Classes WHERE class_teacher_id = u.user_id) " +
                "LEFT JOIN Classes c ON c.class_teacher_id = u.user_id " +
                "LEFT JOIN TeacherAssignments t ON t.teacher_id = u.user_id " +
                "WHERE (u.role = 'Teacher' OR u.role = 'HOD') AND u.status = 'Active' " +
                "GROUP BY u.user_id, u.full_name, u.email, u.phone, u.status, d.department_name, d.hod_id, c.class_teacher_id";
        
        try (	Connection conn = DatabaseConnection.getConnection();
        		PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                teachers.add(mapResultSetToTeacher(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teachers;
    }

    // 🔹 Helper method to map ResultSet to Teacher Object
    private Teacher mapResultSetToTeacher(ResultSet rs) throws SQLException {
        Teacher teacher = new Teacher();
        teacher.setTeacherId(rs.getInt("teacher_id"));
        teacher.setFullName(rs.getString("full_name"));
        teacher.setEmail(rs.getString("email"));
        teacher.setPhone(rs.getString("phone"));
        teacher.setStatus(rs.getString("status"));
        teacher.setDepartmentName(rs.getString("department_name"));
        teacher.setIsHod(rs.getBoolean("is_hod"));
        teacher.setIsClassTeacher(rs.getBoolean("is_class_teacher"));
        teacher.setAssignedSubjects(rs.getString("assigned_subjects"));
        return teacher;
    }
}
