package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.attendance.dao.RecessPeriodDao;
import com.attendance.dao.StudentClassroomLogDao;
import com.attendance.models.StudentClassroomLog;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.DatabaseConnection;

public class StudentClassroomLogDaoImpl implements StudentClassroomLogDao {

	private RecessPeriodDao recessPeriodDao = new RecessPeriodDaoImpl();
	
	// INSERT log
	@Override
	public boolean insertLog(StudentClassroomLog log) {
		String sql = "INSERT INTO student_classroom_logs (student_id, class_id, log_time, log_type, academic_year) VALUES (?, ?, ?, ?, ?)";
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, log.getStudentId());
			stmt.setInt(2, log.getClassId());
			stmt.setTimestamp(3, log.getLogTime());
			stmt.setString(4, log.getLogType());
			stmt.setString(5, log.getAcademicYear());
			return stmt.executeUpdate() > 0;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	// READ: Get all logs
	@Override
	public List<StudentClassroomLog> getAllLogs() {
		List<StudentClassroomLog> logs = new ArrayList<>();
		String sql = "SELECT * FROM student_classroom_logs ORDER BY log_time DESC";
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				logs.add(extractLogFromResultSet(rs));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return logs;
	}

	// READ: Get logs by student_id
	@Override
	public List<StudentClassroomLog> getLogsByStudentId(int studentId) {
		List<StudentClassroomLog> logs = new ArrayList<>();
		String sql = "SELECT * FROM student_classroom_logs WHERE student_id = ? ORDER BY log_time DESC";
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, studentId);
			ResultSet rs = stmt.executeQuery();
			while (rs.next()) {
				logs.add(extractLogFromResultSet(rs));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return logs;
	}
	
	@Override
	public List<StudentClassroomLog> getLogsByStudentIdAndAcademicYear(int studentId, String academicYear) {
	    List<StudentClassroomLog> logs = new ArrayList<>();
	    String sql = "SELECT * FROM student_classroom_logs WHERE student_id = ? AND academic_year = ? ORDER BY log_time DESC";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, studentId);
	        stmt.setString(2, academicYear);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                logs.add(extractLogFromResultSet(rs));
	            }
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return logs;
	}

	@Override
	public List<StudentClassroomLog> getTodaysAllLogsOfStudent(int studentId) {
	    List<StudentClassroomLog> logs = new ArrayList<>();
	    String sql = "SELECT * FROM student_classroom_logs " +
	                 "WHERE student_id = ? AND DATE(log_time) = CURRENT_DATE " +
	                 "ORDER BY log_time ASC";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, studentId);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                logs.add(extractLogFromResultSet(rs));
	            }
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return logs;
	}


	@Override
	public StudentClassroomLog getLastLogOfStudent(int studentId) {
	    String sql = "SELECT * FROM student_classroom_logs " +
	                 "WHERE student_id = ? " +
	                 "ORDER BY log_time DESC LIMIT 1";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, studentId);

	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return extractLogFromResultSet(rs);
	            }
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return null;
	}
	
	@Override
	public StudentClassroomLog getTodaysLastLogOfStudent(int studentId) {
	    String sql = """
	        SELECT * FROM student_classroom_logs 
	        WHERE student_id = ? 
	          AND DATE(log_time) = CURRENT_DATE 
	        ORDER BY log_time DESC 
	        LIMIT 1
	    """;

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setInt(1, studentId);

	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                return extractLogFromResultSet(rs);
	            }
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return null; // ❌ No log found
	}


	
	// UPDATE log by log_id (if needed)
	@Override
	public boolean updateLog(StudentClassroomLog log) {
		String sql = "UPDATE student_classroom_logs SET student_id = ?, class_id = ?, log_time = ?, log_type = ?, academic_year = ? WHERE log_id = ?";
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, log.getStudentId());
			stmt.setInt(2, log.getClassId());
			stmt.setTimestamp(3, log.getLogTime());
			stmt.setString(4, log.getLogType());
			stmt.setString(5, log.getAcademicYear());
			stmt.setInt(6, log.getLogId());
			return stmt.executeUpdate() > 0;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	// DELETE log by log_id
	@Override
	public boolean deleteLog(int logId) {
		String sql = "DELETE FROM student_classroom_logs WHERE log_id = ?";
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, logId);
			return stmt.executeUpdate() > 0;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	public StudentClassroomLog getLogByLogId(int logId) {
	    String sql = "SELECT * FROM student_classroom_logs WHERE log_id = ?";
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        stmt.setInt(1, logId);
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return extractLogFromResultSet(rs);
	            }
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return null;
	}

	@Override
	public List<StudentClassroomLog> getLogsByClassId(int classId) {
	    List<StudentClassroomLog> logs = new ArrayList<>();
	    String sql = "SELECT * FROM student_classroom_logs WHERE class_id = ? ORDER BY log_time DESC";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	         
	        stmt.setInt(1, classId);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                logs.add(extractLogFromResultSet(rs));
	            }
	        }
	        
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    
	    return logs;
	}

	@Override
	public List<StudentClassroomLog> getLogsByClassIdAndAcademicYear(int classId, String academicYear) {
	    List<StudentClassroomLog> logs = new ArrayList<>();
	    String sql = "SELECT * FROM student_classroom_logs WHERE class_id = ? AND academic_year = ? ORDER BY log_time DESC";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	         
	        stmt.setInt(1, classId);
	        stmt.setString(2, academicYear);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                logs.add(extractLogFromResultSet(rs));
	            }
	        }
	        
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    
	    return logs;
	}

	@Override
	public boolean wasStudentPresent(int studentId, LocalDate day, LocalTime from, LocalTime to) {
	    Duration lectureDuration = Duration.between(from, to);
	    LocalDateTime fromDateTime = LocalDateTime.of(day, from);
	    LocalDateTime toDateTime = LocalDateTime.of(day, to);

	    List<StudentClassroomLog> logs = getLogsByStudentAndDate(studentId, day);
	    logs.sort(Comparator.comparing(log -> log.getLogTime().toLocalDateTime())); // Fix sorting

	    if (logs.isEmpty()) return false;

	    LocalTime recessEnd = recessPeriodDao.getRecessEndTimeForAcademicYear(AcademicUtil.getCurrentAcademicYear());
	     
	    boolean isAfterRecess = from.compareTo(recessEnd) >= 0;
	    if (isAfterRecess) {
	        boolean foundAfterRecessIn = false;
	        for (StudentClassroomLog log : logs) {
	            LocalTime logTime = log.getLogTime().toLocalDateTime().toLocalTime(); // ✅ Fix
	            if (log.getLogType().equalsIgnoreCase("IN") &&
	                (logTime.equals(recessEnd) ||
	                 (logTime.isAfter(recessEnd.minusMinutes(5)) && logTime.isBefore(to)))) {
	                foundAfterRecessIn = true;
	                break;
	            }
	        }
	        if (!foundAfterRecessIn) return false;
	    } else {
	        boolean foundEntry = false;
	        for (StudentClassroomLog log : logs) {
	            LocalDateTime logTime = log.getLogTime().toLocalDateTime(); // ✅ Fix
	            if (log.getLogType().equalsIgnoreCase("IN") &&
	                !logTime.isAfter(fromDateTime.plusMinutes(10))) {
	                foundEntry = true;
	                break;
	            }
	        }
	        if (!foundEntry) return false;
	    }

	    boolean inside = false;
	    LocalDateTime entryTime = null;
	    Duration totalPresent = Duration.ZERO;

	    for (StudentClassroomLog log : logs) {
	        LocalDateTime logTime = log.getLogTime().toLocalDateTime(); // ✅ Fix

	        if (logTime.isAfter(toDateTime.plusMinutes(10))) {
	            continue;
	        }
	        
	        if (log.getLogType().equalsIgnoreCase("IN")) {
	            if (!inside) {
	                inside = true;
	                entryTime = logTime.isBefore(fromDateTime) ? fromDateTime : logTime;
	            }
	        } else if (log.getLogType().equalsIgnoreCase("OUT")) {
	            if (inside && entryTime != null) {
	                LocalDateTime exitTime = logTime.isAfter(toDateTime) ? toDateTime : logTime;
	                totalPresent = totalPresent.plus(Duration.between(entryTime, exitTime));
	                inside = false;
	                entryTime = null;
	            }
	        }
	    }
	    

	    if (inside && entryTime != null) {
	        totalPresent = totalPresent.plus(Duration.between(entryTime, toDateTime));
	    }

	    double presentMinutes = totalPresent.toMinutes();
	    double requiredMinutes = lectureDuration.toMinutes() * 0.8;

	    return presentMinutes >= requiredMinutes;
	}

	@Override
	public List<StudentClassroomLog> getLogsByStudentAndDate(int studentId, LocalDate day) {
	    List<StudentClassroomLog> logs = new ArrayList<>();

	    String sql = "SELECT * FROM student_classroom_logs " +
	                 "WHERE student_id = ? AND DATE(log_time) = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setInt(1, studentId);
	        ps.setDate(2, Date.valueOf(day));

	        try (ResultSet rs = ps.executeQuery()) {
	            while (rs.next()) 
	                logs.add(extractLogFromResultSet(rs));
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return logs;
	}

	
	
	// Utility: Convert ResultSet to Model
	private StudentClassroomLog extractLogFromResultSet(ResultSet rs) throws SQLException {
		return new StudentClassroomLog(rs.getInt("log_id"), rs.getInt("student_id"), rs.getInt("class_id"),
				rs.getTimestamp("log_time"), rs.getString("log_type"), rs.getString("academic_year"),
				rs.getTimestamp("created_at"));
	}

}
