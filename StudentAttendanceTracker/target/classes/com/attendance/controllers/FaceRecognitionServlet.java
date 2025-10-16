package com.attendance.controllers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.json.JSONObject;

import com.attendance.dao.RecessPeriodDao;
import com.attendance.dao.StudentClassroomLogDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.RecessPeriodDaoImpl;
import com.attendance.dao.impl.StudentClassroomLogDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.StudentClassroomLog;
import com.attendance.models.StudentEnrollment;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/face-detect")
@SuppressWarnings("all")
public class FaceRecognitionServlet extends HttpServlet {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private UserDao userDao; // assuming you have this already set up
	private StudentClassroomLogDao studentClassroomLogDao;
	private RecessPeriodDao recessPeriodDao;
	private StudentEnrollmentDao studentEnrollmentDao;
	
	@Override
	public void init() throws ServletException {
		userDao	= new UserDaoImpl();
		studentClassroomLogDao = new StudentClassroomLogDaoImpl();
		recessPeriodDao = new RecessPeriodDaoImpl();
		studentEnrollmentDao = new StudentEnrollmentDaoImpl();
	}
	
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            // Read JSON from request body
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            JSONObject requestJson = new JSONObject(sb.toString());
            String studentId = requestJson.getString("studentId");
            String mode = requestJson.getString("mode");
            String capturedTimestamp = requestJson.getString("capturedTimestamp");
            String logType = (mode.equalsIgnoreCase("Exit")) ? "OUT" : "IN" ; 
            LocalDateTime capturedTime = LocalDateTime.parse(capturedTimestamp);
            boolean isValid = false;

            //Checking if todays last log has not same mode  
            StudentClassroomLog studentClassroomLog = studentClassroomLogDao.getTodaysLastLogOfStudent(Integer.parseInt(studentId));
            if(studentClassroomLog != null) {
            	LocalTime recess_end_time = recessPeriodDao.getRecessEndTimeForAcademicYear(AcademicUtil.getCurrentAcademicYear());
            	
            	//Both last log and captured time is before the recess
            	if(studentClassroomLog.getLogTime().toLocalDateTime().toLocalTime().isBefore(recess_end_time) &&
            			capturedTime.toLocalTime().isBefore(recess_end_time)) {
            		//Then check is the last log type same or not, if not then it's valid
            		if( ! studentClassroomLog.getLogType().equalsIgnoreCase(logType) ) {
            			isValid = true;
            		}
            	}else if(studentClassroomLog.getLogTime().toLocalDateTime().toLocalTime().isAfter(recess_end_time) &&
            			capturedTime.toLocalTime().isAfter(recess_end_time)) {
            		
            		if( ! studentClassroomLog.getLogType().equalsIgnoreCase(logType) ) {
            			isValid = true;
            		}
            	}
            	else if( studentClassroomLog.getLogTime().toLocalDateTime().toLocalTime().isBefore(recess_end_time) && 
            			capturedTime.toLocalTime().isAfter(recess_end_time) && 
            			logType.equalsIgnoreCase("IN")) {
            		isValid = true;
            	}
            	
            }
            else {
            	isValid = true;
            }
            
            String status =  null;
            String message = null;
            User student = userDao.getById( Integer.parseInt( studentId ) );// Make sure getById(String id) returns a User object
            
            if(isValid) {
            	
            	if(studentClassroomLog == null) {
            		StudentEnrollment studentEnrollment = studentEnrollmentDao.findByStudent( Integer.parseInt(studentId) );
            		if(studentEnrollment == null) {
            			status = "error";
            			message = "Student Enrollment not found for student " + student.getUserId() + " : " + student.getFullName() ;
            		}
            		else {
            			studentClassroomLog = new StudentClassroomLog();
            			studentClassroomLog.setLogTime( Timestamp.valueOf(capturedTime) );
            			studentClassroomLog.setLogType(logType);
            			studentClassroomLog.setStudentId( studentEnrollment.getStudentId() );
            			studentClassroomLog.setClassId( studentEnrollment.getClassId() );
            			studentClassroomLog.setAcademicYear(AcademicUtil.getCurrentAcademicYear());
            			studentClassroomLog.setCreatedAt( Timestamp.valueOf( LocalDateTime.now() ) );
            			
            			if ( studentClassroomLogDao.insertLog(studentClassroomLog) ) {
            				status = "success";
            				message = mode + " is marked for student " + student.getFullName() + " at " + capturedTimestamp;
            			}else {
            				status = "error";
            				message = "Unable to save " + mode + " time for student :" + student.getFullName();
            			}
            		}
            	}
            	else {
            		studentClassroomLog.setLogTime( Timestamp.valueOf(capturedTime) );
        			studentClassroomLog.setLogType(logType);
        			
        			if ( studentClassroomLogDao.insertLog(studentClassroomLog) ) {
        				status = "success";
        				message = mode + " is marked for student " + student.getFullName() + " at " + capturedTimestamp;
        			}else {
        				status = "error";
        				message = "Unable to save " + mode + " time for student :" + student.getFullName();
        			}
            	}
            	
            }
            else {
            	status = "error";
            	message = "Invalid student Log for " + student.getFullName();
            }
            
            // Fetch student details
            
            if(! isValid) {
            	studentClassroomLog = studentClassroomLogDao.getLastLogOfStudent(student.getUserId());
            	
            	if(studentClassroomLog != null && student != null) {
            		message = student.getFullName()  + "'s "+ mode +" time is already marked at " + studentClassroomLog.getLogTime().toString();
            		status = "warning";
            		
            		JSONObject jsonResponse = new JSONObject();
                    jsonResponse.put("status", status);
                    jsonResponse.put("studentName", student.getFullName());
                    jsonResponse.put("message", message);

                    out.print(jsonResponse.toString());
                    out.flush();
                    return;
            		
            	}
            }

            if (student != null) {
                JSONObject jsonResponse = new JSONObject();
                jsonResponse.put("status", status);
                jsonResponse.put("studentName", student.getFullName());
                //jsonResponse.put("message", mode + " is marked for student " + student.getFullName() + " at " + capturedTimestamp);
                jsonResponse.put("message", message);

                out.print(jsonResponse.toString());
            } else {
                JSONObject jsonResponse = new JSONObject();
                jsonResponse.put("status", "error");
                jsonResponse.put("message", "Student not found.");
                out.print(jsonResponse.toString());
            }

        } catch (Exception e) {
            JSONObject jsonResponse = new JSONObject();
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Exception: " + e.getMessage());
            out.print(jsonResponse.toString());
            e.printStackTrace();
        }

        out.flush();
    }
}
