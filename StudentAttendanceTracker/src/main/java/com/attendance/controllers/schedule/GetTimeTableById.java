package com.attendance.controllers.schedule;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.attendance.adapters.LocalDateTimeAdapter;
import com.attendance.adapters.LocalTimeAdapter;
import com.attendance.dao.TimetableDao;
import com.attendance.dao.impl.TimetableDaoImpl;
import com.attendance.models.Timetable;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class GetTimeTableById
 */
@WebServlet("/get-timetable-by-id")
public class GetTimeTableById extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private TimetableDao timetableDao;
	
	@Override
	public void init() throws ServletException {
		timetableDao = new TimetableDaoImpl();
	}

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    int timetableId = Integer.parseInt(request.getParameter("timetableId"));
	    Timetable timetable = timetableDao.getById(timetableId);

	    if (timetable != null) {
	        response.setContentType("application/json");
	        PrintWriter out = response.getWriter();

	        Gson gson = new GsonBuilder()
	                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
	                .registerTypeAdapter(LocalTime.class, new LocalTimeAdapter())
	                .create();

	        out.print(gson.toJson(timetable));
	        out.flush();
	    } else {
	        response.sendError(HttpServletResponse.SC_NOT_FOUND);
	    }
	}


}
