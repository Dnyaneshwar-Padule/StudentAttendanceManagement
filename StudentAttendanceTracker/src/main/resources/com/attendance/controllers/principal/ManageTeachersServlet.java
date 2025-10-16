package com.attendance.controllers.principal;

import java.io.IOException;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.TeacherDao;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.TeacherDaoImpl;
import com.attendance.models.Department;
import com.attendance.models.Teacher;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet({"/principal/manage-teachers", "/hod/manage-teachers"})
public class ManageTeachersServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
    	User currentUser = SessionUtil.getUser(request);
    	if(currentUser == null || ( ! currentUser.getRole().equals(Role.PRINCIPAL) && ! currentUser.getRole().equalsIgnoreCase(Role.HOD))) {
    		response.sendRedirect( request.getContextPath() +  "/logout");
    		return;
    	}
    	
    	TeacherDao teacherDao = new TeacherDaoImpl();
        List<Teacher> teachers = null;
        
        if(currentUser.getRole().equalsIgnoreCase(Role.PRINCIPAL)) {
        	teachers = teacherDao.getAllTeachers();
        	// Set the teachers list in request scope
        	// Forward to manage_teachers.jsp
        	  request.setAttribute("teachers", teachers);
              request.getRequestDispatcher("/views/principal/manage_teachers.jsp").forward(request, response);
        }
        else if(currentUser.getRole().equalsIgnoreCase(Role.HOD)) {
        	Department department = new DepartmentDaoImpl().getDepartmentsByHodId(currentUser.getUserId());        	
        	teachers = teacherDao.getAllTeachersByDepartment(department.getDepartmentId());
        	 request.setAttribute("teachers", teachers);
             request.getRequestDispatcher("/views/hod/manage_teachers.jsp").forward(request, response);
        }


    }
}
