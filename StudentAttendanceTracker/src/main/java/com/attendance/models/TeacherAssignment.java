package com.attendance.models;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import com.attendance.dao.ClassDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;

/**
 * TeacherAssignment model class representing the TeacherAssignments table.
 *
 * Final Schema:
 * ---------------------------------------------------------
 * assignment_id  SERIAL PRIMARY KEY
 * teacher_id     INTEGER NOT NULL REFERENCES Users(user_id)
 * subject_code   VARCHAR(20) NOT NULL REFERENCES Subjects(subject_code)
 * class_id       INTEGER NOT NULL REFERENCES Classes(class_id)
 * academic_year  VARCHAR(20) NOT NULL
 * status         VARCHAR(20) NOT NULL DEFAULT 'Active'
 *                CHECK (status IN ('Active', 'Inactive'))
 * created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
 * updated_at     TIMESTAMP
 * UNIQUE (teacher_id, subject_code, class_id, academic_year)
 * ---------------------------------------------------------
 */
public class TeacherAssignment {
    
    // Primary key: Unique assignment identifier
    private int assignmentId;
    
    // Foreign key: Teacher's user ID
    private int teacherId;
    
    // Foreign key: Subject code (from Subjects table)
    private String subjectCode;
    
    // Foreign key: Class ID (from Classes table)
    private int classId;
    
    // The academic year for which this assignment is valid (e.g., "2024-2025")
    private String academicYear;
    
    // Assignment status: typically "Active" or "Inactive"
    private String status;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Optional references to related entities for ease of access
    private User teacher;
    private List<Subject> subjects;
    private List<ClassEntity> classEntities;
    
    private UserDao userDao;
    private SubjectDao subjectsDao;
    private ClassDao classDao;
    
    /**
     * Default constructor.
     */
    public TeacherAssignment() {
    	userDao = new UserDaoImpl();
    	subjectsDao = new SubjectDaoImpl();
    	classDao = new ClassDaoImpl();
    }
    
    /**
     * Constructor with essential fields.
     *
     * @param teacherId    the teacher's user ID.
     * @param subjectCode  the subject code.
     * @param classId      the class ID.
     * @param academicYear the academic year (e.g., "2024-2025").
     * @param status       the assignment status.
     */
    public TeacherAssignment(int teacherId, String subjectCode, int classId, String academicYear, String status) {
        this.teacherId = teacherId;
        this.subjectCode = subjectCode;
        this.classId = classId;
        this.academicYear = academicYear;
        this.status = status;
        userDao = new UserDaoImpl();
    	subjectsDao = new SubjectDaoImpl();
    	classDao = new ClassDaoImpl();
    }
    
    /**
     * Full constructor.
     *
     * @param assignmentId the unique assignment ID.
     * @param teacherId    the teacher's user ID.
     * @param subjectCode  the subject code.
     * @param classId      the class ID.
     * @param academicYear the academic year.
     * @param status       the assignment status.
     * @param createdAt    creation timestamp.
     * @param updatedAt    update timestamp.
     */
    public TeacherAssignment(int assignmentId, int teacherId, String subjectCode, int classId,
                             String academicYear, String status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.assignmentId = assignmentId;
        this.teacherId = teacherId;
        this.subjectCode = subjectCode;
        this.classId = classId;
        this.academicYear = academicYear;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        userDao = new UserDaoImpl();
    	subjectsDao = new SubjectDaoImpl();
    	classDao = new ClassDaoImpl();
    }
    
    // Getters and Setters
    
    public int getAssignmentId() {
        return assignmentId;
    }
    
    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }
    
    public int getTeacherId() {
        return teacherId;
    }
    
    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }
    
    public String getSubjectCode() {
        return subjectCode;
    }
    
    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }
    
    public int getClassId() {
        return classId;
    }
    
    public void setClassId(int classId) {
        this.classId = classId;
    }
    
    public String getAcademicYear() {
        return academicYear;
    }
    
    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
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
    
    // Optional join references
    
    /**
     * Gets the associated User (teacher) object.
     * @return the teacher object.
     */
    public User getTeacher() {
        try {
			return userDao.getById(teacherId);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return null;
		}
    }
    
    /**
     * Sets the associated User (teacher) object.
     * Also updates teacherId accordingly.
     * @param teacher the teacher object.
     */
    public void setTeacher(User teacher) {
        this.teacher = teacher;
        if (teacher != null) {
            this.teacherId = teacher.getUserId();
        }
    }
    
    /**
     * Gets the associated Subject object.
     * @return the subject.
     */
    public List<Subject> getSubjects() {
        return subjectsDao.getSubjectsByTeacherId(teacherId);
    }
    
    /**
     * Sets the associated Subject object.
     * Also updates subjectCode accordingly.
     * @param subject the subject object.
     */
    public void setSubjects(List<Subject> subjects) {
        this.subjects = subjects;
    }
    
    /**
     * Gets the associated ClassEntity object.
     * @return the class entity.
     */
    public List<ClassEntity> getClassEntities() {
    	return classDao.getClassesByClassTeacherId(teacherId);
        
    }
    
    /**
     * Sets the associated ClassEntity object.
     * Also updates classId accordingly.
     * @param classEntity the class entity object.
     */
    public void setClassEntity(List<ClassEntity> classEntities) {
        this.classEntities = classEntities;
    }
    
    @Override
    public String toString() {
        return "TeacherAssignment{" +
                "assignmentId=" + assignmentId +
                ", teacherId=" + teacherId +
                ", subjectCode='" + subjectCode + '\'' +
                ", classId=" + classId +
                ", academicYear='" + academicYear + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
