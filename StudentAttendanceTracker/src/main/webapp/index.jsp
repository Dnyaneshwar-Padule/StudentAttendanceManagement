<%@ include file="./views/common/header.jsp" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Attendance Management System</title>
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css" rel="stylesheet">

    <style>
        /* Loading spinner styles */
        #preloader {
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background-color: white;
            z-index: 9999;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .spinner-border {
            width: 3rem;
            height: 3rem;
            color: #3b7ddd;
        }

        /* Page styles */
        body {
            background: linear-gradient(135deg, #e0f7fa, #f0f4ff);
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }

        .card {
            border-radius: 16px;
            box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
            transition: all 0.3s ease;
        }

        .card:hover {
            transform: scale(1.01);
        }

        .btn-primary {
            background-color: #3b7ddd;
            border-color: #3b7ddd;
        }

        .btn-outline-primary:hover {
            background-color: #3b7ddd;
            color: #fff;
        }

        .welcome-header {
            font-weight: 700;
            background: linear-gradient(90deg, #3b7ddd, #42a5f5);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
        }

        .footer-text {
            font-size: 0.9rem;
        }
    </style>
</head>
<body>

    <!-- Preloader -->
    <div id="preloader">
        <div class="text-center">
            <div class="spinner-border" role="status">
                <span class="visually-hidden">Loading...</span>
            </div>
            <p class="mt-3">Loading, please wait...</p>
        </div>
    </div>

    <!-- Main Content -->
    <div class="container py-5" style="display: none; margin-top: 50px;" id="main-content">
        <div class="row justify-content-center">
            <div class="col-lg-8">
                <div class="card p-5 text-center">
                    <h1 class="display-5 welcome-header mb-3">Welcome to SAMS</h1>
                    <p class="lead text-secondary mb-4">Student Attendance Management System</p>

                    <div class="d-grid gap-3 d-sm-flex justify-content-sm-center mb-4">
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-lg px-5">
                            <i class="bi bi-box-arrow-in-right me-2"></i>Login
                        </a>
                        <a href="${pageContext.request.contextPath}/register" class="btn btn-outline-primary btn-lg px-5">
                            <i class="bi bi-person-plus me-2"></i>Register
                        </a>
                    </div>

                    <hr>

                    <div class="text-start mt-4">
                        <h5 class="text-primary mb-3"><i class="bi bi-stars me-2"></i>Key Features</h5>
                        <ul class="list-group list-group-flush">
                            <li class="list-group-item"><i class="bi bi-check-circle-fill text-success me-2"></i>Role-based access (Student, Teacher, HOD, Principal)</li>
                            <li class="list-group-item"><i class="bi bi-check-circle-fill text-success me-2"></i>Daily subject-wise attendance tracking</li>
                            <li class="list-group-item"><i class="bi bi-check-circle-fill text-success me-2"></i>Attendance history across academic years</li>
                            <li class="list-group-item"><i class="bi bi-check-circle-fill text-success me-2"></i>Leave application management</li>
                            <li class="list-group-item"><i class="bi bi-check-circle-fill text-success me-2"></i>Comprehensive reports and dashboards</li>
                        </ul>
                    </div>
                </div>

                <div class="text-center mt-4 text-muted footer-text">
                    &copy; 2025 Student Attendance Management System 
                </div>
            </div>
        </div>
    </div>



    <!-- Preloader Script -->
    <script>
    window.addEventListener('load', () => {
        setTimeout(() => {
            const preloader = document.getElementById('preloader');
            const mainContent = document.getElementById('main-content');
            preloader.style.display = 'none';
            mainContent.style.display = 'block';
        }, 1000); // 1000ms = 1 second
    });
</script>

</body>
</html>
<%@ include file="./views/common/footer.jsp" %>
