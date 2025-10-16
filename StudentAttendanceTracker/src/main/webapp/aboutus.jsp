<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="./views/common/header.jsp" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>About Us - Student Attendance Management System</title>
  <!-- Bootstrap CSS (v5) -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet">
  <!-- Custom Styles -->
  <style>
    body {
      background: linear-gradient(135deg, #e0f7fa, #f0f4ff);
      font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
    }
    .about-card {
      border-radius: 16px;
      box-shadow: 0 8px 20px rgba(0,0,0,0.1);
      background-color: #ffffff;
      padding: 2rem;
      margin-top: 3rem;
    }
    .about-card h2 {
      font-weight: 700;
      background: linear-gradient(90deg, #3b7ddd, #42a5f5);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
    .about-card p {
      font-size: 1.1rem;
    }
  </style>
</head>
<body>
  <div class="container mt-5">
    <div class="row justify-content-center">
      <div class="col-lg-8">
        <div class="about-card text-center">
          <h2>About Us</h2>
          <p class="mt-4">
            Welcome to the Student Attendance Management System. Our platform is designed to simplify attendance tracking and improve communication between students, teachers, and administration.
          </p>
          <p>
            With role-based access and intuitive dashboards, our system helps manage daily attendance, enrollment requests, and reporting. Whether you are a student, teacher, or administrator, our solution aims to deliver a seamless experience.
          </p>
          <p>
            Our team is committed to excellence and innovation in educational technology. We continuously strive to improve our features and provide excellent support to our users.
          </p>
          <div class="mt-4">
            
          </div>
        </div>
      </div>
    </div>
  </div>

  <%@ include file="./views/common/footer.jsp" %>

</body>
</html>
