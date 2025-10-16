package com.attendance.controllers.teacher;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.attendance.constants.Role;
import com.attendance.dao.AttendanceDao;
import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.impl.AttendanceDaoImpl;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.EnrollmentRequestDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.models.EnrollmentRequest;
import com.attendance.models.Subject;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class TakeAttendanceServlet
 */
@WebServlet({ "/hod/take-attendance", "/teacher/take-attendance" })
public class TakeAttendanceServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private SubjectDao subjectDao;
	private AttendanceDao attendanceDao;
	private ClassDao classDao; 
	private DepartmentDao departmentDao;
	private EnrollmentRequestDao enrollmentRequestDao;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
	
	@Override
	public void init() throws ServletException {
		super.init();
		subjectDao = new SubjectDaoImpl();
		attendanceDao = new AttendanceDaoImpl();
		classDao  = new ClassDaoImpl();
		departmentDao  = new DepartmentDaoImpl();
		enrollmentRequestDao  = new EnrollmentRequestDaoImpl();
	}
    
	public TakeAttendanceServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		User currentUser = SessionUtil.getUser(request);
		if(currentUser == null || ( ! currentUser.getRole().equalsIgnoreCase(Role.HOD) && ! currentUser.getRole().equalsIgnoreCase(Role.TEACHER))) {
			 response.sendRedirect(request.getContextPath() + "/logout");
             return;
		}
		
		int departmentId = 0;
    	if(currentUser.getRole().equals(Role.HOD)) {
    		departmentId = departmentDao.getDepartmentsByHodId(currentUser.getUserId()).getDepartmentId();
    	}
    	else if (currentUser.getRole().equals(Role.TEACHER)) {
    		EnrollmentRequest enrollment = enrollmentRequestDao.getEnrollmentReqiestByUser(currentUser.getUserId());
    		try {
				departmentId = classDao.getDepartmentId(enrollment.getClassId());
			} catch (SQLException e) {
				e.printStackTrace();
			    request.setAttribute("exception", e);
		        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
		        return;
			}
    	}
		
		
		Map<Subject, Boolean> attendanceStatus = new HashMap<Subject, Boolean>();
		
		List<Subject> assignedSubjects = subjectDao.getSubjectsByTeacherIdAndCurrentSemester(currentUser.getUserId());
		if(assignedSubjects != null) {
			for(Subject s : assignedSubjects) {
				attendanceStatus.put(s, attendanceDao.isTodaysAttendanceTakenForSubject(s.getSubjectCode(), departmentId));
			}
		}
		
		request.setAttribute("assignedSubjects", assignedSubjects);
		request.setAttribute("attendanceStatus", attendanceStatus);
		request.getRequestDispatcher("/views/teacher/take_attendance.jsp").forward(request, response);
	}

}
