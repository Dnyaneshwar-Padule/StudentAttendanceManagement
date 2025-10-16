package com.attendance.dao;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;

import com.attendance.models.Timetable;

public interface TimetableDao {

	boolean addTimetableEntry(Timetable entry) throws SQLException;

	List<Timetable> getTimetableByClass(int classId, String academicYear) throws SQLException;

	List<Timetable> getTimetableByTeacher(int teacherId, String academicYear) throws SQLException;

	boolean updateTimetableEntry(Timetable entry) throws SQLException;

	boolean deleteTimetableEntry(int timetableId) throws SQLException;

	Timetable getCurrentLectureForStudent(int studentId);

	Timetable getNextLectureForStudent(int studentId);

	Timetable getById(int timetableId);

	boolean isTeacherAvailable(String subjectCode, int classId, LocalTime startTime, LocalTime endTime,
			String dayOfWeek, String academicYear);

	Timetable getCurrentLectureByTeacherId(int teacherId, String academicYear);

	Timetable getNextLectureByTeacherId(int teacherId, String academicYear);

	boolean isTimeSlotAvailable(int classId, String dayOfWeek, LocalTime startTime, LocalTime endTime,
			String academicYear, String batchName);

	List<Timetable> getTimetablesBeforeNowForClass(int classId, String academicYear, LocalTime now);

}
