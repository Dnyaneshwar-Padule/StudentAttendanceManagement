<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.attendance.dao.TeacherDao" %>
<%@ page import="com.attendance.dao.impl.TeacherDaoImpl" %>
<%@ page import="com.attendance.models.Teacher" %>
<%@ page import="java.util.List" %>
<%@ include file="/views/common/header.jsp" %>


<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Teachers - HOD</title>

    <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>

<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>

<%
    // Fetch all teachers
    List<Teacher> teachers = (List<Teacher>)request.getAttribute("teachers"); 
    
%>

<style>
	.table-container {
    width: 100%;
    overflow-x: auto; /* Enables horizontal scrolling */
}

table {
    width: 100%;
    border-collapse: collapse;
    white-space: nowrap; /* Prevents text from wrapping */
}
	
</style>


<script>
    $(document).ready(function () {
        $(".toggle-status").click(function () {
            let button = $(this);
            let teacherId = button.data("id");

            $.post( "<%=request.getContextPath()%>" + "/principal/toggle-teacher-status", { teacherId: teacherId }, function (response) {
                if (response.trim() === "success") {
                    let statusBadge = button.closest("tr").find(".status-badge");

                    if (button.hasClass("btn-success")) {
                        // Change to Inactive
                        button.removeClass("btn-success").addClass("btn-danger");
                        button.html('<i class="fas fa-toggle-off"></i>');
                        statusBadge.removeClass("bg-success").addClass("bg-danger").text("Inactive");
                    } else {
                        // Change to Active
                        button.removeClass("btn-danger").addClass("btn-success");
                        button.html('<i class="fas fa-toggle-on"></i>');
                        statusBadge.removeClass("bg-danger").addClass("bg-success").text("Active");
                    }
                } else {
                    alert("Failed to update status. Try again!");
                }
            });
        });
    });
</script>


<body class="d-flex flex-column min-vh-100">
	<main class="flex-grow-1">

<div class="container mt-5">
    <h2 class="text-center">Manage Teachers</h2>

    <!-- 🔍 Search Bar -->
    <input type="text" id="searchTeacher" class="form-control my-3" placeholder="Search by Name or Email">

    <!-- 📋 Teachers Table -->
    <div class="table-container">
    <table class="table table-bordered table-hover">
        <thead class="table-dark">
            <tr>
                <th>#</th>
                <th>Full Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Department</th>
                <th>Class Teacher</th>
                <th>Subjects</th>
                <th>Status</th>
                <th>Actions</th>
            </tr>
        </thead>
     <tbody id="teacherTable">
    <%
        int index = 1;
        for (Teacher teacher : teachers) {
    %>
    <tr>
        <td><%= index++ %></td>
        <td><%= teacher.getFullName() %></td>
        <td><%= teacher.getEmail() %></td>
        <td><%= teacher.getPhone() %></td>
        <td><%= teacher.getDepartmentName() != null ? teacher.getDepartmentName() : "N/A" %></td>
        <td><%= teacher.isClassTeacher() ? "Yes" : "No" %></td>
        <td><%= teacher.getAssignedSubjects().isEmpty() ? "None" : teacher.getAssignedSubjects() %></td>
        <td>
            <!-- Status Badge -->
            <span class="badge status-badge <%= teacher.getStatus().equals("Active") ? "bg-success" : "bg-danger" %>">
                <%= teacher.getStatus() %>
            </span>
        </td>
        <td>
            <!-- Toggle Status Button -->
            <button class="btn btn-sm <%= teacher.getStatus().equals("Active") ? "btn-success" : "btn-danger" %> toggle-status" 
                    data-id="<%= teacher.getTeacherId() %>">
                <i class="fas fa-toggle-<%= teacher.getStatus().equals("Active") ? "on" : "off" %>"></i>
            </button>
        </td>
    </tr>
    <% } %>
</tbody>

    </table>
    </div>
</div>
</main>
<!-- 🔥 JavaScript for Search and Status Toggle -->
<script>
    document.getElementById("searchTeacher").addEventListener("keyup", function() {
        let filter = this.value.toLowerCase();
        let rows = document.querySelectorAll("#teacherTable tr");

        rows.forEach(row => {
            let name = row.cells[1].innerText.toLowerCase();
            let email = row.cells[2].innerText.toLowerCase();
            row.style.display = (name.includes(filter) || email.includes(filter)) ? "" : "none";
        });
    });

    document.querySelectorAll(".toggle-status").forEach(button => {
        button.addEventListener("click", function() {
            let teacherId = this.getAttribute("data-id");

            fetch( "<%=request.getContextPath()%>" + "/principal/toggle-teacher-status?id=" + teacherId, { method: "POST" })
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        location.reload();
                    } else {
                        alert("Error updating status!");
                    }
                });
        });
    });
</script>

<%@ include file="/views/common/footer.jsp" %>
</body>
