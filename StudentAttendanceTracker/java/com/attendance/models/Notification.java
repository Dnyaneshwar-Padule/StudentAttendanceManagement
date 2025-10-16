package com.attendance.models;

import java.sql.Timestamp;

/**
 * Represents a Notification sent by higher authorities (Principal, HOD, Teacher)
 * to target roles (Students, Teachers, HODs, or All).
 * 
 * Each notification may optionally be tied to a department or a class.
 */
public class Notification {

    private int notificationId;
    private String title;
    private String message;
    private int senderId;
    private String role;         // Sender role: Admin, Principal, HOD, Teacher
    private String targetRole;   // Recipient role: HOD, Teacher, Student, All
    private Integer departmentId;
    private Integer classId;
    private Timestamp createdAt;

    /** Default constructor */
    public Notification() {}

    /** Parameterized constructor */
    public Notification(int notificationId, String title, String message, int senderId,
                        String role, String targetRole, Integer departmentId, Integer classId, Timestamp createdAt) {
        this.notificationId = notificationId;
        this.title = title;
        this.message = message;
        this.senderId = senderId;
        this.role = role;
        this.targetRole = targetRole;
        this.departmentId = departmentId;
        this.classId = classId;
        this.createdAt = createdAt;
    }

    /** @return Notification ID (Primary Key) */
    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    /** @return Title of the notification */
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    /** @return Body message of the notification */
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    /** @return User ID of the sender */
    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    /** @return Role of the sender (e.g., Principal, HOD) */
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /** @return Target role (e.g., Student, Teacher, All) */
    public String getTargetRole() {
        return targetRole;
    }

    public void setTargetRole(String targetRole) {
        this.targetRole = targetRole;
    }

    /** @return Department ID if applicable */
    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    /** @return Class ID if applicable */
    public Integer getClassId() {
        return classId;
    }

    public void setClassId(Integer classId) {
        this.classId = classId;
    }

    /** @return Timestamp when the notification was created */
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "notificationId=" + notificationId +
                ", title='" + title + '\'' +
                ", message='" + message + '\'' +
                ", senderId=" + senderId +
                ", role='" + role + '\'' +
                ", targetRole='" + targetRole + '\'' +
                ", departmentId=" + departmentId +
                ", classId=" + classId +
                ", createdAt=" + createdAt +
                '}';
    }
}
