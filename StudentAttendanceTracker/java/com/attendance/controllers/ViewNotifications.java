package com.attendance.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.attendance.dao.NotificationDao;
import com.attendance.dao.NotificationReadDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.NotificationDaoImpl;
import com.attendance.dao.impl.NotificationReadDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.Notification;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class ViewNotifications
 */
@WebServlet("/notifications")
public class ViewNotifications extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private NotificationDao notificationDao;
	private NotificationReadDao notificationReadDao;
	
	@Override
	public void init() throws ServletException {
		super.init();
		notificationDao = new NotificationDaoImpl();
		notificationReadDao = new NotificationReadDaoImpl();
	} 
	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		User user = SessionUtil.getUser(request);
		if(user == null){
            response.sendRedirect(request.getContextPath() + "/logout");
            return;
        }
		
		try {
			
			int unreadMessageCnt = 0;
			List<Notification> notificationList = notificationDao.getAllNotificationsForUser(user);
			
			try {
				if(notificationList != null && notificationList.size() > 0) {
					for(Notification notification : notificationList) {
						if(notificationReadDao.isNotificationRead(notification.getNotificationId(), user.getUserId())) {					
							break;
						}
						unreadMessageCnt++;
						notificationReadDao.markNotificationAsRead(notification.getNotificationId(), user.getUserId());
					}
				}				
			}catch(Exception e) {
				e.printStackTrace();
				request.setAttribute("exception", e);
		        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
		        return;
			}
			request.setAttribute("unreadMessageCnt", unreadMessageCnt);
			request.setAttribute("notificationList", notificationList);
		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("exception", e);
	        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
	        return;
		}
		
		
		request.setAttribute("userDao", new UserDaoImpl());
		request.setAttribute("departmentDao", new DepartmentDaoImpl());
		request.setAttribute("classDao", new ClassDaoImpl());
		request.getRequestDispatcher("/views/view-notice.jsp").forward(request, response);
	}

}
