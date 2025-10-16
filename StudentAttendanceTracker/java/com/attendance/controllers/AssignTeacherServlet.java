package com.attendance.controllers;

import java.io.IOException;

import com.attendance.dao.ClassDao;
import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.utils.AcademicUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/assignTeacher")
public class AssignTeacherServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private TeacherAssignmentDao teacherAssignmentDao;
    private ClassDao classDao;

    @Override
    public void init() throws ServletException {
        teacherAssignmentDao = new TeacherAssignmentDaoImpl();
        classDao = new ClassDaoImpl();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int teacherId = Integer.parseInt(request.getParameter("teacherId"));
            String subjectCode = request.getParameter("subjectCode");
            String departmentId = request.getParameter("departmentId"); // Fetch selected department
            
            System.out.println("I am in Assign teacher Servlet");
            
            // Get classId based on subject and department
            int classId = classDao.getClassIdBySubjectAndDepartment(subjectCode, departmentId);
            
            // Assign teacher to the subject
            boolean assigned = teacherAssignmentDao.assignTeacherToSubject(teacherId, subjectCode, classId, AcademicUtil.getCurrentAcademicYear());

            if (assigned) {
                response.sendRedirect("subjects?success=Teacher Assigned Successfully");
            } else {
                response.sendRedirect("subjects?error=Failed to Assign Teacher");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("subjects?error=Invalid Data");
        }
    }
}


