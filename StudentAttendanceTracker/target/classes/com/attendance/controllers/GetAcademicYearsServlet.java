package com.attendance.controllers;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.SessionUtil;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/get-academic-years")
public class GetAcademicYearsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private StudentEnrollmentDao studentEnrollmentDao;

    @Override
    public void init() throws ServletException {
        studentEnrollmentDao = new StudentEnrollmentDaoImpl(); // Initialize DAO
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
      	User user = SessionUtil.getUser(request);
    	if(user == null || user.getRole().equals(Role.STUDENT)) {
    		request.getRequestDispatcher("/logout").forward(request, response);
    		return;
    	}

    	response.setContentType("application/json");
    	response.setCharacterEncoding("UTF-8");    	

    	List<String> academicYears = new ArrayList<String>();
    	
    	if(user.getRole().equals(Role.TEACHER)) {
    		academicYears.add(AcademicUtil.getCurrentAcademicYear());
    	}
    	else {
    		academicYears = studentEnrollmentDao.getAllAcademicYears(); // Fetch academic years    		
    	}
        
        PrintWriter out = response.getWriter();
        Gson gson = new Gson();
        out.print(gson.toJson(academicYears)); // Convert to JSON
        out.flush();
    }
}
