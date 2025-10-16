package com.attendance.controllers.hod;

import java.io.IOException;

import com.attendance.constants.Role;
import com.attendance.constants.Status;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.TimetableDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.EnrollmentRequestDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.dao.impl.TimetableDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.Department;
import com.attendance.models.Timetable;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/hod/dashboard")
public class HodDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    private SubjectDao subjectDao;
    private EnrollmentRequestDao enrollmentRequestDao;
    private StudentEnrollmentDao studentDao;
    private DepartmentDao departmentDao;
    private UserDao userDao;
    private TimetableDao timetableDao;

    @Override
    public void init() throws ServletException {
        subjectDao = new SubjectDaoImpl();
        studentDao = new StudentEnrollmentDaoImpl();
        enrollmentRequestDao = new EnrollmentRequestDaoImpl();
        departmentDao = new DepartmentDaoImpl();
        userDao = new UserDaoImpl();
        timetableDao = new TimetableDaoImpl();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	User hod = SessionUtil.getUser(request);
    	
        if (hod == null || !hod.getRole().equals("HOD")) {
            response.sendRedirect(request.getContextPath() + "/logout");
            return;
        }
        
        try {

        	// Fetch HOD Name
        	String hodName = hod.getFullName();     
        	Department department = departmentDao.getDepartmentsByHodId(hod.getUserId());

        	// Fetch statistics
        	int totalStudents = studentDao.getAllStudentsByStatusDepartmentAndAcademicYear(Status.ACTIVE, department.getDepartmentId(), AcademicUtil.getCurrentAcademicYear()).size();
        	
        	int totalTeachers = userDao.getAllValidUsersByRoleDepartmentAndAcademicYear(
                    Role.TEACHER, department.getDepartmentId(), AcademicUtil.getCurrentAcademicYear()).size();
        	
        	int totalSubjects = subjectDao.getSubjectsByDepartmentId(department.getDepartmentId()).size();
        	int pendingApprovals = enrollmentRequestDao.getEnrollmentRequestsForHODByStatusANDAcademicYear(department.getDepartmentId(), Status.PENDING, AcademicUtil.getCurrentAcademicYear()).size();
        	
        	Timetable timetable = timetableDao.getCurrentLectureByTeacherId(hod.getUserId(), AcademicUtil.getCurrentAcademicYear());
        	if(timetable != null) {
        		request.setAttribute("currentLecture", timetable);
        		request.setAttribute("currentLectureSubject", subjectDao.getSubjectByCode(timetable.getSubjectCode()).getName() );
        	}

        	Timetable timetable1  = timetableDao.getNextLectureByTeacherId(hod.getUserId(), AcademicUtil.getCurrentAcademicYear());
        	if(timetable1 != null) {
        		request.setAttribute("nextLecture", timetable1);
        		request.setAttribute("nextLectureSubject", subjectDao.getSubjectByCode(timetable1.getSubjectCode()).getName() );
        	}
        	
        	// Set attributes for JSP
        	request.setAttribute("hodName", hodName);
        	request.setAttribute("totalStudents", totalStudents);
        	request.setAttribute("totalTeachers", totalTeachers);
        	request.setAttribute("totalSubjects", totalSubjects);
        	request.setAttribute("pendingApprovals", pendingApprovals);

        	// Forward to JSP
        	request.getRequestDispatcher("/views/hod/dashboard.jsp").forward(request, response);
        }
        catch(Exception exception) {
        	request.setAttribute("exception", exception);
            response.sendRedirect(request.getContextPath() + "/views/error/error.jsp");
            return;
        }
    }
}
