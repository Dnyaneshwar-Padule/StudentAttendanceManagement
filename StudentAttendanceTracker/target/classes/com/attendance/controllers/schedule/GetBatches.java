package com.attendance.controllers.schedule;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import com.attendance.dao.BatchDao;
import com.attendance.dao.ClassDao;
import com.attendance.dao.impl.BatchDaoImpl;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.models.StudentBatch;
import com.attendance.models.User;
import com.attendance.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class GetBatches
 */
@WebServlet("/get-batches")
public class GetBatches extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private BatchDao batchDao;
	private ClassDao classDao;

	@Override
	public void init() throws ServletException {
		batchDao = new BatchDaoImpl();
		classDao = new ClassDaoImpl();
	}

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
	 *      response)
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
	            out.println("<tr><td colspan='4'>Class ID not found</td></tr>");
	            return;
	        }

	        List<StudentBatch> batches;
	        try {
	            batches = batchDao.getBatchesByClassId(classId);
	        } catch (Exception e) {
	            out.println("<tr><td colspan='4'>Error fetching batches: " + e.getMessage() + "</td></tr>");
	            return;
	        }

	        if (batches.isEmpty()) {
	            out.println("<tr><td colspan='4'>No batches found.</td></tr>");
	        } else {
	            for (StudentBatch batch : batches) {
	                out.println("<tr>");
	                out.println("<td>" + batch.getBatchName() + "</td>");
	                out.println("<td>" + batch.getFromRoll() + "</td>");
	                out.println("<td>" + batch.getToRoll() + "</td>");

	                // Edit & Delete buttons
	                out.println("<td>");
	                out.println("<button class='btn btn-sm btn-primary edit-batch me-2' data-id='" + batch.getBatchId() + "'><i class='fas fa-edit'></i></button>");
	                out.println("<button class='btn btn-sm btn-danger delete-batch' data-id='" + batch.getBatchId() + "'><i class='fas fa-trash'></i></button>");
	                out.println("</td>");

	                out.println("</tr>");
	            }
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	        out.println("<tr><td colspan='4'>Server error: " + e.getMessage() + "</td></tr>");
	    }
	}



}
