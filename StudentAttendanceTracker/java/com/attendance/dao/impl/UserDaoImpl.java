package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.UserDao;
import com.attendance.models.User;
import com.attendance.utils.DatabaseConnection;
import com.attendance.utils.PasswordUtils;

/**
 * Implementation of UserDao interface for database operations
 */
public class UserDaoImpl implements UserDao {

	@Override
	 public List<User> getAllValidUsersByRoleDepartmentAndAcademicYear(String role, int departmentId, String academicYear) {
	        List<User> userList = new ArrayList<>();
	        String sql = "";

	        if (role.equalsIgnoreCase("Teacher")) {
	            sql = "SELECT DISTINCT u.* " +
	                    "FROM users u " +
	                    "JOIN enrollmentrequests er ON er.user_id = u.user_id " +
	                    "JOIN classes c ON er.class_id = c.class_id " +
	                    "JOIN teacherassignments ta ON ta.teacher_id = u.user_id OR ta.teacher_id = er.user_id " +
	                    "WHERE u.role = ? " +
	                    "AND u.status = 'Active' " +
	                    "AND er.request_status = 'Approved' " +
	                    "AND c.department_id = ? " +
	                    "AND ta.academic_year = ? " +
	                    "AND ta.status = 'Active'";

	        } else if (role.equalsIgnoreCase("Student")) {
	            sql = "SELECT DISTINCT u.* " +
	                    "FROM users u " +
	                    "JOIN enrollmentrequests er ON er.user_id = u.user_id " +
	                    "JOIN classes c ON er.class_id = c.class_id " +
	                    "JOIN studentenrollments se ON se.student_id = u.user_id " +
	                    "WHERE u.role = ? " +
	                    "AND u.status = 'Active' " +
	                    "AND er.request_status = 'Approved' " +
	                    "AND c.department_id = ? " +
	                    "AND se.academic_year = ? " +
	                    "AND se.status = 'Active'";
	        }

	        try (Connection conn = DatabaseConnection.getConnection();
	             PreparedStatement ps = conn.prepareStatement(sql)) {

	            ps.setString(1, role);
	            ps.setInt(2, departmentId);
	            ps.setString(3, academicYear);

	            ResultSet rs = ps.executeQuery();
	            while (rs.next()) {
	                userList.add(mapResultSetToUser(rs));
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	        return userList;
	    }
	
	
	@Override
	public int getDepartmentId(User user) {
	    String role = user.getRole();
	    int userId = user.getUserId();
	    String sql = "";
	    
	    // For Student: join StudentEnrollments with Classes to get department_id
	    if (role.equalsIgnoreCase("Student")) {
	        sql = "SELECT c.department_id " +
	              "FROM StudentEnrollments se " +
	              "JOIN Classes c ON se.class_id = c.class_id " +
	              "WHERE se.student_id = ? LIMIT 1";
	    }
	    // For Teacher: join TeacherAssignments with Classes to get department_id
	    else if (role.equalsIgnoreCase("Teacher")) {
	        sql = "SELECT c.department_id " +
	              "FROM TeacherAssignments ta " +
	              "JOIN Classes c ON ta.class_id = c.class_id " +
	              "WHERE ta.teacher_id = ? LIMIT 1";
	    }
	    // For HOD: retrieve the department where this user is the HOD
	    else if (role.equalsIgnoreCase("HOD")) {
	        sql = "SELECT department_id FROM Departments WHERE hod_id = ?";
	    }
	    // For Principal and Admin, or any role without a department association, return -1.
	    else {
	        return -1;
	    }
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, userId);
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return rs.getInt("department_id");
	            }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    
	    return -1; // Return -1 if not found or on error.
	}


	
	@Override
	public User registerUser(User user) throws SQLException {
		String sql = "INSERT INTO Users (full_name, email, password, phone, address, role, status, created_at, updated_at) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			// Hash the password before storing
			String securePassword = PasswordUtils.generateSecurePassword(user.getPassword());

			stmt.setString(1, user.getFullName());
			stmt.setString(2, user.getEmail());
			stmt.setString(3, securePassword);
			stmt.setString(4, user.getPhone());
			stmt.setString(5, user.getAddress());
			stmt.setString(6, user.getRole());
			stmt.setString(7, user.getStatus());
			stmt.setTimestamp(8, Timestamp.valueOf(user.getCreatedAt()));
			stmt.setTimestamp(9, Timestamp.valueOf(user.getUpdatedAt()));

			int affectedRows = stmt.executeUpdate();

			if (affectedRows == 0) {
				throw new SQLException("Creating user failed, no rows affected.");
			}

			try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					user.setUserId(generatedKeys.getInt(1));
					return user;
				} else {
					throw new SQLException("Creating user failed, no ID obtained.");
				}
			}
		} catch (SQLException e) {
			throw e;
		}
	}

	@Override
	public User findById(Integer id) throws SQLException {
		String sql = "SELECT * FROM Users WHERE user_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, id);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return mapResultSetToUser(rs); // Make sure this method is updated as we discussed
				}
			}
		} catch (SQLException e) {
			throw e;
		}

		return null; // No user found
	}

	@Override
	public List<User> findAll() throws SQLException {
		List<User> users = new ArrayList<>();
		String sql = "SELECT * FROM Users";

		try (Connection conn = DatabaseConnection.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				users.add(mapResultSetToUser(rs)); // Uses your updated mapper
			}
		} catch (SQLException e) {
			throw e;
		}

		return users;
	}

	@Override
	public User save(User user) throws SQLException {
		String sql = "INSERT INTO users (full_name, phone, email, password, role, status) "
				+ "VALUES (?, ?, ?, ?, ?, ?) RETURNING user_id";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, user.getFullName());
			stmt.setString(2, user.getPhone());
			stmt.setString(3, user.getEmail());

			// Hash password before saving
			String securePassword = PasswordUtils.generateSecurePassword(user.getPassword());
			stmt.setString(4, securePassword);

			stmt.setString(5, user.getRole());
			stmt.setString(6, user.getStatus() != null ? user.getStatus() : "Active");

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					user.setUserId(rs.getInt("user_id"));
					return user;
				}
			}
		} catch (SQLException e) {
			throw e;
		}

		return null;
	}

	@Override
	public User update(User user) throws SQLException {
		String sql = "UPDATE users SET full_name = ?, phone = ?, email = ?, role = ?, status = ? "
				+ "WHERE user_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, user.getFullName());
			stmt.setString(2, user.getPhone());
			stmt.setString(3, user.getEmail());
			stmt.setString(4, user.getRole());
			stmt.setString(5, user.getStatus() != null ? user.getStatus() : "Active");
			stmt.setInt(6, user.getUserId());

			int rowsAffected = stmt.executeUpdate();
			if (rowsAffected > 0) {
				return user;
			}
		} catch (SQLException e) {
			throw e;
		}

		return null;
	}

	/**
	 * Update user's password
	 * 
	 * @param userId      User ID
	 * @param newPassword New password (plain text)
	 * @return true if password was updated, false otherwise
	 * @throws SQLException If a database error occurs
	 */
	public boolean updatePassword(int userId, String newPassword) throws SQLException {
		String sql = "UPDATE users SET password = ? WHERE user_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			// Generate secure password hash
			String securePassword = PasswordUtils.generateSecurePassword(newPassword);
			stmt.setString(1, securePassword);
			stmt.setInt(2, userId);

			int rowsAffected = stmt.executeUpdate();
			return rowsAffected > 0;
		} catch (SQLException e) {
			throw e;
		}
	}

	@Override
	public boolean delete(Integer id) throws SQLException {
		String sql = "DELETE FROM Users WHERE user_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, id);

			int rowsAffected = stmt.executeUpdate();
			return rowsAffected > 0;
		} catch (SQLException e) {
			throw e;
		}
	}

	@Override
	public User findByUsername(String username) throws SQLException {
		String sql = "SELECT * FROM Users WHERE full_name = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, username);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return mapResultSetToUser(rs);
				}
			}
		} catch (SQLException e) {
			;
			throw e;
		}

		return null;
	}

	@Override
	public User findByEmail(String email) throws SQLException {
		String sql = "SELECT * FROM users WHERE email = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, email);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return mapResultSetToUser(rs);
				}
			}
		} catch (SQLException e) {
			throw e;
		}

		return null;
	}

	@Override
	public User findByPhoneNo(String phoneNo) throws SQLException {
		String sql = "SELECT * FROM Users WHERE phone = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, phoneNo);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return mapResultSetToUser(rs);
				}
			}
		} catch (SQLException e) {
			throw e;
		}

		return null;
	}

	@Override
	public List<User> findByRole(String role) throws SQLException {
		List<User> users = new ArrayList<>();
		String sql = "SELECT * FROM Users WHERE role = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, role);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					users.add(mapResultSetToUser(rs));
				}
			}
		} catch (SQLException e) {
			throw e;
		}

		return users;
	}

	@Override
	public List<User> findByDepartment(int departmentId) throws SQLException {
	    List<User> users = new ArrayList<>();

	    String sql = """
	            SELECT DISTINCT u.* FROM users u
	            JOIN studentenrollments se ON u.user_id = se.student_id
	            JOIN classes c ON se.class_id = c.class_id
	            WHERE c.department_id = ?

	            UNION

	            SELECT DISTINCT u.* FROM users u
	            JOIN teacherassignments ta ON u.user_id = ta.teacher_id
	            JOIN classes c ON ta.class_id = c.class_id
	            WHERE c.department_id = ?
	        """;

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, departmentId); // for students
	        stmt.setInt(2, departmentId); // for teachers

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                users.add(mapResultSetToUser(rs));
	            }
	        }
	    }

	    return users;
	}


	@Override
	public List<User> findByRoleAndDepartment(String role, int departmentId) throws SQLException {
	    List<User> users = new ArrayList<>();

	    String sql = "";

	    switch (role.toLowerCase()) {
	        case "student":
	            sql = """
	                    SELECT u.* FROM users u
	                    JOIN studentenrollments se ON u.user_id = se.student_id
	                    JOIN classes c ON se.class_id = c.class_id
	                    WHERE u.role = 'Student' AND c.department_id = ?
	                """;
	            break;
	        case "teacher":
	        case "hod":
	            sql = """
	                    SELECT DISTINCT u.* FROM users u
	                    JOIN teacherassignments ta ON u.user_id = ta.teacher_id
	                    JOIN classes c ON ta.class_id = c.class_id
	                    WHERE u.role = ? AND c.department_id = ?
	                """;
	            break;
	        default:
	            throw new IllegalArgumentException("Invalid role: " + role);
	    }

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        if (role.equalsIgnoreCase("student")) {
	            stmt.setInt(1, departmentId);
	        } else {
	            stmt.setString(1, role.substring(0, 1).toUpperCase() + role.substring(1).toLowerCase()); // e.g., "hod" → "HOD"
	            stmt.setInt(2, departmentId);
	        }

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                users.add(mapResultSetToUser(rs));
	            }
	        }
	    }

	    return users;
	}

	@Override
	public User authenticate(String email, String password) throws SQLException {
		String sql = "SELECT * FROM Users WHERE email = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, email);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					User user = mapResultSetToUser(rs);
					String storedSecurePassword = user.getPassword();
					
					// Verify password matches
					if (PasswordUtils.verifySecurePassword(password, storedSecurePassword)) {
						// Don't return the password in the user object for security reasons
						user.setPassword(null);
						return user;
					}
				}
			}
		} catch (SQLException e) {
			throw e;
		}

		return null;
	}


	@Override
	public List<User> findStudentsByDepartment(int departmentId) throws SQLException {
	    List<User> students = new ArrayList<>();

	    String sql = """
	        SELECT u.* FROM Users u
	        JOIN StudentEnrollments se ON u.user_id = se.student_id
	        JOIN Classes c ON se.class_id = c.class_id
	        WHERE u.role = 'Student' AND c.department_id = ?
	    """;

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, departmentId);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                students.add(mapResultSetToUser(rs));
	            }
	        }
	    }

	    return students;
	}


	@Override
	public List<User> findStudentsByClass(int classId) throws SQLException {
	    List<User> students = new ArrayList<>();

	    String sql = """
	        SELECT u.* FROM Users u
	        JOIN StudentEnrollments se ON u.user_id = se.student_id
	        WHERE se.class_id = ? AND u.role = 'Student'
	    """;

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, classId);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                students.add(mapResultSetToUser(rs));
	            }
	        }
	    } catch (SQLException e) {
	        System.out.println("Error finding students by class ID: " + classId + " : " + e.getMessage());
	        e.printStackTrace();
	        throw e;
	    }

	    return students;
	}


	@Override
	public List<User> findStudentsByAcademicYear(String academicYear) throws SQLException {
	    List<User> students = new ArrayList<>();

	    String sql = """
	        SELECT u.* FROM Users u
	        JOIN StudentEnrollments se ON u.user_id = se.student_id
	        WHERE se.academic_year = ? AND u.role = 'Student'
	    """;

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, academicYear);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                students.add(mapResultSetToUser(rs));
	            }
	        }
	    } catch (SQLException e) {
	        System.out.println("Error finding students by academic year: " + academicYear + " : " + e.getMessage());
	        e.printStackTrace();
	        throw e;
	    }

	    return students;
	}


	@Override
	public List<User> findUsersByRoleAndStatus(String role, String status) throws SQLException {
	    List<User> users = new ArrayList<>();

	    String sql = "SELECT * FROM Users WHERE role = ? AND status = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, role);
	        stmt.setString(2, status);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                users.add(mapResultSetToUser(rs));
	            }
	        }
	    } catch (SQLException e) {
	        System.out.println("Error fetching users by role and status: " + e.getMessage());
	        e.printStackTrace();
	        throw e;
	    }

	    return users;
	}


	@Override
	public List<User> searchStudents(String query) throws SQLException {
		List<User> students = new ArrayList<>();
		String sql = "SELECT * FROM users WHERE role = 'Student' AND " + "(LOWER(full_name) LIKE LOWER(?) OR "
				+ "LOWER(email) LIKE LOWER(?) OR " + "CAST(user_id AS VARCHAR) LIKE ?)";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			String searchParam = "%" + query + "%";
			stmt.setString(1, searchParam);
			stmt.setString(2, searchParam);
			stmt.setString(3, searchParam);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					students.add(mapResultSetToUser(rs));
				}
			}
		} catch (SQLException e) {
			throw e;
		}

		return students;
	}

	@Override
	public List<User> searchUsers(String query) throws SQLException {
		List<User> users = new ArrayList<>();
		String sql = "SELECT * FROM users WHERE " + "LOWER(full_name) LIKE LOWER(?) OR "
				+ "LOWER(email) LIKE LOWER(?) OR " + "CAST(user_id AS VARCHAR) LIKE ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			String searchParam = "%" + query + "%";
			stmt.setString(1, searchParam);
			stmt.setString(2, searchParam);
			stmt.setString(3, searchParam);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					users.add(mapResultSetToUser(rs));
				}
			}
		} catch (SQLException e) {
			throw e;
		}

		return users;
	}
	
	@Override
	public List<User> searchUsersByQueryAndRole(String query, String role) throws SQLException {
	    List<User> users = new ArrayList<>();
	    String sql = "SELECT * FROM users WHERE role = ? AND (LOWER(full_name) LIKE LOWER(?) OR LOWER(email) LIKE LOWER(?) OR CAST(user_id AS VARCHAR) LIKE ?)";
	    
	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	         
	        String searchParam = "%" + query + "%";
	        stmt.setString(1, role);
	        stmt.setString(2, searchParam);
	        stmt.setString(3, searchParam);
	        stmt.setString(4, searchParam);

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                users.add(mapResultSetToUser(rs));
	            }
	        }
	    } catch (SQLException e) {
			throw e;
		}

	    return users;
	}


	@Override
	public List<User> findByStatus(String status) throws SQLException {
		List<User> users = new ArrayList<>();
		// Query using the status column in the updated schema.
		String sql = "SELECT * FROM users WHERE status = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			// Bind the status parameter (e.g., "Active", "Inactive", etc.)
			stmt.setString(1, status);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					users.add(mapResultSetToUser(rs));
				}
			}
		} catch (SQLException e) {
			throw e;
		}

		return users;
	}

	@Override
	public int countUsers() throws SQLException {
		String sql = "SELECT COUNT(*) FROM users";

		try (Connection conn = DatabaseConnection.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {

			if (rs.next()) {
				return rs.getInt(1);
			}
		} catch (SQLException e) {
			throw e;
		}

		return 0;
	}

	@Override
	public int countUsersByStatus(String status) throws SQLException {
	    String sql = "SELECT COUNT(*) FROM users WHERE status = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, status);

	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return rs.getInt(1);
	            }
	        }
	    } catch (SQLException e) {
	        throw e;
	    }

	    return 0;
	}

	@Override
	public boolean updateUserStatus(int userId, String newStatus) throws SQLException {
		User user = getById(userId);		
		if(user == null)
			return false;
		user.setStatus(newStatus);
		update(user);
		return true;
	}

	@Override
	public User getById(Integer id) throws SQLException {
		return findById(id);
	}

	@Override
	public List<User> getAll() throws SQLException {
		return findAll();
	}

	@Override
	public List<User> findAllValidTeachers() {
	    List<User> teachers = new ArrayList<>();
	    String sql = "SELECT u.* " +
	                 "FROM users u " +
	                 "JOIN enrollmentrequests er ON u.user_id = er.user_id " +
	                 "WHERE ( u.role = 'Teacher' or u.role = 'HOD' ) AND u.status = 'Active' " +
	                 "AND er.request_status = 'Approved'";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql);
	         ResultSet rs = stmt.executeQuery()) {

	        while (rs.next()) {
	            User user = mapResultSetToUser(rs); // Use the existing method to map the result
	            teachers.add(user);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return teachers;
	}
	
	@Override
	public List<User> findAllValidTeachersByDepartmentId(String departmentId) {
	    List<User> teachers = new ArrayList<>();
	    String query = """
	        SELECT DISTINCT u.*
	        FROM Users u
	        JOIN EnrollmentRequests er ON u.user_id = er.user_id
	        JOIN Classes c ON er.class_id = c.class_id
	        WHERE (u.role = 'HOD' OR u.role = 'Teacher')
	          AND u.status = 'Active'
	          AND er.request_status = 'Approved'
	          AND c.department_id = ?;
	    """;

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query)) {
	        stmt.setInt(1, Integer.parseInt(departmentId));

	        try (ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                teachers.add(mapResultSetToUser(rs)); // Uses your existing mapping method
	            }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace(); // Replace with proper logging
	    }
	    return teachers;
	}



	
	/**
	 * Maps a database result set to a User object.
	 * 
	 * @param rs The result set positioned at the current row.
	 * @return A populated User object.
	 * @throws SQLException If a database error occurs.
	 */
	private User mapResultSetToUser(ResultSet rs) throws SQLException {
		User user = new User();
		user.setUserId(rs.getInt("user_id"));
		user.setFullName(rs.getString("full_name"));
		user.setEmail(rs.getString("email"));
		user.setPassword(rs.getString("password")); // This would be the hashed password
		user.setPhone(rs.getString("phone"));
		user.setAddress(rs.getString("address"));
		user.setRole(rs.getString("role"));
		user.setStatus(rs.getString("status"));

		Timestamp createdAtTs = rs.getTimestamp("created_at");
		if (createdAtTs != null) {
			user.setCreatedAt(createdAtTs.toLocalDateTime());
		}

		Timestamp updatedAtTs = rs.getTimestamp("updated_at");
		if (updatedAtTs != null) {
			user.setUpdatedAt(updatedAtTs.toLocalDateTime());
		}

		return user;
	}

}