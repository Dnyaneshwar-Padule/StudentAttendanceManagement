package com.attendance.test;

import java.util.List;

import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.models.Subject;

public class TestSubjectDaoImpl {

	public static void main(String[] args) {
		
		SubjectDaoImpl s = new SubjectDaoImpl();
		
		System.out.println("Testing SubjectDaoImpl\n");
		
		System.out.println("Getting all subjects");
		List<Subject> slist = s.getAllSubjects();
		
		System.out.println("Total Subjects : " + slist.size());
		
		for(Subject sbjt : slist) {
			System.out.println(sbjt.getCode() + " : " + sbjt.getName());
		}
		
		if(slist != null)
			slist.clear();
		
		System.out.println("\n\n\nGetting all subjects by Department ID");
		slist = s.getSubjectsByDepartmentId(5); //Computer Engineering
		
		System.out.println("Total Subjects : " + slist.size());
		
		for(Subject sbjt : slist) {
			System.out.println(sbjt.getCode() + " : " + sbjt.getName());
		}
		
	
		
		if(slist != null)
			slist.clear();
		
		System.out.println("\n\n\nGetting all subjects by Semester 1");
		slist = s.getSubjectsBySemester(1); //Computer Engineering
		
		System.out.println("Total Subjects : " + slist.size());
		
		for(Subject sbjt : slist) {
			System.out.println(sbjt.getCode() + " : " + sbjt.getName());
		}
		
		if(slist != null)
			slist.clear();
		
		System.out.println("\n\n\nGetting all subjects by Semester 2");
		slist = s.getSubjectsBySemester(2); //Computer Engineering
		
		System.out.println("Total Subjects : " + slist.size());
		
		for(Subject sbjt : slist) {
			System.out.println(sbjt.getCode() + " : " + sbjt.getName());
		}
		
		if(slist != null)
			slist.clear();
		
		System.out.println("\n\n\nGetting all subjects by Semester 3");
		slist = s.getSubjectsBySemester(3); //Computer Engineering
		
		System.out.println("Total Subjects : " + slist.size());
		
		for(Subject sbjt : slist) {
			System.out.println(sbjt.getCode() + " : " + sbjt.getName());
		}
		
		if(slist != null)
			slist.clear();
		
		System.out.println("\n\n\nGetting all subjects by Semester 4");
		slist = s.getSubjectsBySemester(4); //Computer Engineering
		
		System.out.println("Total Subjects : " + slist.size());
		
		for(Subject sbjt : slist) {
			System.out.println(sbjt.getCode() + " : " + sbjt.getName());
		}
		
		if(slist != null)
			slist.clear();
		
		System.out.println("\n\n\nGetting all subjects by Semester 5");
		slist = s.getSubjectsBySemester(5); //Computer Engineering
		
		System.out.println("Total Subjects : " + slist.size());
		
		for(Subject sbjt : slist) {
			System.out.println(sbjt.getCode() + " : " + sbjt.getName());
		}
		
		if(slist != null)
			slist.clear();
		
		
		System.out.println("\n\n\nGetting all subjects by Semester 6");
		slist = s.getSubjectsBySemester(6); //Computer Engineering
		
		System.out.println("Total Subjects : " + slist.size());
		
		for(Subject sbjt : slist) {
			System.out.println(sbjt.getCode() + " : " + sbjt.getName());
		}
		
		if(slist != null)
			slist.clear();
		
		System.out.println("\n\n\nGetting all subjects by Department (Computer Engineering) And Semester (6)");
		slist = s.getSubjectByDepartmentSemester(5, "6"); //Computer Engineering
	
		System.out.println("Total Subjects : " + slist.size());
		
		for(Subject sbjt : slist) {
			System.out.println(sbjt.getCode() + " : " + sbjt.getName());
		}
		
		if(slist != null)
			slist.clear();
		
		
		
		// 22617        | Mobile Application Development
		//Subject subject = new Subject("Mobile Application Development", "226171");
		Subject subject = new Subject("Mobile Application Development", "226171");
		System.out.println("Subject_name : " + subject.getName() + " Subject_code : " + subject.getCode());
		

		System.out.println("Trying to create a new Subject");
		if(s.createSubject(subject)) {
			System.out.println("Subject is added successfully !");
		}
		else {
			System.out.println("Subject already exists !");			
		}
		
		
		System.out.println("\n\nGetting Subject by Id");
		Subject sub = s.getSubjectById(226171);
		if(sub == null) {
			System.out.println("Subject with id 226171 does not exists !");
		}
		else {
			System.out.println("Subject Found !!");
			System.out.println("Subject_code : " + sub.getCode() + " subject_Name : " + sub.getName());
		}
		
		if (s.deleteSubject("226171")) {
			System.out.println("226171 is deleted Successfully !");
		}
		else {
			System.out.println("226171 can not be deleted !!");			
		}
		
	}

}
