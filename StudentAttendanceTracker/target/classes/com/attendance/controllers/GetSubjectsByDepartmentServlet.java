package com.attendance.controllers;

import java.io.IOException;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.attendance.dao.SubjectDao;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.models.Subject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/getSubjectsByDepartment")
public class GetSubjectsByDepartmentServlet extends HttpServlet {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private SubjectDao subjectDao;

    @Override
    public void init() throws ServletException {
        subjectDao = new SubjectDaoImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String term = request.getParameter("term");
        String departmentIdParam = request.getParameter("departmentId");
        int departmentId = 0;

        try {
            if (departmentIdParam != null) {
                departmentId = Integer.parseInt(departmentIdParam);
            }

            List<Subject> subjects = subjectDao.findByDepartmentAndTerm(departmentId, term);

            JSONArray jsonArray = new JSONArray();
            for (Subject subject : subjects) {
                JSONObject json = new JSONObject();
                json.put("id", subject.getSubjectCode());
                json.put("text", subject.getSubjectName() + " (" + subject.getSubjectCode() + ")");
                jsonArray.put(json);
            }

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(jsonArray.toString());

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
