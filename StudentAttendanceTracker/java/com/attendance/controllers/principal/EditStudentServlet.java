package com.attendance.controllers.principal;

import java.io.IOException;
import java.util.List;

import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.StudentDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.StudentDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.ClassEntity;
import com.attendance.models.Department;
import com.attendance.models.Student;
import com.attendance.models.StudentEnrollment;
import com.attendance.models.User;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/principal/edit-student")
public class EditStudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private StudentEnrollmentDao studentEnrollmentDao;
    private StudentDao studentDao;
    private UserDao userDao;
    private ClassDao classDao;
    private DepartmentDao departmentDao;

    @Override
    public void init() throws ServletException {
        studentEnrollmentDao = new StudentEnrollmentDaoImpl(); // Ensure this DAO supports getting and updating a student.
        userDao = new UserDaoImpl();
        studentDao = new StudentDaoImpl();
        classDao = new ClassDaoImpl();
        departmentDao = new DepartmentDaoImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String enrollmentId = request.getParameter("id");
        
        if (enrollmentId != null && !enrollmentId.isEmpty()) {
            Student student = null;
			try {
				student = studentDao.getStudentByEnrollmentId(enrollmentId);
			} catch (Exception e) {
				e.printStackTrace();
			}
            if (student == null) {
                response.sendRedirect(request.getContextPath() + "/principal/manage-students");
                return;
            }
            
            
            Department department = departmentDao.getDepartmentByName(student.getDepartmentName());
            List<ClassEntity> classes = classDao.getClassesByDepartmentId(department.getDepartmentId());
            
            request.setAttribute("student", student);
            request.setAttribute("classes", classes);
            RequestDispatcher dispatcher = request.getRequestDispatcher("/views/principal/edit_student.jsp");
            dispatcher.forward(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/principal/manage-students");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // Get student details from the form
            String academicYear = request.getParameter("academicYear").trim();
            String studentIdStr = request.getParameter("studentId");
            String rollNumber = request.getParameter("rollNumber").trim();
            String classIdStr = request.getParameter("classId");
            String status = request.getParameter("status").trim();
            String name = request.getParameter("name").trim();

            // Validate input
            if (studentIdStr == null || classIdStr == null || academicYear.isEmpty() || rollNumber.isEmpty() || status.isEmpty() || name.isEmpty()) {
                request.getSession().setAttribute("errorMessage", "All fields are required!");
                response.sendRedirect(request.getContextPath() + "/principal/manage-students");
                return;
            }

            int studentId = Integer.parseInt(studentIdStr);
            int classId = Integer.parseInt(classIdStr);

            // Retrieve student enrollment record
            StudentEnrollment studentEnrollment = studentEnrollmentDao.getById(String.valueOf(studentId));
            if (studentEnrollment == null) {
                request.getSession().setAttribute("errorMessage", "Student not found!");
                response.sendRedirect(request.getContextPath() + "/principal/manage-students");
                return;
            }
            
            if( studentEnrollmentDao.getStudentEnrollmentByClassIdRollNumberAndAcademicYear(classId, Integer.parseInt(rollNumber)  , academicYear)  != null) {
            	 request.getSession().setAttribute("errorMessage", "Roll number already exists !");
                 response.sendRedirect(request.getContextPath() + "/principal/manage-students");
                 return;
            }
            
            studentEnrollment.setAcademicYear(academicYear);
            studentEnrollment.setRollNumber(Integer.parseInt(rollNumber));
            studentEnrollment.setClassId(classId);
            studentEnrollment.setStatus(status);

            User user = userDao.getById(studentId);
            if (user == null) {
                request.getSession().setAttribute("errorMessage", "User not found!");
                response.sendRedirect(request.getContextPath() + "/principal/manage-students");
                return;
            }

            // First, update name if changed
            String oldName = user.getFullName();
            if (!user.getFullName().equals(name)) {
                user.setFullName(name);
                if (userDao.update(user) == null) {
                    user.setFullName(oldName);
                    request.getSession().setAttribute("errorMessage", "Error updating name, please try again.");
                    response.sendRedirect(request.getContextPath() + "/principal/edit-student?id=" + studentEnrollment.getEnrollmentId());
                    return;
                }
            }

            // Update student enrollment details
            if (studentEnrollmentDao.update(studentEnrollment) == null) {
                // Rollback name update if enrollment update fails
                user.setFullName(oldName);
                userDao.update(user);
                request.getSession().setAttribute("errorMessage", "Error updating student details, please try again.");
                response.sendRedirect(request.getContextPath() + "/principal/edit-student?id=" + studentEnrollment.getEnrollmentId());
                return;
            }

            request.getSession().setAttribute("successMessage", "Student details updated successfully!");
            response.sendRedirect(request.getContextPath() + "/principal/manage-students");

        } catch (Exception e) {
            e.printStackTrace();
            request.getSession().setAttribute("errorMessage", "An error occurred, please try again.");
            response.sendRedirect(request.getContextPath() + "/principal/manage-students");
        }
    }
}
