package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.ClassDao;
import com.attendance.dao.NotificationDao;
import com.attendance.models.Notification;
import com.attendance.models.User;
import com.attendance.utils.DatabaseConnection;

/**
 * Data Access Object for handling notifications in the system.
 * Allows insertion and retrieval of notifications based on role and target.
 */
public class NotificationDaoImpl  implements NotificationDao{
	
	private ClassDao classDao = new ClassDaoImpl();

    /**
     * Inserts a new notification into the database.
     *
     * @param notification The notification object to be saved.
     * @return true if insertion is successful, false otherwise.
     * @throws SQLException
     */
	@Override
    public boolean insertNotification(Notification notification) throws SQLException {
        String sql = "INSERT INTO notifications (title, message, sender_id, role, target_role, department_id, class_id, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, notification.getTitle());
            stmt.setString(2, notification.getMessage());
            stmt.setInt(3, notification.getSenderId());
            stmt.setString(4, notification.getRole());
            stmt.setString(5, notification.getTargetRole());

            if (notification.getDepartmentId() != null)
                stmt.setInt(6, notification.getDepartmentId());
            else
                stmt.setNull(6, Types.INTEGER);

            if (notification.getClassId() != null)
                stmt.setInt(7, notification.getClassId());
            else
                stmt.setNull(7, Types.INTEGER);

            return stmt.executeUpdate() > 0;
        }
    }

	@Override
	public boolean createNotice(Notification notice, User user) throws SQLException {
	    String sql;
	    boolean isSaved = false;

	    // Dynamically construct SQL based on role
	    if ("Principal".equalsIgnoreCase(user.getRole())) {
	        sql = "INSERT INTO notifications (title, message, sender_id, role, target_role, created_at) " +
	              "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
	    } else if ("HOD".equalsIgnoreCase(user.getRole())) {
	        sql = "INSERT INTO notifications (title, message, sender_id, role, target_role, department_id, created_at) " +
	              "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
	    } else if ("Teacher".equalsIgnoreCase(user.getRole())) {
	        sql = "INSERT INTO notifications (title, message, sender_id, role, target_role, class_id, created_at) " +
	              "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
	    } else {
	        throw new IllegalArgumentException("Unsupported user role for sending notifications");
	    }

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setString(1, notice.getTitle());
	        stmt.setString(2, notice.getMessage());
	        stmt.setInt(3, user.getUserId());
	        stmt.setString(4, user.getRole());
	        stmt.setString(5, notice.getTargetRole());

	        if ("HOD".equalsIgnoreCase(user.getRole())) {
	            stmt.setInt(6, notice.getDepartmentId());
	        } else if ("Teacher".equalsIgnoreCase(user.getRole())) {
	            stmt.setInt(6, notice.getClassId());
	        }

	        isSaved = stmt.executeUpdate() > 0;
	    }

	    return isSaved;
	}

	@Override
	public boolean createLeaveNotification(Notification notification) {
	    StringBuilder query = new StringBuilder("INSERT INTO notifications (title, message, sender_id, role, target_role");

	    // Always include class_id for leave notifications to teacher
	    query.append(", class_id");
	    query.append(", created_at) VALUES (?, ?, ?, ?, ?, ?, ?)");

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query.toString())) {

	        int index = 1;
	        stmt.setString(index++, notification.getTitle());
	        stmt.setString(index++, notification.getMessage());
	        stmt.setInt(index++, notification.getSenderId());
	        stmt.setString(index++, notification.getRole());
	        stmt.setString(index++, notification.getTargetRole());
	        stmt.setInt(index++, notification.getClassId()); // Only class_id is included
	        stmt.setTimestamp(index, Timestamp.valueOf(LocalDateTime.now()));

	        int rows = stmt.executeUpdate();
	        return rows > 0;

	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}

	

	@Override
	public boolean createEnrollmentRequestNotification(Notification notification) {
	    StringBuilder query = new StringBuilder("INSERT INTO notifications (title, message, sender_id, role, target_role");

	    boolean includeDepartmentId = false;
	    boolean includeClassId = false;

	    switch (notification.getTargetRole().toLowerCase()) {
	        case "hod":
	            includeDepartmentId = true;
	            break;
	        case "teacher":
	            includeClassId = true;
	            break;
	        case "student":
	            includeClassId = true;
	            break;
	        // If Principal or All — don't add dept or class
	    }

	    if (includeDepartmentId) query.append(", department_id");
	    if (includeClassId) query.append(", class_id");

	    query.append(", created_at) VALUES (?, ?, ?, ?, ?");

	    if (includeDepartmentId) query.append(", ?");
	    if (includeClassId) query.append(", ?");

	    query.append(", ?)"); // created_at
	    

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query.toString())) {

	        int index = 1;
	        stmt.setString(index++, notification.getTitle());
	        stmt.setString(index++, notification.getMessage());
	        stmt.setInt(index++, notification.getSenderId());
	        stmt.setString(index++, notification.getRole());
	        stmt.setString(index++, notification.getTargetRole());

	        if (includeDepartmentId) {
	            stmt.setInt(index++, notification.getDepartmentId());
	        }

	        if (includeClassId) {
	            stmt.setInt(index++, notification.getClassId());
	        }

	        stmt.setTimestamp(index, Timestamp.valueOf(LocalDateTime.now()));
	        int rows = stmt.executeUpdate();
	        return rows > 0;

	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}

	
	@Override
	public List<Notification> getAllNotificationsForUser(User user) throws SQLException {
		List<Notification> notifications = new ArrayList<>();
		int userId = user.getUserId();
		String role = user.getRole();

		StringBuilder query = new StringBuilder();
		boolean hasParam = false;
		boolean isClassTeacher = false;
		
		if(role.equalsIgnoreCase(Role.TEACHER)) {
			isClassTeacher = 
			classDao.isClassTeacher(userId);
		}

		if(role.equalsIgnoreCase(Role.PRINCIPAL)) {
			query.append("SELECT DISTINCT * from notifications where role LIKE 'Admin' and target_role LIKE 'Principal' AND created_at >= CURRENT_DATE - INTERVAL '5 months' ORDER BY created_at DESC");
		}
		else {
			query.append("SELECT DISTINCT n.* FROM notifications n ");

			if ("Teacher".equalsIgnoreCase(role)) {
				query.append("LEFT JOIN teacherassignments ta ON ta.teacher_id = ? ")
				.append("LEFT JOIN classes c ON c.class_id = ta.class_id ");
				hasParam = true;
			} else if ("Student".equalsIgnoreCase(role)) {
				query.append("LEFT JOIN studentenrollments se ON se.student_id = ? ")
				.append("LEFT JOIN classes c ON c.class_id = se.class_id ");
				hasParam = true;
			}

			query.append("WHERE (");
			
			if ("HOD".equalsIgnoreCase(role)) {
				query.append("((n.role = 'Principal' or n.role = 'Admin') AND (n.target_role = 'Teacher' OR n.target_role = 'All' OR n.target_role = 'HOD') AND n.class_id IS NULL ) ");
			} else if ("Teacher".equalsIgnoreCase(role)) {
				
				if(isClassTeacher) {
					query.append("((n.role = 'Principal' OR n.role = 'Admin') AND (n.target_role = 'Teacher' OR n.target_role = 'All')) ")
				     .append("OR (n.role = 'HOD' AND (n.target_role = 'Teacher' OR n.target_role = 'All') AND n.department_id = c.department_id) ");
				}
				else {
					query.append("((n.role = 'Principal' OR n.role = 'Admin') AND (n.target_role = 'Teacher' OR n.target_role = 'All') AND n.class_id IS NULL  ) ")
				     .append("OR (n.role = 'HOD' AND (n.target_role = 'Teacher' OR n.target_role = 'All') AND n.department_id = c.department_id AND n.class_id IS NULL  )");
				}
				
			} else if ("Student".equalsIgnoreCase(role)) {
				query.append("(((n.role = 'Principal' or n.role = 'Admin') AND (n.target_role = 'Student' OR n.target_role = 'All')) ")
				.append("OR (n.role = 'HOD' AND (n.target_role = 'Student' OR n.target_role = 'All') ")
				.append("AND n.department_id = c.department_id) ")
				.append("OR (n.role = 'Teacher' AND (n.target_role = 'Student' OR n.target_role = 'All') ")
				.append("AND n.class_id = c.class_id)) ");
			}

			// Add 5-month filter
			query.append(") AND n.created_at >= CURRENT_DATE - INTERVAL '5 months' ");

			query.append("ORDER BY n.created_at DESC");

		}
		
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(query.toString())) {

			if (hasParam) {
				stmt.setInt(1, userId);
			}

			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				notifications.add(mapResultSetToNotification(rs));
			}
		}

		return notifications;
	}



	
    /**
     * Retrieves all notifications targeted to a specific role.
     * E.g., All students will receive notifications where target_role = 'Student' or 'All'.
     *
     * @param targetRole Target user role
     * @return List of notifications
     * @throws SQLException
     */
	@Override
    public List<Notification> getNotificationsForRole(String targetRole) throws SQLException {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE target_role = ? OR target_role = 'All' ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, targetRole);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
        }
        return notifications;
    }

	/**
	 * Deletes a notification by its ID.
	 *
	 * @param notificationId The ID of the notification to delete.
	 * @return true if deletion was successful, false otherwise.
	 * @throws SQLException
	 */
	@Override
	public boolean deleteNotification(int notificationId) throws SQLException {
	    String sql = "DELETE FROM notifications WHERE notification_id = ?";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, notificationId);
	        return stmt.executeUpdate() > 0;
	    }
	}

	@Override
	public List<Notification> getAllNotificationsBySenderId(int senderId) throws SQLException {
	    List<Notification> notifications = new ArrayList<>();

	    String sql = "SELECT * FROM notifications " +
	                 "WHERE sender_id = ? " +
	                 "AND created_at >= CURRENT_DATE - INTERVAL '5 months' " +
	                 "ORDER BY created_at DESC";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, senderId);
	        ResultSet rs = stmt.executeQuery();

	        while (rs.next()) {
	            Notification notification = mapResultSetToNotification(rs);
	            notifications.add(notification);
	        }
	    }

	    return notifications;
	}

	
    /**
     * Maps a ResultSet row to a Notification object.
     *
     * @param rs ResultSet containing notification data
     * @return Notification object
     * @throws SQLException
     */
    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setNotificationId(rs.getInt("notification_id"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));
        n.setSenderId(rs.getInt("sender_id"));
        n.setRole(rs.getString("role"));
        n.setTargetRole(rs.getString("target_role"));
        n.setDepartmentId((Integer) rs.getObject("department_id")); // can be null
        n.setClassId((Integer) rs.getObject("class_id"));           // can be null
        n.setCreatedAt(rs.getTimestamp("created_at"));
        return n;
    }
}
