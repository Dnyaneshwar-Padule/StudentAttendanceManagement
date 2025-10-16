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
import com.attendance.dao.SubjectDao;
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

@WebServlet("/submit-attendance")
@SuppressWarnings("all")
public class SaveAttendanceServlet extends HttpServlet {

	  private AttendanceDao attendanceDao = new AttendanceDaoImpl();
      private DepartmentSubjectDao departmentSubjectDao = new DepartmentSubjectDaoImpl();
      private ClassDao classDao = new ClassDaoImpl();
      private StudentDao studentDao = new StudentDaoImpl();
      private LeaveApplicationDao leaveApplicationDao = new LeaveApplicationDaoImpl();
	
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    	User teacher = SessionUtil.getUser(request);
    	if(teacher == null || (! teacher.getRole().equals(Role.HOD) &&  ! teacher.getRole().equals(Role.TEACHER))) {
    		response.sendRedirect( request.getContextPath() + "/logout" );
    	}
    	
    	
        String subjectCode = request.getParameter("subjectCode");
        String[] presentStudentIds = request.getParameterValues("attendance");
        int classId = 0;
        try {
         	classId = Integer.parseInt( request.getParameter("classId") );        	
        }catch(Exception e) {
        	e.printStackTrace();
        	request.setAttribute("exception", new Exception("Unable to get the class ID"));
        	request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }
        
        if(classId < 0 || subjectCode == null || subjectCode.isEmpty() || presentStudentIds == null) {
        	request.setAttribute("exception", new Exception("Got invalid paramenters."));
        	request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
            return;
        }

        // Assuming teacher's user_id is stored in session
        String markedBy = String.valueOf(teacher.getUserId());
        LocalDate today = LocalDate.now();
        String academicYear = AcademicUtil.getCurrentAcademicYear();
        
       
        Set<Integer> presentIds = new HashSet<>();
        if (presentStudentIds != null) {
            for (String id : presentStudentIds) {
                presentIds.add(Integer.parseInt(id));
            }
        }


        String semester = departmentSubjectDao.getSemesterBySubjectCode(subjectCode);
        int departmentId;
		try {
			departmentId = classDao.getDepartmentId( classId );
		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("exception", e);
            response.sendRedirect(request.getContextPath() + "/views/error/error.jsp");
            return;
		}
        

        List<Student> students = studentDao.getStudentsInClassAndAcademicYear(classId, academicYear);
        Map<Student, Boolean> studentLeaveStatus = new HashMap<>();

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

            Attendance attendance = new Attendance();
            attendance.setAttendanceDate(today);
            attendance.setStudentId(studentId);
            attendance.setSubjectCode(subjectCode);
            attendance.setStatus(status);
            attendance.setMarkedBy(markedBy);
            attendance.setAcademicYear(academicYear);
            attendance.setSemester(semester);
            attendance.setDepartmentId( departmentId );

            if (!attendanceDao.attendanceExists(studentId, subjectCode, today)) {
                try {
					attendanceDao.save(attendance);
					//System.out.println(attendance);
				} catch (Exception e) {
					e.printStackTrace();
				}
            }
               
        }

        SubjectDao subjectDao = new SubjectDaoImpl();
        Subject subject = subjectDao.getSubjectByCode(subjectCode);
        
        request.setAttribute("success", "Attendance for " + subject.getName() + " has been successfully recorded for today.");
        if(teacher.getRole().equals(Role.TEACHER)) {
        	request.getRequestDispatcher("/views/teacher/dashboard.jsp").forward(request, response);
        }
        else if(teacher.getRole().equals(Role.HOD)) {
        	request.getRequestDispatcher("/views/hod/dashboard.jsp").forward(request, response);
        }
        
    }
}
