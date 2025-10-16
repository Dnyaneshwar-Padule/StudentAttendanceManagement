package com.attendance.models;

import java.sql.SQLException;
import java.util.Date;

import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;

public class Student {
	// User details (from Users table)
	private int userId;
	private String name;
	private String email;
	private String phone;
	private String address;
	private String userStatus;
	private String userRole;
	private Date userCreatedDate;
	private Date userUpdatedDate;

	// Enrollment Request details (from EnrollmentRequests table)
	private int enrollmentRequestId;
	private String enrollmentRequestStatus;
	private Date enrollmentRequestRequestedAt;
	private Date enrollmentRequestReviewedAt;
	private Integer approvedBy;

	// Student Enrollment details (from StudentEnrollments table)
	private String studentEnrollmentId;
	private String academicYear;
	private int classId;
	private String semester;
	private Date studentEnrollmentDate;
	private String studentEnrollmentStatus;
	private Integer studentRollNumber;

	private String departmentName;
	private String className;

	private DepartmentDao departmentDao = new DepartmentDaoImpl();
	private ClassDao classDao = new ClassDaoImpl();

	// Constructors
	public Student() {
	}

	// Getters and Setters
	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getUserStatus() {
		return userStatus;
	}

	public void setUserStatus(String userStatus) {
		this.userStatus = userStatus;
	}

	public String getUserRole() {
		return userRole;
	}

	public void setUserRole(String userRole) {
		this.userRole = userRole;
	}

	public Date getUserCreatedDate() {
		return userCreatedDate;
	}

	public void setUserCreatedDate(Date userCreatedDate) {
		this.userCreatedDate = userCreatedDate;
	}

	public Date getUserUpdatedDate() {
		return userUpdatedDate;
	}

	public void setUserUpdatedDate(Date userUpdatedDate) {
		this.userUpdatedDate = userUpdatedDate;
	}

	public int getEnrollmentRequestId() {
		return enrollmentRequestId;
	}

	public void setEnrollmentRequestId(int enrollmentRequestId) {
		this.enrollmentRequestId = enrollmentRequestId;
	}

	public String getEnrollmentRequestStatus() {
		return enrollmentRequestStatus;
	}

	public void setEnrollmentRequestStatus(String enrollmentRequestStatus) {
		this.enrollmentRequestStatus = enrollmentRequestStatus;
	}

	public Date getEnrollmentRequestRequestedAt() {
		return enrollmentRequestRequestedAt;
	}

	public void setEnrollmentRequestRequestedAt(Date enrollmentRequestRequestedAt) {
		this.enrollmentRequestRequestedAt = enrollmentRequestRequestedAt;
	}

	public Date getEnrollmentRequestReviewedAt() {
		return enrollmentRequestReviewedAt;
	}

	public void setEnrollmentRequestReviewedAt(Date enrollmentRequestReviewedAt) {
		this.enrollmentRequestReviewedAt = enrollmentRequestReviewedAt;
	}

	public Integer getApprovedBy() {
		return approvedBy;
	}

	public void setApprovedBy(Integer approvedBy) {
		this.approvedBy = approvedBy;
	}

	public String getStudentEnrollmentId() {
		return studentEnrollmentId;
	}

	public void setStudentEnrollmentId(String studentEnrollmentId) {
		this.studentEnrollmentId = studentEnrollmentId;
	}

	public String getAcademicYear() {
		return academicYear;
	}

	public void setAcademicYear(String academicYear) {
		this.academicYear = academicYear;
	}

	public int getClassId() {
		return classId;
	}

	public void setClassId(int classId) {
		this.classId = classId;
		className = classDao.getClassById(classId).getClassName();
		try {
			departmentName = departmentDao.getDepartmentById(classDao.getDepartmentId(classId)).getDepartmentName();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public String getSemester() {
		return semester;
	}

	public void setSemester(String semester) {
		this.semester = semester;
	}

	public Date getStudentEnrollmentDate() {
		return studentEnrollmentDate;
	}

	public void setStudentEnrollmentDate(Date studentEnrollmentDate) {
		this.studentEnrollmentDate = studentEnrollmentDate;
	}

	public String getStudentEnrollmentStatus() {
		return studentEnrollmentStatus;
	}

	public void setStudentEnrollmentStatus(String studentEnrollmentStatus) {
		this.studentEnrollmentStatus = studentEnrollmentStatus;
	}

	public Integer getStudentRollNumber() {
		return studentRollNumber;
	}

	public void setStudentRollNumber(Integer studentRollNumber) {
		this.studentRollNumber = studentRollNumber;
	}

	public String getDepartmentName() {
		try {
			if (departmentName != null && !departmentName.isEmpty()) {
				return departmentName;
			} else {
				departmentName = departmentDao.getDepartmentById(classDao.getDepartmentId(classId)).getDepartmentName();
				return departmentName;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return null;
		}
	}

	public String getClassName() {
		try {
			if (className != null && !className.isEmpty()) {
				return className;
			} else {
				className = classDao.getClassById(classId).getClassName();
				return className;
			}
		} catch (Exception e) {
			return "NA";
		}
	}

	// toString Method for Debugging
	@Override
	public String toString() {
		return "Student{" + "userId=" + userId + ", name='" + name + '\'' + ", email='" + email + '\'' + ", phone='"
				+ phone + '\'' + ", address='" + address + '\'' + ", userStatus='" + userStatus + '\'' + ", userRole='"
				+ userRole + '\'' + ", userCreatedDate=" + userCreatedDate + ", userUpdatedDate=" + userUpdatedDate
				+ ", enrollmentRequestId=" + enrollmentRequestId + ", enrollmentRequestStatus='"
				+ enrollmentRequestStatus + '\'' + ", enrollmentRequestRequestedAt=" + enrollmentRequestRequestedAt
				+ ", enrollmentRequestReviewedAt=" + enrollmentRequestReviewedAt + ", approvedBy=" + approvedBy
				+ ", studentEnrollmentId='" + studentEnrollmentId + '\'' + ", academicYear='" + academicYear + '\''
				+ ", classId=" + classId + ", semester='" + semester + '\'' + ", studentEnrollmentDate="
				+ studentEnrollmentDate + ", studentEnrollmentStatus='" + studentEnrollmentStatus + '\''
				+ ", studentRollNumber=" + studentRollNumber + '}';
	}
}
