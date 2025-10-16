package com.attendance.controllers.schedule;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.util.List;

import com.attendance.dao.BatchDao;
import com.attendance.dao.ClassDao;
import com.attendance.dao.RecessPeriodDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.TimetableDao;
import com.attendance.dao.impl.BatchDaoImpl;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.RecessPeriodDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.dao.impl.TimetableDaoImpl;
import com.attendance.models.ClassEntity;
import com.attendance.models.StudentBatch;
import com.attendance.models.Subject;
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

@WebServlet("/classSchedular")
public class ClassSchedularServlet extends HttpServlet {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private BatchDao batchDao;
	private ClassDao classDao;
	private TimetableDao timetableDao;
	private SubjectDao subjectDao;
	private TeacherAssignmentDao teacherAssignmentDao;
	private RecessPeriodDao recessPeriodDao;

	@Override
	public void init() throws ServletException {
		batchDao = new BatchDaoImpl();
		classDao = new ClassDaoImpl();
		timetableDao = new TimetableDaoImpl();
		subjectDao = new SubjectDaoImpl();
		teacherAssignmentDao = new TeacherAssignmentDaoImpl();
		recessPeriodDao = new RecessPeriodDaoImpl();
	}

	// GET -> Return batches (all or by classId)
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		User teacher = SessionUtil.getUser(request);
		if (teacher == null) {
    		response.sendRedirect(request.getContextPath() + "/logout");
			return;
		}

		request.getRequestDispatcher("/views/teacher/class_scheduler.jsp").forward(request, response);

	}

	/*
	 * We also need to give Subject names (the subjects which are only in that
	 * class) teacher (name/id) only the teachers which teach for that class
	 */

	// POST -> Add or Update batch
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		User teacher = SessionUtil.getUser(request);
		if (teacher == null) {
    		response.sendRedirect(request.getContextPath() + "/logout");
			return;
		}

		String action = request.getParameter("action");

		if (action == null || action.isEmpty()) {
			request.setAttribute("exception", new Exception("Invalid Operation."));
			request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
			return;
		}

		try {
			switch (action) {
			case "add-batch":
			case "update-batch":
				handleBatchOperation(request, response, action);
				break;

			case "delete-batch":
				handleBatchDelete(request, response);
				break;

			case "add-timetable":
			case "update-timetable":
				handleTimetableOperation(request, response, action);
				break;

			case "delete-timetable":
				handleTimetableDelete(request, response);
				break;

			case "get-subjects":
				handleGetSubjects(request, response);
				break;

			default:
				response.sendError(400, "Invalid action");
			}
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("exception", e);
			request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
		}
	}

	private void handleGetSubjects(HttpServletRequest request, HttpServletResponse response) throws IOException {
		int classId = classDao.getClassesByClassTeacherId(SessionUtil.getUser(request).getUserId()).get(0).getId();
		ClassEntity classEntity = classDao.getClassById(classId);
		String currentSemester = String.valueOf(AcademicUtil.getCurrentSemesterByClass(classEntity));
		List<Subject> subjects = subjectDao.getSubjectsByClassIdAndSemester(classId, currentSemester);

		response.setContentType("application/json");
		PrintWriter out = response.getWriter();

		StringBuilder json = new StringBuilder();
		json.append("[");

		for (int i = 0; i < subjects.size(); i++) {
			Subject s = subjects.get(i);
			json.append("{").append("\"subjectCode\":\"").append(s.getSubjectCode()).append("\",")
					.append("\"subjectName\":\"").append(s.getSubjectName()).append("\"").append("}");

			if (i != subjects.size() - 1) {
				json.append(",");
			}
		}
		json.append("]");

		out.print(json.toString());
		out.flush();

	}

	private void handleBatchOperation(HttpServletRequest request, HttpServletResponse response, String action)
			throws Exception {
		String batchName = request.getParameter("batch_name");
		String fromRollParam = request.getParameter("from_roll");
		String toRollParam = request.getParameter("to_roll");
		String batchIdParam = null;

		if (action.equals("update-batch")) {
			batchIdParam = request.getParameter("batch_id");
		}

		if (batchName == null || fromRollParam == null || toRollParam == null) {
			request.setAttribute("exception", new Exception("Invalid parametres."));
			request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
			return;
		}

		try {
			int fromRoll = Integer.parseInt(fromRollParam);
			int toRoll = Integer.parseInt(toRollParam);

			// System does not allow to assign one teacher to multiple classes
			int classId = classDao.getClassesByClassTeacherId(SessionUtil.getUser(request).getUserId()).get(0).getId();

			StudentBatch batch = new StudentBatch();
			batch.setAcademicYear(AcademicUtil.getCurrentAcademicYear());
			batch.setBatchName(batchName);
			batch.setFromRoll(fromRoll);
			batch.setToRoll(toRoll);
			batch.setClassId(classId);

			boolean success;
			if ("update-batch".equals(action) && batchIdParam != null && !batchIdParam.isEmpty()) {
				int batchId = Integer.parseInt(batchIdParam);
				batch.setBatchId(batchId);
				success = batchDao.updateBatch(batch);
			} else {
				success = batchDao.addBatch(batch);
			}

			if (success) {
				response.getWriter().write("success");
			} else {
				response.getWriter().write("error");
			}

		} catch (Exception e) {
			request.setAttribute("exception", e);
			request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
			return;
		}
	}

	private void handleBatchDelete(HttpServletRequest request, HttpServletResponse response) throws Exception {
		try {

			String batchIdParam = request.getParameter("batch_id");

			if (batchIdParam != null && !batchIdParam.isEmpty()) {
				int batchId = Integer.parseInt(batchIdParam);
				boolean deleted = batchDao.deleteBatch(batchId);

				if (deleted) {
					response.getWriter().write("success");
				} else {
					response.getWriter().write("failed");
				}
			} else {
				response.sendError(400, "Missing batch_id");
			}
		} catch (Exception e) {
			request.setAttribute("exception", e);
			request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
			return;
		}
	}

	private void handleTimetableOperation(HttpServletRequest request, HttpServletResponse response, String action)
			throws ServletException, IOException {
		try {

			String dayOfWeek = request.getParameter("day_of_week");
			String startTime = request.getParameter("start_time");
			String endTime = request.getParameter("end_time");
			String subjectCode = request.getParameter("subject_code");
			String room = request.getParameter("room");
			String batchName = request.getParameter("batch_name");
			String timetableIdStr = null;


			int classId = classDao.getClassesByClassTeacherId(SessionUtil.getUser(request).getUserId()).get(0).getId();
			int timetableId = 0;

			
			if (action.equals("update-timetable")) {
				timetableIdStr = request.getParameter("time_table_id");

				if (timetableIdStr == null || timetableIdStr.isEmpty()) {
					request.setAttribute("exception", new Exception("Timetable not found !"));
					request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
					return;
				}

				timetableId = Integer.parseInt(timetableIdStr);
			}

			
			try {

				if (action.equals("update-timetable")) {
					Timetable t = timetableDao.getById(timetableId);

					if (!t.getStartTime().toString().equals(startTime) && !t.getEndTime().toString().equals(endTime)) {
						if (!timetableDao.isTimeSlotAvailable(classId, dayOfWeek, LocalTime.parse(startTime),
								LocalTime.parse(endTime), AcademicUtil.getCurrentAcademicYear(), batchName)) {
							response.getWriter().write("error");
							return;
						}
						
						if(recessPeriodDao.isComingInRecessTime(t)) {
							response.getWriter().write("error");
							return;							
						}
					}

				} else {
					if (!timetableDao.isTimeSlotAvailable(classId, dayOfWeek, LocalTime.parse(startTime),
							LocalTime.parse(endTime), AcademicUtil.getCurrentAcademicYear(), batchName)) {
						response.getWriter().write("error");
						return;
					}

				}
			} catch (Exception e) {
				request.setAttribute("exception", e);
				request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
				return;
			}

			if( ! action.equalsIgnoreCase("update-timetable")) {
				try {
					TeacherAssignment teacherAssignment = teacherAssignmentDao.findBySubject(subjectCode);
					if (teacherAssignment != null) {
						if (!timetableDao.isTeacherAvailable(subjectCode, classId, LocalTime.parse(startTime),
								LocalTime.parse(endTime), dayOfWeek, AcademicUtil.getCurrentAcademicYear())) {
							response.getWriter().write("error");
							return;
						}
					}

				} catch (Exception e) {
					request.setAttribute("exception", e);
					request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
					return;
				}
			}

			Timetable timetable = new Timetable();
			timetable.setAcademicYear(AcademicUtil.getCurrentAcademicYear());
			timetable.setBatchName(batchName);
			timetable.setClassId(classId);
			timetable.setRoom(room);
			timetable.setDayOfWeek(dayOfWeek);
			timetable.setEndTime(LocalTime.parse(endTime));
			timetable.setStartTime(LocalTime.parse(startTime));
			timetable.setSubjectCode(subjectCode);

			if (timetable.getStartTime() == timetable.getEndTime()) {
				response.getWriter().write("error");
				return;
			} else if (timetable.getStartTime().isAfter(timetable.getEndTime())) {
				response.getWriter().write("error");
				return;
			}

			if (action.equals("update-timetable")) {
				timetable.setTimetableId(timetableId);

				if (timetableDao.updateTimetableEntry(timetable)) {
					response.getWriter().write("success");
				} else {
					response.getWriter().write("error");
				}

			} else if (action.equals("add-timetable")) {
				
				
				if(recessPeriodDao.isComingInRecessTime(timetable)) {
					response.getWriter().write("error");
					return;
				}
				
				if (timetableDao.addTimetableEntry(timetable)) {
					response.getWriter().write("success");
				} else {
					response.getWriter().write("error");
				}

			}

		} catch (Exception e) {
			request.setAttribute("exception", e);
			request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
			return;
		}
	}

	private void handleTimetableDelete(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		try {

			String timetableIdStr = request.getParameter("time_table_id");

			if (timetableIdStr == null || timetableIdStr.isEmpty()) {
				request.setAttribute("exception", new Exception("Timetable not found."));
				request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
				return;
			}

			int timetableId = Integer.parseInt(timetableIdStr);
			if (timetableId < 1) {
				request.setAttribute("exception", new Exception("Timetable not found."));
				request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
				return;
			}

			if (timetableDao.deleteTimetableEntry(timetableId)) {
				response.getWriter().write("success");
			} else {
				response.getWriter().write("error");
			}

		} catch (Exception e) {
			request.setAttribute("exception", e);
			request.getRequestDispatcher("/views/error/error.jsp").forward(request, response);
			return;
		}
	}

}
