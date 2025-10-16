package com.attendance.dao;

import java.sql.SQLException;
import java.util.List;

import com.attendance.models.Notification;
import com.attendance.models.User;

public interface NotificationDao {

	/**
	 * Inserts a new notification into the database.
	 *
	 * @param notification The notification object to be saved.
	 * @return true if insertion is successful, false otherwise.
	 * @throws SQLException
	 */
	boolean insertNotification(Notification notification) throws SQLException;

	/**
	 * Retrieves all notifications targeted to a specific role.
	 * E.g., All students will receive notifications where target_role = 'Student' or 'All'.
	 *
	 * @param targetRole Target user role
	 * @return List of notifications
	 * @throws SQLException
	 */
	List<Notification> getNotificationsForRole(String targetRole) throws SQLException;

	/**
	 * Deletes a notification by its ID.
	 *
	 * @param notificationId The ID of the notification to delete.
	 * @return true if deletion was successful, false otherwise.
	 * @throws SQLException
	 */
	boolean deleteNotification(int notificationId) throws SQLException;

	boolean createNotice(Notification notice, User user) throws SQLException;

	List<Notification> getAllNotificationsForUser(User user) throws SQLException;

	List<Notification> getAllNotificationsBySenderId(int senderId) throws SQLException;

	boolean createEnrollmentRequestNotification(Notification notification);

	boolean createLeaveNotification(Notification notification);

}
