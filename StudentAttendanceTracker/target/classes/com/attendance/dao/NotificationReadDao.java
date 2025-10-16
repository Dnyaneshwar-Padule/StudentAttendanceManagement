package com.attendance.dao;

import java.sql.SQLException;

import com.attendance.models.User;

public interface NotificationReadDao {

	void markNotificationAsRead(int notificationId, int userId) throws SQLException;

	boolean isNotificationRead(int notificationId, int userId) throws SQLException;


	int getUnreadCountForUser(User user) throws SQLException;

}
