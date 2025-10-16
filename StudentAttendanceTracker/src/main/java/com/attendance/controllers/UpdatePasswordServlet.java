package com.attendance.controllers;

import java.io.IOException;

import com.attendance.dao.UserDao;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.User;
import com.attendance.utils.PasswordUtils;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class UpdatePasswordServlet
 */
@WebServlet("/updatePassword")
public class UpdatePasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.getRequestDispatcher("/user/updatePassword.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		int userId = (int) request.getSession().getAttribute("userId");
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        UserDao userDao = new UserDaoImpl();
        
        try {
        	
        	User user = userDao.findById(userId);
        	if (user == null) {
        		request.setAttribute("error", "User not found.");
        		request.getRequestDispatcher("/user/updatePassword.jsp").forward(request, response);
        		return;
        	}
	
        	if( ! PasswordUtils.checkPassword(currentPassword, user.getPassword()) ) {
        		request.setAttribute("error", "Currnet password not matched.");
				request.setAttribute("forgotPasswordVisibility", "true");
        		request.getRequestDispatcher("/user/updatePassword.jsp").forward(request, response);
        		return;
        	}
        	
        	if (!newPassword.equals(confirmPassword)) {
        		request.setAttribute("error", "New passwords do not match.");
        		request.getRequestDispatcher("/user/updatePassword.jsp").forward(request, response);
        		return;
        	}

        	
        	if( currentPassword.equals(newPassword) ) {
        		request.setAttribute("error", "Current password and new password should not be same.");
        		request.getRequestDispatcher("/user/updatePassword.jsp").forward(request, response);
        		return;        		
        	}

        	
        	// Update password
        	user.setPassword(newPassword);
        	userDao.updatePassword(userId, newPassword);
        	
        	request.setAttribute("success", "Password updated successfully!");
        	request.getRequestDispatcher("/user/updatePassword.jsp").forward(request, response);
        }
        catch(Exception e) {
        	request.setAttribute("error", "Something went wrong while updating password ! Please try again .");
        	request.getRequestDispatcher("/user/updatePassword.jsp").forward(request, response);
        	
        }

	}

}
