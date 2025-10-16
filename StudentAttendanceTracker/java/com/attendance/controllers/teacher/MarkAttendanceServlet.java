package com.attendance.controllers.teacher;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.attendance.constants.Role;
import com.attendance.dao.ClassDao;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.dao.LeaveApplicationDao;
import com.attendance.dao.StudentDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.EnrollmentRequestDaoImpl;
import com.attendance.dao.impl.LeaveApplicationDaoImpl;
import com.attendance.dao.impl.StudentDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.models.EnrollmentRequest;
import com.attendance.models.Student;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet({"/mark-attendance"})
public class MarkAttendanceServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private StudentDao studentDao = new StudentDaoImpl();
    private ClassDao classDao = new ClassDaoImpl();
    private EnrollmentRequestDao enrollmentRequestDao = new EnrollmentRequestDaoImpl();
    private LeaveApplicationDao leaveApplicationDao = new LeaveApplicationDaoImpl();
    private SubjectDao subjectDao = new SubjectDaoImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        // Check if the user is logged in and is a teacher or HOD
        User currentUser = SessionUtil.getUser(request);
        if (currentUser == null || !(currentUser.getRole().equals(Role.TEACHER) || currentUser.getRole().equals(Role.HOD))) {
            response.sendRedirect(request.getContextPath() + "/logout");
            return;
        }

        // Get the subject code from the request
        String subjectCode = request.getParameter("subjectCode");
        if (subjectCode == null || subjectCode.isEmpty()) {
            request.setAttribute("exception", new Exception("Invalid Subject Code!"));
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        String subjectName = subjectDao.getSubjectByCode(subjectCode).getName();
        
        // Get the academic year
        String academicYear = AcademicUtil.getCurrentAcademicYear();

        // Get the teacher's assigned department
        EnrollmentRequest enrollmentRequest = enrollmentRequestDao.getEnrollmentReqiestByUser(currentUser.getUserId());
        if (enrollmentRequest == null) {
            request.setAttribute("exception", new Exception("Enrollment request not found for user."));
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        int departmentId = classDao.getClassById(enrollmentRequest.getClassId()).getDepartmentId();
        if (departmentId < 1) {
            request.setAttribute("exception", new Exception("Department not found for class ID: " + enrollmentRequest.getClassId()));
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        // Get the classId for the subject and department
        int classId;
        try {
            classId = classDao.getClassIdBySubjectAndDepartment(subjectCode, String.valueOf(departmentId));
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("exception", new Exception("Database error while fetching class ID for subject: " + subjectCode));
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        if (classId < 1) {
            request.setAttribute("exception", new Exception("Class not found for subject: " + subjectCode + " in department ID: " + departmentId));
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        // Fetch students for the given class and academic year
        List<Student> students = studentDao.getStudentsInClassAndAcademicYear(classId, academicYear);
        students.sort(Comparator.comparingInt(s -> s.getStudentRollNumber()));

        
        // ✅ Step 1: Get today's date
        LocalDate today = LocalDate.now();

        // ✅ Step 2: Create Map<Student, Boolean> to track leave status
        Map<Student, Boolean> studentLeaveStatus = new HashMap<>();

        // ✅ Step 3: Check if each student is on leave
        for (Student student : students) {
            boolean isOnLeave;
			try {
				isOnLeave = leaveApplicationDao.hasActiveLeave(student.getUserId(), today);
				
			} catch (SQLException e) {
				e.printStackTrace();
		        request.setAttribute("exception", e);
		        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
		        return;
			}
            studentLeaveStatus.put(student, isOnLeave);
        }
        
        Map<Student, Boolean> sortedLeaveStatus = studentLeaveStatus.entrySet()
        	    .stream()
        	    .sorted(Comparator.comparingInt(e -> e.getKey().getStudentRollNumber()))
        	    .collect(Collectors.toMap(
        	        Map.Entry::getKey,
        	        Map.Entry::getValue,
        	        (oldValue, newValue) -> oldValue,
        	        LinkedHashMap::new
        	    ));


        // Pass data to JSP
        request.setAttribute("studentLeaveStatus", sortedLeaveStatus);
        request.setAttribute("students", students);
        request.setAttribute("subjectCode", subjectCode);
        request.setAttribute("subjectName", subjectName);
        request.setAttribute("academicYear", academicYear);
        request.setAttribute("classId", classId);
        request.getRequestDispatcher("/views/teacher/mark-attendance.jsp").forward(request, response);
    }
}

