package com.attendance.controllers.principal;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.StudentDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.StudentDaoImpl;
import com.attendance.models.ClassEntity;
import com.attendance.models.Department;
import com.attendance.models.Student;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet({ "/principal/manage-students", "/hod/manage-students", "/teacher/manage-students"})
public class ManageStudentsServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private StudentDao studentDao;
	private DepartmentDao departmentDao;
	private ClassDao classDao;

	@Override
	public void init() throws ServletException {
		// Initialize StudentDao
		studentDao = new StudentDaoImpl();
		departmentDao = new DepartmentDaoImpl();
		classDao = new ClassDaoImpl();
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		User currentUser = SessionUtil.getUser(request);
		if (currentUser == null || currentUser.getRole().equals(Role.STUDENT)) {
			RequestDispatcher dispatcher = request.getRequestDispatcher("/logout");
			dispatcher.forward(request, response);
			return;
		}

		String query = request.getParameter("query"); // Search input (name or enrollment number)
		String classIdParam = request.getParameter("classId"); // Selected Class
		String academicYear = request.getParameter("academicYear"); // Selected Academic Year

		List<Student> students = new ArrayList<Student>();

		Integer classId = null;
		if (classIdParam != null && !classIdParam.isEmpty()) {
			try {
				classId = Integer.parseInt(classIdParam);
			} catch (NumberFormatException e) {
				classId = null; // Ignore invalid value
			}
		}

		if (currentUser.getRole().equalsIgnoreCase(Role.PRINCIPAL)) {

			try {
				// If a search query is provided, perform search; otherwise, filter by
				// class/academicYear
				if (query != null && !query.trim().isEmpty()) {
					students = studentDao.searchStudents(query);
				} else {
					students = studentDao.getAllStudents(academicYear, classId);
				}
			} catch (Exception e) {
				e.printStackTrace();
				request.setAttribute("errorMessage", "Error retrieving student records.");
			}
		} else if (currentUser.getRole().equalsIgnoreCase(Role.HOD)) {
			Department department = departmentDao.getDepartmentsByHodId(currentUser.getUserId());

			try {

				if (query != null && !query.trim().isEmpty()) {
					if (classId != null) {
						students = studentDao.searchStudentsInClassAndAcademicYear(query, classId, academicYear);
					} else {
						students = studentDao.searchStudentsInDepartmentAndAcademicYear(query,
								department.getDepartmentId(), academicYear);
					}
				} else {
					if (classId != null) {
						students = studentDao.getStudentsInClassAndAcademicYear(classId, academicYear);
					} else {
						students = studentDao.getStudentsInDepartmentAndAcademicYear(department.getDepartmentId(),
								academicYear);
					}
				}

			} catch (Exception e) {
				e.printStackTrace();
				request.setAttribute("errorMessage", "Error retrieving student records.");
			}

		}
		else if(currentUser.getRole().equalsIgnoreCase(Role.TEACHER)) {
			
			
			if (query != null && !query.trim().isEmpty()) {
				if (classId != null) {
					students = studentDao.searchStudentsInClassAndAcademicYear(query, classId, academicYear);
				}else {
					List<ClassEntity> classes = classDao.getClassesByClassTeacherId(currentUser.getUserId());
					try {
						for(ClassEntity classEntity : classes) {	
							students.addAll(
									students.size(), 
									studentDao.searchStudentsInClassAndAcademicYear(query, classEntity.getId(), academicYear)
									);
						}
					}catch(Exception e) {
						e.printStackTrace();
						request.setAttribute("errorMessage", "Error retrieving student records.");
					}
				}
			} else {
				if (classId != null) {
					students = studentDao.getStudentsInClassAndAcademicYear(classId, academicYear);
				}
				else {
					List<ClassEntity> classes = classDao.getClassesByClassTeacherId(currentUser.getUserId());
					try {
						for(ClassEntity classEntity : classes) {	
							students.addAll(
									students.size(), 
									studentDao.getStudentsInClassAndAcademicYear(classEntity.getId(), academicYear)
									);
						}
					}catch(Exception e) {
						e.printStackTrace();
						request.setAttribute("errorMessage", "Error retrieving student records.");
					}
				}
			}
		
	 	}
	 	
  		// Check if the request is an AJAX request
		String requestedWith = request.getHeader("X-Requested-With");
		if ("XMLHttpRequest".equals(requestedWith)) {
			// Return JSON response
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			com.google.gson.Gson gson = new com.google.gson.Gson();
			response.getWriter().write(gson.toJson(students));
			response.getWriter().flush();
		} else {
			// Normal request: forward to JSP
			request.setAttribute("students", students);
			RequestDispatcher dispatcher = request.getRequestDispatcher("/views/principal/manage_students.jsp");
			dispatcher.forward(request, response);

		}
	}
}
