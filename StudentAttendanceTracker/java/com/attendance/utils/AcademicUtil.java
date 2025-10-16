package com.attendance.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.models.ClassEntity;

public class AcademicUtil {

	public static void main(String[] args) {

		System.out.println(getCurrentAcademicYear());
		System.out.println(getCurrentSemester());
		System.out.println(getCurrentSemesterByClass( new ClassDaoImpl().getClassById(15) ));
	}

	// Existing method
	public static String getCurrentAcademicYear() {
		LocalDate today = LocalDate.now();
		int year = today.getYear();
		LocalDate june15 = LocalDate.of(year, 6, 15);

		if (today.isBefore(june15)) {
			return (year - 1) + "-" + year;
		} else {
			return year + "-" + (year + 1);
		}
	}

	public static int getCurrentSemester() {
	    // Updated SQL: Query the 'semester' column from the Attendance table.
	    String sql = "SELECT semester FROM Attendance ORDER BY attendance_date DESC LIMIT 1";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {
	        
	        ResultSet rs = ps.executeQuery();
	        if (rs.next()) {
	            String semesterStr = rs.getString("semester");
	            try {
	                // Convert the semester value to int (assuming it's stored as "1", "2", etc.)
	                return Integer.parseInt(semesterStr);
	            } catch (NumberFormatException e) {
	                e.printStackTrace(); // Log if conversion fails
	            }
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    
	    // Fallback: Determine semester based on current date.
	    LocalDate today = LocalDate.now();
	    int month = today.getMonthValue();
	    
	    // Assuming first semester: June 15 to December 31, second semester: January 1 to May 31.
	    // (You might adjust the boundary dates if needed.)
	    if (month >= 6 && month <= 12) {
	        return 1; // First semester
	    } else {
	        return 2; // Second semester
	    }
	}
	
	/**
     * Determines the current semester for a given class based on its name prefix.
     *
     * @param cls the class entity; its name should indicate the academic year (FY/SY/TY)
     * @return the current semester number for that class
     */
    public static int getCurrentSemesterByClass(ClassEntity cls) {
        // Get the class name (e.g., "FY - Computer Engineering")
        String className = cls.getClassName();
        LocalDate today = LocalDate.now();
        int month = today.getMonthValue();
        
        // Determine if current month is June to December (considered the first half of the academic year)
        // Otherwise, January to May is treated as the second half.
        boolean isFirstHalf = (month >= 6 && month <= 12);
        
        if (className.startsWith("FY")) {
            return isFirstHalf ? 1 : 2;
        } else if (className.startsWith("SY")) {
            return isFirstHalf ? 3 : 4;
        } else if (className.startsWith("TY")) {
            return isFirstHalf ? 5 : 6;
        } else {
            // Fallback if class name doesn't match expected prefixes
            return 1;
        }
    }

}
