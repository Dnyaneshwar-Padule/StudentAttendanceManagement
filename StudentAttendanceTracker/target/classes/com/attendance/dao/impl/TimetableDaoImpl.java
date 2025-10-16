package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.attendance.dao.TimetableDao;
import com.attendance.models.Timetable;
import com.attendance.utils.DatabaseConnection;

import jakarta.annotation.Nullable;

public class TimetableDaoImpl implements TimetableDao {

	@Override
	public List<Timetable> getTimetablesBeforeNowForClass(int classId, String academicYear, LocalTime now) {
	    List<Timetable> timetables = new ArrayList<>();

	    // Get today's day name in "Monday", "Tuesday" format
	    String dayOfWeek = LocalDate.now().getDayOfWeek().toString(); // e.g., MONDAY
	    dayOfWeek = dayOfWeek.charAt(0) + dayOfWeek.substring(1).toLowerCase(); // => "Monday"

	    String sql = "SELECT * FROM timetable WHERE class_id = ? AND academic_year = ? AND day_of_week = ? AND end_time < ? ORDER BY start_time";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setInt(1, classId);
	        ps.setString(2, academicYear);
	        ps.setString(3, dayOfWeek);
	        ps.setTime(4, Time.valueOf(now));

	        ResultSet rs = ps.executeQuery();
	        while (rs.next()) {
	            timetables.add(mapRow(rs));
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return timetables;
	}

	
	@Override
	public Timetable getById(int timetableId) {
		String sql = "SELECT * from timetable WHERE timetable_id = ?";
		
		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)){
			
			ps.setInt(1, timetableId);
			ResultSet rs = ps.executeQuery();
            if (rs.next()) {
            	return (mapRow(rs));
            }
            else {
            	return null;
            }
			
		}catch(Exception e) {
			e.printStackTrace();
			return null;
		}
		
	}
	
	@Override
    public boolean addTimetableEntry(Timetable entry) throws SQLException {
        String sql = "INSERT INTO timetable (class_id, subject_code, day_of_week, start_time, end_time, room, batch_name, academic_year) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, entry.getClassId());
            ps.setString(2, entry.getSubjectCode());
            ps.setString(3, entry.getDayOfWeek());
            ps.setTime(4, Time.valueOf( entry.getStartTime() ));
            ps.setTime(5, Time.valueOf( entry.getEndTime() ));
            ps.setString(6, entry.getRoom());
            ps.setString(7, entry.getBatchName());
            ps.setString(8, entry.getAcademicYear());

            return ps.executeUpdate() > 0;
        }
        catch(Exception e) {
        	e.printStackTrace();
        	return false;
        }
    }

	@Override
    public List<Timetable> getTimetableByClass(int classId, String academicYear) throws SQLException {
        List<Timetable> list = new ArrayList<>();
        String sql = "SELECT * FROM timetable WHERE class_id = ? AND academic_year = ? ORDER BY day_of_week, start_time";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, classId);
            ps.setString(2, academicYear);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

	@Override
	public List<Timetable> getTimetableByTeacher(int teacherId, String academicYear) throws SQLException {
	    List<Timetable> list = new ArrayList<>();

	    String sql = "SELECT t.* FROM timetable t " +
	                 "JOIN teacherassignments ta ON t.subject_code = ta.subject_code " +
	                 "AND t.class_id = ta.class_id AND t.academic_year = ta.academic_year " +
	                 "WHERE ta.teacher_id = ? AND t.academic_year = ? " +
	                 "ORDER BY t.day_of_week, t.start_time";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setInt(1, teacherId);
	        ps.setString(2, academicYear);
	        ResultSet rs = ps.executeQuery();

	        while (rs.next()) {
	            list.add(mapRow(rs)); // Assumes mapRow(ResultSet) exists and maps Timetable object properly
	        }
	    }

	    return list;
	}


	@Override
    public boolean updateTimetableEntry(Timetable entry) throws SQLException {
        String sql = "UPDATE timetable SET class_id = ?, subject_code = ?, day_of_week = ?, start_time = ?, end_time = ?, room = ?, batch_name = ?, academic_year = ? " +
                     "WHERE timetable_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, entry.getClassId());
            ps.setString(2, entry.getSubjectCode());
            ps.setString(3, entry.getDayOfWeek());
            ps.setTime(4, Time.valueOf( entry.getStartTime() ));
            ps.setTime(5, Time.valueOf( entry.getEndTime() ));
            ps.setString(6, entry.getRoom());
            ps.setString(7, entry.getBatchName());
            ps.setString(8, entry.getAcademicYear());
            ps.setInt(9, entry.getTimetableId());

            return ps.executeUpdate() > 0;
        }catch(Exception e) {
        	e.printStackTrace();
        	return false;
        }
    }

	@Override
    public boolean deleteTimetableEntry(int timetableId) throws SQLException {
        String sql = "DELETE FROM timetable WHERE timetable_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, timetableId);
            return ps.executeUpdate() > 0;
        }
    }

	@Override
	public Timetable getCurrentLectureByTeacherId(int teacherId, String academicYear) {
	    String sql = "SELECT t.* FROM timetable t " +
	                 "JOIN teacherassignments ta ON t.subject_code = ta.subject_code " +
	                 "AND t.class_id = ta.class_id AND t.academic_year = ta.academic_year " +
	                 "WHERE ta.teacher_id = ? AND t.academic_year = ? " +
	                 "AND t.day_of_week = ? " +
	                 "AND t.start_time <= ? AND t.end_time >= ? " +
	                 "ORDER BY t.start_time ASC LIMIT 1";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        LocalTime now = LocalTime.now();
	        String currentDay = LocalDate.now().getDayOfWeek()
	                                .getDisplayName(TextStyle.FULL, Locale.ENGLISH);

	        ps.setInt(1, teacherId);
	        ps.setString(2, academicYear);
	        ps.setString(3, currentDay);
	        ps.setTime(4, Time.valueOf(now));
	        ps.setTime(5, Time.valueOf(now));

	        ResultSet rs = ps.executeQuery();
	        if (rs.next()) {
	            return mapRow(rs);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return null;
	}


	@Override
	public Timetable getNextLectureByTeacherId(int teacherId, String academicYear) {
	    String sql = "SELECT t.* FROM timetable t " +
	                 "JOIN teacherassignments ta ON t.subject_code = ta.subject_code " +
	                 "AND t.class_id = ta.class_id AND t.academic_year = ta.academic_year " +
	                 "WHERE ta.teacher_id = ? AND t.academic_year = ? " +
	                 "AND t.day_of_week = ? " +
	                 "AND t.start_time > ? " +
	                 "ORDER BY t.start_time ASC LIMIT 1";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        LocalTime now = LocalTime.now();
	        String currentDay = LocalDate.now().getDayOfWeek()
	                                .getDisplayName(TextStyle.FULL, Locale.ENGLISH);

	        ps.setInt(1, teacherId);
	        ps.setString(2, academicYear);
	        ps.setString(3, currentDay);
	        ps.setTime(4, Time.valueOf(now));

	        ResultSet rs = ps.executeQuery();
	        if (rs.next()) {
	            return mapRow(rs);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return null;
	}


	@Override
	public Timetable getCurrentLectureForStudent(int studentId) {
	    String day = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
	    LocalTime now = LocalTime.now();

	    String batchName = null;
	    int classId = 0;
	    String academicYear = null;

	    try (Connection conn = DatabaseConnection.getConnection()) {

	        // 1. Get class_id, roll_number, academic_year from student_enrollments
	        String query1 = "SELECT class_id, roll_number, academic_year FROM studentenrollments WHERE student_id = ?";
	        try (PreparedStatement ps = conn.prepareStatement(query1)) {
	            ps.setInt(1, studentId);
	            ResultSet rs = ps.executeQuery();
	            if (rs.next()) {
	                classId = rs.getInt("class_id");
	                int roll = rs.getInt("roll_number");
	                academicYear = rs.getString("academic_year");

	                // 2. Get batch name based on roll number
	                String query2 = "SELECT batch_name FROM student_batches WHERE class_id = ? AND ? BETWEEN from_roll AND to_roll";
	                try (PreparedStatement ps2 = conn.prepareStatement(query2)) {
	                    ps2.setInt(1, classId);
	                    ps2.setInt(2, roll);
	                    ResultSet rs2 = ps2.executeQuery();
	                    if (rs2.next()) {
	                        batchName = rs2.getString("batch_name");
	                    }
	                }
	            }
	        }

	        // 3. Query for current lecture
	        String timetableQuery = "SELECT * FROM timetable WHERE class_id = ? AND academic_year = ? AND day_of_week = ? " +
	                                "AND start_time <= ? AND end_time >= ? " +
	                                "AND (batch_name = '' OR batch_name = ?) ORDER BY start_time ASC LIMIT 1";
	        try (PreparedStatement ps = conn.prepareStatement(timetableQuery)) {
	            ps.setInt(1, classId);
	            ps.setString(2, academicYear);
	            ps.setString(3, day);
	            ps.setTime(4, Time.valueOf(now));
	            ps.setTime(5, Time.valueOf(now));
	            ps.setString(6, batchName);

	            ResultSet rs = ps.executeQuery();
	            if (rs.next()) {
	                return mapRow(rs);
	            }
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return null;
	}

	@Override
	public Timetable getNextLectureForStudent(int studentId) {
	    String day = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
	    LocalTime now = LocalTime.now();

	    String batchName = null;
	    int classId = 0;
	    String academicYear = null;

	    try (Connection conn = DatabaseConnection.getConnection()) {

	        String query1 = "SELECT class_id, roll_number, academic_year FROM studentenrollments WHERE student_id = ?";
	        try (PreparedStatement ps = conn.prepareStatement(query1)) {
	            ps.setInt(1, studentId);
	            ResultSet rs = ps.executeQuery();
	            if (rs.next()) {
	                classId = rs.getInt("class_id");
	                int roll = rs.getInt("roll_number");
	                academicYear = rs.getString("academic_year");

	                String query2 = "SELECT batch_name FROM student_batches WHERE class_id = ? AND ? BETWEEN from_roll AND to_roll";
	                try (PreparedStatement ps2 = conn.prepareStatement(query2)) {
	                    ps2.setInt(1, classId);
	                    ps2.setInt(2, roll);
	                    ResultSet rs2 = ps2.executeQuery();
	                    if (rs2.next()) {
	                        batchName = rs2.getString("batch_name");
	                    }
	                }
	            }
	        }
	        
	        String timetableQuery = "SELECT * FROM timetable WHERE class_id = ? AND academic_year = ? AND day_of_week = ? " +
	                                "AND start_time > ? " +
	                                "AND (batch_name = '' OR batch_name = ?) ORDER BY start_time ASC LIMIT 1";
	        try (PreparedStatement ps = conn.prepareStatement(timetableQuery)) {
	            ps.setInt(1, classId);
	            ps.setString(2, academicYear);
	            ps.setString(3, day);
	            ps.setTime(4, Time.valueOf(now));
	            ps.setString(5, batchName);

	            ResultSet rs = ps.executeQuery();
	            if (rs.next()) {
	                return mapRow(rs);
	            }
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return null;
	}

	@Override
	public boolean isTeacherAvailable(String subjectCode, int classId, LocalTime startTime, LocalTime endTime, String dayOfWeek, String academicYear) {
	    String teacherQuery = "SELECT teacher_id FROM teacherassignments " +
	                          "WHERE subject_code = ? AND class_id = ? AND academic_year = ? AND status = 'Active'";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement teacherStmt = conn.prepareStatement(teacherQuery)) {

	        teacherStmt.setString(1, subjectCode);
	        teacherStmt.setInt(2, classId);
	        teacherStmt.setString(3, academicYear);

	        ResultSet teacherRs = teacherStmt.executeQuery();
	        if (teacherRs.next()) {
	            int teacherId = teacherRs.getInt("teacher_id");

	            // Now check if this teacher has a conflicting class
	            String availabilityQuery = "SELECT COUNT(*) FROM timetable t " +
	                "JOIN teacherassignments ta ON ta.subject_code = t.subject_code AND ta.class_id = t.class_id AND ta.academic_year = t.academic_year " +
	                "WHERE ta.teacher_id = ? AND t.day_of_week = ? AND t.academic_year = ? " +
	                "AND t.start_time < ? AND t.end_time > ?";

	            try (PreparedStatement availabilityStmt = conn.prepareStatement(availabilityQuery)) {
	                availabilityStmt.setInt(1, teacherId);
	                availabilityStmt.setString(2, dayOfWeek);
	                availabilityStmt.setString(3, academicYear);
	                availabilityStmt.setTime(4, Time.valueOf(endTime));
	                availabilityStmt.setTime(5, Time.valueOf(startTime));

	                ResultSet rs = availabilityStmt.executeQuery();
	                if (rs.next()) {
	                    int count = rs.getInt(1);
	                    return count == 0; // Available if no overlap
	                }
	            }
	        } else {
	            // No teacher assigned yet — consider it available
	            return true;
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return false;
	}

	@Override
	public boolean isTimeSlotAvailable(int classId, String dayOfWeek, LocalTime startTime, LocalTime endTime, String academicYear, @Nullable String batchName) {
	    if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
	        return false;
	    }

	    StringBuilder sql = new StringBuilder(
	        "SELECT COUNT(*) FROM timetable " +
	        "WHERE class_id = ? AND day_of_week = ? AND academic_year = ? AND (" +
	        " (start_time < ? AND end_time > ?) OR " +  // Existing wraps around new
	        " (start_time >= ? AND start_time < ?) OR " + // Existing starts inside new
	        " (end_time > ? AND end_time <= ?) " +       // Existing ends inside new
	        ")"
	    );

	    boolean isBatch = batchName != null && !batchName.trim().isEmpty();
	    if (isBatch) {
	        sql.append(" AND (batch_name = ? OR batch_name IS NULL)");
	    } else {
	        sql.append(" AND batch_name IS NULL");
	    }

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql.toString())) {

	        int idx = 1;
	        ps.setInt(idx++, classId);
	        ps.setString(idx++, dayOfWeek);
	        ps.setString(idx++, academicYear);

	        // (start_time < newEnd AND end_time > newStart)
	        ps.setTime(idx++, Time.valueOf(endTime));
	        ps.setTime(idx++, Time.valueOf(startTime));

	        // (start_time >= newStart AND start_time < newEnd)
	        ps.setTime(idx++, Time.valueOf(startTime));
	        ps.setTime(idx++, Time.valueOf(endTime));

	        // (end_time > newStart AND end_time <= newEnd)
	        ps.setTime(idx++, Time.valueOf(startTime));
	        ps.setTime(idx++, Time.valueOf(endTime));

	        if (isBatch) {
	            ps.setString(idx++, batchName);
	        }

	        ResultSet rs = ps.executeQuery();
	        if (rs.next()) {
	            return rs.getInt(1) == 0; // true = slot is free
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return false; // if error, assume slot not available
	}



	
    private Timetable mapRow(ResultSet rs) throws SQLException {
        Timetable t = new Timetable();
        t.setTimetableId(rs.getInt("timetable_id"));
        t.setClassId(rs.getInt("class_id"));
        t.setSubjectCode(rs.getString("subject_code"));
        t.setDayOfWeek(rs.getString("day_of_week"));
        t.setStartTime( rs.getTime("start_time").toLocalTime() );
        t.setEndTime( rs.getTime("end_time").toLocalTime() );
        t.setRoom(rs.getString("room"));
        t.setBatchName(rs.getString("batch_name"));
        t.setAcademicYear(rs.getString("academic_year"));
        return t;
    }
}
