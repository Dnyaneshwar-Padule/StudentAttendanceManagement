package com.attendance.dao;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;

import com.attendance.models.RecessPeriod;
import com.attendance.models.Timetable;

public interface RecessPeriodDao {

	boolean addRecessPeriod(RecessPeriod period) throws SQLException;

	List<RecessPeriod> getRecessPeriodsByYear(String academicYear) throws SQLException;

	List<RecessPeriod> getAllRecessPeriods() throws SQLException;

	boolean updateRecessPeriod(RecessPeriod period) throws SQLException;

	boolean deleteRecessPeriod(int recessId) throws SQLException;

	boolean isComingInRecessTime(Timetable timetable) throws SQLException;

	LocalTime getRecessEndTimeForAcademicYear(String academicYear);


}
