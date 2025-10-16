package com.attendance.controllers.admin;
import java.io.IOException;

import com.attendance.dao.RecessPeriodDao;
import com.attendance.dao.impl.RecessPeriodDaoImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/delete-recess")
public class DeleteRecessServlet extends HttpServlet {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private RecessPeriodDao recessDao = new RecessPeriodDaoImpl();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("recess_id"));
        try {
            recessDao.deleteRecessPeriod(id);
            response.sendRedirect(request.getContextPath() + "/admin/recess");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("exception", e);
            request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
        }
    }
}
