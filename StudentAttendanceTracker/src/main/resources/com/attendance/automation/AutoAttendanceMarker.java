package com.attendance.automation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.attendance.dao.AttendanceDao;
import com.attendance.dao.ClassDao;
import com.attendance.dao.LeaveApplicationDao;
import com.attendance.dao.StudentClassroomLogDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.TimetableDao;
import com.attendance.dao.impl.AttendanceDaoImpl;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.LeaveApplicationDaoImpl;
import com.attendance.dao.impl.StudentClassroomLogDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.TimetableDaoImpl;
import com.attendance.models.Attendance;
import com.attendance.models.ClassEntity;
import com.attendance.models.StudentEnrollment;
import com.attendance.models.Timetable;
import com.attendance.utils.AcademicUtil;

public class AutoAttendanceMarker {

    private final TimetableDao timetableDao = new TimetableDaoImpl();
    private final StudentEnrollmentDao studentEnrollmentDao = new StudentEnrollmentDaoImpl();
    private final AttendanceDao attendanceDao = new AttendanceDaoImpl();
    private final LeaveApplicationDao leaveApplicationDao = new LeaveApplicationDaoImpl();
    private final StudentClassroomLogDao studentClassroomLogDao = new StudentClassroomLogDaoImpl();
    private final ClassDao classDao = new ClassDaoImpl();

    public void run() {
        try {
            String currentAcademicYear = AcademicUtil.getCurrentAcademicYear();
            LocalDate today = LocalDate.now();
            LocalTime now = LocalTime.now();

            System.out.println(now.toString());
            
            List<StudentEnrollment> studentEnrollments = studentEnrollmentDao
                    .findActiveStudentsEnrollmentsByAcademicYear(currentAcademicYear);

            for (StudentEnrollment enrollment : studentEnrollments) {
            	
                try { 
                    int studentId = enrollment.getStudentId();
                    int classId = enrollment.getClassId();

                    List<Timetable> lectures = timetableDao
                            .getTimetablesBeforeNowForClass(classId, currentAcademicYear, now);
                    
                    for (Timetable lecture : lectures) {
                    	
                        try {
                            String subjectCode = lecture.getSubjectCode();

                            // Skip if already marked
                            boolean isMarked = attendanceDao.attendanceExists(studentId, subjectCode, today);
                            if (isMarked) continue;

                            // Leave check
                            boolean isOnLeave = leaveApplicationDao.hasActiveLeave(studentId, today);
                            String status;

                            if (isOnLeave) {
                                status = "On Leave";
                            } else {
                                boolean wasPresent = studentClassroomLogDao.wasStudentPresent(
                                        studentId, today, lecture.getStartTime(), lecture.getEndTime());
                                status = wasPresent ? "Present" : "Absent";
                                                                
                            }
                            
                            ClassEntity classEntity = classDao.getClassById(classId);
                            int departmentId = classEntity.getDepartmentId();
                            String semester = String.valueOf(AcademicUtil.getCurrentSemesterByClass(classEntity));

                            // Save attendance
                            Attendance attendance = new Attendance();
                            attendance.setStudentId(studentId);
                            attendance.setSubjectCode(subjectCode);
                            attendance.setDepartmentId(departmentId);
                            attendance.setAttendanceDate(today);
                            attendance.setStatus(status);
                            attendance.setSemester(semester);
                            attendance.setAcademicYear(currentAcademicYear);
                            attendance.setMarkedBy("SystemScheduler");
                            attendance.setRemarks("Marked by scheduled automation");

                            attendanceDao.save(attendance);

                        } catch (Exception lectureEx) {
                            System.err.println("Error processing lecture for student ID " + enrollment.getStudentId() + ": " + lectureEx.getMessage());
                            lectureEx.printStackTrace();
                        }
                    }
                } catch (Exception studentEx) {
                    System.err.println("Error processing student enrollment: " + studentEx.getMessage());
                    studentEx.printStackTrace();
                }
            }

            System.out.println("Auto attendance marking completed at " + LocalTime.now());

        } catch (Exception ex) {
            System.err.println("Error during attendance scheduler run: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
