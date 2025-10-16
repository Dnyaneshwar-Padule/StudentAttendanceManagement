<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    <%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ page import="java.util.*, com.attendance.models.Attendance" %>
<%@ include file="/views/common/header.jsp" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>View Full Attendance</title>
  <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <!-- Bootstrap CSS -->
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
  <!-- Bootstrap Icons -->
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons/font/bootstrap-icons.css">
  <!-- SweetAlert -->
  <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>

</head>
<body>

<div class="container mt-4">
  <div class="d-flex align-items-center mb-3">
    <i class="bi bi-calendar-event me-2 fs-4 text-primary"></i>
    <h4 class="mb-0">Full Attendance Record</h4>
  </div>

  <div class="card shadow-sm">
    <div class="card-header bg-light fw-bold">
      Subject Code: <%= request.getAttribute("subjectCode") %>
    </div>
    <div class="card-body p-0">
      <table class="table table-bordered table-hover mb-0">
        <thead class="table-light">
          <tr>
            <th>Date</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          <%
            List<Attendance> list = (List<Attendance>) request.getAttribute("attendanceList");
            if (list != null && !list.isEmpty()) {
              for (Attendance att : list) {
                String status = att.getStatus();
                String css = "text-danger";
                if ("Present".equalsIgnoreCase(status)) {
                  css = "text-success";
                }
          %>
          <tr>
            <td><%= att.getAttendanceDate() %></td>
            <td class="fw-bold <%= css %>"><%= status %></td>
          </tr>
          <% } } else { %>
          <tr>
            <td colspan="2" class="text-center text-muted py-4">
              <i class="bi bi-info-circle me-2"></i> No attendance records available for this subject.
            </td>
          </tr>
          <% } %>
        </tbody>
      </table>
    </div>
  </div>

  <div class="mt-3">
    <a href="<%= request.getContextPath() %>/student/view-attendance" class="btn btn-secondary">
      <i class="bi bi-arrow-left-circle me-1"></i> Back to Attendance Summary
    </a>
  </div>
</div>

<%@ include file="/views/common/footer.jsp" %>

</body>
</html>