package com.attendance.controllers.admin;
import java.io.IOException;
import java.time.LocalTime;
import java.util.List;

import com.attendance.constants.Role;
import com.attendance.dao.RecessPeriodDao;
import com.attendance.dao.impl.RecessPeriodDaoImpl;
import com.attendance.models.RecessPeriod;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/recess")
public class RecessServlet extends HttpServlet {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private RecessPeriodDao recessDao = new RecessPeriodDaoImpl();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
       
    	User user = SessionUtil.getUser(request);
    	if(user == null || ! user.getRole().equals(Role.ADMIN)) {
    		response.sendRedirect(request.getContextPath() + "/logout");
    		return;
    	}
    	
    	String year = AcademicUtil.getCurrentAcademicYear();
        try {
            List<RecessPeriod> breaks = recessDao.getRecessPeriodsByYear(year);
            request.setAttribute("recessList", breaks);
            request.getRequestDispatcher("/views/admin/recess_setup.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("exception", e);
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
       
    	User user = SessionUtil.getUser(request);
    	if(user == null || ! user.getRole().equals(Role.ADMIN)) {
    		request.getRequestDispatcher(request.getContextPath() + "/logout");
    		return;
    	}
    	
    	String start = request.getParameter("start_time");
        String end = request.getParameter("end_time");
        String year = AcademicUtil.getCurrentAcademicYear();
        
        RecessPeriod p = new RecessPeriod();
        p.setStartTime(LocalTime.parse(start));
        p.setEndTime(LocalTime.parse(end));
        p.setAcademicYear(year);

        if(p.getEndTime().isBefore(p.getStartTime())) {
        	response.sendRedirect(request.getContextPath() + "/admin/recess");
        	return;
        }
        
        try {
            recessDao.addRecessPeriod(p);
            doGet(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("exception", e);
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
        }
    }
}
