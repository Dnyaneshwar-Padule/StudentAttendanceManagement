package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentSubjectDao;
import com.attendance.models.ClassEntity;
import com.attendance.utils.DatabaseConnection;

/**
 * Implementation of ClassDAO interface
 */
public class ClassDaoImpl implements ClassDao {
   
	private DepartmentSubjectDao d = new DepartmentSubjectDaoImpl();
	
	@Override
	/**
	 * Retrieves a unique class ID for a given subject and department.
	 * This method assumes that a subject is offered in a single class for a department.
	 *
	 * @param subjectCode The subject code.
	 * @param departmentId The department ID.
	 * @return The unique class ID if found, or null otherwise.
	 * @throws SQLException If a database error occurs.
	 */
	/**
	 * Retrieves a unique class ID for a given subject and department.
	 * The method determines the target class based on the semester extracted
	 * from the department subject record. It assumes that the query returns
	 * a list of classes ordered by class_id such that:
	 *  - The first record corresponds to FY,
	 *  - The second record corresponds to SY,
	 *  - The third record corresponds to TY.
	 *
	 * @param subjectCode The subject code.
	 * @param departmentId The department ID as a String.
	 * @return The unique class ID for the specified criteria, or null if not found.
	 * @throws SQLException If a database error occurs.
	 */
	public Integer getClassIdBySubjectAndDepartment(String subjectCode, String departmentId) throws SQLException {
	    // Obtain the semester for the given subject and department.
	    // 'd' should be an instance of the appropriate DAO that provides findByDepartmentAndSubject().
	    int semester;
	    try {
	        // This call returns a DepartmentSubject (or similar) from which we extract semester.
	        semester = Integer.parseInt(d.findByDepartmentAndSubject(Integer.parseInt(departmentId), subjectCode).getSemester());
	    } catch (Exception e) {
	        // Log or handle error in fetching semester info
	        e.printStackTrace();
	        return null;
	    }
	    
	    // Query to retrieve all class_ids in the department that offer the given subject.
	    String sql = "SELECT c.class_id " +
	                 "FROM Classes c " +
	                 "JOIN DepartmentSubjects ds ON c.department_id = ds.department_id " +
	                 "WHERE ds.subject_code = ? AND ds.department_id = ? " +
	                 "ORDER BY c.class_id"; // Ensure proper ordering: FY, SY, TY.
	    
	    List<Integer> classIds = new ArrayList<>();
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setString(1, subjectCode);
	        stmt.setInt(2, Integer.parseInt(departmentId));
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            // Collect all matching class IDs.
	            while (rs.next()) {
	                classIds.add(rs.getInt("class_id"));
	            }
	        }
	    }
	    
	    // Decide which class to return based on the semester.
	    // Assumes that the list has exactly 3 entries corresponding to FY, SY, and TY respectively.
	    if (!classIds.isEmpty()) {
	        if (semester <= 2) {
	            return classIds.size() >= 1 ? classIds.get(0) : null;
	        } else if (semester <= 4) {
	            return classIds.size() >= 2 ? classIds.get(1) : null;
	        } else if (semester <= 6) {
	            return classIds.size() >= 3 ? classIds.get(2) : null;
	        }
	    }
	    
	    return null; // Return null if no matching class found.
	}

	
	@Override
	public boolean assignClassTeacher(int classId, int teacherId) {
        String sql = "UPDATE classes SET class_teacher_id = ? WHERE class_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ps.setInt(2, classId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
	
	@Override
	public boolean isClassTeacher(int teacherId) {
	    String query = "SELECT COUNT(*) FROM classes WHERE class_teacher_id = ?";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query)) {
	        
	        stmt.setInt(1, teacherId);
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                int count = rs.getInt(1);
	                return count > 0;
	            }
	        }
	        
	    } catch (SQLException e) {
	        e.printStackTrace(); // You can log it instead
	    }
	    
	    return false;
	}

	
    @Override
    /**
     * Retrieves a list of ClassEntity objects for the given subject code.
     * It first retrieves the semester from DepartmentSubjects for the subject,
     * then derives the academic level (FY, SY, or TY) from that semester.
     * Finally, it returns the classes from that department that match the level.
     *
     * @param subjectID The subject code.
     * @return A list of ClassEntity objects that offer the subject at the appropriate academic level.
     * @throws SQLException If a database error occurs.
     */
    public List<ClassEntity> getClassBySubjectID(String subjectCode) throws SQLException {
        
    	List<ClassEntity> classes = new ArrayList<ClassEntity>();
    	
        // Step 1: Retrieve the semester for the subject from DepartmentSubjects.
        String semSql = "SELECT semester FROM DepartmentSubjects WHERE subject_code = ? LIMIT 1";
        String semesterStr = null;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement semStmt = conn.prepareStatement(semSql)) {
            
            semStmt.setString(1, subjectCode);
            try (ResultSet semRs = semStmt.executeQuery()) {
                if (semRs.next()) {
                    semesterStr = semRs.getString("semester");
                }
            }
        }
        
        // If no semester is found, return an empty list.
        if (semesterStr == null) {
            return classes;
        }
        
        // Step 2: Determine the academic level from the semester.
        // For example, if semester (as integer) is 1-2, level is "FY";
        // 3-4 => "SY"; 5-6 => "TY".
        int semInt;
        try {
            semInt = Integer.parseInt(semesterStr);
        } catch (NumberFormatException e) {
            // Fallback if the semester value is not numeric.
            semInt = 1;
        }
        
        String academicLevel;
        if (semInt <= 2) {
            academicLevel = "FY";
        } else if (semInt <= 4) {
            academicLevel = "SY";
        } else {
            academicLevel = "TY";
        }
        
        // Step 3: Retrieve the classes that match the subject and academic level.
        // We assume that the Classes table has a 'class_name' field that starts with the academic level.
        String sql = "SELECT DISTINCT c.* " +
                     "FROM Classes c " +
                     "JOIN DepartmentSubjects ds ON c.department_id = ds.department_id " +
                     "WHERE ds.subject_code = ? AND c.class_name LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, subjectCode);
            // The pattern "FY - %" (or SY/TY) is used to filter classes whose names begin with the academic level.
            stmt.setString(2, academicLevel + " - %");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    classes.add(mapResultSetToClass(rs));
                }
            }
        }
        
        return classes;
    }


	
    /**
     * Create a new class in the database
     */
    @Override
    public int createClass(ClassEntity classObj) {
        String sql = "INSERT INTO Classes (class_name, department_id, class_teacher_id, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, classObj.getClassName());
            pstmt.setInt(2, classObj.getDepartmentId());
            // Assuming classTeacherId is optional; if it's null, use setNull:
            if (classObj.getClassTeacherId() != null) {
                pstmt.setInt(3, classObj.getClassTeacherId());
            } else {
                pstmt.setNull(3, java.sql.Types.INTEGER);
            }
            // Use provided timestamps or default to now:
            LocalDateTime now = LocalDateTime.now();
            pstmt.setTimestamp(4, Timestamp.valueOf(classObj.getCreatedAt() != null ? classObj.getCreatedAt() : now));
            pstmt.setTimestamp(5, Timestamp.valueOf(classObj.getUpdatedAt() != null ? classObj.getUpdatedAt() : now));
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating class failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Creating class failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error creating class: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    
    // Method to get department_id based on class_id
    @Override
    public int getDepartmentId(int classId) throws SQLException {
        String sql = "SELECT department_id FROM classes WHERE class_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("department_id"); // Return the department_id if found
            } else {
                throw new SQLException("No department found for classId: " + classId);
            }
        } catch (SQLException e) {
            throw new SQLException("Error fetching department for classId: " + classId, e);
        }
    }
    
    /**
     * Get a class by ID
     */
    @Override
    public ClassEntity getClassById(int classId) {
        String sql = "SELECT * FROM Classes WHERE class_id = ?";  // Use 'class_id' instead of 'id'
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, classId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToClass(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving class by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    
    /**
     * Get classes by department ID
     */
    @Override
    public List<ClassEntity> getClassesByDepartmentId(int departmentId) {
        return getClassesByDepartment(departmentId); // Use the alias method
    }
    
    /**
     * Alias for getClassesByDepartmentId()
     */
    @Override
    public List<ClassEntity> getClassesByDepartment(int departmentId) {
        List<ClassEntity> classes = new ArrayList<>();
        // Order by class_name as 'year' and 'semester' are no longer part of the schema
        String sql = "SELECT * FROM Classes WHERE department_id = ? ORDER BY class_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, departmentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    classes.add(mapResultSetToClass(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving classes by department ID: " + e.getMessage());
            e.printStackTrace();
        }
        return classes;
    }

    
    /**
     * Get classes by class teacher ID
     */
    @Override
    public List<ClassEntity> getClassesByClassTeacherId(int classTeacherId) {
        List<ClassEntity> classes = new ArrayList<>();
        // Order by created_at descending and then by class_name
        String sql = "SELECT * FROM Classes WHERE class_teacher_id = ? ORDER BY created_at DESC, class_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, classTeacherId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    classes.add(mapResultSetToClass(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving classes by class teacher ID: " + e.getMessage());
            e.printStackTrace();
        }
        return classes;
    }

    
    /**
     * Get classes by academic year
     */
    @Override
    public List<ClassEntity> getClassesByAcademicYear(String academicYear) {
        List<ClassEntity> classes = new ArrayList<>();
        
        // Split the academic year string. For example, "2024-2025"
        String[] parts = academicYear.split("-");
        if (parts.length != 2) {
            System.out.println("Invalid academic year format: " + academicYear);
            return classes;
        }
        
        try {
            int startYear = Integer.parseInt(parts[0]);
            int endYear = Integer.parseInt(parts[1]);
            
            // Define boundaries:
            // Start: June 15 of startYear
            // End: May 31 of endYear, end of day (23:59:59)
            LocalDate startDate = LocalDate.of(startYear, 6, 15);
            LocalDate endDate = LocalDate.of(endYear, 5, 31);
            
            Timestamp startTimestamp = Timestamp.valueOf(startDate.atStartOfDay());
            Timestamp endTimestamp = Timestamp.valueOf(endDate.atTime(23, 59, 59));
            
            String sql = "SELECT * FROM Classes WHERE created_at BETWEEN ? AND ? ORDER BY department_id, class_name";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                 
                pstmt.setTimestamp(1, startTimestamp);
                pstmt.setTimestamp(2, endTimestamp);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        classes.add(mapResultSetToClass(rs));
                    }
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Error parsing academic year: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error retrieving classes by academic year: " + e.getMessage());
            e.printStackTrace();
        }
        
        return classes;
    }

    
    /**
     * Get classes by year
     */
    @Override
    public List<ClassEntity> getClassesByYear(String year) {
        List<ClassEntity> classes = new ArrayList<>();
        // Use EXTRACT to get the year from created_at and order by department_id and class_name
        String sql = "SELECT * FROM Classes WHERE EXTRACT(YEAR FROM created_at) = ? ORDER BY department_id, class_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, Integer.parseInt(year)); // Convert the year to int
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    classes.add(mapResultSetToClass(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving classes by year: " + e.getMessage());
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.out.println("Invalid year format: " + e.getMessage());
            e.printStackTrace();
        }
        return classes;
    }

    
    /**
     * Get classes by semester
     */
    @Override
    public List<ClassEntity> getClassesBySemester(int semester) {
        List<ClassEntity> classes = new ArrayList<>();
        
        // Map semester to academic class designation
        String academicClass;
        if (semester <= 2) {
            academicClass = "FY%";
        } else if (semester <= 4) {
            academicClass = "SY%";
        } else if (semester <= 6) {
            academicClass = "TY%";
        } else {
            System.out.println("Invalid semester: " + semester);
            return classes; // Return empty list for invalid semester values
        }
        
        // SQL query assuming class_name holds the academic class (FY, SY, TY)
        String sql = "SELECT * FROM Classes WHERE class_name LIKE ? ORDER BY department_id, class_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
             pstmt.setString(1, academicClass);
             
             try (ResultSet rs = pstmt.executeQuery()) {
                 while (rs.next()) {
                     classes.add(mapResultSetToClass(rs));
                 }
             }
        } catch (SQLException e) {
             System.out.println("Error retrieving classes by semester mapping: " + e.getMessage());
             e.printStackTrace();
        }
        
        return classes;
    }


    
    /**
     * Update an existing class
     */
    @Override
    public boolean updateClass(ClassEntity classObj) {
        String sql = "UPDATE Classes SET class_name = ?, department_id = ?, class_teacher_id = ?, updated_at = ? WHERE class_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set the class name
            pstmt.setString(1, classObj.getClassName());
            // Set the department id
            pstmt.setInt(2, classObj.getDepartmentId());
            // Set the class teacher id or null if not assigned
            if (classObj.getClassTeacherId() != null) {
                pstmt.setInt(3, classObj.getClassTeacherId());
            } else {
                pstmt.setNull(3, java.sql.Types.INTEGER);
            }
            // Update the updated_at timestamp to now
            pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            // Where clause: use the class_id
            pstmt.setInt(5, classObj.getId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("Error updating class: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    
    /**
     * Delete a class by ID
     */
    @Override
    public boolean deleteClass(int classId) {
        String sql = "DELETE FROM Classes WHERE class_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, classId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting class: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get all classes
     */
    @Override
    public List<ClassEntity> getAllClasses() {
        List<ClassEntity> classes = new ArrayList<>();
        // Order by department_id and class_name since "year" and "semester" are not present
        String sql = "SELECT * FROM Classes ORDER BY department_id, class_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                classes.add(mapResultSetToClass(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving all classes: " + e.getMessage());
            e.printStackTrace();
        }
        return classes;
    }

    
    /**
     * Get classes by department ID and academic year
     */
    @Override
    public List<ClassEntity> getClassesByDepartmentIdAndAcademicYear(int departmentId, String academicYear) {
        List<ClassEntity> classes = new ArrayList<>();
        
        // Parse the academic year, e.g., "2024-2025"
        String[] parts = academicYear.split("-");
        if (parts.length != 2) {
            System.out.println("Invalid academic year format: " + academicYear);
            return classes;
        }
        
        try {
            int startYear = Integer.parseInt(parts[0]);
            int endYear = Integer.parseInt(parts[1]);
            
            // Define academic year boundaries
            LocalDate startDate = LocalDate.of(startYear, 6, 15);
            LocalDate endDate = LocalDate.of(endYear, 5, 31);
            Timestamp startTimestamp = Timestamp.valueOf(startDate.atStartOfDay());
            Timestamp endTimestamp = Timestamp.valueOf(endDate.atTime(23, 59, 59));
            
            // SQL query filtering by department and created_at range
            String sql = "SELECT * FROM Classes WHERE department_id = ? AND created_at BETWEEN ? AND ? ORDER BY class_name";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, departmentId);
                pstmt.setTimestamp(2, startTimestamp);
                pstmt.setTimestamp(3, endTimestamp);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        classes.add(mapResultSetToClass(rs));
                    }
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Error parsing academic year: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Error retrieving classes by department ID and academic year: " + e.getMessage());
            e.printStackTrace();
        }
        
        return classes;
    }

    
    /**
     * Helper method to map a ResultSet to a Class object
     */
    private ClassEntity mapResultSetToClass(ResultSet rs) throws SQLException {
        ClassEntity classObj = new ClassEntity();
        
        // Map the primary key and basic fields
        classObj.setId(rs.getInt("class_id"));
        classObj.setClassName(rs.getString("class_name"));
        classObj.setDepartmentId(rs.getInt("department_id"));
        
        // Map class_teacher_id, checking for null (if applicable)
        int teacherId = rs.getInt("class_teacher_id");
        if (rs.wasNull()) {
            classObj.setClassTeacherId(null);
        } else {
            classObj.setClassTeacherId(teacherId);
        }
        
        // Map timestamps: created_at and updated_at
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        
        if (createdAt != null) {
            classObj.setCreatedAt(createdAt.toLocalDateTime());
        }
        if (updatedAt != null) {
            classObj.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return classObj;
    }

}