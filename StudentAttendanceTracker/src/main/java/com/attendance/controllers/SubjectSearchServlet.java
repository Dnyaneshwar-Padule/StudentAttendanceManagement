package com.attendance.controllers;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.attendance.dao.SubjectDao;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.models.Subject;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/subjectSearch")
public class SubjectSearchServlet extends HttpServlet {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String term = request.getParameter("term");
        List<Map<String, String>> results = new ArrayList<>();
        
        // Use your SubjectDao to get matching subjects (by code or name)
        try {
            SubjectDao subjectDao = new SubjectDaoImpl();
            List<Subject> subjects = subjectDao.searchSubjects(term);  // Implement searchSubjects method in your SubjectDao
            
            // Build a list of maps with 'label' and 'value'
            for (Subject subject : subjects) {
                Map<String, String> map = new HashMap<>();
                // 'label' is what the user sees
                map.put("label", subject.getSubjectName() + " (" + subject.getSubjectCode() + ")");
                // 'value' is the subject code (or you can use subject name if preferred)
                map.put("value", subject.getSubjectCode());
                results.add(map);
            }
        } catch (SQLException e) {
        	e.printStackTrace();
        	request.setAttribute("exception", e);
            response.sendRedirect(request.getContextPath() + "/views/error/error.jsp");
        }
        
        // Set content type and return JSON
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        out.print(new Gson().toJson(results));  // Using Gson library to convert list to JSON
        out.flush();
    }
}
