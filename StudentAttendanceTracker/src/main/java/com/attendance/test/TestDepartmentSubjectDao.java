package com.attendance.test;

import java.sql.SQLException;
import java.util.List;

import com.attendance.dao.DepartmentSubjectDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.impl.DepartmentSubjectDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.models.DepartmentSubject;

public class TestDepartmentSubjectDao {

	public static void main(String[] args) throws SQLException {
		DepartmentSubjectDao dao = new DepartmentSubjectDaoImpl();
		SubjectDao subDao = new SubjectDaoImpl();
		List<DepartmentSubject> dlist = null;
		
		System.out.println("Testing Department Subject Dao \n\n");
		
		System.out.println("\n\nFind All");
		dlist =  dao.findAll();
		for(DepartmentSubject d : dlist)
		{		
			System.out.println(d.toString() + " : Subject " + subDao.getSubjectByCode(d.getSubjectCode()).getName());
		}
		
		if(dlist != null)
			dlist.clear();
		
				
		System.out.println("\n\nFind By Department");
		dlist =  dao.findByDepartment(5); //Computer Engineering
		for(DepartmentSubject d : dlist)
		{		
			System.out.println(d.toString() + " : Subject " + subDao.getSubjectByCode(d.getSubjectCode()).getName() ) ;
		}
		
		if(dlist != null)
			dlist.clear();
				
		
		System.out.println("\n\nFind By Semester");
		dlist =  dao.findBySemester("5"); //Computer Engineering
		for(DepartmentSubject d : dlist)
		{		
			System.out.println(d.toString() + " : Subject " + subDao.getSubjectByCode(d.getSubjectCode()).getName() ) ;
		}
		
		if(dlist != null)
			dlist.clear();
		
		System.out.println("\n\nFind By Department(CO) and Semester(6)");
		dlist =  dao.findByDepartmentAndSemester(5,"6"); //Computer Engineering
		for(DepartmentSubject d : dlist)
		{		
			System.out.println(d.toString() + " : Subject " + subDao.getSubjectByCode(d.getSubjectCode()).getName() ) ;
		}
		
		if(dlist != null)
			dlist.clear();
		
		System.out.println("\n\nFind By Subject Code : 22102");
		dlist =  dao.findBySubjectCode("22102"); //Computer Engineering
		for(DepartmentSubject d : dlist)
		{		
			System.out.println(d.toString()  + " : Subject " + subDao.getSubjectByCode(d.getSubjectCode()).getName()) ;
		}
		
		if(dlist != null)
			dlist.clear();
		
		
		
		
		
	}

}
