package com.attendance.controllers.teacher;

import java.io.IOException;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.ClassDao;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.dao.StudentDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.TimetableDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.EnrollmentRequestDaoImpl;
import com.attendance.dao.impl.StudentDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.dao.impl.TimetableDaoImpl;
import com.attendance.models.EnrollmentRequest;
import com.attendance.models.Subject;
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
 * Servlet implementation class TeacherDashboardServlet
 */
@WebServlet("/teacher/dashboard")
public class TeacherDashboardServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private SubjectDao subjectDao;
	private ClassDao classDao;
	private EnrollmentRequestDao enrollmentRequestDao;
	private StudentDao studentDao;
    private TimetableDao timetableDao;
	@Override
	public void init() throws ServletException {
		super.init();
		classDao = new ClassDaoImpl();
		enrollmentRequestDao  = new EnrollmentRequestDaoImpl();
		studentDao = new StudentDaoImpl();
		subjectDao = new SubjectDaoImpl();
        timetableDao = new TimetableDaoImpl();
	}
	
	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		User currentuser = SessionUtil.getUser(request);
		if(currentuser == null || (! currentuser.getRole().equalsIgnoreCase(Role.TEACHER))) {
			response.sendRedirect(request.getContextPath() + "/logout");
            return;
		}
		
		int classId = 0;
		int studentsCnt = 0;
		
		try {
			EnrollmentRequest enrollment = enrollmentRequestDao.getEnrollmentReqiestByUser(currentuser.getUserId());
			classId =  enrollment.getClassId();
		} catch (Exception e) {
			e.printStackTrace();
		    request.setAttribute("exception", e);
	        request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
	        return;
		}

		Boolean isClassTeacher = classDao.isClassTeacher(currentuser.getUserId());
		List<Subject> assignedSubjects = subjectDao.getSubjectsByTeacherId(currentuser.getUserId());		
		
		if(isClassTeacher) {
			try {
				studentsCnt =  studentDao.getAllStudents(AcademicUtil.getCurrentAcademicYear(), classId).size();
				request.setAttribute("studentsCnt", studentsCnt);
			} catch (Exception e) {
				e.printStackTrace();
				request.setAttribute("exception", e);
				request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
				return;
			}
		}
		
		
		StringBuilder subjects = new StringBuilder();
		for(Subject s : assignedSubjects) {
			subjects.append(s.getName() + "(" + s.getSubjectCode() + "),  " );
		}
		subjects.replace(subjects.length() - 3, subjects.length(), "");
		
		Timetable timetable = timetableDao.getCurrentLectureByTeacherId(currentuser.getUserId(), AcademicUtil.getCurrentAcademicYear());
    	if(timetable != null) {
    		request.setAttribute("currentLecture", timetable);
    		request.setAttribute("currentLectureSubject", subjectDao.getSubjectByCode(timetable.getSubjectCode()).getName() );
    	}

    	Timetable timetable1  = timetableDao.getNextLectureByTeacherId(currentuser.getUserId(), AcademicUtil.getCurrentAcademicYear());
    	if(timetable1 != null) {
    		request.setAttribute("nextLecture", timetable1);
    		request.setAttribute("nextLectureSubject", subjectDao.getSubjectByCode(timetable1.getSubjectCode()).getName() );
    	}
		
		request.setAttribute("isClassTeacher", isClassTeacher);
		request.setAttribute("teacherName", currentuser.getFullName());
		request.setAttribute("subjects", String.valueOf(subjects) );
		//Upcoming Classes :: Remaining
		request.getRequestDispatcher("/views/teacher/dashboard.jsp").forward(request, response);
		
	}

}
