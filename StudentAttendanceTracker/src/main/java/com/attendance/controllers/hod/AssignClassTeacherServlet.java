package com.attendance.controllers.hod;

import java.io.IOException;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.ClassEntity;
import com.attendance.models.Department;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@WebServlet("/hod/class-management")
public class AssignClassTeacherServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ClassDao classDao = new ClassDaoImpl();
    private final DepartmentDao departmentDao = new DepartmentDaoImpl();
    private final UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 🔒 Authenticate User & Ensure Role is HOD
            User currentUser = SessionUtil.getUser(request);
            if (currentUser == null || !currentUser.getRole().equalsIgnoreCase(Role.HOD)) {
                response.sendRedirect(request.getContextPath() + "/logout");
                return;
            }

            // 🏫 Get HOD's Department
            Department department = departmentDao.getDepartmentsByHodId(currentUser.getUserId());
            if (department == null) {
                throw new Exception("Department not found for HOD ID: " + currentUser.getUserId());
            }

            // 📌 Fetch Classes & Available Teachers
            List<ClassEntity> classes = classDao.getClassesByDepartment(department.getDepartmentId());
            List<User> teachers = userDao.getAllValidUsersByRoleDepartmentAndAcademicYear(
                    Role.TEACHER, department.getDepartmentId(), AcademicUtil.getCurrentAcademicYear());

            // 🎯 Set Data in Request Scope & Forward to JSP
            request.setAttribute("classList", classes);
            request.setAttribute("teacherList", teachers);
            request.getRequestDispatcher("/views/hod/class-management.jsp").forward(request, response);

        } catch (Exception e) {
            // ❌ Handle Errors Gracefully
            request.setAttribute("exception", e);
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 📌 Parse Parameters Safely
            int classId = Integer.parseInt(request.getParameter("classId"));
            int teacherId = Integer.parseInt(request.getParameter("teacherId"));

            if( classDao.isClassTeacher(teacherId) ) {
            	 response.getWriter().write("alreadyAssigned");
            	 return;
            }
            
            // ✅ Update Class Teacher
            boolean isUpdated = classDao.assignClassTeacher(classId, teacherId);

            // 📢 Send Success/Failure Response to AJAX
            response.getWriter().write(isUpdated ? "success" : "error");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("error");
        }
    }
}
