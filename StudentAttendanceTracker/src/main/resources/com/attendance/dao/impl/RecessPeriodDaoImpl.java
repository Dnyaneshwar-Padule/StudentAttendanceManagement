package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.RecessPeriodDao;
import com.attendance.models.RecessPeriod;
import com.attendance.models.Timetable;
import com.attendance.utils.DatabaseConnection;

public class RecessPeriodDaoImpl implements RecessPeriodDao {

	@Override
	public boolean isComingInRecessTime(Timetable timetable) throws SQLException {
	    String query = "SELECT 1 FROM recess_periods " +
	                   "WHERE academic_year = ? " +
	                   "AND (start_time < ? AND end_time > ?) LIMIT 1";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query)) {

	        stmt.setString(1, timetable.getAcademicYear());
	        stmt.setTime(2, Time.valueOf(timetable.getEndTime()));   // class endTime > recess start
	        stmt.setTime(3, Time.valueOf(timetable.getStartTime())); // class startTime < recess end

	        ResultSet rs = stmt.executeQuery();
	        return rs.next(); // returns true if any recess period overlaps
	    }
	}

	
    // Create
	@Override
    public boolean addRecessPeriod(RecessPeriod period) throws SQLException {
        String sql = "INSERT INTO recess_periods (start_time, end_time, academic_year) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTime(1, Time.valueOf( period.getStartTime()));
            ps.setTime(2, Time.valueOf( period.getEndTime()));
            ps.setString(3, period.getAcademicYear());

            return ps.executeUpdate() > 0;
        }
    }
	
	@Override
	public LocalTime getRecessEndTimeForAcademicYear(String academicYear) {
	    String sql = """
	        SELECT end_time 
	        FROM recess_periods 
	        WHERE academic_year = ? 
	          AND start_time >= TIME '12:00:00' 
	          AND start_time < TIME '13:00:00' 
	        LIMIT 1
	    """;

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setString(1, academicYear);

	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                Time endTime = rs.getTime("end_time");
	                return endTime.toLocalTime();  // ✅ SQL Time → Java LocalTime
	            }
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return LocalTime.NOON; // 🔁 Fallback if no record found
	}


    // Get all by academic year
	@Override
    public List<RecessPeriod> getRecessPeriodsByYear(String academicYear) throws SQLException {
        List<RecessPeriod> list = new ArrayList<>();
        String sql = "SELECT * FROM recess_periods WHERE academic_year = ? ORDER BY start_time";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, academicYear);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapRowToRecessPeriod(rs));
            }
        }
        return list;
    }

    // Get all
	@Override
    public List<RecessPeriod> getAllRecessPeriods() throws SQLException {
        List<RecessPeriod> list = new ArrayList<>();
        String sql = "SELECT * FROM recess_periods ORDER BY academic_year, start_time";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(mapRowToRecessPeriod(rs));
            }
        }
        return list;
    }

    // Update
	@Override
    public boolean updateRecessPeriod(RecessPeriod period) throws SQLException {
        String sql = "UPDATE recess_periods SET start_time = ?, end_time = ?, academic_year = ? WHERE recess_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTime(1, Time.valueOf( period.getStartTime()));
            ps.setTime(2, Time.valueOf(period.getEndTime()));
            ps.setString(3, period.getAcademicYear());
            ps.setInt(4, period.getRecessId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete
	@Override
    public boolean deleteRecessPeriod(int recessId) throws SQLException {
        String sql = "DELETE FROM recess_periods WHERE recess_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, recessId);
            return ps.executeUpdate() > 0;
        }
    }

    // Helper: map row to object
    private RecessPeriod mapRowToRecessPeriod(ResultSet rs) throws SQLException {
        RecessPeriod period = new RecessPeriod();
        period.setRecessId(rs.getInt("recess_id"));
        period.setStartTime(rs.getTime("start_time").toLocalTime());
        period.setEndTime(rs.getTime("end_time").toLocalTime());
        period.setAcademicYear(rs.getString("academic_year"));
        return period;
    }
}
