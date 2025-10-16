package com.attendance.controllers.student;

import java.io.IOException;
import java.util.List;

import com.attendance.dao.AttendanceDao;
import com.attendance.dao.impl.AttendanceDaoImpl;
import com.attendance.models.Attendance;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/viewSubjectAttendance")
public class ViewSubjectAttendanceServlet extends HttpServlet {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private AttendanceDao attendanceDao;

    @Override
    public void init() {
        attendanceDao = new AttendanceDaoImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

        User student = SessionUtil.getUser(request);

        if (student == null || !student.getRole().equals("Student")) {
            response.sendRedirect(request.getContextPath() + "/logout");
            return;
        }

        String subjectCode = request.getParameter("subjectCode");
        if (subjectCode == null || subjectCode.trim().isEmpty()) {
            request.setAttribute("exception", new Exception("Subject code is missing."));
            request.getRequestDispatcher(request.getContextPath() + "/views/error/error.jsp").forward(request, response);
            return;
        }

        try {
            List<Attendance> attendanceList = attendanceDao
                    .getAttendanceByStudentAndSubject(student.getUserId(), subjectCode);

            request.setAttribute("subjectCode", subjectCode);
            request.setAttribute("attendanceList", attendanceList);
            request.getRequestDispatcher("/views/student/view_subject_attendance.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("exception", e);
            request.getRequestDispatcher("/views/error.jsp").forward(request, response);
        }
    }
}
