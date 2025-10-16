package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.BatchDao;
import com.attendance.models.StudentBatch;
import com.attendance.models.StudentEnrollment;
import com.attendance.utils.DatabaseConnection;

public class BatchDaoImpl implements BatchDao{

	@Override
	public boolean isValidBatch(StudentBatch batch) throws SQLException {
		
		if( (batch.getFromRoll() == batch.getToRoll()) || (batch.getFromRoll() > batch.getToRoll()) ) {
			return false;
		}
		else if( batch.getFromRoll() < 1 || batch.getToRoll() < 1 ) {
			return false;
		}
		
	    String sql = "SELECT * FROM student_batches WHERE class_id = ? AND academic_year = ?";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, batch.getClassId());
	        stmt.setString(2, batch.getAcademicYear());

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                String existingName = rs.getString("batch_name");
	                int existingFrom = rs.getInt("from_roll");
	                int existingTo = rs.getInt("to_roll");

	                // 1. Check for batch name conflict
	                if (existingName.equalsIgnoreCase(batch.getBatchName())) {
	                    return false; // duplicate batch name
	                }

	                // 2. Check for roll number overlap
	                boolean overlaps = !(batch.getToRoll() < existingFrom || batch.getFromRoll() > existingTo);
	                if (overlaps) {
	                    return false; // overlapping roll numbers
	                }
	            }
	        }
	    }

	    return true; // If no conflicts
	}

	
	@Override
	public StudentBatch findById(int batchId) {
		String sql = "SELECT * from student_batches WHERE batch_id = ?";
		
		try (Connection conn = DatabaseConnection.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)){
			
			ps.setInt(1, batchId);
			ResultSet rs = ps.executeQuery();
			if(rs.next()) {
				return mapResultSetToBatch(rs);
			}
			else {
				return null;
			}
			
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	
	@Override
	public boolean batchExists(String batchName, int classId) throws SQLException {
	    String sql = "SELECT COUNT(*) FROM student_batches WHERE LOWER(batch_name) = LOWER(?) AND class_id = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {
	        ps.setString(1, batchName.trim());
	        ps.setInt(2, classId);
	        ResultSet rs = ps.executeQuery();

	        if (rs.next()) {
	            return rs.getInt(1) > 0;
	        }
	    }
	    return false;
	}

	
	@Override
    public boolean addBatch(StudentBatch batch) {
		
		 try {
			if (!isValidBatch(batch)) {
			        return false;
			    }
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
		
        String sql = "INSERT INTO student_batches  (batch_name, from_roll, to_roll, class_id, academic_year) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, batch.getBatchName());
            stmt.setInt(2, batch.getFromRoll());
            stmt.setInt(3, batch.getToRoll());
            stmt.setInt(4, batch.getClassId());
            stmt.setString(5, batch.getAcademicYear());

            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

	
	@Override
	public boolean updateBatch(StudentBatch batch) {
	    String sql = "UPDATE student_batches  SET batch_name = ?, from_roll = ?, to_roll = ?, class_id = ? WHERE batch_id = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, batch.getBatchName());
	        stmt.setInt(2, batch.getFromRoll());
	        stmt.setInt(3, batch.getToRoll());
	        stmt.setInt(4, batch.getClassId());
	        stmt.setInt(5, batch.getBatchId());

	        return stmt.executeUpdate() > 0;

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return false;
	}

	
	@Override
	public boolean deleteBatch(int batchId) {
		String sql = "DELETE FROM student_batches WHERE batch_id = ?";
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setInt(1, batchId);
			return stmt.executeUpdate() > 0;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
	
	@Override
	public StudentBatch getBatchOfTheStudent(StudentEnrollment student) {
	    String sql = "SELECT * FROM student_batches  WHERE class_id = ? AND ? BETWEEN from_roll AND to_roll";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, student.getClassId());
	        stmt.setInt(2, student.getRollNumber());

	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return mapResultSetToBatch(rs);
	            }
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return null;
	}

	@Override
	public List<StudentBatch> getBatchesByClassId(int classId) throws SQLException {
	    List<StudentBatch> batches = new ArrayList<>();
	    String sql = "SELECT * FROM student_batches WHERE class_id = ? ORDER BY batch_name ASC";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {
	        ps.setInt(1, classId);
	        ResultSet rs = ps.executeQuery();

	        while (rs.next()) {
	            batches.add(mapResultSetToBatch(rs));
	        }
	    }
	    return batches;
	}
	
	@Override
	public List<StudentBatch> getAllBatches() throws SQLException {
	    List<StudentBatch> batches = new ArrayList<>();
	    String sql = "SELECT * FROM student_batches ORDER BY class_id, batch_name";

	    try (Connection conn = DatabaseConnection.getConnection();
	         Statement stmt = conn.createStatement()) {
	        ResultSet rs = stmt.executeQuery(sql);

	        while (rs.next()) {
	            batches.add(mapResultSetToBatch(rs));
	        }
	    }
	    return batches;
	}
	
	
	@Override
	public List<StudentBatch> getBatchesByTeacherId(int teacherId) throws SQLException {
	    List<StudentBatch> batches = new ArrayList<>();
	    String sql = """
	        SELECT sb.* FROM student_batches sb
	        JOIN classes c ON sb.class_id = c.class_id
	        WHERE c.teacher_id = ?
	        ORDER BY sb.batch_name
	    """;

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {
	        ps.setInt(1, teacherId);
	        ResultSet rs = ps.executeQuery();

	        while (rs.next()) {
	            batches.add(mapResultSetToBatch(rs));
	        }
	    }
	    return batches;
	}

	
	private StudentBatch mapResultSetToBatch(ResultSet rs) throws SQLException {
	    StudentBatch batch = new StudentBatch();
	    batch.setBatchId(rs.getInt("batch_id"));
	    batch.setClassId(rs.getInt("class_id"));
	    batch.setBatchName(rs.getString("batch_name"));
	    batch.setFromRoll(rs.getInt("from_roll"));
	    batch.setToRoll(rs.getInt("to_roll"));
	    batch.setAcademicYear(rs.getString("academic_year"));
	    return batch;
	    
	}



}
