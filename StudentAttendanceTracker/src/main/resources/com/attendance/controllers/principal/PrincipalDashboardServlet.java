package com.attendance.controllers.principal;

import java.io.IOException;

import com.attendance.constants.Status;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.EnrollmentRequestDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/principal/dashboard")
public class PrincipalDashboardServlet extends HttpServlet {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Assuming the current admin user is stored in session
        User currentUser = (User) request.getSession().getAttribute("user");
        if(currentUser == null){
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        // Instantiate DAOs (or use dependency injection if available)
        StudentEnrollmentDao studentDao = new StudentEnrollmentDaoImpl();
        TeacherAssignmentDao teacherDao = new TeacherAssignmentDaoImpl();
        UserDao userDao = new UserDaoImpl();
        DepartmentDao departmetnDao = new DepartmentDaoImpl();
        EnrollmentRequestDao enrollmentRequestDao = new EnrollmentRequestDaoImpl();
        
        try {        	
        	
        	// Retrieve dynamic values from the database
        	int totalStudents = studentDao.getAllByStatus(Status.ACTIVE).size();
        	int totalTeachers = teacherDao.findAllTeachersByStatus(Status.ACTIVE).size();
        	int totalHODs = departmetnDao.getCntOfDepartmentsWithHODAssigned();
        	int totalActiveUsers = userDao.findByStatus(Status.ACTIVE).size();
        	int totalDepartments = departmetnDao.getAllDepartments().size();
        	int totalPendingEnrollments = enrollmentRequestDao.getEnrollmentRequestsByStatus(Status.PENDING).size();
        	
        // Set attributes to be used in JSP
       		request.setAttribute("principalName", currentUser.getFullName());
       	    request.setAttribute("totalStudents", totalStudents);
       		request.setAttribute("totalTeachers", totalTeachers);
       		request.setAttribute("totalDepartments", totalDepartments);
       		request.setAttribute("activeUsers", totalActiveUsers);
       		request.setAttribute("totalHODs", totalHODs);
       		request.setAttribute("pendingEnrollmentRequests", totalPendingEnrollments);      
        }
        catch(Exception e) {
        	e.printStackTrace();
        	request.setAttribute("exception", e);
            response.sendRedirect(request.getContextPath() + "/views/error/error.jsp");
            return;
        }
        // Forward to the dashboard JSP
        request.getRequestDispatcher("/views/principal/dashboard.jsp").forward(request, response);
    }
}
