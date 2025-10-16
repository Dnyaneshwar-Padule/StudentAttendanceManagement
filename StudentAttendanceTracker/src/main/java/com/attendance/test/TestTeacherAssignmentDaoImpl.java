package com.attendance.test;

import java.sql.SQLException;
import java.util.List;

import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.models.TeacherAssignment;

public class TestTeacherAssignmentDaoImpl {

	public static void main(String[] args) throws SQLException {
		System.out.println("Testing TeacherAssignmentDao Implementaion \n\n");
		
		TeacherAssignmentDao techerAssignmentDao = new TeacherAssignmentDaoImpl();
		List<TeacherAssignment> tList = null;
		
		System.out.println("\n\n Find All");
	    tList = techerAssignmentDao.findAll();
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    	    
	    System.out.println("\n\n Find By Class (14)");
	    tList = techerAssignmentDao.findByClass(14);
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    
	    System.out.println("\n\n Find By Class (15)");
	    tList = techerAssignmentDao.findByClass(15);
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    System.out.println("\n\n Find By Class (16)");
	    tList = techerAssignmentDao.findByClass(16);
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    System.out.println("\n\n Find By Class And Subject (15, \"22617\"");
	    tList = techerAssignmentDao.findByClassAndSubject(15, "22617");
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    
	    System.out.println("\n\n Find By Class And Subject (15, \"22618\")");
	    tList = techerAssignmentDao.findByClassAndSubject(15, "22618");
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    System.out.println("\n\n Find By Class And Subject (14, \"22412\")");
	    tList = techerAssignmentDao.findByClassAndSubject(14, "22412");
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    System.out.println("\n\n Find By Class And Subject (14, \"22413\")");
	    tList = techerAssignmentDao.findByClassAndSubject(14, "22413");
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    System.out.println("\n\n Find By Class And Type (Active)");
	    tList = techerAssignmentDao.findByClassIdAndType(15, "Active");
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    System.out.println("\n\n Find By Status (Active)");
	    tList = techerAssignmentDao.findByStatus("Active");
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    System.out.println("\n\n Find By Status (Inactive)");
	    tList = techerAssignmentDao.findByStatus("Inactive");
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    System.out.println("\n\n Find By Teacher id '3'");
	    tList = techerAssignmentDao.findByTeacher(3);
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    System.out.println("\n\n Find By Teacher id '4'");
	    tList = techerAssignmentDao.findByTeacher(4);
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    
	    System.out.println("\n\n Find By Teacher id '5'");
	    tList = techerAssignmentDao.findByTeacher(5);
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();

	    System.out.println("\n\n Find Class Teachers 5");
	    tList = techerAssignmentDao.findClassTeachersByDepartment(5);
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    System.out.println("\n\n Find All Teachers 5");
	    tList = techerAssignmentDao.findAllTeacherByDepartment(5);
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    
	    System.out.println("\n\n Find Teachers By class (14)");
	    tList = techerAssignmentDao.findTeachersByClass(15);
	    for(TeacherAssignment t : tList) {
	    	System.out.println(t.toString());
	    }
	    if(tList != null)
	    	tList.clear();
	    
	    System.out.println( "\n\n Teacher By class (15)" +  techerAssignmentDao.findTeacherByClass(15).toString() );
	    
	    
	        
	}
}
