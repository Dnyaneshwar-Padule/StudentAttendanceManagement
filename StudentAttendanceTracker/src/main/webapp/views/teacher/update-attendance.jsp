<%@ page import="java.util.List, java.util.Map, com.attendance.models.Student" %>
<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ include file="/views/common/header.jsp"%>
<!DOCTYPE html>
<html lang="en">
<head>
   <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Update Attendance</title>

    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

        
    <style>
        body {
    background-color: #f8f9fa;
}

/* Attendance Container */
.attendance-container {
    width: 90%;
    background: #ffffff;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

/* Responsive Design */
@media (max-width: 768px) {
    .attendance-container {
        width: 100%;
        padding: 10px;
    }
    .table-responsive {
        display: block;
        overflow-x: auto;
        width: 100%;
    }
    .student-img {
        width: 50px;
        height: 50px;
             aspect-ratio: 1/1; /* Always maintains square dimensions */
    object-fit: cover;
    }
}

th:first-child,
td:first-child {
    min-width: 70px; /* or whatever works best for your image size */
    width: 80px;
}

.table th, .table td {
    vertical-align: middle;
}

/* Bootstrap override for leave row */
.table-warning {
    background-color: #fff3cd !important;
}

/* Badge styles */
.badge-on-leave {
    background-color: #ffc107;
    color: #000;
    font-weight: bold;
    padding: 6px 10px;
    border-radius: 5px;
}

.badge-not-on-leave {
    background-color: #28a745;
    color: #fff;
    font-weight: bold;
    padding: 6px 10px;
    border-radius: 5px;
}

/* Student Image Borders */
.student-img {
    width: 50px;
    height: 50px;
    border-radius: 50%;
     aspect-ratio: 1/1; /* Always maintains square dimensions */
    object-fit: cover;
    border: 3px solid gray;
    transition: border-color 0.3s ease;
}

.border-leave { border-color: #ffc107 !important; }  /* Yellow for on leave */
.border-present { border-color: #28a745 !important; } /* Green when marked present */
.border-default { border-color: gray !important; }    /* Gray when unchecked */

/* Toggle Switch */
.toggle {
    position: relative;
    display: inline-block;
    width: 45px;
    height: 22px;
}

.toggle input {
    opacity: 0;
    width: 0;
    height: 0;
}

.toggle-slider {
    position: absolute;
    cursor: pointer;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: #ccc;
    border-radius: 22px;
    transition: 0.4s;
}

.toggle-slider:before {
    content: "";
    position: absolute;
    height: 16px;
    width: 16px;
    left: 4px;
    bottom: 3px;
    background-color: white;
    border-radius: 50%;
    transition: 0.4s;
}

.container-fluid {
    width: 100%;
    padding: 0;
}

input:checked + .toggle-slider {
    background-color: #28a745;
}

input:checked + .toggle-slider:before {
    transform: translateX(23px);
}

/* Error popup */
.error-popup {
    display: none;
    color: red;
    font-weight: bold;
    margin-top: 10px;
}

    </style>
</head>
<body class="d-flex flex-column min-vh-100">

<main class="flex-grow-1">
    <h3 class="text-center text-secondary mt-5 mb-4">
        Update Attendance for : <font style="color: black;"> <%= request.getAttribute("subjectName") %></font>
         [<font style="color: green;"><%= request.getAttribute("attendanceDate")%></font>]
    </h3>

    <div class="attendance-container mx-auto mt-5">
        <form id="attendanceForm" action="${pageContext.request.contextPath}/attendance/update" method="post">
            <input type="hidden" name="subjectCode" value="<%= request.getAttribute("subjectCode") %>">
            <input type="hidden" name="classId" value="<%= request.getAttribute("classId") %>">
            <input type="hidden" name="attendanceDate" value="<%= request.getAttribute("attendanceDate") %>">

            <div class="table-responsive">
                <table class="table table-bordered text-center">
                    <thead class="table-dark">
                        <tr>
                            <th>Face</th>
                            <th>Student Name</th>
                            <th>Roll No</th>
                            <th>Status</th>
                        </tr>
                    </thead>
<tbody>
<%
    Map<Student, String> studentsAndStatus = 
        (Map<Student, String>) request.getAttribute("studentsAndStatus");
    for (Map.Entry<Student, String> entry : studentsAndStatus.entrySet()) {
        Student student = entry.getKey();
        String status = entry.getValue().toUpperCase();
        boolean isPresent = "PRESENT".equals(status);
        boolean isLeave = "ON LEAVE".equals(status);
        String borderClass = isLeave ? "border-leave" : (isPresent ? "border-present" : "border-default");
%>
<tr  class="<%= isLeave ? "table-warning" : "" %>">
    <td>
        <img src="<%= request.getContextPath() %>/data/studentFaces/<%= student.getUserId() %>.jpg" 
             alt="Student Image" 
             class="student-img <%= borderClass %>" 
             id="img-<%= student.getStudentEnrollmentId() %>">
    </td>
    <td><strong><%= student.getName() %></strong></td>
    <td><%= student.getStudentRollNumber() %></td>
    <td>
        <% if (isLeave) { %>
            <span class="badge bg-warning text-dark">ON LEAVE</span>
        <% } else { %>
            <label class="toggle">
                <input type="checkbox"
                       class="attendance-toggle"
                      name="attendance" value="<%= student.getUserId() %>"
                       data-student-id="<%= student.getStudentEnrollmentId() %>"
                       <%= isPresent ? "checked" : "" %>>
                <span class="toggle-slider"></span>
            </label>

            <input type="hidden" name="attendance_<%= student.getStudentEnrollmentId() %>" value="<%= status %>">
            
        <% } %>
    </td>
</tr>
<% } %>
</tbody>


                </table>
            </div>

            <div class="text-center mt-3">
                <button type="button" class="btn btn-secondary me-2" id="cancelBtn">Cancel</button>
                <button type="submit" class="btn btn-primary">Update Attendance</button>
            </div>

            <p class="text-center error-popup">Please mark attendance for at least one student!</p>
        </form>
    </div>
</main>



<script>
document.getElementById("cancelBtn").addEventListener("click", function () {
    location.reload(); // Reloads the current page
});


document.getElementById("attendanceForm").addEventListener("submit", function (event) {
    const checkboxes = document.querySelectorAll('input[name="attendance"]:checked');

    if (checkboxes.length === 0) {
        event.preventDefault();
        const errorPopup = document.querySelector(".error-popup");
        errorPopup.style.display = "block";
        errorPopup.style.animation = "shake 0.5s";
        setTimeout(() => (errorPopup.style.animation = ""), 500);
    }
});


    document.addEventListener("DOMContentLoaded", function () {
        let checkboxes = document.querySelectorAll('.attendance-toggle');

        checkboxes.forEach(checkbox => {
            checkbox.addEventListener("change", function () {
                let row = this.closest("tr"); 
                let img = row.querySelector(".student-img");

                if (this.checked) {
                    img.classList.remove("border-default");
                    img.classList.add("border-present");
                    row.classList.remove("table-danger");
                    row.classList.add("table-success");
                } else {
                    img.classList.remove("border-present");
                    img.classList.add("border-default");
                    row.classList.remove("table-success");
                    row.classList.add("table-danger");
                }
            });

            // Initialize on load
            let row = checkbox.closest("tr"); 
            if (!checkbox.checked) {
                row.classList.add("table-danger");
            } else {
                row.classList.add("table-success");
            }
        });
    });
    
</script>

<footer class="container-fluid">
    <%@ include file="/views/common/footer.jsp" %>
</footer>

</body>
</html>
