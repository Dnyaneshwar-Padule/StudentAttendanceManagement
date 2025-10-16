package com.attendance.test;

import java.sql.SQLException;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.User;

public class TestUsersDaoImpl {

	public static void main(String[] args) throws SQLException {
		System.out.println("Testing users Dao Implemeentation \n\n");
		
		UserDao userDao = new UserDaoImpl();
		List<User> userList = null;
		
		System.out.println("\n\n Get All");
		userList = userDao.getAll();
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
		
		System.out.println("\n\n Get All Users");
		userList = userDao.getAllUsers();
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
		System.out.println("\n\n Get By Role (Admin)");
		userList = userDao.getByRole("Admin");
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
		System.out.println("\n\n Get By Role (Principal)");
		userList = userDao.getByRole("Principal");
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
		System.out.println("\n\n Get By Role (HOD)");
		userList = userDao.getByRole("HOD");
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
		System.out.println("\n\n Get By Role (Teacher)");
		userList = userDao.getByRole("Teacher");
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
		
		System.out.println("\n\n Get By ID (1)");
		userList.add( userDao.getById(1) );
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
		System.out.println("\n\n Find BY Department");
		userList = userDao.findByDepartment(5);
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();

		System.out.println("\n\n Find BY Role and Department (teacher, 5)");
		userList = userDao.findByRoleAndDepartment("Teacher", 5);
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
		System.out.println("\n\n Find Status (active)");
		userList = userDao.findByStatus("Active");
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();

		System.out.println("\n\n Find Students by department");
		userList = userDao.findStudentsByDepartment(5);
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
		System.out.println("\n\n Find Students by Academic Year 2024-2025 ");
		userList = userDao.findStudentsByAcademicYear("2024-2025");
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();

		System.out.println("\n\n Find Students by Class (15) ");
		userList = userDao.findStudentsByClass(15);
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
		System.out.println("\n\n Find Users by Role and Status ");
		userList = userDao.findUsersByRoleAndStatus("Teacher", "Active");
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
		//email
		//phone
		//userName
		//validate
		
		System.out.println("\nFind By email : dnyaneshwarpadule83@gmail.com" + userDao.findByEmail("dnyaneshwarpadule83@gmail.com").toString());
		System.out.println("\nfind BY phone 7823053656 : " + userDao.findByPhoneNo("7823053656").toString());
		System.out.println("\nFinf b username : " + userDao.findByUsername("Dnyaneshwar Padule").toString());
		
		//userDao.updatePassword(1, "admin@123");
		
		System.out.println("\nValidation : " + userDao.authenticate("dnyaneshwarpadule83@gmail.com", "admin@123"));
		System.out.println("\nValidate by userName : " + userDao.authenticateByUsername("Dnyaneshwar Padule", "admin@123"));
		
		System.out.println("Active Count : " + userDao.countUsersByStatus("Active"));
		System.out.println("Inactive Count : " + userDao.countUsersByStatus("Inactive"));
		
		System.out.println("\n\nPrincipal : " );
		userList = userDao.findByRole(Role.PRINCIPAL);
		for(User u : userList) {
			System.out.println(u.toString());
		}
		if(userList != null)
			userList.clear();
		
	}

}
