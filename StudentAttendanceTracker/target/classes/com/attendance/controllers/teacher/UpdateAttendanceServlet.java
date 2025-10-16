package com.attendance.controllers.teacher;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.attendance.constants.Role;
import com.attendance.dao.AttendanceDao;
import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentSubjectDao;
import com.attendance.dao.LeaveApplicationDao;
import com.attendance.dao.StudentDao;
import com.attendance.dao.impl.AttendanceDaoImpl;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentSubjectDaoImpl;
import com.attendance.dao.impl.LeaveApplicationDaoImpl;
import com.attendance.dao.impl.StudentDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.models.Attendance;
import com.attendance.models.Student;
import com.attendance.models.Subject;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/attendance/update")
public class UpdateAttendanceServlet extends HttpServlet {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private AttendanceDao attendanceDao = new AttendanceDaoImpl();
    private DepartmentSubjectDao departmentSubjectDao = new DepartmentSubjectDaoImpl();
    private ClassDao classDao = new ClassDaoImpl();
    private StudentDao studentDao = new StudentDaoImpl();
    private LeaveApplicationDao leaveApplicationDao = new LeaveApplicationDaoImpl();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User teacher = SessionUtil.getUser(request);
        if (teacher == null || (!teacher.getRole().equals(Role.HOD) && !teacher.getRole().equals(Role.TEACHER))) {
            response.sendRedirect(request.getContextPath() + "/logout");
            return;
        }

        String subjectCode = request.getParameter("subjectCode");
        String[] presentIdsRaw = request.getParameterValues("attendance");
        String attendanceDateStr = request.getParameter("attendanceDate");

    
        int classId;
        try {
            classId = Integer.parseInt(request.getParameter("classId"));
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("exception", new Exception("Invalid class ID"));
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        if (subjectCode == null || subjectCode.isEmpty() || attendanceDateStr == null || attendanceDateStr.isEmpty()) {
            request.setAttribute("exception", new Exception("Missing required parameters"));
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        Set<Integer> presentIds = new HashSet<>();
        if (presentIdsRaw != null) {
            for (String id : presentIdsRaw) {
                presentIds.add(Integer.parseInt(id));
            }
        }

        LocalDate attendanceDate;
        try {
            attendanceDate = LocalDate.parse(attendanceDateStr);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("exception", new Exception("Invalid attendance date format"));
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        String academicYear = AcademicUtil.getCurrentAcademicYear();
        String semester = departmentSubjectDao.getSemesterBySubjectCode(subjectCode);

        int departmentId;
        try {
            departmentId = classDao.getDepartmentId(classId);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("exception", e);
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        List<Student> students = studentDao.getStudentsInClassAndAcademicYear(classId, academicYear);

        Map<Student, Boolean> studentLeaveStatus = new HashMap<>();
        for (Student student : students) {
            boolean isOnLeave;
            try {
                isOnLeave = leaveApplicationDao.hasActiveLeave(student.getUserId(), attendanceDate);
            } catch (SQLException e) {
                e.printStackTrace();
                request.setAttribute("exception", e);
                request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
                return;
            }
            studentLeaveStatus.put(student, isOnLeave);
        }

        for (Student student : students) {
            int studentId = student.getUserId();
            String status;

            if (studentLeaveStatus.getOrDefault(student, false)) {
                status = "On Leave";
            } else if (presentIds.contains(studentId)) {
                status = "Present";
            } else {
                status = "Absent";
            }

            Attendance updated = new Attendance();
            updated.setAttendanceDate(attendanceDate);
            updated.setStudentId(studentId);
            updated.setSubjectCode(subjectCode);
            updated.setStatus(status);
            updated.setMarkedBy(String.valueOf(teacher.getUserId()));
            updated.setAcademicYear(academicYear);
            updated.setSemester(semester);
            updated.setDepartmentId(departmentId);

            try {
                if (attendanceDao.attendanceExists(studentId, subjectCode, attendanceDate)) {
                    attendanceDao.updateByDateSubjectCodeAndDepartment(updated);
                } else {
                    attendanceDao.save(updated); // If missing, insert it (optional)
                }
            } catch (Exception e) {
                e.printStackTrace();
                request.setAttribute("exception", e);
                request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
                return;
            }
        }

        Subject subject = new SubjectDaoImpl().getSubjectByCode(subjectCode);
        request.setAttribute("success", "Attendance for " + subject.getName() + " has been updated successfully.");

        if (teacher.getRole().equals(Role.TEACHER)) {
            request.getRequestDispatcher("/views/teacher/dashboard.jsp").forward(request, response);
        } else {
            request.getRequestDispatcher("/views/hod/dashboard.jsp").forward(request, response);
        }
    }
}
