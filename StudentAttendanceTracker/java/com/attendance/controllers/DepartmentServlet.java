package com.attendance.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.models.Department;
import com.attendance.models.TeacherAssignment;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/departments")
public class DepartmentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private DepartmentDao departmentDao;
    private TeacherAssignmentDao teacherAssignmentDao;

    @Override
    public void init() throws ServletException {
        departmentDao = new DepartmentDaoImpl();
        teacherAssignmentDao = new TeacherAssignmentDaoImpl();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Check user role
        HttpSession session = request.getSession();
        String userRole = (String) session.getAttribute("role");

        if (userRole == null || (!userRole.equals("Admin") && !userRole.equals("Principal"))) {
            request.setAttribute("error", "Unauthorized access.");
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }
        
        // Fetch departments and available HODs
        try {
            List<Department> departments = departmentDao.getAllDepartments();
            List<TeacherAssignment> teachers = teacherAssignmentDao.findAllUnassignedHODs(); 

            request.setAttribute("departments", departments);
            request.setAttribute("teachers", teachers);

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Database error: " + e.getMessage());
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        RequestDispatcher dispatcher = request.getRequestDispatcher("views/department-management.jsp");
        dispatcher.forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        String userRole = (String) session.getAttribute("role");

        if (userRole == null || (!userRole.equals("Admin") && !userRole.equals("Principal"))) {
            request.setAttribute("error", "Unauthorized access.");
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        try {
            if ("add".equals(action)) {
                handleAddDepartment(request, response);
            } 
            else if ("edit".equals(action)) {
                handleEditDepartment(request, response);
            } 
            else if ("delete".equals(action) && userRole.equals("Admin")) { // Only Admin can delete
                handleDeleteDepartment(request, response);
            }
            else if ("assignHOD".equals(action) && (userRole.equals("Admin") || userRole.equalsIgnoreCase(Role.PRINCIPAL) ) ) { 
                handleAssignHOD(request, response);
            }
            else if ("removeHOD".equals(action) && (userRole.equals("Admin") || userRole.equalsIgnoreCase(Role.PRINCIPAL) )) { 
                handleRemoveHOD(request, response);
            }
            else {
                request.setAttribute("error", "Invalid action.");
                request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error: " + e.getMessage());
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
        }
    }

    private void handleAddDepartment(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        String departmentName = request.getParameter("departmentName");

        if (departmentName == null || departmentName.trim().isEmpty()) {
            request.setAttribute("error", "Department name cannot be empty.");
            doGet(request, response);
            return;
        }

        Department department = new Department(departmentName);
        departmentDao.createDepartment(department);
        response.sendRedirect("departments");
    }

    private void handleEditDepartment(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        int departmentId = Integer.parseInt(request.getParameter("departmentId"));
        String departmentName = request.getParameter("departmentName");

        if (departmentName == null || departmentName.trim().isEmpty()) {
            request.setAttribute("error", "Department name cannot be empty.");
            doGet(request, response);
            return;
        }

        Department existingDepartment = departmentDao.getDepartmentById(departmentId);
        if (existingDepartment == null) {
            request.setAttribute("error", "Department not found.");
            doGet(request, response);
            return;
        }

        existingDepartment.setDepartmentName(departmentName);
        departmentDao.updateDepartment(existingDepartment);
        response.sendRedirect("departments");
    }

    private void handleDeleteDepartment(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        int departmentId = Integer.parseInt(request.getParameter("departmentId"));

        System.out.println(departmentId);
        
        Department existingDepartment = departmentDao.getDepartmentById(departmentId);
        if (existingDepartment == null) {
            request.setAttribute("error", "Department not found.");
            doGet(request, response);
            return;
        }

        departmentDao.deleteDepartment(departmentId);
        response.sendRedirect("departments");
    }

    private void handleAssignHOD(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        int departmentId = Integer.parseInt(request.getParameter("departmentId"));
        int hodId = Integer.parseInt(request.getParameter("hodId"));

        if (departmentDao.getDepartmentById(departmentId) == null) {
            request.setAttribute("error", "Invalid Department.");
            doGet(request, response);
            return;
        }

        departmentDao.assignHOD(departmentId, hodId);
        response.sendRedirect("departments");
    }

    private void handleRemoveHOD(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        int departmentId = Integer.parseInt(request.getParameter("departmentId"));

        System.out.println("In remoe HOD : "  + departmentId);
        
        if (departmentDao.getDepartmentById(departmentId) == null) {
            request.setAttribute("error", "Invalid Department.");
            doGet(request, response);
            return;
        }

        departmentDao.removeHOD(departmentId);
        response.sendRedirect("departments");
    }
}
