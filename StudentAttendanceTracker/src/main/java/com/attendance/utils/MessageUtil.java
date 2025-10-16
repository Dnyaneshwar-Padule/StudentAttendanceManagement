package com.attendance.utils;

public class MessageUtil {
	
    public static String composePrincipalMessage(String name, String role, String department) {
        StringBuilder sb = new StringBuilder();
        sb.append("Dear Principal,\n\n");
        sb.append("A new enrollment request has been submitted by a faculty member for verification.\n\n");
        sb.append("Details:\n");
        sb.append("• Name: ").append(name).append("\n");
        sb.append("• Role: ").append(role).append("\n");

        if ("HOD".equalsIgnoreCase(role) && department != null) {
            sb.append("• Department: ").append(department).append("\n");
        }

        sb.append("\nKindly review and take appropriate action at your earliest convenience.\n\n");
        sb.append("Regards,\nStudent Attendance Management System");
        return sb.toString();
    }

    public static String composePrincipalMessage(String name, String role, String department, String subjectCode, String subject) {
    	StringBuilder sb = new StringBuilder();
    	sb.append("Dear Principal,\n\n");
    	sb.append("A new enrollment request has been submitted by a faculty member for verification.\n\n");
    	sb.append("Details:\n");
    	sb.append("• Name: ").append(name).append("\n");
    	sb.append("• Role: ").append(role).append("\n");
    	
    	if ("HOD".equalsIgnoreCase(role) && department != null) {
    		sb.append("• Department: ").append(department).append("\n");
    	}
    	
    	sb.append("• Subject code: ").append(subjectCode).append("\n");
    	sb.append("• Subject Name: ").append(subject).append("\n");
    	
    	sb.append("\nKindly review and take appropriate action at your earliest convenience.\n\n");
    	sb.append("Regards,\nStudent Attendance Management System");
    	return sb.toString();
    }
    
    public static String getHODNotificationMessage(String role, String name, String department, String academicYear) {
        StringBuilder message = new StringBuilder();

        message.append("Dear HOD,\n\n");

        if ("Teacher".equalsIgnoreCase(role)) {
            message.append("A new enrollment request has been submitted by a faculty member for your verification.\n\n");
            message.append("Details:\n");
            message.append("• Name: ").append(name).append("\n");
            message.append("• Role: Teacher\n");
            message.append("• Department: ").append(department).append("\n");
            message.append("\nKindly review and take appropriate action at your earliest convenience.");
        } else if ("Student".equalsIgnoreCase(role)) {
            message.append("A new enrollment request has been submitted by a student for your department.\n\n");
            message.append("Details:\n");
            message.append("• Name: ").append(name).append("\n");
            message.append("• Department: ").append(department).append("\n");
            message.append("• Academic Year: ").append(academicYear).append("\n");
            message.append("\nKindly review and approve the request after necessary verification.");
        }

        message.append("\n\nRegards,\nStudent Attendance Management System");

        return message.toString();
    }
    
    public static String getHODNotificationMessage(String role, String name, String department, String academicYear,String subjectCode, String subjectName) {
    	StringBuilder message = new StringBuilder();
    	
    	message.append("Dear HOD,\n\n");
    	message.append("A new enrollment request has been submitted by a faculty member for your verification.\n\n");
    	message.append("Details:\n");
    	message.append("• Name: ").append(name).append("\n");
    	message.append("• Role: Teacher\n");
    	message.append("• Department: ").append(department).append("\n");
    	message.append("• Subject code: ").append(subjectCode).append("\n");
    	message.append("• Subject name: ").append(subjectName).append("\n");
    	message.append("\nKindly review and take appropriate action at your earliest convenience.");
    	message.append("\n\nRegards,\nStudent Attendance Management System");

    	return message.toString();
    }
    
    
    public static String getClassTeacherNotificationMessage(String studentName, String className, String department, String academicYear) {
        StringBuilder message = new StringBuilder();

        message.append("Dear Class Teacher,\n\n");
        message.append("You have received a new student enrollment request that requires your verification.\n\n");
        message.append("Student Details:\n");
        message.append("• Name: ").append(studentName).append("\n");
        message.append("• Class: ").append(className).append("\n");
        message.append("• Department: ").append(department).append("\n");
        message.append("• Academic Year: ").append(academicYear).append("\n");
        
        message.append("\nPlease review and take necessary action at your earliest convenience.");
        message.append("\n\nRegards,\nStudent Attendance Management System");

        return message.toString();
    }
    
    public static String composeLeaveNotificationForClassTeacher(String studentName) {
        StringBuilder message = new StringBuilder();

        message.append("Dear Class Teacher,\n\n");
        message.append("This is to inform you that the following student has submitted a leave request:\n\n");
        message.append("• Name: ").append(studentName).append("\n\n");
        message.append("Kindly review the request and take appropriate action.\n\n");
        message.append("Regards,\n");
        message.append("Student Attendance Management System");

        return message.toString();
    }

    
}
