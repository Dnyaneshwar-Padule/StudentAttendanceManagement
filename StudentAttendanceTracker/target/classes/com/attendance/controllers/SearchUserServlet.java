package com.attendance.controllers;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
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

@WebServlet("/search-user")
public class SearchUserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private UserDao userDao;

    @Override
    public void init() {
        userDao = new UserDaoImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String query = req.getParameter("query");
        String role = req.getParameter("role");
        resp.setHeader("Access-Control-Allow-Origin", "*"); // helpful for cross-origin issues (if any)
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        // Handle missing query
        if (query == null || query.trim().isEmpty()) {
        	out.write("[]");
            return;
        }

        List<User> matchedUsers = new ArrayList<>();

        
        try {
            matchedUsers = userDao.searchUsersByQueryAndRole(query.trim(),role);
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write("[]"); // Return empty array on error to avoid JS breaking
            return;
        }

        // Build JSON
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < matchedUsers.size(); i++) {
            User u = matchedUsers.get(i);
            json.append(String.format(
                "{\"userId\":%d,\"fullName\":\"%s\",\"email\":\"%s\"}",
                u.getUserId(),
                escapeJson(u.getFullName()),
                escapeJson(u.getEmail())
            ));
            if (i < matchedUsers.size() - 1) json.append(",");
        }
        json.append("]");

        out.write(json.toString());
        out.flush();
    }
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\b", "\\b")
                  .replace("\f", "\\f")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }


}
