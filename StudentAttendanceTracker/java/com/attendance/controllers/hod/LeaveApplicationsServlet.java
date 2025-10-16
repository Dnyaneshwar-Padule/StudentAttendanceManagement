package com.attendance.controllers.hod;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.LeaveApplicationDao;
import com.attendance.dao.impl.LeaveApplicationDaoImpl;
import com.attendance.models.LeaveApplication;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet({"/hod/leave-applications", "/teacher/leave-applications"})
public class LeaveApplicationsServlet extends HttpServlet {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private LeaveApplicationDao leaveDao;

    @Override
    public void init() throws ServletException {
        leaveDao = new LeaveApplicationDaoImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

    
        User currentUser = SessionUtil.getUser(request);
        if(currentUser == null) {
        	 response.sendRedirect(request.getContextPath() + "/logout");
	         return;
        }
        	
        try {
            List<LeaveApplication> pendingLeaves = null;

            // Assuming only HOD can approve leaves
            if ( currentUser.getRole().equals(Role.HOD) ) {
                pendingLeaves = leaveDao.findLeaveApplicationsForHOD(currentUser.getUserId());
            } 
            else if(currentUser.getRole().equals(Role.TEACHER)){
               pendingLeaves = leaveDao.findLeaveApplicationsForTeacher(currentUser.getUserId());
            }

            request.setAttribute("leaveList", pendingLeaves);
            request.getRequestDispatcher("/views/hod/leave-applications.jsp").forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("exception", e);
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
        }
    }
}
