package com.attendance.controllers.teacher;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.AttendanceDao;
import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.dao.impl.AttendanceDaoImpl;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.EnrollmentRequestDaoImpl;
import com.attendance.models.Department;
import com.attendance.models.EnrollmentRequest;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.SessionUtil;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/get-attendance-dates")
public class GetAttendanceDatesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private AttendanceDao attendanceDao = new AttendanceDaoImpl();
    private ClassDao classDao = new ClassDaoImpl();
    private DepartmentDao departmentDao = new DepartmentDaoImpl();
    private EnrollmentRequestDao enrollmentRequestDao = new EnrollmentRequestDaoImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // Get logged-in user
        User currentUser = SessionUtil.getUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/logout");
            return;
        }

        // Determine department ID based on role
        int departmentId = 0;
        if (currentUser.getRole().equals(Role.HOD)) {
            Department department = departmentDao.getDepartmentsByHodId(currentUser.getUserId());
            if (department != null) {
                departmentId = department.getDepartmentId();
            }
        } else if (currentUser.getRole().equals(Role.TEACHER)) {
            EnrollmentRequest enrollment = enrollmentRequestDao.getEnrollmentReqiestByUser(currentUser.getUserId());
            if (enrollment != null) {
                try {
                    departmentId = classDao.getDepartmentId(enrollment.getClassId());
                } catch (SQLException e) {
                    e.printStackTrace();
                    request.setAttribute("exception", e);
                    request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
                    return;
                }
            }
        }

        // Set response type
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Get subject code from request
        String subjectCode = request.getParameter("subjectCode");

        // Write JSON response
        try (PrintWriter out = response.getWriter()) {
            if (subjectCode == null || subjectCode.isEmpty()) {
                out.write("[]");
                return;
            }

            System.out.println("I am in get-attendance-dates: " + subjectCode);
            String academicYear = AcademicUtil.getCurrentAcademicYear();

            // Fetch attendance dates
            List<String> availableDates = attendanceDao.getAllDatesWhereAttendanceIsTakenForSubjectInCurrentAcademicYear(subjectCode, departmentId, academicYear);

            Gson gson = new Gson();
            out.write(gson.toJson(availableDates));
        }
    }
}
