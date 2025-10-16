package com.attendance.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;

import com.attendance.dao.UserDao;
import com.attendance.dao.VerificationCodeDao;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.dao.impl.VerificationCodeDaoImpl;
import com.attendance.models.User;
import com.attendance.models.VerificationCode;
import com.attendance.service.EmailService;
import com.attendance.utils.OtpGenerator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private VerificationCodeDao verificationCodeDao;
	private UserDao userDao;

	@Override
	public void init() throws ServletException {
		super.init();
		verificationCodeDao = new VerificationCodeDaoImpl();
		userDao = new UserDaoImpl();
	}
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.getRequestDispatcher("/user/forgot_password.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String action = request.getParameter("action");

		switch (action) {
			case "send-otp":
				sendOtp(request, response);
				break;
			case "verify-otp":
				verifyOtp(request, response);
				break;
			case "reset-password":
				resetPassword(request,response);
				break;
			default:
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid action.");
		}
	}

	private void resetPassword(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String email = request.getParameter("email");
		String newPassword = request.getParameter("newPassword");
		
		response.setContentType("text/plain");
		
		try {
			User user = userDao.getByEmail(email);		
			if(user == null) {
				response.getWriter().write("error");
				return;
			}
			userDao.updatePassword(user.getUserId(), newPassword);
			response.getWriter().write("success");
		} catch(Exception e) {
			e.printStackTrace();
			response.getWriter().write("error");
		}
		
	}
	
	private void sendOtp(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String email = request.getParameter("email");
		String otp = OtpGenerator.generateOtp(6);

		response.setContentType("text/plain");

		try {
			if (userDao.getByEmail(email) == null) {
				response.getWriter().write("account_not_exists");
				return;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			response.getWriter().write("error");
			return;
		}

		VerificationCode code = new VerificationCode();
		code.setEmail(email);
		code.setOtp(otp);
		code.setExpiryDate(LocalDateTime.now().plusMinutes(5));

		boolean saved = verificationCodeDao.create(code);

		if (saved && EmailService.sendOtpForForgotPassword(email, otp)) {
			response.getWriter().write("sent");
		} else {
			response.getWriter().write("failed");
		}
	}

	private void verifyOtp(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String email = request.getParameter("email");
		String givenOtp = request.getParameter("otp");

		response.setContentType("text/plain");

		VerificationCode code = verificationCodeDao.getByEmail(email);

		if (code != null) {
			if (code.getExpiryDate().isBefore(LocalDateTime.now())) {
				response.getWriter().write("expired");
			} else if (code.getOtp().equals(givenOtp)) {
				response.getWriter().write("success");
			} else {
				response.getWriter().write("invalid");
			}
		} else {
			response.getWriter().write("not_found");
		}
	}
}
