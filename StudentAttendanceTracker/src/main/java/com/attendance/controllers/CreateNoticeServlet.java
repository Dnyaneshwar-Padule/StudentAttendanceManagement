package com.attendance.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.NotificationDao;
import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.NotificationDaoImpl;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.models.ClassEntity;
import com.attendance.models.Department;
import com.attendance.models.Notification;
import com.attendance.models.TeacherAssignment;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class CreateNoticeServlet
 */
@WebServlet({
			"/principal/create-notice",
			"/hod/create-notice",
			"/teacher/create-notice",
		})
public class CreateNoticeServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private NotificationDao notificationDao;
	private DepartmentDao departmentDao;
	private TeacherAssignmentDao teacherAssignmentDao;
	private ClassDao classDao;
	
	
	@Override
	public void init() throws ServletException {
		super.init();
		notificationDao = new NotificationDaoImpl();
		departmentDao = new DepartmentDaoImpl();
		teacherAssignmentDao = new TeacherAssignmentDaoImpl();
		classDao = new ClassDaoImpl();
	}

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		User user = SessionUtil.getUser(request);
		if(user == null || user.getRole().equals(Role.STUDENT)) {
			request.getRequestDispatcher(request.getContextPath() + "/logout").forward(request, response);
			return;
		}
		
		try {
			List<Notification> notificationList = notificationDao.getAllNotificationsBySenderId(user.getUserId());
			request.setAttribute("notificationList", notificationList);
		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("exception", e);
	        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
	        return;
		}
		
		if(user.getRole().equalsIgnoreCase(Role.TEACHER)) {
			try {
				List<TeacherAssignment> teacherAssignments =  teacherAssignmentDao.findByTeacher(user.getUserId());
				
				if(teacherAssignments == null) {
					request.setAttribute("exception", new Exception("Teacher Assignment not found for :" + user.getUserId() + ", " + user.getFullName()));
			        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
			        return;
				}

				List<TeacherAssignment> uniqueAssignments = new ArrayList<TeacherAssignment>();
				
				for(TeacherAssignment t : teacherAssignments) {
					boolean present = false;
					
					for(TeacherAssignment ta : uniqueAssignments) {
						if(ta.getClassId() == t.getClassId()) {
							present = true;
						}
					}
					
					if(!present) {
						uniqueAssignments.add(t);
					}
				}
				
				teacherAssignments.clear();
				
				List<ClassEntity> teacherClasses = new ArrayList<ClassEntity>();
				
				try {
					for(TeacherAssignment teacherAssignment : uniqueAssignments) {
						ClassEntity cls = classDao.getClassById( teacherAssignment.getClassId() );
						if(! teacherClasses.contains(cls)) {
							teacherClasses.add( cls );
						}
					}
					
				}catch(Exception e) {
					request.setAttribute("exception", e);
			        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
			        return;
				}
				
				request.setAttribute("teacherClasses", teacherClasses);
				request.setAttribute("classDao", classDao);
			} catch (SQLException e) {
				e.printStackTrace();
				request.setAttribute("exception", e);
		        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
		        return;
			}
		}
		
		if(user.getRole().equalsIgnoreCase(Role.HOD)) {
			request.setAttribute("departmentDao", departmentDao);
		}
		
		request.setAttribute("user", user);
		request.getRequestDispatcher("/views/create-notice.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		User user = SessionUtil.getUser(request);
		if(user == null || user.getRole().equals(Role.STUDENT)) {
			request.getRequestDispatcher(request.getContextPath() + "/logout").forward(request, response);
			return;
		}
		
		String action = request.getParameter("action");
		if(action == null || action.isEmpty()) {
			request.setAttribute("exception", new Exception("Invalid Operation."));
	        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
	        return;
		}
		
		if(action.equalsIgnoreCase("delete")) {
			try {
				int notificationId = Integer.parseInt( request.getParameter("notificationId") );
				
				if(notificationId < 1) {
					request.setAttribute("exception", new Exception("Invalid notification Id."));
			        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
			        return;
				}
				
				response.setContentType("text/plain");
				
				if(notificationDao.deleteNotification(notificationId)) {
					response.getWriter().write("success");
					return;
				}
				else {
					response.getWriter().write("error");
					return;
				}
				
			}catch(Exception e) {
				request.setAttribute("exception", new Exception("Invalid Operation."));
		        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
		        return;
			}
		}
		else if(action.equalsIgnoreCase("save")) {
			String title = request.getParameter("title");
			String message = request.getParameter("message");
			String targetRole = request.getParameter("targetRole");
			
			if(title == null || message == null || targetRole == null || title.isEmpty() || message.isEmpty() || targetRole.isEmpty()) {
				request.setAttribute("exception", new Exception("Invalid Data."));
		        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
		        return;
			}
			
			Notification notification = new Notification();
			notification.setTitle(title);
			notification.setMessage(message);
			notification.setTargetRole(targetRole);
			notification.setRole(user.getRole());
			notification.setSenderId(user.getUserId());
			
			if(user.getRole().equals(Role.HOD)) {
				Department department = departmentDao.getDepartmentsByHodId(user.getUserId());
				
				if(department == null || department.getDepartmentId() < 1) {
					request.setAttribute("exception", new Exception("Department not found."));
			        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
			        return;
				}
				
				notification.setDepartmentId(department.getDepartmentId());
			}
			else if(user.getRole().equals(Role.TEACHER)) {
				try {
					int classId = Integer.parseInt( request.getParameter("classId"));					
					notification.setClassId(classId);
				}catch(Exception e) {
					request.setAttribute("exception", e);
			        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
			        return;
				}
			}
			
			try {
				
				if( notificationDao.createNotice(notification, user) ) {
					request.setAttribute("success", "Notice is sent succesfully to " + targetRole.toLowerCase() + ".");
					doGet(request, response);
					return;
				}
				else {
					request.setAttribute("error", "Something went wrong while creating the notice, please try again.");
					doGet(request, response);
					return;
				}
				
			} catch (SQLException e) {
				e.printStackTrace();
				request.setAttribute("exception", e);
		        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
		        return;
			}
			
		}
		else {
			request.setAttribute("exception", new Exception("Invalid Operation."));
	        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
	        return;
		}
		
	}

}
