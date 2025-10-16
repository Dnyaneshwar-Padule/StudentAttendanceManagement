package com.attendance.controllers;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import com.attendance.adapters.LocalDateTimeAdapter;
import com.attendance.constants.Role;
import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.models.ClassEntity;
import com.attendance.models.Department;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/get-classes")
public class GetClassesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ClassDao classDao;
    private DepartmentDao departmemtDao;
    private Gson gson;
    @Override
    public void init() throws ServletException {
        classDao = new ClassDaoImpl(); // Initialize DAO
        departmemtDao = new DepartmentDaoImpl();
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
    	
    	User currentUser = SessionUtil.getUser(request);
    	if(currentUser == null || currentUser.getRole().equals(Role.STUDENT)) {
    		response.sendRedirect("/logout");
    		return;
    	}

    	response.setContentType("application/json");
    	response.setCharacterEncoding("UTF-8");
    	List<ClassEntity> classes = null;
    	
    	if(currentUser.getRole().equals(Role.PRINCIPAL)) {
    		classes = classDao.getAllClasses(); // Fetch all classes    		
    	}
    	else if (currentUser.getRole().equals(Role.HOD)) {
    		Department department = departmemtDao.getDepartmentsByHodId(currentUser.getUserId());
    		classes = classDao.getClassesByDepartment(department.getDepartmentId());
    	}
    	else if(currentUser.getRole().equalsIgnoreCase(Role.TEACHER)) {
    		classes = classDao.getClassesByClassTeacherId(currentUser.getUserId());
    	}
        
        String json = gson.toJson(classes);
        response.setContentType("application/json");
        response.getWriter().write(json);
    }
}
