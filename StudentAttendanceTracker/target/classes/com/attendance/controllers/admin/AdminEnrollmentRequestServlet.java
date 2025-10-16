package com.attendance.controllers.admin;


import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import com.attendance.constants.Role;
import com.attendance.constants.Status;
import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.EnrollmentRequestDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.EnrollmentRequest;
import com.attendance.models.StudentEnrollment;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet({
			"/admin/enrollment-requests",
			"/admin/update-enrollment-request",
			"/principal/enrollment-requests", 
			"/principal/update-enrollment-request",
			"/hod/enrollment-requests",
			"/hod/update-enrollment-request",
			"/teacher/enrollment-requests",
			"/teacher/update-enrollment-request"
	})

public class AdminEnrollmentRequestServlet extends HttpServlet {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private EnrollmentRequestDao enrollmentRequestDao;
	private UserDao userDao;
	private TeacherAssignmentDao teacherAssignmentDao;
	private StudentEnrollmentDao studentEnrollmentDao;
	private DepartmentDao departmentDao;
	private ClassDao classDao;
	
    @Override
    public void init() {
        enrollmentRequestDao = new EnrollmentRequestDaoImpl();
        userDao = new UserDaoImpl();
        teacherAssignmentDao = new TeacherAssignmentDaoImpl();
        studentEnrollmentDao = new StudentEnrollmentDaoImpl();
        departmentDao = new DepartmentDaoImpl();
        classDao = new ClassDaoImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) SessionUtil.getUser(request);

        // Redirect if the user is not logged in or doesn't have the required role
        if (user == null || !Set.of(Role.ADMIN, Role.PRINCIPAL, Role.HOD, Role.TEACHER).contains(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        // Get role and status parameters with default values
        String role = request.getParameter("role");
        String status = request.getParameter("status");
        role = (role == null || role.trim().isEmpty()) ? "Student" : role;
        status = (status == null || status.trim().isEmpty()) ? "All" : status;

        // Fetch enrollment requests
        List<EnrollmentRequest> enrollmentRequests = fetchEnrollmentRequests(user, role, status);

        // Set attribute based on selected role
        request.setAttribute(role.toLowerCase() + "Requests", enrollmentRequests);
        
        // Set additional attributes for JSP
        request.setAttribute("selectedRole", role);
        request.setAttribute("selectedStatus", status);

        
        String viewPath = null;
        
        if(user.getRole().equals(Role.TEACHER)) {
        	viewPath = "/views/teacher/enrollment-request.jsp";
        }else {
        	// Determine the correct JSP page based on the user's role
        	viewPath = user.getRole().equalsIgnoreCase(Role.HOD) 
        			? "/views/hod/enrollment-request.jsp" 
        			: "/views/admin/enrollment-request-management.jsp";        	
        }
        
        request.getRequestDispatcher(viewPath).forward(request, response);
    }

    /**
     * Fetches enrollment requests based on the user's role and status.
     */
    private List<EnrollmentRequest> fetchEnrollmentRequests(User user, String role, String status) {
        return "All".equalsIgnoreCase(status) 
               ? enrollmentRequestDao.getEnrollmentRequestsForUserByRole(user, role)
               : enrollmentRequestDao.getEnrollmentRequestsForUserByRoleAndStatus(user, role, status);
    }

    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) SessionUtil.getUser(request);

        // Check if user is authorized (only ADMIN or PRINCIPAL)
        if (user == null || (! Role.ADMIN.equals(user.getRole()) && ! Role.PRINCIPAL.equals(user.getRole()) && ! Role.HOD.equals(user.getRole()) && ! Role.TEACHER.equals(user.getRole() ))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int requestId;
        String newStatus = request.getParameter("status");

        try {
            requestId = Integer.parseInt(request.getParameter("request_id"));
        } catch (NumberFormatException e) {
            response.getWriter().write("error");
            return;
        }

        // Fetch enrollment request details
        EnrollmentRequest enrollmentRequest = enrollmentRequestDao.getEnrollmentRequestById(requestId);
        if (enrollmentRequest == null) {
            response.getWriter().write("error");
            return;
        }

        // Fetch user associated with this request
        User requestedUser;
        try {
            requestedUser = userDao.getById(enrollmentRequest.getUserId());
        } catch (SQLException e) {
            e.printStackTrace();
            response.getWriter().write("error");
            return;
        }

        if (requestedUser == null) {
            response.getWriter().write("error");
            return;
        }

        // Update enrollment request status
        enrollmentRequest.setApprovedBy(user.getUserId());
        enrollmentRequest.setRequestStatus(newStatus);
        enrollmentRequest.setReviewedAt(LocalDateTime.now());

        boolean updateSuccess = enrollmentRequestDao.updateEnrollmentRequest(enrollmentRequest);
        if (!updateSuccess) {
            response.getWriter().write("error");
            return;
        }

        // If request is approved, update related records (TeacherAssignments or StudentEnrollments)
        if (newStatus.equalsIgnoreCase(Status.APPROVED)) {
            boolean statusUpdated = false;

            try {
                if (Role.TEACHER.equalsIgnoreCase(requestedUser.getRole()) || Role.HOD.equalsIgnoreCase(requestedUser.getRole())) {
                    statusUpdated = updateTeacherAssignment(requestedUser.getUserId());
                    
                    //Assign to his Department
                    if(Role.HOD.equalsIgnoreCase(requestedUser.getRole())) {
                    	int classId = enrollmentRequest.getClassId();
                    	int departmentId = classDao.getDepartmentId(classId);
                    	departmentDao.assignHOD(departmentId, requestedUser.getUserId());
                    }
                    
                } else if (Role.STUDENT.equalsIgnoreCase(requestedUser.getRole())) {
                    statusUpdated = updateStudentEnrollment(requestedUser.getUserId());
                }
            } catch (SQLException e) {
                e.printStackTrace();
                rollbackRequestStatus(enrollmentRequest);
                response.getWriter().write("error");
                return;
            }

            if (!statusUpdated) {
                rollbackRequestStatus(enrollmentRequest);
                response.getWriter().write("error");
                return;
            }
        }

        response.getWriter().write("success");
    }

    private boolean updateTeacherAssignment(int teacherId) throws SQLException {
        return teacherAssignmentDao.updateTeacherAssignmentStatus(teacherId, Status.ACTIVE);
    }

    private boolean updateStudentEnrollment(int studentId) throws SQLException {
        StudentEnrollment student = studentEnrollmentDao.findByStudent(studentId);
        if (student == null) return false;

        student.setStatus(Status.ACTIVE);
        return studentEnrollmentDao.update(student) != null;
    }

    private void rollbackRequestStatus(EnrollmentRequest request) {
        request.setRequestStatus(Status.PENDING);
        enrollmentRequestDao.updateEnrollmentRequest(request);
    }


}
