package com.attendance.controllers.student;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import com.attendance.constants.Status;
import com.attendance.dao.AttendanceDao;
import com.attendance.dao.ClassDao;
import com.attendance.dao.LeaveApplicationDao;
import com.attendance.dao.StudentDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.TimetableDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.AttendanceDaoImpl;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.LeaveApplicationDaoImpl;
import com.attendance.dao.impl.StudentDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.dao.impl.TimetableDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.ClassEntity;
import com.attendance.models.LeaveApplication;
import com.attendance.models.StudentEnrollment;
import com.attendance.models.Timetable;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class StudentDashboardServlet
 */
@WebServlet("/student/dashboard")
public class StudentDashboardServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private StudentEnrollmentDao studentEnrollmentDao;
	private ClassDao classDao;
	private AttendanceDao attendanceDao;
	private LeaveApplicationDao leaveApplicationDao;
	private UserDao userDao; 
	private StudentDao studentDao;
	private TimetableDao timetableDao ;
	private SubjectDao subjectDao;
	private TeacherAssignmentDao teacherAssignmentDao;
	
	@Override
	public void init() throws ServletException {
		super.init();
		studentEnrollmentDao = new StudentEnrollmentDaoImpl();
		classDao = new ClassDaoImpl();
		attendanceDao = new AttendanceDaoImpl();
		leaveApplicationDao = new LeaveApplicationDaoImpl();
		userDao = new UserDaoImpl();
		studentDao = new StudentDaoImpl();
		timetableDao = new TimetableDaoImpl();
		subjectDao = new SubjectDaoImpl();
		teacherAssignmentDao = new TeacherAssignmentDaoImpl();
	}
	
	
	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		User student = SessionUtil.getUser(request);
		if(student == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}
		
		StudentEnrollment studentEnrollment = null;
		try {
			studentEnrollment = studentEnrollmentDao.findByStudent(student.getUserId());
		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("exception", e);
            response.sendRedirect(request.getContextPath() + "/views/error/error.jsp");
            return;
		}
		
		ClassEntity classEntity = classDao.getClassById(studentEnrollment.getClassId());
		if (classEntity == null) {
		    request.setAttribute("exception",  new Exception("Class not found for the student."));
		    response.sendRedirect(request.getContextPath() + "/views/error/error.jsp");
		    return;
		}
		
		int totalStudents = 0;
		try {
			totalStudents = studentDao.getStudentsInClassAndAcademicYear(classEntity.getId(), AcademicUtil.getCurrentAcademicYear()).size();			
		}catch(Exception e) {
			request.setAttribute("exception",  e);
			response.sendRedirect(request.getContextPath() + "/views/error/error.jsp");
			return;			
		}
		String currentSemester = String.valueOf( AcademicUtil.getCurrentSemesterByClass(classEntity));
		double attendancePercentage = attendanceDao.getAttendancePercentageOfStudentForCurrentSemester(student.getUserId(), currentSemester);
		int studentRank = -1;
		Map<String, String> todaysAttendanceSummary = null;
		LeaveApplication studentLatestLeave = null;
		
		try {
			studentRank = attendanceDao.getStudentAttendanceRankInClassInCurrentAcademicYear(student.getUserId());
			todaysAttendanceSummary = attendanceDao.getTodaysAttendanceSummaryForStudent(student.getUserId());
			studentLatestLeave = leaveApplicationDao.getLatestLeaveOfStudent(student.getUserId());
			
			if(studentLatestLeave != null) {
				if( ! LocalDate.now().isAfter(studentLatestLeave.getEndDate())) {
					long totalDays = (ChronoUnit.DAYS.between(studentLatestLeave.getStartDate(), studentLatestLeave.getEndDate()) + 1);
					long daysPassed = (ChronoUnit.DAYS.between(studentLatestLeave.getStartDate(), LocalDate.now()) + 1);
					double progressPercentage = totalDays > 0 ? (daysPassed * 100.0) / totalDays : 0;
					progressPercentage = Math.min(progressPercentage, 100.0); // cap it

					if(! studentLatestLeave.getStatus().equals(Status.PENDING)) {
						User leaveReviewer =  userDao.getById(studentLatestLeave.getApprovedBy());						
						request.setAttribute("leaveReviewedBy", leaveReviewer.getFullName());
						request.setAttribute("leaveReviewerRole", leaveReviewer.getRole());
					}
					
					request.setAttribute("studentLeave", studentLatestLeave);
					request.setAttribute("leaveProgress",progressPercentage );
				}
			
			}
		}catch(Exception e) {
			e.printStackTrace();
			request.setAttribute("exception", e);
            response.sendRedirect(request.getContextPath() + "/views/error/error.jsp");
            return;
		}

		Timetable currentLecture = timetableDao.getCurrentLectureForStudent(student.getUserId());
		if(currentLecture != null) {
			String currentSubjectName = subjectDao.getSubjectByCode( currentLecture.getSubjectCode() ).getName();
			try {
				String currentTeacherName = userDao.getById( teacherAssignmentDao.findBySubject( currentLecture.getSubjectCode() ).getTeacherId() ).getFullName();				
				request.setAttribute("currentTeacherName", currentTeacherName);
			}
			catch(Exception e) {
				request.setAttribute("currentTeacherName", "N/A");
			}
			request.setAttribute("currentSubjectName", currentSubjectName);
			request.setAttribute("currentLecture", currentLecture);
		}
		
		Timetable nextLecture = timetableDao.getNextLectureForStudent(student.getUserId());
		if(nextLecture != null) {
			String nextSubjectName = subjectDao.getSubjectByCode( nextLecture.getSubjectCode() ).getName();
			try {
				String nextTeacherName = userDao.getById( teacherAssignmentDao.findBySubject( nextLecture.getSubjectCode() ).getTeacherId() ).getFullName();				
				request.setAttribute("nextTeacherName", nextTeacherName);
			}
			catch(Exception e) {
				request.setAttribute("nextTeacherName", "N/A");
			}
			request.setAttribute("nextSubjectName", nextSubjectName);
			request.setAttribute("nextLecture", nextLecture);
		}
		
		
		request.setAttribute("studentName", student.getFullName());
		request.setAttribute("attendancePercentage", attendancePercentage);
		request.setAttribute("totalStudents", totalStudents);
		request.setAttribute("studentRank", studentRank);
		request.setAttribute("todaysAttendanceSummary", todaysAttendanceSummary);
		request.getRequestDispatcher("/views/student/dashboard.jsp").forward(request, response);
		
	}

}
