package com.attendance.controllers.student;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.attendance.constants.Role;
import com.attendance.constants.Status;
import com.attendance.dao.LeaveApplicationDao;
import com.attendance.dao.NotificationDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.LeaveApplicationDaoImpl;
import com.attendance.dao.impl.NotificationDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.LeaveApplication;
import com.attendance.models.Notification;
import com.attendance.models.StudentEnrollment;
import com.attendance.models.User;
import com.attendance.utils.MessageUtil;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/student/apply-for-leave")
public class ApplyLeaveServlet extends HttpServlet {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private LeaveApplicationDao leaveApplicationDao;
	private StudentEnrollmentDao studentEnrollmentDao;
	private UserDao userDao;
	private NotificationDao notificationDao;
	
	@Override
	public void init() throws ServletException {
		super.init();
		leaveApplicationDao = new LeaveApplicationDaoImpl();
		studentEnrollmentDao = new StudentEnrollmentDaoImpl();
		userDao = new UserDaoImpl();
		notificationDao = new NotificationDaoImpl();
	}
	
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		User student = SessionUtil.getUser(request);
		if(student == null) {
			 response.sendRedirect(request.getContextPath() + "/logout");
	         return;
		}
		
		try {
			Boolean canApplyForLeave = leaveApplicationDao.canApplyForLeave(student.getUserId());
			
			System.out.println(canApplyForLeave);
			
			if( ! canApplyForLeave) {
				String eligibilityReason = leaveApplicationDao.checkEligibilityReason(student.getUserId());
				request.setAttribute("eligibilityReason", eligibilityReason);
				request.setAttribute("canApplyForLeave", canApplyForLeave);
				request.getRequestDispatcher("/views/student/student_leave_application.jsp").forward(request, response);
			}
			else {
				request.setAttribute("canApplyForLeave", canApplyForLeave);
				request.getRequestDispatcher("/views/student/student_leave_application.jsp").forward(request, response);
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
			 request.setAttribute("exception", e);
	         request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
	         return;
		}
	}
	
	@Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

		User student = SessionUtil.getUser(request);
		if(student == null) {
			 response.sendRedirect(request.getContextPath() + "/logout");
	         return;
		}
        
        String startDateStr = request.getParameter("start_date");
        String endDateStr = request.getParameter("end_date");
        String remark = request.getParameter("remark");
        String reason = request.getParameter("reason");

        if (student.getUserId() < 0 || reason == null || startDateStr == null || endDateStr == null  ||
            startDateStr.isEmpty() || endDateStr.isEmpty() || reason.isEmpty() ) {
            request.setAttribute("error", "Invalid input. Please fill all required fields.");
			request.getRequestDispatcher("/views/student/student_leave_application.jsp").forward(request, response);
            return;
        }

        try {
            if (!leaveApplicationDao.canApplyForLeave(student.getUserId())) {
                request.setAttribute("error", "You are not eligible to apply for leave right now.");
    			request.getRequestDispatcher("/views/student/student_leave_application.jsp").forward(request, response);
                return;
            }

            LocalDate startDate = LocalDate.parse(startDateStr);
            LocalDate endDate = LocalDate.parse(endDateStr);

            if (endDate.isBefore(startDate)) {
                request.setAttribute("error", "End date cannot be before start date.");
    			request.getRequestDispatcher("/views/student/student_leave_application.jsp").forward(request, response);
                return;
            }
            
            int classId = 0;
            try {
            	StudentEnrollment studentEnrollment = studentEnrollmentDao.findByStudent(student.getUserId());
            	classId = studentEnrollment.getClassId();
            }catch(Exception e){
                request.setAttribute("exception", e);
    			request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
                return;
            }

            LeaveApplication leave = new LeaveApplication();
            leave.setStudentId(student.getUserId());
            leave.setClassId(classId);
            leave.setStartDate(Date.valueOf(startDate).toLocalDate());
            leave.setEndDate(Date.valueOf(endDate).toLocalDate());
            leave.setStatus(Status.PENDING);
            leave.setRemarks(remark.trim());
            leave.setReason(reason);
            leave.setApprovedBy(1);

            
            if (leaveApplicationDao.save(leave) != null) {
            	request.setAttribute("success", "Leave request submitted successfully!");

            	//Create a notification for the class teacher
            	Notification notification = new Notification();
                User admin = userDao.getByRole(Role.ADMIN).get(0);
                User studentUser = userDao.getById( leave.getStudentId() );

                notification.setSenderId(admin.getUserId());
                notification.setRole(Role.ADMIN);
                notification.setClassId( classId );
                notification.setTitle("Leave Application");
                notification.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
                notification.setTargetRole(Role.TEACHER);
                notification.setMessage( MessageUtil.composeLeaveNotificationForClassTeacher( studentUser.getFullName() ) );
                try {
                	notificationDao.createLeaveNotification(notification);
                }catch(Exception e) {
                	e.printStackTrace();
                }
            	
            } else {
                request.setAttribute("error", "Failed to submit leave request. Please try again.");
            }
            
            request.getRequestDispatcher("/views/student/student_leave_application.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("exception",e);
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

    }
}
