package com.attendance.controllers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.attendance.constants.Role;
import com.attendance.constants.Status;
import com.attendance.dao.ClassDao;
import com.attendance.dao.DepartmentDao;
import com.attendance.dao.EnrollmentRequestDao;
import com.attendance.dao.NotificationDao;
import com.attendance.dao.StudentEnrollmentDao;
import com.attendance.dao.SubjectDao;
import com.attendance.dao.TeacherAssignmentDao;
import com.attendance.dao.UserDao;
import com.attendance.dao.impl.ClassDaoImpl;
import com.attendance.dao.impl.DepartmentDaoImpl;
import com.attendance.dao.impl.EnrollmentRequestDaoImpl;
import com.attendance.dao.impl.NotificationDaoImpl;
import com.attendance.dao.impl.StudentEnrollmentDaoImpl;
import com.attendance.dao.impl.SubjectDaoImpl;
import com.attendance.dao.impl.TeacherAssignmentDaoImpl;
import com.attendance.dao.impl.UserDaoImpl;
import com.attendance.models.ClassEntity;
import com.attendance.models.Department;
import com.attendance.models.EnrollmentRequest;
import com.attendance.models.Notification;
import com.attendance.models.StudentEnrollment;
import com.attendance.models.TeacherAssignment;
import com.attendance.models.User;
import com.attendance.utils.AcademicUtil;
import com.attendance.utils.DatabaseConnection;
import com.attendance.utils.FaceAPIClient;
import com.attendance.utils.FaceAPIResponse;
import com.attendance.utils.MessageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

/**
 * Servlet for handling user registration
 */
@MultipartConfig(
	    fileSizeThreshold = 1024 * 1024, // 1 MB
	    maxFileSize = 1024 * 1024 * 5,   // 5 MB
	    maxRequestSize = 1024 * 1024 * 10 // 10 MB
	)

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    private UserDao userDao = new UserDaoImpl();
    private DepartmentDao departmentDao = new DepartmentDaoImpl();
    private ClassDao classDao = new ClassDaoImpl();
    private SubjectDao subjectDao = new SubjectDaoImpl();
    private EnrollmentRequestDao enrollDao = new EnrollmentRequestDaoImpl();
    private TeacherAssignmentDao teacherAssignmentDao = new TeacherAssignmentDaoImpl();
    private StudentEnrollmentDao studentEnrollmentDao = new StudentEnrollmentDaoImpl();
    private NotificationDao notificationDao = new NotificationDaoImpl();
    
    private FaceAPIResponse faceAPIResponse;  
    private File tempImageFile; 
    
    
    /**
     * Handles the HTTP GET request - displays the registration form
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            // Load all departments for the registration form
            List<Department> departments = departmentDao.getAllDepartments();
            request.setAttribute("departments", departments);
            
            List<ClassEntity> classes = classDao.getAllClasses();
            request.setAttribute("classes", classes);
  
            List<User> principal = userDao.getByRole(Role.PRINCIPAL);
            if(principal == null || principal.size() < 1) {
            	request.setAttribute("isPrincipalExists", false);
            }
            else {
            	request.setAttribute("isPrincipalExists", true);            	
            }
            
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        } catch (SQLException e) {
            System.out.println("Error loading departments : " + e.getMessage());
            request.setAttribute("error", "Error loading departments: " + e.getMessage());
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }
    
    /**
     * Handles the HTTP POST request - processes the registration form submission
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String classIdStr = request.getParameter("classId");
     
        String name = request.getParameter("fullName");
        String phoneNo = request.getParameter("phone");
        String email = request.getParameter("mail");
        String address = request.getParameter("address");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String role = request.getParameter("role");
        String departmentIdStr = request.getParameter("departmentId");
        
        if(name == null)
        	System.out.println("Name null...");
        if(email == null)
        	System.out.println("Email null...");
        if(password == null)
        	System.out.println("Password null...");
        if(role == null)
        	System.out.println("Role null...");
        
        // Basic validation
        if (name == null || name.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            role == null || role.trim().isEmpty()) {
            
            request.setAttribute("error", "All fields marked with * are required");
            loadDepartments(request, response);
            return;
        }
        
        // Password confirmation
        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "Passwords do not match");
            loadDepartments(request, response);
            return;
        }
        
        // Email format validation (basic check)
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            request.setAttribute("error", "Invalid email format !");
            loadDepartments(request, response);
            return;
        }
        
        //Phone number validation
        if(! phoneNo.matches("^(?:\\+91[\\-\\s]?|0)?[6-9]\\d{9}$") ) {
        	request.setAttribute("error", "Invalid phone number !");
        	 loadDepartments(request, response);
             return;
        }
        
        try {
            // Check if email already exists
            User existingUser = userDao.findByEmail(email);
            if (existingUser != null) {
                request.setAttribute("error", "Email-ID is already in use !");
                loadDepartments(request, response);
                return;
            }
            
            //Check if phone already exists
            existingUser = userDao.findByPhoneNo(phoneNo);
            if(existingUser != null) {
            	request.setAttribute("error", "Phone no. is already in use !");
            	   loadDepartments(request, response);
                   return;
            }
            
            // Parse department ID if provided
            int departmentId = 0;
            if (departmentIdStr != null && !departmentIdStr.isEmpty()) {
                try {
                    departmentId = Integer.parseInt(departmentIdStr);
                } catch (NumberFormatException e) {
                    // Invalid department ID
                    request.setAttribute("error", "Invalid department selected");
                    loadDepartments(request, response);
                    return;
                }
            }
            
            // Create user object
            User user = new User();
            user.setFullName(name);
            user.setPhone(phoneNo);
            user.setEmail(email);
            user.setPassword(password);
            user.setRole(role);
            
            if(! address.isEmpty() || address != null );
            	user.setAddress(address);
            
            	if (departmentId > 0) {
                user.setDepartmentId(departmentId);
            }
         
            //Before Registration verify emailID......
            //For every role	
            	
            //If role is Principal
            //Then Directly Create his Account/ without enrollment request
            if(role.equalsIgnoreCase(Role.PRINCIPAL)) {
            	 // Register the user
                User registeredUser = userDao.registerUser(user);
                
                
                if (registeredUser != null && registeredUser.getUserId() > 0) {
                    // Registration successful 
                	//request.setAttribute("success", name + ", your enrollment request has been submitted. Please wait for confirmation from the administration.");
                	request.setAttribute("successForPrincipal", name + ", your registration is successful.");
                    request.getRequestDispatcher("/register.jsp").forward(request, response);
                } else {
                    // Registration failed
                    request.setAttribute("error", "Registration failed. Please try again.");
                    loadDepartments(request, response);
                }
            }
            else if (role.equalsIgnoreCase(Role.HOD) || role.equalsIgnoreCase(Role.TEACHER)) {
            	String[] subjectSelect = request.getParameterValues("subjectSelect[]"); 
                // Retrieve the current academic year once.
                String academicYear = AcademicUtil.getCurrentAcademicYear();
                
                // Map to store subjectCode -> classId to avoid duplicate queries.
                Map<String, Integer> subjectToClassMap = new HashMap<>();
                
                // Validate each selected subject.
                for (String subjectCode : subjectSelect) {
                    // Retrieve the classId for this subject and department.
                    Integer clsId = classDao.getClassIdBySubjectAndDepartment(subjectCode, departmentIdStr);
                    if (clsId == null) {
                        // Error: No class found for this subject in the selected department.
                        request.setAttribute("error", "No class found for subject " + subjectCode + " in the selected department.");
                        loadDepartments(request, response);
                        return; // Exit further processing.
                    }
                    subjectToClassMap.put(subjectCode, clsId);
                    
                    // Check if an assignment already exists for this teacher for the subject.
                    List<TeacherAssignment> existingAssignments = teacherAssignmentDao.findByClassAndSubjectAndAcademicYear(
                            clsId,
                            subjectCode,
                            academicYear);
                    
                    if (existingAssignments != null && !existingAssignments.isEmpty()) {
                        // Teacher is already assigned to this subject for this class and academic year.
                        request.setAttribute("error", "Registration failed. Teacher is already assigned to subject " + subjectCode + ".");
                        loadDepartments(request, response);
                        return; // Exit further processing.
                    }
                }
                
                // If role is HOD, ensure there is no existing HOD for the department.
                if (role.equalsIgnoreCase(Role.HOD)) {
                    try {
                        if (departmentDao.getHODIdByDepartment(departmentId) > 0) { // Assuming 0 means no HOD assigned.
                            Department dept = departmentDao.getDepartmentById(departmentId);
                            request.setAttribute("error", "Registration failed. HOD is already assigned to department '" + dept.getDepartmentName() + "'.");
                            loadDepartments(request, response);
                            return; // Exit further processing.
                        }
                    } catch (Exception e) {
                        request.setAttribute("error", "Registration failed. Please try again.");
                        loadDepartments(request, response);
                        return;
                    }
                }
                
                // Register the teacher/HOD in the Users table.
                User registeredUser = userDao.registerUser(user);
                if (registeredUser == null) {
                    request.setAttribute("error", "Registration failed. Please try again.");
                    loadDepartments(request, response);
                    return;
                }
                
                // Create enrollment requests for each selected subject.
                for (String subjectCode : subjectSelect) {
                	
                	String subject = subjectDao.getSubjectByCode(subjectCode).getName();
                	
                    EnrollmentRequest enrollmentRequest = new EnrollmentRequest();
                    enrollmentRequest.setAcademicYear(academicYear);
                    enrollmentRequest.setRequestStatus(Status.PENDING); // Status pending until verified.
                    enrollmentRequest.setUserId(registeredUser.getUserId());
                    enrollmentRequest.setRequestedAt(LocalDateTime.now());
                    
                    // Use the pre-fetched class ID.
                    Integer clsId = subjectToClassMap.get(subjectCode);
                    enrollmentRequest.setClassId(clsId);
                    
                    TeacherAssignment teacherAssignment = new TeacherAssignment();
                    teacherAssignment.setAcademicYear(AcademicUtil.getCurrentAcademicYear());
                    teacherAssignment.setClassId(clsId);
                    teacherAssignment.setTeacherId(registeredUser.getUserId());
                    teacherAssignment.setSubjectCode(subjectCode);
                    teacherAssignment.setStatus(Status.INACTIVE);
                    teacherAssignment.setCreatedAt(LocalDateTime.now());
                    
                    
                    int requestId = enrollDao.createEnrollmentRequest(enrollmentRequest);
                    if (requestId < 1) {
                        // If enrollment request fails, delete the user record to roll back.
                        userDao.delete(registeredUser.getUserId());
                        request.setAttribute("error", "Registration failed for subject " + subjectCode + ". Please try again.");
                        loadDepartments(request, response);
                        return;
                    }
                    
                    TeacherAssignment teacherAssignmentId = teacherAssignmentDao.save(teacherAssignment);
                    if(teacherAssignmentId == null) {
                    	 userDao.delete(registeredUser.getUserId());
                    	 enrollDao.deleteEnrollmentRequest(requestId);
                    	 request.setAttribute("error", "Registration failed for subject " + subjectCode + ". Please try again.");
                         loadDepartments(request, response);
                         return;
                    }

                    Notification notification = new Notification();
                    User admin = userDao.getByRole(Role.ADMIN).get(0);
                    Department department = departmentDao.getDepartmentById(departmentId);
                    
                    //Notify Authorities 
                    notification.setSenderId(admin.getUserId());
                    notification.setRole(Role.ADMIN);
                    notification.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
                    notification.setTitle("Enrollment Request");
                    
                    if( role.equalsIgnoreCase(Role.TEACHER) ) {
                    	
                    	notification.setDepartmentId(departmentId);
                    	notification.setTargetRole(Role.HOD);
                    	notification.setMessage( MessageUtil.getHODNotificationMessage(role, registeredUser.getFullName() , department.getDepartmentName(),  academicYear, subjectCode, subject) );
                    	
                    	//Notify HOD 
                    	try {
                    		notificationDao.createEnrollmentRequestNotification(notification);
                    	}catch(Exception e) {
                    		e.printStackTrace();
                    	}
                    }
                    
                    //Send Notification to Principal
                    notification.setTargetRole(Role.PRINCIPAL);
                    notification.setMessage( MessageUtil.composePrincipalMessage(registeredUser.getFullName(), role, department.getDepartmentName(), subjectCode, subject)  );
                    notification.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));

                    try {
                    	notificationDao.createEnrollmentRequestNotification(notification);
                    }catch(Exception e) {
                    	e.printStackTrace();
                    }
                    
                }
                
                // Registration successful.
                request.setAttribute("success", user.getFullName() + ", your enrollment request has been submitted. Please wait for confirmation from the administration.");
                request.getRequestDispatcher("/register.jsp").forward(request, response);
                
            }
            else if (role.equalsIgnoreCase(Role.STUDENT)) {
            	
            	//Extract Image given by the user, and store as a tempFile
            	if(! extractImage(request) ) {
            		loadDepartments(request, response);
                    return;
            	}
            	
            	//If image is not valid, delete the tempFile, and return with error 
            	if( ! validateImage(request) ) {
            		deleteTempFile();
            		loadDepartments(request, response);
                    return;
                }
            	
            	//If image is valid, Store Student details into database
                Connection conn = null;
                try {
                    // Validate required parameters
                    String enrollmentNumber = request.getParameter("enrollmentNumber");
                    if (enrollmentNumber == null || enrollmentNumber.isEmpty()) {
                        request.setAttribute("error", "Enrollment number not found!");
                        loadDepartments(request, response);
                        return;
                    }

                    String rollNumberStr = request.getParameter("rollNumber");
                    if (rollNumberStr == null || rollNumberStr.isEmpty()) {
                        request.setAttribute("error", "Roll number not found!");
                        loadDepartments(request, response);
                        return;
                    }
                    
                    // Parse classId from request parameter (assumed to be set)
                    classIdStr = request.getParameter("classId");
                    if (classIdStr == null || classIdStr.isEmpty()) {
                        request.setAttribute("error", "Class selection is missing!");
                        loadDepartments(request, response);
                        return;
                    }
                    
                    // Begin transaction
                    conn = DatabaseConnection.getConnection();
                    conn.setAutoCommit(false);
                    
                    // Step 1: Register the user in the Users table.
                    User registeredUser = userDao.registerUser(user);
                    if (registeredUser == null) {
                        request.setAttribute("error", "Registration failed. Please try again.");
                        loadDepartments(request, response);
                        return;
                    }
                    
                    // Step 2: Create an enrollment request record.
                    String currentAcademicYear = AcademicUtil.getCurrentAcademicYear(); // e.g., "2024-2025"
                    EnrollmentRequest enrollmentRequest = new EnrollmentRequest();
                    enrollmentRequest.setUserId(registeredUser.getUserId());
                    enrollmentRequest.setAcademicYear(currentAcademicYear);
                    enrollmentRequest.setClassId(Integer.parseInt(classIdStr));
                    enrollmentRequest.setRequestStatus("Pending");
                    enrollmentRequest.setRequestedAt(LocalDateTime.now());
                    
                    int reqId = enrollDao.createEnrollmentRequest(enrollmentRequest);
                    if (reqId < 1) {
                        // Roll back if enrollment request creation fails.
                        userDao.delete(registeredUser.getUserId());
                        request.setAttribute("error", "Enrollment request creation failed. Please try again.");
                        loadDepartments(request, response);
                        return;
                    }
                    
                    // Step 3: Create a StudentEnrollment record.
                    StudentEnrollment enrollment = new StudentEnrollment();
                    // Use the student-provided enrollment number.
                    enrollment.setEnrollmentId(enrollmentNumber);
                    enrollment.setStudentId(registeredUser.getUserId());
                    enrollment.setClassId(Integer.parseInt(classIdStr));
                    enrollment.setAcademicYear(currentAcademicYear);
                    // Determine semester logic here; for example, for FY, it might be "1" or "2"
                    enrollment.setSemester( String.valueOf( AcademicUtil.getCurrentSemesterByClass( classDao.getClassById(Integer.parseInt(classIdStr)))) );
                    enrollment.setStatus("Inactive");  // Mark as inactive until verified.
                    enrollment.setRollNumber(Integer.parseInt(rollNumberStr));
                    
                    StudentEnrollment savedEnrollment = studentEnrollmentDao.save(enrollment);
                    if (savedEnrollment == null) {
                        // If saving enrollment fails, delete the enrollment request and the user.
                        enrollDao.deleteEnrollmentRequest(reqId);
                        userDao.delete(registeredUser.getUserId());
                        request.setAttribute("error", "Student enrollment record creation failed. Please try again.");
                        loadDepartments(request, response);
                        return;
                    }
                    
                    //Notify Authorities 

                    Notification notification = new Notification();
                    User admin = userDao.getByRole(Role.ADMIN).get(0);

                    notification.setSenderId(admin.getUserId());
                    notification.setRole(Role.ADMIN);
                    notification.setClassId( enrollmentRequest.getClassId() );
                    notification.setDepartmentId(departmentId);
                    notification.setTitle("Enrollment Request");
                    notification.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
                    
                    //Notify HOD 
                    ClassEntity studentClass = classDao.getClassById( enrollmentRequest.getClassId() );
                    Department department = departmentDao.getDepartmentById(studentClass.getDepartmentId());
                    
                    notification.setTargetRole(Role.HOD);
                    notification.setMessage( MessageUtil.getHODNotificationMessage(role, registeredUser.getFullName() , department.getDepartmentName(),  AcademicUtil.getCurrentAcademicYear()) );
                    try {
                    	notificationDao.createEnrollmentRequestNotification(notification);
                    }catch(Exception e) {
                    	e.printStackTrace();
                    }
                    
                    notification.setClassId( enrollmentRequest.getClassId() );
                    notification.setTargetRole(Role.TEACHER);
                    notification.setMessage( MessageUtil.getClassTeacherNotificationMessage(registeredUser.getFullName() , studentClass.getClassName(), department.getDepartmentName(),  AcademicUtil.getCurrentAcademicYear()) );
                    try {
                    	notificationDao.createEnrollmentRequestNotification(notification);
                    }catch(Exception e) {
                    	e.printStackTrace();
                    }
                    
                    //Before committing Store the cropped Image
                    
                    if( ! storeImage(user, request)) {
                    	deleteTempFile(); 
                    	if (conn != null) {
                               conn.rollback();
                         }
                    	loadDepartments(request, response);
                        return;
                    }
                    else {
                    	deleteTempFile();
                    	// All steps succeeded; commit the transaction.
                    	conn.commit();
                    	request.setAttribute("success", registeredUser.getFullName() +
                    			", your enrollment request has been submitted. Please wait for confirmation from the administration.");
                    	request.getRequestDispatcher("/register.jsp").forward(request, response);
                    	                    	
                    }
                       

                } catch (SQLException e) {
                    // Rollback transaction if any error occurs
                	deleteTempFile();
                    if (conn != null) {
                        try {
                        	userDao.delete(user.getUserId());
                            conn.rollback();
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                        }
                    }
                    e.printStackTrace();
                    request.setAttribute("error", "Registration failed due to a system error. Please try again.");
                    loadDepartments(request, response);
                } finally {
                    // Reset auto-commit and close the connection
                    if (conn != null) {
                        try {
                            conn.setAutoCommit(true);
                            conn.close();
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            }

        } catch (SQLException e) {
    
            request.setAttribute("error", "Registration error: " + e.getMessage());
            loadDepartments(request, response);
        }
    }
    
    /**
     * Helper method to load departments and forward to the registration page
     */
    private void loadDepartments(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        try {
        	// Load all departments for the registration form
            List<Department> departments = departmentDao.getAllDepartments();
            request.setAttribute("departments", departments);
            
            List<ClassEntity> classes = classDao.getAllClasses();
            request.setAttribute("classes", classes);
            
            List<User> principal = userDao.getByRole(Role.PRINCIPAL);
            if(principal == null || principal.size() < 1) {
            	request.setAttribute("isPrincipalExists", false);
            }
            else {
            	request.setAttribute("isPrincipalExists", true);            	
            }
        } catch (SQLException e) {
            System.out.println("Error loading departments" + e.getMessage());
            request.setAttribute("departments", new ArrayList<>());
        }
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }
    
    
    private boolean extractImage(HttpServletRequest request) {
    	try {
    		 Part filePart = request.getPart("faceImage");
             String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
             
             File tempSaveDir = new File("C:\\Diploma-Final-Year-Project\\StudentAttendanceTracker\\src\\main\\data\\tempUploads");
             if (!tempSaveDir.exists()) {
                 tempSaveDir.mkdirs();
             }
             
             // Create a temporary file to hold the uploaded image
             tempImageFile = new File(tempSaveDir, fileName);
             filePart.write(tempImageFile.getAbsolutePath());
             System.out.println("Temporary image saved to: " + tempImageFile.getAbsolutePath());
             return true;
    	}
    	catch(Exception e) {
    		request.setAttribute("error", "Unable to extract image file, please try again !");
    		return false;
    	}
    }
    
    private void deleteTempFile() {
    	try {
    		tempImageFile.delete();
    	}catch(Exception e) {
    		e.printStackTrace();
    	}
    }

    private boolean storeImage(User student, HttpServletRequest request) {
    	//studentId is obtained from the DB after a successful registratio

    	if (faceAPIResponse.getCroppedImage() != null) {

    		// Define the destination path for the cropped face image
    		File destinationDir = new File("C:\\Diploma-Final-Year-Project\\StudentAttendanceTracker\\src\\main\\webapp\\data\\studentFaces");
    		if (!destinationDir.exists()) {
    			destinationDir.mkdirs();
    		}

    		File finalImageFile = new File(destinationDir, student.getUserId() + ".jpg");

    		// Save the cropped face image
    		try {
				FaceAPIClient.saveImage(faceAPIResponse.getCroppedImage(), finalImageFile);
			} catch (IOException e) {
				request.setAttribute("error", "Something went wrong while storing the image ! Please try again .");
				//e.printStackTrace();
				return false;
			}
    		
    		System.out.println("Cropped face image saved to: " + finalImageFile.getAbsolutePath());
       		return true;
    	} else {
    		request.setAttribute("error", "Something went wrong while storing the image ! Please try again .");
    		System.err.println("Failed to receive a valid cropped face image from the API.");
    		return false;
    	}

    }

    private boolean validateImage(HttpServletRequest request) {
        try {
            
            // Send the temporary file to the Python API for face detection/cropping
            faceAPIResponse = FaceAPIClient.sendToFaceAPI(tempImageFile);
            
            //Error Message isn't added to the request Attribute
            if(faceAPIResponse.getCroppedImage() != null) {
            	return true;
            }
            
            request.setAttribute("error", faceAPIResponse.getErrorMessage());
            return false;
            
           
        } catch (IOException ex) {
        	request.setAttribute("error", "Something went wrong while processing image, please try again!");
        	return false;
        }
    }
    
}
