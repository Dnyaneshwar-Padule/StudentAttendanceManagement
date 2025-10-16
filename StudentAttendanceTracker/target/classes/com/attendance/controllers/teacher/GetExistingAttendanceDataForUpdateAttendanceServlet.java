package com.attendance.controllers.teacher;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.attendance.constants.AttendanceStatus;
import com.attendance.constants.Role;
import com.attendance.dao.AttendanceDao;
import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentSubjectDao;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.dao.StudentDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.impl.AttendanceDaoImpl;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentSubjectDaoImpl;
import com.attendance.dao.impl.EnrollmentRequestDaoImpl;
import com.attendance.dao.impl.StudentDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.models.Attendance;
import com.attendance.models.EnrollmentRequest;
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

/**
 * Servlet implementation class GetExistingAttendanceDataForUpdateAttendanceServlet
 */
@WebServlet({"/update-attendance","/view-attendance"})
public class GetExistingAttendanceDataForUpdateAttendanceServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    private StudentDao studentDao = new StudentDaoImpl();
    private ClassDao classDao = new ClassDaoImpl();
    private EnrollmentRequestDao enrollmentRequestDao = new EnrollmentRequestDaoImpl();
    private SubjectDao subjectDao = new SubjectDaoImpl();
    private DepartmentSubjectDao departmentSubjectDao = new DepartmentSubjectDaoImpl();
    private AttendanceDao attendanceDao = new AttendanceDaoImpl();
	
    /**
     * @see HttpServlet#HttpServlet()
     */
    public GetExistingAttendanceDataForUpdateAttendanceServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

    /**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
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
            handleException(request, response, "Invalid Subject Code!");
            return;
        }
        
        // Get and validate attendance date
        LocalDate date;
        try {
            date = LocalDate.parse(request.getParameter("attendanceDate"));
        } catch (Exception e) {
            date = LocalDate.now();
        }
        Date attendanceDate = Date.valueOf(date);

        
        // Fetch subject name
        Subject subject = subjectDao.getSubjectByCode(subjectCode);
        if (subject == null) {
            handleException(request, response, "Subject not found for code: " + subjectCode);
            return;
        }
        String subjectName = subject.getName();

        
        // Get the academic year
        String academicYear = AcademicUtil.getCurrentAcademicYear();

        // Get teacher's assigned department via enrollment request
        EnrollmentRequest enrollmentRequest = enrollmentRequestDao.getEnrollmentReqiestByUser(currentUser.getUserId());
        if (enrollmentRequest == null) {
            handleException(request, response, "Enrollment request not found for user.");
            return;
        }
 
        
        // Get department ID and class ID
        int departmentId = classDao.getClassById(enrollmentRequest.getClassId()).getDepartmentId();
        if (departmentId < 1) {
            handleException(request, response, "Department not found for class ID: " + enrollmentRequest.getClassId());
            return;
        }

       
        int classId;
        try {
            classId = classDao.getClassIdBySubjectAndDepartment(subjectCode, String.valueOf(departmentId));
        } catch (SQLException e) {
            handleException(request, response, "Database error while fetching class ID for subject: " + subjectCode);
            return;
        }

        if (classId < 1) {
            handleException(request, response, "Class not found for subject: " + subjectCode + " in department ID: " + departmentId);
            return;
        }

        
        // Fetch students in class and academic year
        List<Student> students = studentDao.getStudentsInClassAndAcademicYear(classId, academicYear);
        if (students.isEmpty()) {
            handleException(request, response, "No students found for this class in the current academic year.");
            return;
        }

        
        // Fetch existing attendance records
        List<Attendance> existingAttendance;
        Map<Integer, String> studentAttendanceRecord = new HashMap<>();

        try {
            String semester = departmentSubjectDao.getSemesterBySubjectCode(subjectCode);
            existingAttendance = attendanceDao.findBySubjectDateAndSemester(subjectCode, attendanceDate, semester);
            
            for (Attendance attendance : existingAttendance) {
                studentAttendanceRecord.put(attendance.getStudentId(), attendance.getStatus());
            }
        } catch (SQLException e) {
        	e.printStackTrace();
            handleException(request, response, "Error retrieving existing attendance records.");
            return;
        }


        // Prepare student attendance status map
        Map<Student, String> studentsAndStatus = new HashMap<>();
        for (Student student : students) {
            studentsAndStatus.put(student, studentAttendanceRecord.getOrDefault(student.getUserId(), AttendanceStatus.ABSENT));
        }
        
        Map<Student, String> sortedStudentsAndStatus = studentsAndStatus.entrySet()
        	    .stream()
        	    .sorted(Comparator.comparing(entry -> entry.getKey().getStudentRollNumber()))
        	    .collect(Collectors.toMap(
        	        Map.Entry::getKey,
        	        Map.Entry::getValue,
        	        (e1, e2) -> e1,
        	        LinkedHashMap::new // preserves insertion (sorted) order
        	    ));


        // Pass data to JSP
        request.setAttribute("studentsAndStatus", sortedStudentsAndStatus);
        request.setAttribute("subjectCode", subjectCode);
        request.setAttribute("subjectName", subjectName);
        request.setAttribute("academicYear", academicYear);
        request.setAttribute("classId", classId);
        request.setAttribute("attendanceDate", attendanceDate);
        
        String mode = request.getParameter("mode");
        if(mode == null || mode.isEmpty()) {
        	request.getRequestDispatcher("/views/teacher/update-attendance.jsp").forward(request, response);        	
        }
        else {
        	request.getRequestDispatcher("/views/teacher/view-attendance.jsp").forward(request, response);        	        	
        }
        
    }

    /**
     * Handles exceptions by forwarding to the error page.
     */
    private void handleException(HttpServletRequest request, HttpServletResponse response, String message) throws ServletException, IOException {
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
    }


}
