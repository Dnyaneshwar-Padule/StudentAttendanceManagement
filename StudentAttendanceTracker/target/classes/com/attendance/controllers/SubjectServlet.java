package com.attendance.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.DepartmentSubjectDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.DepartmentSubjectDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.models.ClassEntity;
import com.attendance.models.Department;
import com.attendance.models.DepartmentSubject;
import com.attendance.models.Subject;
import com.attendance.models.TeacherAssignment;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/subjects")
public class SubjectServlet extends HttpServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private SubjectDao subjectDao;
	private DepartmentDao departmentDao;
	private ClassDao classDao;
	private TeacherAssignmentDao teacherAssignmentDao;

	@Override
	public void init() throws ServletException {
		subjectDao = new SubjectDaoImpl();
		departmentDao = new DepartmentDaoImpl();
		classDao = new ClassDaoImpl();
		teacherAssignmentDao = new TeacherAssignmentDaoImpl();
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
	    String departmentId = req.getParameter("departmentId");
	    String classId = req.getParameter("classId");
	    String search = req.getParameter("search");

	    List<Subject> subjects = new ArrayList<>();

	    try {
	        // 1. Priority: Search overrides all filters
	        if (search != null && !search.trim().isEmpty()) {
	            subjects = subjectDao.searchSubjects(search.trim());
	        }
	        else if( ! isValid(departmentId) ) {
	        	subjects = subjectDao.getAllSubjects();
	        }
	        // 2. Filter by department AND class
	        else if (isValid(departmentId) && isValid(classId)) {
	            subjects = subjectDao.getSubjectsByDepartmentIdAndClassId(
	                    Integer.parseInt(departmentId),
	                    Integer.parseInt(classId));
	        }
	        // 3. Filter by department only
	        else if (isValid(departmentId)) {
	            subjects = subjectDao.getSubjectsByDepartmentId(Integer.parseInt(departmentId));
	        }
	        // 4. Filter by class only
	        else if (isValid(classId)) {
	            subjects = subjectDao.getSubjectsByClass(Integer.parseInt(classId));
	        }
	        // 5. No filters
	        else {
	            subjects = subjectDao.getAllSubjects();
	        }

	        // Dropdown data
	        List<Department> departments = departmentDao.getAllDepartments();
	        List<ClassEntity> classes = new ArrayList<>();
	        if (isValid(departmentId)) {
	            classes = classDao.getClassesByDepartment(Integer.parseInt(departmentId));
	        }


	        // Get teacher assignments
	        List<TeacherAssignment> teacherAssignments = new ArrayList<>();
	        for (Subject s : subjects) {
	            TeacherAssignment ta = teacherAssignmentDao.findBySubject(s.getSubjectCode());
	            if (ta != null) {
	                teacherAssignments.add(ta);
	            }
	        }

	        req.setAttribute("subjects", subjects);
	        req.setAttribute("departments", departments);
	        req.setAttribute("classes", classes);
	        req.setAttribute("teacherAssignments", teacherAssignments);

	        req.getRequestDispatcher("/views/admin/subject-management.jsp").forward(req, resp);

	    } catch (Exception e) {
	        e.printStackTrace();
	        req.setAttribute("exception", e);
	        req.getRequestDispatcher("/views/error/error.jsp").forward(req, resp);
	    }
	}

	private boolean isValid(String value) {
	    return value != null && !value.trim().isEmpty();
	}


	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		String action = req.getParameter("action");

		if ("delete".equalsIgnoreCase(action)) {
			String subjectCode = req.getParameter("subjectCode");
			if (subjectCode != null) {
				subjectDao.deleteSubject(subjectCode);
			}
		}
		else if ("add".equalsIgnoreCase(action)) 
		{
			String subjectCode = req.getParameter("subjectCode");
			String subjectName = req.getParameter("subjectName");
			String semester = req.getParameter("semester");
			int departmentId = Integer.parseInt(req.getParameter("departmentId"));

			SubjectDao subjectDao = new SubjectDaoImpl();
			DepartmentSubjectDao deptSubDao = new DepartmentSubjectDaoImpl();

			System.out.println(subjectCode);
			
			// Step 1: Insert into subjects table if not exists
			if ( subjectDao.getSubjectByCode(subjectCode) == null ) {
				subjectDao.createSubject(new Subject(subjectName, subjectCode));
			}else {
				System.out.println("Exists....");
			}

			DepartmentSubject departmentSubject = new DepartmentSubject();
			departmentSubject.setDepartmentId(departmentId);
			departmentSubject.setSemester(semester);
			departmentSubject.setSubjectCode(subjectCode);
			departmentSubject.setCreatedAt(LocalDateTime.now());
			// Step 2: Map to department_subjects
			try {
				deptSubDao.save(departmentSubject) ;
			} catch (SQLException e) {
				e.printStackTrace();
				req.setAttribute("exception", e);
	            req.getRequestDispatcher("/views/error/error.jsp").forward(req, resp);
	            return;
			}
		}
		else if ("edit".equals(action)) {
		    String subjectCode = req.getParameter("subjectCode");
		    String subjectName = req.getParameter("subjectName");
		    String semester = req.getParameter("semester");
		    int departmentId = Integer.parseInt(req.getParameter("departmentId"));

		    SubjectDao subjectDao = new SubjectDaoImpl();
		    DepartmentSubjectDao deptSubDao = new DepartmentSubjectDaoImpl();

		    // Step 1: Update Subject Name in Subject table
		    Subject subject = new Subject();
		    subject.setSubjectCode(subjectCode);
		    subject.setSubjectName(subjectName);
		    boolean subjectUpdated = subjectDao.updateSubject(subject);

		    // Step 2: Update mapping in DepartmentSubjects
		    boolean mappingUpdated = deptSubDao.updateDepartmentSubject(subjectCode, departmentId, semester);

		    if (subjectUpdated && mappingUpdated) {
		        req.setAttribute("message", "Subject updated successfully.");
		    } else {
		        req.setAttribute("error", "Failed to update subject.");
		    }
		}

		// Redirect back to refresh the subject list
		resp.sendRedirect("subjects");
	}
}
