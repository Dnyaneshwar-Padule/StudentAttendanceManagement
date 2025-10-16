CREATE TABLE IF NOT EXISTS Users (
    user_id SERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    role VARCHAR(20) NOT NULL CHECK (role IN ('Admin', 'Principal', 'HOD', 'Teacher', 'Student')),
    status VARCHAR(20) NOT NULL DEFAULT 'Active' CHECK (status IN ('Active', 'Inactive', 'Suspended')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS Departments (
    department_id SERIAL PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL,
    hod_id INTEGER REFERENCES Users(user_id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS Classes (
    class_id SERIAL PRIMARY KEY,
    class_name VARCHAR(100) NOT NULL,
    department_id INTEGER NOT NULL REFERENCES Departments(department_id),
    class_teacher_id INTEGER REFERENCES Users(user_id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS Subjects (
    subject_code VARCHAR(20) PRIMARY KEY,
    subject_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS DepartmentSubjects (
    department_subject_id SERIAL PRIMARY KEY,
    department_id INTEGER NOT NULL REFERENCES Departments(department_id),
    subject_code VARCHAR(20) NOT NULL REFERENCES Subjects(subject_code),
    semester VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    UNIQUE (department_id, subject_code, semester)
);

CREATE TABLE IF NOT EXISTS EnrollmentRequests (
    request_id SERIAL PRIMARY KEY,
    user_id INT NOT NULL REFERENCES Users(user_id) ON DELETE CASCADE,
    academic_year VARCHAR(20) NOT NULL,
    class_id INT NOT NULL REFERENCES Classes(class_id) ON DELETE CASCADE,
    request_status VARCHAR(20) DEFAULT 'Pending' CHECK (request_status IN ('Pending', 'Approved', 'Rejected')),
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP,
    approved_by INT REFERENCES Users(user_id),
    remarks TEXT
);

CREATE TABLE IF NOT EXISTS StudentEnrollments (
    enrollment_id VARCHAR(24) PRIMARY KEY,
    student_id INTEGER NOT NULL REFERENCES Users(user_id),
    class_id INTEGER NOT NULL REFERENCES Classes(class_id),
    semester VARCHAR(10) NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    enrollment_date DATE NOT NULL DEFAULT CURRENT_DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'Active' CHECK (status IN ('Active', 'Inactive', 'Completed', 'Dropped')),
    roll_number INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    UNIQUE (student_id, academic_year),
    UNIQUE (class_id, roll_number)
);

CREATE TABLE IF NOT EXISTS TeacherAssignments (
    assignment_id SERIAL PRIMARY KEY,
    teacher_id INTEGER NOT NULL REFERENCES Users(user_id),
    subject_code VARCHAR(20) NOT NULL REFERENCES Subjects(subject_code),
    class_id INTEGER NOT NULL REFERENCES Classes(class_id),
    academic_year VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Active' CHECK (status IN ('Active', 'Inactive')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    UNIQUE (teacher_id, subject_code, class_id, academic_year)
);

CREATE TABLE IF NOT EXISTS Attendance (
    attendance_id SERIAL PRIMARY KEY,
    student_id INTEGER NOT NULL REFERENCES Users(user_id),
    subject_code VARCHAR(20) NOT NULL REFERENCES Subjects(subject_code),
    department_id INTEGER NOT NULL REFERENCES Departments(department_id),  -- NEW
    semester VARCHAR(10) NOT NULL,  -- KEPT as VARCHAR since no `Semesters` table
    academic_year VARCHAR(20) NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('Present', 'Absent', 'On Leave')),
    marked_by VARCHAR(100),
    remarks TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    UNIQUE (student_id, subject_code, attendance_date, department_id, semester) -- UPDATED CONSTRAINT
);


CREATE TABLE IF NOT EXISTS LeaveApplications (
    leave_id SERIAL PRIMARY KEY,
    student_id INTEGER NOT NULL REFERENCES Users(user_id),
    class_id INTEGER NOT NULL REFERENCES Classes(class_id),
    reason TEXT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Pending' CHECK (status IN ('Pending', 'Approved', 'Rejected')),
    approved_by INTEGER REFERENCES Users(user_id),
    approval_date TIMESTAMP,
    remarks TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS notifications (
    notification_id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    sender_id INT NOT NULL REFERENCES users(user_id),
    role VARCHAR(20) NOT NULL CHECK (role IN ('Admin', 'Principal', 'HOD', 'Teacher')),
    target_role VARCHAR(20) NOT NULL CHECK (target_role IN ('HOD', 'Teacher', 'Student', 'All', 'Principal')),
    department_id INT REFERENCES departments(department_id), -- Optional (nullable)
    class_id INT REFERENCES classes(class_id),               -- Optional (nullable)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE notification_reads (
    notification_id INT REFERENCES notifications(notification_id) ON DELETE CASCADE,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    read_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (notification_id, user_id)
);


CREATE TABLE IF NOT EXISTS student_classroom_logs (
    log_id SERIAL PRIMARY KEY,
    student_id INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    class_id INT NOT NULL REFERENCES classes(class_id),
    log_time TIMESTAMP NOT NULL,
    log_type VARCHAR NOT NULL CHECK (log_type IN ('IN', 'OUT')),
    academic_year VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS recess_periods (
    recess_id SERIAL PRIMARY KEY,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    academic_year VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS student_batches (
    batch_id SERIAL PRIMARY KEY,
    class_id INT NOT NULL REFERENCES classes(class_id),
    batch_name VARCHAR(10) NOT NULL, -- A, B, C, etc.
    from_roll INT NOT NULL,
    to_roll INT NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    UNIQUE (class_id, batch_name, academic_year)
);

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
);

CREATE TABLE IF NOT EXISTS verification_codes (
    id SERIAL PRIMARY KEY,
    email VARCHAR(320) NOT NULL UNIQUE,
    otp VARCHAR(6) NOT NULL,
    expiry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP + INTERVAL '15 minutes'
);





