package com.attendance.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.attendance.constants.Role;
import com.attendance.dao.ClassDao;
import com.attendance.dao.NotificationReadDao;
import com.attendance.models.User;
import com.attendance.utils.DatabaseConnection;

public class NotificationReadDaoImpl implements NotificationReadDao {

	private ClassDao classDao = new ClassDaoImpl(); 
    // Mark a notification as read by a user
	@Override
    public void markNotificationAsRead(int notificationId, int userId) throws SQLException {
        String sql = "INSERT INTO notification_reads (notification_id, user_id) VALUES (?, ?) ON CONFLICT DO NOTHING";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, notificationId);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    // Check if a notification has been read by a user
	@Override
    public boolean isNotificationRead(int notificationId, int userId) throws SQLException {
        String sql = "SELECT 1 FROM notification_reads WHERE notification_id = ? AND user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, notificationId);
            stmt.setInt(2, userId);

            ResultSet rs = stmt.executeQuery();
            return rs.next(); // returns true if a record exists
        }
    }

    // Get unread notification count for a user
	@Override
	public int getUnreadCountForUser(User user) throws SQLException {
	    int userId = user.getUserId();
	    String role = user.getRole();

	    StringBuilder query = new StringBuilder();
	    query.append("SELECT COUNT(DISTINCT n.notification_id) FROM notifications n ");

	    boolean hasParam = false;
		boolean isClassTeacher = false;
		
		if(role.equalsIgnoreCase(Role.TEACHER)) {
			isClassTeacher = 
			classDao.isClassTeacher(userId);
		}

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
	    } else if ("Principal".equalsIgnoreCase(role)) {
	        query.append("(n.target_role = 'Principal') ");
	    }

	    // Add 5-month filter
	    query.append(") AND n.created_at >= CURRENT_DATE - INTERVAL '5 months' ");

	    // Only unread
	    query.append("AND NOT EXISTS (SELECT 1 FROM notification_reads nr WHERE nr.notification_id = n.notification_id AND nr.user_id = ?)");

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query.toString())) {

	        if (hasParam) {
	            stmt.setInt(1, userId);
	            stmt.setInt(2, userId);
	        } else {
	            stmt.setInt(1, userId);
	        }
	        
	        ResultSet rs = stmt.executeQuery();
	        if (rs.next()) {
	            return rs.getInt(1);
	        }

	        return 0;
	    }
	}


}
