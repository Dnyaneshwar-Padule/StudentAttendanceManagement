package com.attendance.models;

public class Teacher {
	private int teacherId;
	private String fullName;
	private String email;
	private String phone;
	private String status;
	private String departmentName;
	private boolean isHod;
	private boolean isClassTeacher;
	private String assignedSubjects;

	// Constructors
	public Teacher() {
	}

	public Teacher(int teacherId, String fullName, String email, String phone, String status, String departmentName,
			boolean isHod, boolean isClassTeacher, String assignedSubjects) {
		this.teacherId = teacherId;
		this.fullName = fullName;
		this.email = email;
		this.phone = phone;
		this.status = status;
		this.departmentName = departmentName;
		this.isHod = isHod;
		this.isClassTeacher = isClassTeacher;
		this.assignedSubjects = assignedSubjects;
	}

	// Getters and Setters
	public int getTeacherId() {
		return teacherId;
	}

	public void setTeacherId(int teacherId) {
		this.teacherId = teacherId;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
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

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}

	public boolean isHod() {
		return isHod;
	}

	public void setHod(boolean isHod) {
		this.isHod = isHod;
	}

	public boolean isClassTeacher() {
		return isClassTeacher;
	}

	public void setClassTeacher(boolean isClassTeacher) {
		this.isClassTeacher = isClassTeacher;
	}

	// 🟢 Check if the teacher is Active
	public boolean isActive() {
		return "Active".equalsIgnoreCase(this.status);
	}

	// 🟢 Check if the teacher has assigned subjects
	public boolean hasSubjects() {
		return assignedSubjects != null && !assignedSubjects.isEmpty();
	}

	// 🟢 Get formatted subject list (comma-separated)
	public String getFormattedSubjects() {
		return hasSubjects() ? String.join(", ", assignedSubjects) : "No Subjects Assigned";
	}

	// 🟢 Check if the teacher is ONLY a HOD (Not a regular teacher)
	public boolean isOnlyHod() {
		return isHod && !isClassTeacher && !hasSubjects();
	}

	// 🟢 Check if the teacher is ONLY a Class Teacher (Not a HOD)
	public boolean isOnlyClassTeacher() {
		return isClassTeacher && !isHod && !hasSubjects();
	}
	
	public void setIsHod(boolean status) {
		isHod = status;
	}
	public boolean getIsHod() {
		return isHod;
	}
	
	public void setIsClassTeacher(boolean status) {
		isClassTeacher = status;
	}
	
	public boolean  getIsClassTeacher() {
		return isClassTeacher;
	}
	
    // ✅ Getter & Setter for assignedSubjects
    public String getAssignedSubjects() {
        return assignedSubjects;
    }

    public void setAssignedSubjects(String assignedSubjects) {
        this.assignedSubjects = assignedSubjects;
    }
	
}
