package com.attendance.controllers.hod;


import java.io.IOException;

import com.attendance.dao.LeaveApplicationDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.LeaveApplicationDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.LeaveApplication;
import com.attendance.models.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/review-leave-application")
public class ReviewLeaveApplicationServlet extends HttpServlet {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int leaveId = Integer.parseInt(request.getParameter("leave_id"));

        try {
            LeaveApplicationDao leaveDao = new LeaveApplicationDaoImpl();
            UserDao userDao = new UserDaoImpl();

            LeaveApplication leave = leaveDao.findById(leaveId);
            User student = userDao.findById(leave.getStudentId());

            request.setAttribute("leave", leave);
            request.setAttribute("student", student);

            request.getRequestDispatcher("/views/hod/ReviewLeaveApplication.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("exception", new Exception("Unable to load leave request."));
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
        }
    }
}
