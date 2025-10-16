package com.attendance.test;

import java.sql.SQLException;
import java.util.List;

import com.attendance.dao.DepartmentDao;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.models.Department;

public class TestDepartmentDaoImpl {

	public static void main(String[] args) throws SQLException {
		System.out.println("Testing DeaprtmentDaoImpl....\n\n");

		DepartmentDao departDao = new DepartmentDaoImpl();
		List<Department> departmentList = null;

		System.out.println("\n\nGetting All Departments..");
		departmentList = departDao.getAllDepartments();
		for (Department d : departmentList) {
			System.out.println(d.getDepartmentId() + " : " + d.getDepartmentName() + " : " + d.getHodId());
		}

		if (departmentList != null)
			departmentList.clear();

	
		System.out.println("\n\nGet Departmen By id (5) : " + departDao.getDepartmentById(5) );
		System.out.println("\n\nGet Departmen By Name (CO) : " + departDao.getDepartmentByName("Computer Engineering") );
		System.out.println("\n\nGet Departmen By Name (ME) : " + departDao.getDepartmentByName("Mechanical Engineering") );
		System.out.println("\n\nGet Departmen By HOD id (1) : " + departDao.getDepartmentsByHodId(1) );
		
	}

}
