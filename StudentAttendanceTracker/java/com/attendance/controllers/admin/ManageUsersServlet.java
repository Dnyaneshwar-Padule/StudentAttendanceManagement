package com.attendance.controllers.admin;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.UserDao;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/manage-users")
public class ManageUsersServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private UserDao userDao;

    @Override
    public void init() throws ServletException {
        userDao = new UserDaoImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
        	
        	List<User> userList;
        	// Get filters from query params
        	String role = request.getParameter("role");
        	String status = request.getParameter("status");

        	String emailId = request.getParameter("emailId");
        	if(emailId != null && ! emailId.isEmpty()) {
        		User user = userDao.getByEmail(emailId);
        		if(user != null) {
        			userList = new ArrayList<User>();
        			userList.add(user);
        			request.setAttribute("students", "Student".equals(role) ? userList : null);
                    request.setAttribute("teachers", "Teacher".equals(role) ? userList : null);
                    request.setAttribute("hods", "HOD".equals(role) ? userList : null);

                    // Pass current filters to the view
                    request.setAttribute("role", role);
                    request.setAttribute("status", status);

                    // Forward to JSP
                    request.getRequestDispatcher("/views/admin/manage_users.jsp").forward(request, response);
                    
                    return;
        		}
        	}
        	

            // Set default role/status if null
            if (role == null || role.trim().isEmpty()) {
                role = "Student";
            }
            if (status == null || status.trim().isEmpty()) {
                status = "Active";
            }

            // Based on selected role and status
            if ("All".equalsIgnoreCase(status)) {
                userList = userDao.findUsersByRole(role); // You must implement this in your DAO
            } else {
                userList = userDao.findUsersByRoleAndStatus(role, status);
            }

            // Set only the current role's list
            request.setAttribute("students", "Student".equals(role) ? userList : null);
            request.setAttribute("teachers", "Teacher".equals(role) ? userList : null);
            request.setAttribute("hods", "HOD".equals(role) ? userList : null);

            // Pass current filters to the view
            request.setAttribute("role", role);
            request.setAttribute("status", status);

            // Forward to JSP
            request.getRequestDispatcher("/views/admin/manage_users.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("exception", e);
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
        }
    }
}
