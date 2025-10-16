package com.attendance.test;

import java.util.List;

import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.models.ClassEntity;

public class TestClassDaoImpl {
	
	public static void main(String[] args) {
		System.out.println("Testing ClasDaoImpl \n");
		
		ClassDaoImpl c = new ClassDaoImpl();
		List<ClassEntity> cle = null;
		
		System.out.println("\n\nAll Classes ");
		cle = c.getAllClasses();
		System.out.println("Total Classes : " + cle.size());
		
		for(ClassEntity ce : cle) {
			System.out.println(ce.getId() + " : " + ce.getClassName() + " : " +  ce.getDepartmentId() );
		}
		
		if(cle != null)
			cle.clear();
		
		
		System.out.println("\n\n Classes By Academic Year");
		cle = c.getClassesByAcademicYear("2024-2025");
		System.out.println("Total Classes : " + cle.size());
		
		for(ClassEntity ce : cle) {
			System.out.println(ce.getId() + " : " + ce.getClassName() + " : " +  ce.getDepartmentId() );
		}
		
		if(cle != null)
			cle.clear();
		
		System.out.println("\n\n Classes By Department Id (5)");
		cle = c.getClassesByDepartment(5); //Computer Engineering
		System.out.println("Total Classes : " + cle.size());
		
		for(ClassEntity ce : cle) {
			System.out.println(ce.getId() + " : " + ce.getClassName() + " : " +  ce.getDepartmentId() );
		}
		
		if(cle != null)
			cle.clear();
		
		System.out.println("\n\n Classes By Semester (1)");
		cle = c.getClassesBySemester(1);
		System.out.println("Total Classes : " + cle.size());
		
		for(ClassEntity ce : cle) {
			System.out.println(ce.getId() + " : " + ce.getClassName() + " : " +  ce.getDepartmentId() );
		}
		
		if(cle != null)
			cle.clear();
		
		
		System.out.println("\n\n Classes By Semester (2)");
		cle = c.getClassesBySemester(2);
		System.out.println("Total Classes : " + cle.size());
		
		for(ClassEntity ce : cle) {
			System.out.println(ce.getId() + " : " + ce.getClassName() + " : " +  ce.getDepartmentId() );
		}
		
		if(cle != null)
			cle.clear();
		
		
		System.out.println("\n\n Classes By Semester (3)");
		cle = c.getClassesBySemester(3);
		System.out.println("Total Classes : " + cle.size());
		
		for(ClassEntity ce : cle) {
			System.out.println(ce.getId() + " : " + ce.getClassName() + " : " +  ce.getDepartmentId() );
		}
		
		if(cle != null)
			cle.clear();
		
		System.out.println("\n\n Classes By Semester (6)");
		cle = c.getClassesBySemester(6);
		System.out.println("Total Classes : " + cle.size());
		
		for(ClassEntity ce : cle) {
			System.out.println(ce.getId() + " : " + ce.getClassName() + " : " +  ce.getDepartmentId() );
		}
		
		if(cle != null)
			cle.clear();
		
		
		
		System.out.println("\n\n Classes By Department and Academic Year (2024-2025)");
		cle = c.getClassesByDepartmentIdAndAcademicYear(5, "2024-2025");
		System.out.println("Total Classes : " + cle.size());
		
		for(ClassEntity ce : cle) {
			System.out.println(ce.getId() + " : " + ce.getClassName() + " : " +  ce.getDepartmentId() );
		}
		
		if(cle != null)
			cle.clear();
		
		System.out.println("\n\n Classes By Department and Academic Year (2025-2026)");
		cle = c.getClassesByDepartmentIdAndAcademicYear(5, "2025-2026");
		System.out.println("Total Classes : " + cle.size());
		
		for(ClassEntity ce : cle) {
			System.out.println(ce.getId() + " : " + ce.getClassName() + " : " +  ce.getDepartmentId() );
		}
		
		if(cle != null)
			cle.clear();
		

		
		
		
	}
}
