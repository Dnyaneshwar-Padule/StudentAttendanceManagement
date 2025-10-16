package com.attendance.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model class representing a leave application.
 * Maps to the LeaveApplications table in the database.
 */
public class LeaveApplication {
    private int leaveId;                    // Primary key
    private int studentId;                 // ID of the student applying for leave
    private int classId;                   // Class to which the student belongs
    private String reason;                 // Reason for the leave
    private LocalDate startDate;          // Leave start date
    private LocalDate endDate;            // Leave end date
    private String status;                // Pending, Approved, Rejected
    private Integer approvedBy;           // User ID of approver (nullable)
    private LocalDateTime approvalDate;   // DateTime of approval (nullable)
    private String remarks;               // Optional remarks from approver
    private LocalDateTime createdAt;      // Timestamp when leave was applied
    private LocalDateTime updatedAt;      // Timestamp when leave was last updated (nullable)

    public LeaveApplication() {
    }

    public LeaveApplication(int leaveId, int studentId, int classId, String reason,
                            LocalDate startDate, LocalDate endDate, String status,
                            Integer approvedBy, LocalDateTime approvalDate, String remarks,
                            LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.leaveId = leaveId;
        this.studentId = studentId;
        this.classId = classId;
        this.reason = reason;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.approvedBy = approvedBy;
        this.approvalDate = approvalDate;
        this.remarks = remarks;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getLeaveId() {
        return leaveId;
    }

    public void setLeaveId(int leaveId) {
        this.leaveId = leaveId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(Integer approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDateTime getApprovalDate() {
        return approvalDate;
    }

    public void setApprovalDate(LocalDateTime approvalDate) {
        this.approvalDate = approvalDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Check if leave is approved for a specific date.
     */
    public boolean isLeaveActiveOn(LocalDate date) {
        return "Approved".equalsIgnoreCase(status) &&
                (date != null && !date.isBefore(startDate) && !date.isAfter(endDate));
    }

    @Override
    public String toString() {
        return "LeaveApplication{" +
                "leaveId=" + leaveId +
                ", studentId=" + studentId +
                ", classId=" + classId +
                ", reason='" + reason + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", status='" + status + '\'' +
                ", approvedBy=" + approvedBy +
                ", approvalDate=" + approvalDate +
                ", remarks='" + remarks + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
