package com.attendance.controllers.student;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.AttendanceDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.impl.AttendanceDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.models.StudentEnrollment;
import com.attendance.models.Subject;
import com.attendance.models.SubjectAttendanceSummary;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/student/view-attendance")
public class ViewAttendanceServlet extends HttpServlet {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private SubjectDao subjectDao;
    private AttendanceDao attendanceDao;
    private StudentEnrollmentDao enrollmentDao;

    @Override
    public void init() throws ServletException {
        subjectDao = new SubjectDaoImpl();
        attendanceDao = new AttendanceDaoImpl();
        enrollmentDao = new StudentEnrollmentDaoImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User student = SessionUtil.getUser(request);

        if (student == null || !student.getRole().equals("Student")) {
            response.sendRedirect(request.getContextPath() + "/logout");
            return;
        }

        try {
            // Fetch enrollment info (classId and semester)
            StudentEnrollment enrollment = enrollmentDao.findByStudent(student.getUserId());

            if (enrollment == null) {
                request.setAttribute("exception", new Exception("Enrollment not found for student."));
                request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
                return;
            }

            int classId = enrollment.getClassId();
            String semester = enrollment.getSemester();

            // 1. Get all subjects assigned to this class + semester
            List<Subject> subjects = subjectDao.getSubjectsByClassIdAndSemester(classId, semester);
     
            List<SubjectAttendanceSummary> attendanceSummaryList = new ArrayList<>();

            for (Subject subject : subjects) {
                String subjectCode = subject.getCode();
                String subjectName = subject.getName();

                int leaveCount = attendanceDao.getLeaveCountForStudentInSubject(student.getUserId(), subjectCode);
                int presentCount = attendanceDao.getPresentCountForStudentInSubject(student.getUserId(), subjectCode);
                int totalCount = attendanceDao.getTotalClassesForStudentInSubject(student.getUserId(), subjectCode);
                int absentCount = totalCount - presentCount - leaveCount;

                if (totalCount > 0) {
                    // Option 1: Count Leave in percentage
                    double percentage = ((double)(presentCount + leaveCount) / totalCount) * 100;

                    // Option 2: Only count Present in percentage
                    // double percentage = ((double) presentCount / totalCount) * 100;

                    SubjectAttendanceSummary summary = new SubjectAttendanceSummary();
                    summary.setSubjectCode(subjectCode);
                    summary.setSubjectName(subjectName);
                    summary.setPresentCount(presentCount);
                    summary.setLeaveCount(leaveCount);
                    summary.setAbsentCount(absentCount);
                    summary.setTotalClasses(totalCount);
                    summary.setAttendancePercentage(Math.round(percentage * 100.0) / 100.0); // round to 2 decimal

                    attendanceSummaryList.add(summary);
                }
            }

            request.setAttribute("attendanceSummaryList", attendanceSummaryList);
            request.getRequestDispatcher("/views/student/view_attendance.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("exception", e);
            request.getRequestDispatcher("/views/error.jsp").forward(request, response);
        }
    }

}
