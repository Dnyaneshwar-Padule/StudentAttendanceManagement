package com.attendance.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

import com.attendance.constants.Role;
import com.attendance.constants.Status;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.EnrollmentRequestDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.EnrollmentRequest;
import com.attendance.models.StudentEnrollment;
import com.attendance.models.TeacherAssignment;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet for handling user login. This servlet validates input, authenticates
 * the user, and performs role-specific checks before redirecting to the
 * appropriate dashboard.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private UserDao userDao;
	private EnrollmentRequestDao enrollmentRequestDao;
	private StudentEnrollmentDao studentEnrollmentDao;
	private TeacherAssignmentDao teacherAssignmentDao;
	private SubjectDao subjectDao;

	@Override
	public void init() {
		userDao = new UserDaoImpl();
		enrollmentRequestDao = new EnrollmentRequestDaoImpl();
		studentEnrollmentDao = new StudentEnrollmentDaoImpl();
		teacherAssignmentDao = new TeacherAssignmentDaoImpl();
		subjectDao = new SubjectDaoImpl();
	}

	/**
	 * Handles GET requests to display the login page.
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// If user is already logged in, redirect to dashboard.

		if (SessionUtil.getUser(request) != null) {
			SessionUtil.redirectToDashboard(request, response);
			return;
		}

		// Check Remember Me cookies
		String email = null;
		String password = null;

		Cookie[] cookies = request.getCookies();
		if (cookies != null) {
			for (Cookie cookie : cookies) {
				if ("rememberEmail".equals(cookie.getName())) {
					email = cookie.getValue();
				} else if ("rememberPassword".equals(cookie.getName())) {
					password = cookie.getValue();
				}
			}
		}

		// If cookies are found, try auto-login
		if (email != null && password != null) {
			UserDao userDao = new UserDaoImpl();
			User user = null;
			try {
				user = userDao.authenticate(email, password);
			} catch (SQLException e) {
				e.printStackTrace();
				request.getRequestDispatcher("/login.jsp").forward(request, response);
				return;
			}

			if (user != null) {
				SessionUtil.setUser(request, user);
				SessionUtil.redirectToDashboard(request, response);
				return;
			}
		}

		request.getRequestDispatcher("/login.jsp").forward(request, response);
	}

	/**
	 * Handles POST requests for user login.
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String email = request.getParameter("email");
		String password = request.getParameter("password");
		String rememberMe = request.getParameter("rememberMe");
		// Basic input validation.
		if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
			request.setAttribute("message", "Both email and password must be provided.");
			request.getRequestDispatcher("/login.jsp").forward(request, response);
			return;
		}

		try {

			// Verify that the email is registered.
			User user = userDao.getByEmail(email);
			if (user == null) {
				request.setAttribute("message",
						"The provided email address is not registered. Please verify and try again.");
				request.setAttribute("registerVisibility", "true");
				request.getRequestDispatcher("/login.jsp").forward(request, response);
				return;
			}

			// Authenticate the user.
			user = userDao.authenticate(email, password);
			if (user == null) {
				request.setAttribute("message", "The password entered is incorrect. Please try again.");
				request.setAttribute("forgotPasswordVisibility", "true");
				request.getRequestDispatcher("/login.jsp").forward(request, response);
				return;
			}

			if (user.getRole().equalsIgnoreCase(Role.ADMIN)) {

				try {

					if (request.getParameter("rememberMe").equals("on")) {
						Cookie emailCookie = new Cookie("rememberEmail", user.getEmail());
						Cookie passwordCookie = new Cookie("rememberPassword", user.getPassword()); // ideally, store a
						// hashed token

						// Set expiry time to 7 days (in seconds)
						emailCookie.setMaxAge(7 * 24 * 60 * 60);
						passwordCookie.setMaxAge(7 * 24 * 60 * 60);

						// Optional: restrict access to cookie
						emailCookie.setHttpOnly(true);
						passwordCookie.setHttpOnly(true);

						response.addCookie(emailCookie);
						response.addCookie(passwordCookie);
					}
				}catch (Exception e) {
					e.printStackTrace();
				}

				SessionUtil.setUser(request, user);
				SessionUtil.redirectToDashboard(request, response);
				return;
			}

			// Check user status.
			if (user.getStatus().equalsIgnoreCase(Status.INACTIVE)) {
				request.setAttribute("errorMessage", "Dear " + user.getFullName()
						+ ", your account is currently inactive. Please contact the administration for assistance.");
				request.getRequestDispatcher("/login.jsp").forward(request, response);
				return;
			} else if (user.getStatus().equalsIgnoreCase(Status.SUSPENDED)) {
				request.setAttribute("errorMessage", "Dear " + user.getFullName()
						+ ", your account has been suspended. Please contact the administration for further details.");
				request.getRequestDispatcher("/login.jsp").forward(request, response);
				return;
			}

			// Allow Principal to log in immediately.
			if (user.getRole().equalsIgnoreCase(Role.PRINCIPAL)) {

				try {

					if (request.getParameter("rememberMe").equals("on")) {
						Cookie emailCookie = new Cookie("rememberEmail", user.getEmail());
						Cookie passwordCookie = new Cookie("rememberPassword", user.getPassword()); // ideally, store a
						// hashed token

						// Set expiry time to 7 days (in seconds)
						emailCookie.setMaxAge(7 * 24 * 60 * 60);
						passwordCookie.setMaxAge(7 * 24 * 60 * 60);

						// Optional: restrict access to cookie
						emailCookie.setHttpOnly(true);
						passwordCookie.setHttpOnly(true);

						response.addCookie(emailCookie);
						response.addCookie(passwordCookie);
					}
				}catch (Exception e) {
					e.printStackTrace();
				}

				SessionUtil.setUser(request, user);
				SessionUtil.redirectToDashboard(request, response);
				return;
			}

			// For Students, Teachers, HOD, or Class Teachers, check enrollment request.
			EnrollmentRequest enrollmentRequest = enrollmentRequestDao.getEnrollmentReqiestByUser(user.getUserId());
			if (enrollmentRequest == null) {
				request.setAttribute("errorMessage", "Dear " + user.getFullName()
						+ ", your enrollment request was not found. Please contact the administration for support.");
				request.getRequestDispatcher("/login.jsp").forward(request, response);
				return;
			} else if (enrollmentRequest.getRequestStatus().equalsIgnoreCase(Status.PENDING)) {
				request.setAttribute("cautionMessage", "Dear " + user.getFullName()
						+ ", your enrollment request is still pending verification. Please wait for approval.");
				request.getRequestDispatcher("/login.jsp").forward(request, response);
				return;
			} else if (enrollmentRequest.getRequestStatus().equalsIgnoreCase(Status.REJECTED)) {
				request.setAttribute("errorMessage", "Dear " + user.getFullName()
						+ ", your enrollment request has been rejected. Please contact the administration for further clarification.");
				request.getRequestDispatcher("/login.jsp").forward(request, response);
				return;
			}

			// For Student role, validate student enrollment.
			if (user.getRole().equalsIgnoreCase(Role.STUDENT)) {
				StudentEnrollment studentEnrollment = (StudentEnrollment) studentEnrollmentDao
						.findByStudent(user.getUserId());
				if (studentEnrollment == null) {
					request.setAttribute("errorMessage", "Dear " + user.getFullName()
							+ ", your student enrollment record could not be located. Please contact the administration.");
					request.getRequestDispatcher("/login.jsp").forward(request, response);
					return;
				} else if (studentEnrollment.getStatus().equalsIgnoreCase(Status.INACTIVE)) {
					request.setAttribute("cautionMessage", "Dear " + user.getFullName()
							+ ", your student enrollment is currently inactive. Please contact the administration.");
					request.getRequestDispatcher("/login.jsp").forward(request, response);
					return;
				}
			} else {
				// For Teacher, Class Teacher, or HOD, check teacher assignments.
				ArrayList<TeacherAssignment> teacherAssignments = (ArrayList<TeacherAssignment>) teacherAssignmentDao
						.findByTeacherIdAndCurrentAcademicYear(user.getUserId());
				if (teacherAssignments != null) {
					for (TeacherAssignment assignment : teacherAssignments) {
						if (assignment.getStatus().equalsIgnoreCase(Status.INACTIVE)) {
							String subjectName = subjectDao
									.getSubjectById(Integer.parseInt(assignment.getSubjectCode())).getName();
							request.setAttribute("cautionMessage",
									"Dear " + user.getFullName() + ", your assignment for subject " + subjectName
											+ " is inactive. Please contact the administration.");
							request.getRequestDispatcher("/login.jsp").forward(request, response);
							return;
						}
					}
				}
			}

			try {

				if (request.getParameter("rememberMe").equals("on")) {
					Cookie emailCookie = new Cookie("rememberEmail", user.getEmail());
					Cookie passwordCookie = new Cookie("rememberPassword", user.getPassword()); // ideally, store a
					// hashed token

					// Set expiry time to 7 days (in seconds)
					emailCookie.setMaxAge(7 * 24 * 60 * 60);
					passwordCookie.setMaxAge(7 * 24 * 60 * 60);

					// Optional: restrict access to cookie
					emailCookie.setHttpOnly(true);
					passwordCookie.setHttpOnly(true);

					response.addCookie(emailCookie);
					response.addCookie(passwordCookie);
				}
			}catch (Exception e) {
				e.printStackTrace();
			}

			// All validations passed. Set user in session and redirect to dashboard.
			request.setAttribute("rememberMe", rememberMe);
			SessionUtil.setUser(request, user);
			SessionUtil.redirectToDashboard(request, response);

		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("message", "An unexpected error occurred during login. Please try again later.");
			request.getRequestDispatcher("/login.jsp").forward(request, response);
		}
	}
}
