package com.attendance.controllers;

import java.io.IOException;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.attendance.dao.UserDao;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/getTeachers")
public class GetTeachersServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private UserDao userDao = new UserDaoImpl();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
    	String departmentId = request.getParameter("departmentId");
    	
    	response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        List<User> teacherList = userDao.findAllValidTeachersByDepartmentId(departmentId);// Fetch teachers and HODs from DB
        JSONArray jsonArray = new JSONArray();

        for (User teacher : teacherList) {
            JSONObject obj = new JSONObject();
            obj.put("userId", teacher.getUserId());
            obj.put("fullName", teacher.getFullName());
            obj.put("email", teacher.getEmail());
            jsonArray.put(obj);
        }

        response.getWriter().write(jsonArray.toString());
    }
}
