package com.attendance.dao;

import java.util.List;

import com.attendance.models.Teacher;

public interface TeacherDao {

	List<Teacher> getAllTeachers();

	Teacher getTeacherById(int teacherId);

	List<Teacher> searchTeachersByName(String keyword);

	boolean updateTeacherAssignmentStatus(int teacherId, String newStatus);

	List<Teacher> getActiveTeachers();

	List<Teacher> getAllTeachersByDepartment(int departmentId);

	List<Teacher> searchTeachersByNameAndDepartment(String keyword, int departmentId);

}
