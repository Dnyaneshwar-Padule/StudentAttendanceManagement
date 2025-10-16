package com.attendance.controllers.principal;

import java.io.IOException;

import com.attendance.dao.UserDao;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class A
 */
@WebServlet("/principal/toggle-teacher-status")
public class ToggleTeacherStatusServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int teacherId = Integer.parseInt(request.getParameter("teacherId"));
            
            UserDao userDao = new UserDaoImpl();
            User teacher = userDao.getById(teacherId);
            
            String currentStatus = teacher.getStatus(); // Fetch current status
            String newStatus = currentStatus.equals("Active") ? "Inactive" : "Active";

            boolean updated = userDao.updateUserStatus(teacherId, newStatus);
            
            if (updated) {
                response.getWriter().write("success");
            } else {
                response.getWriter().write("error");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("error");
        }
    }
}
