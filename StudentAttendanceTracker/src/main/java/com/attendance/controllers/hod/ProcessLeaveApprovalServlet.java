package com.attendance.controllers.hod;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;

import com.attendance.constants.Status;
import com.attendance.dao.LeaveApplicationDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.LeaveApplicationDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.LeaveApplication;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/processLeaveApproval")
public class ProcessLeaveApprovalServlet extends HttpServlet {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1;
	private LeaveApplicationDao leaveDao;
	private UserDao userDao;

    @Override
    public void init() {
        leaveDao = new LeaveApplicationDaoImpl();
        userDao = new UserDaoImpl();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int leaveId = Integer.parseInt(request.getParameter("leave_id"));
        String action = request.getParameter("action"); // "approve" or "reject"
        String remarks = request.getParameter("remarks");

        // Assume user_id is stored in session after login
        User user = SessionUtil.getUser(request);
        if (user == null ) {
            response.sendRedirect(request.getContextPath() + "/logout");
            return;
        }

        int approverId = user.getUserId();

        try{
            LeaveApplication leave = leaveDao.findById(leaveId);

            if (leave == null || !leave.getStatus().equalsIgnoreCase(Status.PENDING)) {
                request.setAttribute("error", "Invalid leave request.");
                response.sendRedirect("/views/hod/ReviewLeaveApplication.jsp");
                return;
            }

            // Update status
            String newStatus = action.equalsIgnoreCase("approve") ? Status.APPROVED : Status.REJECTED;
            leave.setStatus(newStatus);
            leave.setApprovedBy(approverId);
            leave.setApprovalDate(LocalDateTime.now());
            leave.setRemarks(remarks != null ? remarks.trim() : "");

            
            
            if (leaveDao.update(leave) != null) {
            	request.setAttribute("success", "Leave request has been " + newStatus.toLowerCase() + ".");            	
            }
            else {
            	request.setAttribute("error", "Something went wrong while updating leave status, please try again !");            	            	
            }

            request.setAttribute("student", userDao.getById(leave.getStudentId()));
            request.setAttribute("leave", leave);
            request.getRequestDispatcher("/views/hod/ReviewLeaveApplication.jsp").forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("exception", e);
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
        }
    }
}
