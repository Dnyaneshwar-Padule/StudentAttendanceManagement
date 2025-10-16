package com.attendance.test;

import java.io.File;
import java.sql.SQLException;

public class Test {

	public static void main(String[] args) throws SQLException {
		
		
		
		//UserDao userDao = new UserDaoImpl();
		//ClassDao classDao = new ClassDaoImpl();
		 //SubjectDao subjectDao = new  SubjectDaoImpl();
		//DepartmentSubjectDao d = new DepartmentSubjectDaoImpl();
		//TeacherAssignmentDao t = new TeacherAssignmentDaoImpl();
		//TimetableDao timetableDao = new TimetableDaoImpl();
		
		/*
		
		List<TeacherAssignment> tl = t.findAllHODsByStatus(com.attendance.constants.Status.ACTIVE);
		for(TeacherAssignment ta : tl) {
			User user = userDao.getById(ta.getTeacherId());
			
			System.out.println(user);
		}
		
		List<ClassEntity> cl = classDao.getClassesByDepartment(5);
		for(ClassEntity c : cl) {
			System.out.println(c);
		}
		
		*/
		
		//Timetable ti =  timetableDao.getCurrentLectureForStudent(49);
		
		//Teach
		
		/*
		if(ti != null) {
			System.out.println(ti.getSubjectCode() + " : " + subjectDao.getSubjectByCode(ti.getSubjectCode()).getName() );
		}
		
		ti = timetableDao.getNextLectureForStudent(49);
		if(ti != null) {
			System.out.println(ti.getSubjectCode() + " : " + subjectDao.getSubjectByCode(ti.getSubjectCode()).getName() );
		}
		System.out.println(t.findBySubject("22617").getTeacherId());
		ti = timetableDao.getCurrentLectureByTeacherId(t.findBySubject("22617").getTeacherId(), "2024-2025");
		if(ti!=null) {
			System.out.println(ti.getSubjectCode() + "  : "  + ti.getClassId() + " : "  + ti.getRoom());
		}
		else {
			System.out.println("null");
		}
		ti = timetableDao.getNextLectureByTeacherId(t.findBySubject("22617").getTeacherId(), "2024-2025");
		if(ti!=null) {
			System.out.println(ti.getSubjectCode() + "  : "  + ti.getClassId() + " : "  + ti.getRoom());
		}
		else {
			System.out.println("null");
		}
		List<Teacher> teachers = new TeacherDaoImpl().getAllTeachersByDepartment(2);
		
		for(Teacher te : teachers) {
			System.out.println(te.getFullName()  );
		} */
		
		/*
		List<ClassEntity> l = classDao.getClassBySubjectID("22102");
		
		for(ClassEntity c : l) {
			System.out.println(c.getClassName());			
		}
		
		System.out.println(d.findByDepartmentAndSubject(5, "22617").getSemester());
		
		System.out.println( classDao.getClassIdBySubjectAndDepartment("22617", "5" ) );
	
		*/
		
		//User user = userDao.getById(1);
		//user.setPassword("Admin@123");
		//userDao.updatePassword(1, "Admin@123");

		/*
		File file = new File("resources/database/schema.sql");
		
		if(file == null) {
			System.out.println("Not Exists");
		}
		else {
			System.out.println("Exists");
		}
		*/
	}

}
