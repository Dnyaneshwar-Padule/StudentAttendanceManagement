package com.attendance.controllers.schedule;

import java.io.IOException;
import java.io.PrintWriter;

import com.attendance.dao.BatchDao;
import com.attendance.dao.impl.BatchDaoImpl;
import com.attendance.models.StudentBatch;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class GetBatchById
 */
@WebServlet("/get-batch-by-id")
public class GetBatchById extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    int batchId = Integer.parseInt(request.getParameter("batchId"));
	    BatchDao batchDao = new BatchDaoImpl();
	    StudentBatch batch = batchDao.findById(batchId); // Add this method in your DAO

	    response.setContentType("application/json");
	    PrintWriter out = response.getWriter();
	    if (batch != null) {
	        out.print(new Gson().toJson(batch)); // Use Gson library to convert to JSON
	    } else {
	        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
	        out.print("{\"error\":\"Batch not found\"}");
	    }
	}

}
