package com.attendance.controllers;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import com.attendance.adapters.LocalDateTimeAdapter;
import com.attendance.dao.DepartmentSubjectDao;
import com.attendance.dao.impl.DepartmentSubjectDaoImpl;
import com.attendance.models.Department;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class GetDepartmentsBySubjectServlet
 * 
 * */
 @WebServlet("/getDepartments")
public class GetDepartmentsBySubjectServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private DepartmentSubjectDao departmentSubjectDao;

    @Override
    public void init() throws ServletException {
        departmentSubjectDao = new DepartmentSubjectDaoImpl();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String subjectCode = request.getParameter("subjectCode");
        if (subjectCode == null || subjectCode.isEmpty()) {
            response.getWriter().write("[]");
            return;
        }

        List<Department> departments = departmentSubjectDao.getDepartmentsBySubjectCode(subjectCode);
        
        // Register the custom adapter
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();

        response.getWriter().write(gson.toJson(departments));
    }

}
