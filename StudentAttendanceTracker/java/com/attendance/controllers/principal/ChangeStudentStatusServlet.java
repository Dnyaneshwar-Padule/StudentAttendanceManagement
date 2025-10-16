package com.attendance.controllers.principal;

import java.io.IOException;
import java.io.PrintWriter;

import org.json.JSONObject;

import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.models.StudentEnrollment;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/principal/change-student-status")
public class ChangeStudentStatusServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private StudentEnrollmentDao studentEnrollmentDao;

    @Override
    public void init() throws ServletException {
        studentEnrollmentDao = new StudentEnrollmentDaoImpl();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        JSONObject jsonResponse = new JSONObject();

        try {
            String enrollmentId = request.getParameter("id");
            if (enrollmentId == null || enrollmentId.isEmpty()) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Invalid student ID");
                out.print(jsonResponse);
                return;
            }

            // Fetch student record
            StudentEnrollment student = studentEnrollmentDao.getByEnrollmentNumber(enrollmentId);
            if (student == null) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Student not found");
                out.print(jsonResponse);
                return;
            }

            // Toggle status
            String newStatus = student.getStatus().equals("Active") ? "Inactive" : "Active";
            student.setStatus(newStatus);

            // Update database
            if (studentEnrollmentDao.update(student) != null) {
                jsonResponse.put("success", true);
                jsonResponse.put("newStatus", newStatus);
            } else {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Failed to update status");
            }
        } catch (Exception e) {
            e.printStackTrace();
            jsonResponse.put("success", false);
            jsonResponse.put("message", "An error occurred");
        }

        out.print(jsonResponse);
    }
}
