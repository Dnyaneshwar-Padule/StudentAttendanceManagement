package com.attendance.dao;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.attendance.models.StudentClassroomLog;

public interface StudentClassroomLogDao {

	boolean insertLog(StudentClassroomLog log);

	boolean updateLog(StudentClassroomLog log);
	
	boolean deleteLog(int logId);
	
	boolean wasStudentPresent(int studentId, LocalDate day, LocalTime from, LocalTime to);
	
	StudentClassroomLog getLastLogOfStudent(int studentId);
	
	StudentClassroomLog getTodaysLastLogOfStudent(int studentId);

	List<StudentClassroomLog> getAllLogs();

	List<StudentClassroomLog> getLogsByStudentId(int studentId);

	List<StudentClassroomLog> getLogsByStudentIdAndAcademicYear(int studentId, String academicYear);

	List<StudentClassroomLog> getTodaysAllLogsOfStudent(int studentId);

	List<StudentClassroomLog> getLogsByClassId(int classId);

	List<StudentClassroomLog> getLogsByClassIdAndAcademicYear(int classId, String academicYear);

	List<StudentClassroomLog> getLogsByStudentAndDate(int studentId, LocalDate day);

}
