<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<%@ page import="com.attendance.models.SubjectAttendanceSummary" %>
<%@ include file="/views/common/header.jsp" %>

<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>View Attendance - Student</title>

    <!-- Bootstrap CSS -->
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
  <!-- Bootstrap Icons -->
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons/font/bootstrap-icons.css">
  <!-- SweetAlert -->
  <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>

<body class="d-flex flex-column min-vh-100">
<main class="flex-grow-1">
<div class="container mt-4">

  <!-- Page Title -->
  <div class="d-flex align-items-center mb-4">
    <i class="bi bi-calendar-check fs-3 me-2 text-primary"></i>
    <h3 class="mb-0">View Attendance</h3>
  </div>

  <!-- Attendance Summary Table -->
  <div class="card shadow-sm mb-5">
  <div class="card-header bg-primary text-white d-flex align-items-center">
    <i class="bi bi-bar-chart-line-fill me-2"></i>
    <strong>Attendance Summary (This Semester)</strong>
  </div>
  <div class="card-body p-0">
    <table class="table table-hover mb-0">
      <thead class="table-light">
        <tr>
          <th>Subject</th>
          <th>Present</th>
          <th>
          	Leave
          		<i 	class="bi bi-info-circle text-muted" 
          			data-bs-toggle="tooltip"
     				title="Approved leaves that don't affect attendance percentage.">
     			</i>
          </th>
          <th>Absent</th>
          <th>Total</th>
          <th>Percentage</th>
        </tr>
      </thead>
      <tbody>
        <%
          List<SubjectAttendanceSummary> attendanceList = 
              (List<SubjectAttendanceSummary>) request.getAttribute("attendanceSummaryList");

          if (attendanceList != null && !attendanceList.isEmpty()) {
            for (SubjectAttendanceSummary summary : attendanceList) {
              String name = summary.getSubjectName();
              int present = summary.getPresentCount();
              int leave = summary.getLeaveCount(); // new
              int absent = summary.getAbsentCount();
              int total = summary.getTotalClasses();
              double percentage = summary.getAttendancePercentage();

              String color = percentage >= 75 ? "text-success"
                             : (percentage >= 50 ? "text-warning" : "text-danger");
        %>
        <tr>
          <td><%= name %></td>
          <td><%= present %></td>
          <td><%= leave %></td>
          <td><%= absent %></td>
          <td><%= total %></td>
          <td class="fw-bold <%= color %>"><%= String.format("%.2f", percentage) %> %</td>
        </tr>
        <%
            }
          } else {
        %>
        <tr>
          <td colspan="6" class="text-center text-muted py-4">
            <i class="bi bi-info-circle me-2"></i> No attendance records found for this semester.
          </td>
        </tr>
        <% } %>
      </tbody>
    </table>
  </div>
</div>

  <!-- Subject-wise Cards -->
  <div class="mt-4">
    <h4 class="mb-3 d-flex align-items-center">
      <i class="bi bi-journal-text fs-5 me-2 text-dark"></i> Subject-wise Detailed View
    </h4>
    <div class="row">
    <%
      if (attendanceList != null && !attendanceList.isEmpty()) {
        for (SubjectAttendanceSummary summary : attendanceList) {
          String name = summary.getSubjectName();
          String code = summary.getSubjectCode();
          int present = summary.getPresentCount();
          int total = summary.getTotalClasses();
          double percentage = summary.getAttendancePercentage();

          String progressColor = percentage >= 75 ? "bg-success"
                              : (percentage >= 50 ? "bg-warning" : "bg-danger");
    %>
      <div class="col-md-4 mb-4">
        <div class="card shadow-sm h-100">
          <div class="card-body">
            <div class="d-flex align-items-center mb-2">
              <i class="bi bi-book-fill text-primary fs-4 me-2"></i>
              <h5 class="mb-0"><%= name %></h5>
            </div>
            <p class="text-muted mb-1">Attended <strong><%= present %></strong> out of <strong><%= total %></strong> classes.</p>
            <div class="progress mb-2" style="height: 8px;">
              <div class="progress-bar <%= progressColor %>" role="progressbar"
                style="width: <%= (int) percentage %>%;" aria-valuenow="<%= (int) percentage %>"
                aria-valuemin="0" aria-valuemax="100"></div>
            </div>
            <a href="<%=request.getContextPath()%>/viewSubjectAttendance?subjectCode=<%= code %>" class="btn btn-sm btn-outline-primary w-100 mt-2">
              <i class="bi bi-eye me-1"></i> View Full Attendance
            </a>
          </div>
        </div>
      </div>
    <% } } %>
    </div>
  </div>

</div>
</main>
<%@ include file="/views/common/footer.jsp" %>
</body>
</html>
