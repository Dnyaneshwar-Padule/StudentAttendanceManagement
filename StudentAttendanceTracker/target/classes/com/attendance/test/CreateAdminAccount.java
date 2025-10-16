package com.attendance.test;


import java.sql.SQLException;

import com.attendance.constants.Role;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.User;
import com.attendance.utils.PasswordUtils;
import com.attendance.constants.Status;

public class CreateAdminAccount {

	public static void main(String[] args) {

		UserDao userDao = new UserDaoImpl();
		
		//Change Credentials..
		User admin = new User();
		
		//Admin name
		admin.setFullName("Dnyaneshwar Padule");
		
		//Emails
		admin.setEmail("dnyaneshwarpadule83@gmail.com");
		
		//Don't change this
		admin.setRole(Role.ADMIN);
		admin.setStatus(Status.ACTIVE);
		
		//Password
		admin.setPassword("admin@123"); 
		
		try {
			userDao.save(admin);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

}
