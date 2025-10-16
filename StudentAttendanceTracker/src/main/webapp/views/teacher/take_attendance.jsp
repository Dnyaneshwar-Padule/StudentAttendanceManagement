<%@page import="java.time.LocalDate"%>
<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Map, com.attendance.models.Subject" %>
<%@ page import="jakarta.servlet.http.HttpSession" %>
<%@ page import="com.attendance.models.User" %>
<%@ include file="/views/common/header.jsp"%>



<%
    // Ensure the user is logged in
    HttpSession userSession = request.getSession(false);
    if (userSession == null || userSession.getAttribute("user") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    // Get logged-in teacher
    User teacher = (User) userSession.getAttribute("user");

    // Get data from the servlet
    List<Subject> assignedSubjects = (List<Subject>) request.getAttribute("assignedSubjects");
    Map<Subject, Boolean> attendanceStatus = (Map<Subject, Boolean>) request.getAttribute("attendanceStatus");
    List<String> availableDates = (List<String>) request.getAttribute("availableDates");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Take Attendance</title>
	
    <!-- Bootstrap CSS -->
	<!-- Bootstrap JS -->

    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
        <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
</head>
<body>

<div class="container mt-4">
    <h2 class="mb-4 text-primary text-center">Take Attendance</h2>

    <div class="table-responsive">
        <table class="table table-bordered text-center">
            <thead class="table-primary">
                <tr>
                    <th>Subject Code</th>
                    <th>Subject Name</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <% if (assignedSubjects == null || assignedSubjects.isEmpty()) { %>
                    <tr><td colspan="3" class="text-muted">No subjects assigned.</td></tr>
                <% } else { 
                    for (Subject subject : assignedSubjects) { 
                        boolean isTaken = attendanceStatus.getOrDefault(subject, false);
                %>
                    <tr>
                        <td><%= subject.getSubjectCode() %></td>
                        <td><%= subject.getSubjectName() %></td>
                        <td>
                            <form action="<%= isTaken ? request.getContextPath() + "/update-attendance" :  request.getContextPath() + "/mark-attendance" %>" method="GET">                                
                                <input type="hidden" name="subjectCode" value="<%= subject.getSubjectCode() %>">
                                <button type="submit" class="btn btn-sm <%= isTaken ? "btn-warning" : "btn-primary" %>">
                                    <%= isTaken ? "Update" : "Take Attendance" %>
                                </button>
                            </form>
                        </td>
                    </tr>
                <% } } %>
            </tbody>
        </table>
    </div>

 <div class="row mt-4">
    <!-- View Attendance Section -->
    <div class="col-md-6 mt-2">
        <h3 class="text-info">View Previous Attendance</h3>
        <form action="<%=request.getContextPath()%>/view-attendance" method="GET" class="p-3 border rounded bg-light">
            <input type="hidden" name="mode" value="view">         
            <div class="mb-3">
                <label class="form-label">Select Subject:</label>
                <select id="viewSubjectSelect" name="subjectCode" class="form-select" required>
                    <option value="">-- Select Subject --</option>
                    <% for (Subject subject : assignedSubjects) { %>
                        <option value="<%= subject.getSubjectCode() %>"><%= subject.getSubjectName() %></option>
                    <% } %>
                </select>
            </div>
            <div class="mb-3">
                <label class="form-label">Select Date:</label>
                <select id="viewAttendanceDateSelect" name="attendanceDate" class="form-select" required disabled>
                    <option value="">-- Select Date --</option>
                </select>
            </div>
            <button type="submit" id="viewAttendanceBtn" class="btn btn-primary w-100" disabled>View Attendance</button>
        </form>
    </div>

    <!-- Update Attendance Section -->
    <div class="col-md-6 mt-2">
        <h3 class="text-warning">Update Previous Attendance</h3>
        <form action="<%=request.getContextPath()%>/update-attendance" method="GET" class="p-3 border rounded bg-light">
            <div class="mb-3">
                <label class="form-label">Select Subject:</label>
                <select id="updateSubjectSelect" name="subjectCode" class="form-select" required>
                    <option value="">-- Select Subject --</option>
                    <% for (Subject subject : assignedSubjects) { %>
                        <option value="<%= subject.getSubjectCode() %>"><%= subject.getSubjectName() %></option>
                    <% } %>
                </select>
            </div>
            <div class="mb-3">
                <label class="form-label">Select Date:</label>
                <select id="updateAttendanceDateSelect" name="attendanceDate" class="form-select" required disabled>
                    <option value="">-- Select Date --</option>
                </select>
            </div>
            <button type="submit" id="updateAttendanceBtn" class="btn btn-warning w-100" disabled>Update Attendance</button>
        </form>
    </div>
</div>

</div>




<script>
    document.addEventListener("DOMContentLoaded", function () {
    	
        function loadAttendanceDates(subjectSelectId, dateSelectId, buttonId) {
            const subjectSelect = document.getElementById(subjectSelectId);
            const dateSelect = document.getElementById(dateSelectId);
            const actionButton = document.getElementById(buttonId);

            subjectSelect.addEventListener("change", function () {
                const subjectCode = this.value;
                
                console.log(subjectCode);
                
                if (subjectCode === "") {
                    dateSelect.innerHTML = '<option value="">-- Select Date --</option>';
                    dateSelect.disabled = true;
                    actionButton.disabled = true;
                    return;
                }
       
                // Fetch available dates from the servlet
                fetch( "<%=request.getContextPath()%>" + "/get-attendance-dates?subjectCode=" + subjectCode)
                    .then(response => response.json())
                    .then(dates => {
                        dateSelect.innerHTML = '<option value="">-- Select Date --</option>';
                        dates.forEach(date => {
                            let option = document.createElement("option");
                            option.value = date;
                            option.textContent = date;
                            dateSelect.appendChild(option);
                        });

                        dateSelect.disabled = false;
                        actionButton.disabled = dates.length === 0;
                    })
                    .catch(error => console.error("Error fetching dates:", error));
            });
        }

        // Initialize for both forms
        loadAttendanceDates("viewSubjectSelect", "viewAttendanceDateSelect", "viewAttendanceBtn");
        loadAttendanceDates("updateSubjectSelect", "updateAttendanceDateSelect", "updateAttendanceBtn");
    });
</script>


<%@ include file="/views/common/footer.jsp"%>
</body>
</html>
