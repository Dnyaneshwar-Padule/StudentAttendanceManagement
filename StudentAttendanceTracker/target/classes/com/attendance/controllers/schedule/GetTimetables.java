package com.attendance.controllers.schedule;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import com.attendance.dao.ClassDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.TimetableDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.dao.impl.TimetableDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.TeacherAssignment;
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
 * Servlet implementation class GetTimetables
 */
@WebServlet("/get-timetables")
public class GetTimetables extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private TimetableDao timetableDao;
	private ClassDao classDao;
	private SubjectDao subjectDao;

	 public void init() throws ServletException {
	        timetableDao = new TimetableDaoImpl();
	        classDao = new ClassDaoImpl();
	        subjectDao = new  SubjectDaoImpl();
	 }
	
	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	 protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		    User teacher = SessionUtil.getUser(request);
		    if (teacher == null) {
		        response.sendRedirect(request.getContextPath() + "/logout");
		        return;
		    }

		    response.setContentType("text/html;charset=UTF-8");
		    PrintWriter out = response.getWriter();

		    try {
		        int classId = classDao.getClassesByClassTeacherId(teacher.getUserId()).get(0).getId();

		        if (classId < 1) {
		            out.println("<tr><td colspan='8' class='text-danger'>Class ID not found.</td></tr>");
		            return;
		        }
		        
		        
		        List<Timetable> timetables;
		        try {
		            timetables = timetableDao.getTimetableByClass(classId, AcademicUtil.getCurrentAcademicYear());
		        } catch (Exception e) {
		            out.println("<tr><td colspan='8' class='text-danger'>Error fetching timetable: " + e.getMessage() + "</td></tr>");
		            return;
		        }

		        UserDao userDao = new UserDaoImpl();
		        TeacherAssignmentDao teacherAssignmentDao = new TeacherAssignmentDaoImpl();
		        

		        if (timetables.isEmpty()) {
		            out.println("<tr><td colspan='8'>No timetable entries found.</td></tr>");
		        } else {
		            for (Timetable t : timetables) {
		                String teacherName = "N/A";
		                try {
		                	TeacherAssignment teacherAssignment = teacherAssignmentDao.findBySubject(t.getSubjectCode());
		                    User tUser = userDao.findById(teacherAssignment.getTeacherId());
		                    teacherName = tUser != null ? tUser.getFullName() : "Unknown";
		                } catch (Exception e) {
		                    // keep default "N/A"
		                }

		                out.println("<tr>");
		                out.println("<td>" + t.getDayOfWeek() + "</td>");
		                out.println("<td>" + t.getStartTime() + "</td>");
		                out.println("<td>" + t.getEndTime() + "</td>");
		                out.println("<td>" + t.getSubjectCode() + " - " + subjectDao.getSubjectByCode(t.getSubjectCode()).getName() + "</td>");
		                out.println("<td>" + teacherName + "</td>");
		                out.println("<td>" + t.getRoom() + "</td>");
		                out.println("<td>" + (t.getBatchName() != null ? t.getBatchName() : "-") + "</td>");

		                // Action buttons: Edit & Delete
		                out.println("<td>");
		                out.println("<button class='btn btn-sm btn-primary edit-timetable me-2' data-id='" + t.getTimetableId() + "'><i class='fas fa-edit'></i></button>");
		                out.println("<button class='btn btn-sm btn-danger delete-timetable' data-id='" + t.getTimetableId() + "'><i class='fas fa-trash'></i></button>");
		                out.println("</td>");

		                out.println("</tr>");
		            }
		        }
		    } catch (Exception e) {
		        e.printStackTrace();
		        out.println("<tr><td colspan='8' class='text-danger'>Server error: " + e.getMessage() + "</td></tr>");
		    }
		}



}
