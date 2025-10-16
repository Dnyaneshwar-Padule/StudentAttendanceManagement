package com.attendance.controllers.admin;

import java.io.IOException;

import com.attendance.dao.UserDao;
import com.attendance.dao.impl.UserDaoImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/changeStatus")
public class ChangeStatusServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private UserDao userDao;

    @Override
    public void init() throws ServletException {
        userDao = new UserDaoImpl();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int userId = Integer.parseInt(request.getParameter("userId"));
            String newStatus = request.getParameter("status");
            String role = request.getParameter("role");
            String statusFilter = request.getParameter("currentStatus");


            userDao.updateUserStatus(userId, newStatus);

            // Redirect
            response.sendRedirect("manage-users?role=" + role + "&status=" + statusFilter);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("exception", e);
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            //response.sendRedirect(request.getContextPath() + "/views/error/error.jsp");
        }
    }

}
