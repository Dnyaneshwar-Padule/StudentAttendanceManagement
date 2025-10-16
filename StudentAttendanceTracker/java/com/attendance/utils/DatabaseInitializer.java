package com.attendance.utils;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility class to initialize the database schema
 */
public class DatabaseInitializer {
    
    // SQL statements to create tables - aligned with DatabaseInitializationListener
    private static final String CREATE_USERS_TABLE = 
            "CREATE TABLE IF NOT EXISTS Users (\r\n"
            + "    user_id SERIAL PRIMARY KEY,\r\n"
            + "    full_name VARCHAR(100) NOT NULL,\r\n"
            + "    email VARCHAR(100) UNIQUE NOT NULL,\r\n"
            + "    password VARCHAR(100) NOT NULL,\r\n"
            + "    phone VARCHAR(20),\r\n"
            + "    address TEXT,\r\n"
            + "    role VARCHAR(20) NOT NULL CHECK (role IN ('Admin', 'Principal', 'HOD', 'Teacher', 'Student')),\r\n"
            + "    status VARCHAR(20) NOT NULL DEFAULT 'Active' CHECK (status IN ('Active', 'Inactive', 'Suspended')),\r\n"
            + "    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,\r\n"
            + "    updated_at TIMESTAMP\r\n"
            + ")";
    
    private static final String CREATE_DEPARTMENTS_TABLE = 
            "CREATE TABLE IF NOT EXISTS Departments (\r\n"
            + "    department_id SERIAL PRIMARY KEY,\r\n"
            + "    department_name VARCHAR(100) NOT NULL,\r\n"
            + "    hod_id INTEGER REFERENCES Users(user_id),\r\n"
            + "    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,\r\n"
            + "    updated_at TIMESTAMP\r\n"
            + ")";
    
    private static final String CREATE_CLASSES_TABLE = 
            "CREATE TABLE IF NOT EXISTS Classes (\r\n"
            + "    class_id SERIAL PRIMARY KEY,\r\n"
            + "    class_name VARCHAR(100) NOT NULL,\r\n"
            + "    department_id INTEGER NOT NULL REFERENCES Departments(department_id),\r\n"
            + "    class_teacher_id INTEGER REFERENCES Users(user_id),\r\n"
            + "    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,\r\n"
            + "    updated_at TIMESTAMP\r\n"
            + ")";
    
    private static final String CREATE_SUBJECTS_TABLE = 
            "CREATE TABLE IF NOT EXISTS Subjects (\r\n"
            + "    subject_code VARCHAR(20) PRIMARY KEY,\r\n"
            + "    subject_name VARCHAR(100) NOT NULL,\r\n"
            + "    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,\r\n"
            + "    updated_at TIMESTAMP\r\n"
            + ")";
    
    private static final String CREATE_DEPARTMENT_SUBJECT_TABLE = 
            "CREATE TABLE IF NOT EXISTS DepartmentSubjects (\r\n"
            + "    department_subject_id SERIAL PRIMARY KEY,\r\n"
            + "    department_id INTEGER NOT NULL REFERENCES Departments(department_id),\r\n"
            + "    subject_code VARCHAR(20) NOT NULL REFERENCES Subjects(subject_code),\r\n"
            + "    semester VARCHAR(10) NOT NULL,\r\n"
            + "    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,\r\n"
            + "    updated_at TIMESTAMP,\r\n"
            + "    UNIQUE (department_id, subject_code, semester)\r\n"
            + ")";
    
    private static final String CREATE_ENROLLMENT_REQUEST_TABLE = 
            "CREATE TABLE EnrollmentRequests (\r\n"
            + "    request_id SERIAL PRIMARY KEY,\r\n"
            + "    user_id INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,\r\n"
            + "    academic_year VARCHAR(20) NOT NULL,\r\n"
            + "    class_id INT NOT NULL REFERENCES classes(class_id) ON DELETE CASCADE,\r\n"
            + "    request_status VARCHAR(20) DEFAULT 'Pending' CHECK (request_status IN ('Pending', 'Approved', 'Rejected')),\r\n"
            + "    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,\r\n"
            + "    reviewed_at TIMESTAMP,\r\n"
            + "    approved_by INT REFERENCES users(user_id), "
            + "    remarks TEXT "
            + ")";
    
    private static final String CREATE_STUDENT_ENROLLMENT_TABLE = 
            "CREATE TABLE IF NOT EXISTS StudentEnrollments (\r\n"
            + "    enrollment_id VARCHAR(24) PRIMARY KEY,\r\n"
            + "    student_id INTEGER NOT NULL REFERENCES Users(user_id),\r\n"
            + "    class_id INTEGER NOT NULL REFERENCES Classes(class_id),\r\n"
            + "    semester VARCHAR(10) NOT NULL,\r\n"
            + "    academic_year VARCHAR(20) NOT NULL,\r\n"
            + "    enrollment_date DATE NOT NULL DEFAULT CURRENT_DATE,\r\n"
            + "    status VARCHAR(20) NOT NULL DEFAULT 'Active' CHECK (status IN ('Active', 'Inactive', 'Completed', 'Dropped')),\r\n"
            + "    roll_number INTEGER,  -- Student-provided roll number for the class\r\n"
            + "    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,\r\n"
            + "    updated_at TIMESTAMP,\r\n"
            + "    UNIQUE (student_id, academic_year),\r\n"
            + "    UNIQUE (class_id, roll_number)\r\n"
            + ")";
    
    private static final String CREATE_TEACHER_ASSIGNMENT_TABLE = 
            "CREATE TABLE IF NOT EXISTS TeacherAssignments (\r\n"
            + "    assignment_id SERIAL PRIMARY KEY,\r\n"
            + "    teacher_id INTEGER NOT NULL REFERENCES Users(user_id),\r\n"
            + "    subject_code VARCHAR(20) NOT NULL REFERENCES Subjects(subject_code),\r\n"
            + "    class_id INTEGER NOT NULL REFERENCES Classes(class_id),\r\n"
            + "    academic_year VARCHAR(20) NOT NULL,\r\n"
            + "    status VARCHAR(20) NOT NULL DEFAULT 'Active' CHECK (status IN ('Active', 'Inactive')),\r\n"
            + "    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,\r\n"
            + "    updated_at TIMESTAMP,\r\n"
            + "    UNIQUE (teacher_id, subject_code, class_id, academic_year)\r\n"
            + ")";
    
    private static final String CREATE_ATTENDANCE_TABLE = 
            "CREATE TABLE IF NOT EXISTS Attendance (\r\n"
            + "    attendance_id SERIAL PRIMARY KEY,\r\n"
            + "    student_id INTEGER NOT NULL REFERENCES Users(user_id),\r\n"
            + "    subject_code VARCHAR(20) NOT NULL REFERENCES Subjects(subject_code),\r\n"
            + "    department_id INTEGER NOT NULL REFERENCES Departments(department_id),  -- NEW\r\n"
            + "    semester VARCHAR(10) NOT NULL,  -- KEPT as VARCHAR since no `Semesters` table\r\n"
            + "    academic_year VARCHAR(20) NOT NULL,\r\n"
            + "    attendance_date DATE NOT NULL,\r\n"
            + "    status VARCHAR(20) NOT NULL CHECK (status IN ('Present', 'Absent', 'On Leave')),\r\n"
            + "    marked_by VARCHAR(100),\r\n"
            + "    remarks TEXT,\r\n"
            + "    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,\r\n"
            + "    updated_at TIMESTAMP,\r\n"
            + "    UNIQUE (student_id, subject_code, attendance_date, department_id, semester) -- UPDATED CONSTRAINT\r\n"
            + ")";
    
    private static final String CREATE_LEAVE_APPLICATION_TABLE = 
            "CREATE TABLE IF NOT EXISTS LeaveApplications (\r\n"
            + "    leave_id SERIAL PRIMARY KEY,\r\n"
            + "    student_id INTEGER NOT NULL REFERENCES Users(user_id),\r\n"
            + "    class_id INTEGER NOT NULL REFERENCES Classes(class_id),\r\n"
            + "    reason TEXT NOT NULL,\r\n"
            + "    start_date DATE NOT NULL,\r\n"
            + "    end_date DATE NOT NULL,\r\n"
            + "    status VARCHAR(20) NOT NULL DEFAULT 'Pending' CHECK (status IN ('Pending', 'Approved', 'Rejected')),\r\n"
            + "    approved_by INTEGER REFERENCES Users(user_id),\r\n"
            + "    approval_date TIMESTAMP,\r\n"
            + "    remarks TEXT,\r\n"
            + "    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,\r\n"
            + "    updated_at TIMESTAMP\r\n"
            + ")";
    
    private static final String CREATE_NOTIFICATIONS_TABLE = """
    			CREATE TABLE IF NOT EXISTS notifications (
    				notification_id SERIAL PRIMARY KEY,
    				title VARCHAR(255) NOT NULL,
    				message TEXT NOT NULL,
    				sender_id INT NOT NULL REFERENCES users(user_id),
    				role VARCHAR(20) NOT NULL CHECK (role IN ('Admin', 'Principal', 'HOD', 'Teacher')),
    				target_role VARCHAR(20) NOT NULL CHECK (target_role IN ('Principal', 'HOD', 'Teacher', 'Student', 'All')),
    				department_id INT REFERENCES departments(department_id), -- Optional (nullable)
    				class_id INT REFERENCES classes(class_id),               -- Optional (nullable)
    				created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
				)
    		""";
    
    private static final String CREATE_NOTIFICATION_READS_TABLE = """
    		CREATE TABLE notification_reads (
    			notification_id INT REFERENCES notifications(notification_id) ON DELETE CASCADE,
    			user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    			read_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    			PRIMARY KEY (notification_id, user_id)
			)
    		""";
    
    private static final String CREATE_STUDENT_CLASSROOM_LOGS_TABLE = """
    		CREATE TABLE IF NOT EXISTS student_classroom_logs (
    			log_id SERIAL PRIMARY KEY,
    			student_id INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    			class_id INT NOT NULL REFERENCES classes(class_id),
    			log_time TIMESTAMP NOT NULL,
    			log_type VARCHAR NOT NULL CHECK (log_type IN ('IN', 'OUT')),
    			academic_year VARCHAR(20) NOT NULL,
    			created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
			)
    		""";
    
    private static final String CREATE_RECESS_PERIODS_TABLE = """
    		CREATE TABLE IF NOT EXISTS recess_periods (
    			recess_id SERIAL PRIMARY KEY,
    			start_time TIME NOT NULL,
    			end_time TIME NOT NULL,
    			academic_year VARCHAR(20) NOT NULL
			)
    		""";
    
    private static final String CREATE_STUDENT_BATCHES_TABLE = """
    		CREATE TABLE IF NOT EXISTS student_batches (
    			batch_id SERIAL PRIMARY KEY,
    			class_id INT NOT NULL REFERENCES classes(class_id),
    			batch_name VARCHAR(10) NOT NULL, -- A, B, C, etc.
    			from_roll INT NOT NULL,
    			to_roll INT NOT NULL,
    			academic_year VARCHAR(20) NOT NULL,
    			UNIQUE (class_id, batch_name, academic_year)
			)
    		""";
    
    private static final String CREATE_TIMETABLE_TABLE = """
    		CREATE TABLE IF NOT EXISTS timetable (
    			timetable_id SERIAL PRIMARY KEY,
    			class_id INT NOT NULL REFERENCES classes(class_id),
    			subject_code VARCHAR NOT NULL REFERENCES subjects(subject_code),
    			day_of_week VARCHAR(10) NOT NULL, -- e.g., Monday
    			start_time TIME NOT NULL,
    			end_time TIME NOT NULL,
    			room VARCHAR NOT NULL,
    			batch_name VARCHAR(10), -- Nullable: only used for batch-wise practicals
    			academic_year VARCHAR(20) NOT NULL
			)
    		""";
    
    private static final String CREATE_VERIFICATION_CODES_TABLE = """
    		CREATE TABLE IF NOT EXISTS verification_codes (
    			id SERIAL PRIMARY KEY,
    			email VARCHAR(320) NOT NULL UNIQUE,
    			otp VARCHAR(6) NOT NULL,
    			expiry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP + INTERVAL '15 minutes'
   			)
    		""";
    
    public static void main(String[] args) {
    	initializeDatabase();
    }
    
    
    /**
     * Initialize the database schema
     * 
     * @return true if successful, false otherwise
     */
    public static boolean initializeDatabase() {
        Connection conn = null;
        Statement stmt = null;
        
        try {
            
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            
            // Create tables in order (respecting foreign key constraints)
            System.out.println("Creating Users table");
            stmt.executeUpdate(CREATE_USERS_TABLE);

            System.out.println("Creating Department table");
            stmt.executeUpdate(CREATE_DEPARTMENTS_TABLE);
            
            System.out.println("Creating Classes table");
            stmt.executeUpdate(CREATE_CLASSES_TABLE);
            
            System.out.println("Creating Subject table");
            stmt.executeUpdate(CREATE_SUBJECTS_TABLE);
            
            System.out.println("Creating Department_Subject table");
            stmt.executeUpdate(CREATE_DEPARTMENT_SUBJECT_TABLE);
            
            System.out.println("Creating EnrollmentRequest table");
            stmt.executeUpdate(CREATE_ENROLLMENT_REQUEST_TABLE);
            
            System.out.println("Creating StudentEnrollment table");
            stmt.executeUpdate(CREATE_STUDENT_ENROLLMENT_TABLE);
            
            System.out.println("Creating TeacherAssignment table");
            stmt.executeUpdate(CREATE_TEACHER_ASSIGNMENT_TABLE);
            
            System.out.println("Creating Attendance table");
            stmt.executeUpdate(CREATE_ATTENDANCE_TABLE);
            
            System.out.println("Creating LeaveApplication table");
            stmt.executeUpdate(CREATE_LEAVE_APPLICATION_TABLE);
            
            System.out.println("Creating notifications table");
            stmt.executeUpdate(CREATE_NOTIFICATIONS_TABLE);
            
            System.out.println("Creating notifications_reads table");
            stmt.executeUpdate(CREATE_NOTIFICATION_READS_TABLE);

            System.out.println("Creating student_classroom_logs table");
            stmt.executeUpdate(CREATE_STUDENT_CLASSROOM_LOGS_TABLE);
            
            System.out.println("Creating recess_periods table");
            stmt.executeUpdate(CREATE_RECESS_PERIODS_TABLE);
            
            System.out.println("Creating recess_periods table");
            stmt.executeUpdate(CREATE_RECESS_PERIODS_TABLE);
            
            System.out.println("Creating student_batches table");
            stmt.executeUpdate(CREATE_STUDENT_BATCHES_TABLE);
            
            System.out.println("Creating timetable table");
            stmt.executeUpdate(CREATE_TIMETABLE_TABLE);

            System.out.println("Creating verification_codes table");
            stmt.executeUpdate(CREATE_VERIFICATION_CODES_TABLE);            
            
            System.out.println("Database initialization completed successfully");
            return true;
            
        } catch (SQLException e) {
        	System.out.println("Error initializing database : " + e.getMessage());
            return false;
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                	System.out.println("Error closing Statement : " + e.getMessage());
                }
            }
            
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    /**
     * Initialize the database schema and create admin user
     */
    public static void initialize() {
        if (initializeDatabase()) {
            createAdminUser();
        }
    }
    
    /**
     * Create an admin user in the database
     * 
     * @return true if successful, false otherwise
     */
    public static boolean createAdminUser() {
        Connection conn = null;
        Statement stmt = null;
        
        try {
            System.out.println("Checking for existing admin user");
            
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            
            // Check if admin user already exists
            java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Users WHERE role = 'Admin'");
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("Admin user already exists");
                return true;
            }
            
            // Create admin user
            
           String password = PasswordUtils.generateSecurePassword("admin@123"); // hash the password
            
            String createAdminUserSql = 
                    "INSERT INTO Users (full_name, email, password, role, status) " +
                    "VALUES ('Dnyaneshwar Padule', 'dnyaneshwarpadule83@gmail.com', '"+password+"', 'Admin', 'Active')";
            
            System.out.println("Creating admin user");
            stmt.executeUpdate(createAdminUserSql);
            
            System.out.println("Admin (Dnyaneshwar) user created successfully");
            return true;
            
        } catch (SQLException e) {
        	System.out.println("Error creating admin user : " + e.getMessage());
            return false;
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    System.out.println("Error closing Statement" +  e.getMessage()); 
                }
            }
            
            DatabaseConnection.closeConnection(conn);
        }
    }
}