<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.attendance.models.ClassEntity, com.attendance.models.User" %>
<%@ include file="/views/common/header.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<%
    List<ClassEntity> classList = (List<ClassEntity>) request.getAttribute("classList");
    List<User> teacherList = (List<User>) request.getAttribute("teacherList");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Class Management</title>
	
	<!-- Bootstrap & AJAX Script -->


	
    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
        /* Responsive Table */
        .table-responsive {
            overflow-x: auto;
        }
        /* Custom styling */
        .container {
            max-width: 1200px;
        }
        h2 {
            text-align: center;
            margin-bottom: 20px;
        }
        .save-btn {
            width: 100%;
        }
        /* Mobile Adjustments */
        @media (max-width: 768px) {
            .teacher-select {
                width: 100%;
            }
            .save-btn {
                margin-top: 5px;
            }
        }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">
  <main class="flex-grow-1">

<!-- Include Navbar -->

<div class="container mt-4">
    <h2>📚 Class Management</h2>

    <!-- Table -->
    <div class="table-responsive">
        <table class="table table-hover table-bordered">
            <thead class="table-dark">
                <tr>
                    <th>#</th>
                    <th>Class Name</th>
                    <th>Class Teacher</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="classItem" items="${classList}" varStatus="loop">
                    <tr>
                        <td>${loop.index + 1}</td>
                        <td>${classItem.className}</td>
                        <td>
                            <select class="form-select teacher-select" data-class-id="${classItem.getId()}">
                                <option value="">Select Teacher</option>
                                <c:forEach var="teacher" items="${teacherList}">
                                    <option value="${teacher.userId}" 
                                        ${teacher.userId == classItem.classTeacherId ? 'selected' : ''}>
                                        ${teacher.fullName}
                                    </option>
                                </c:forEach>
                            </select>
                        </td>
                        <td>
                            <button class="btn btn-${classItem.classTeacherId == teacher.userId ? 'success' : 'warning'} save-btn save-teacher"
                                    data-class-id="${classItem.id}">
                                ${classItem.classTeacherId == teacher.userId ? 'Assign' : 'Update'}
                            </button>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>
</main>


<script>
document.querySelectorAll(".save-teacher").forEach(button => {
    button.addEventListener("click", function () {
        let classId = this.getAttribute("data-class-id");

        // Find the closest row and get the teacher select dropdown
        let row = this.closest("tr");
        let teacherSelect = row.querySelector(".teacher-select");

        if (!teacherSelect) {
            console.error(`Dropdown not found for classId: ${classId}`);
            alert("⚠️ Error: Could not find the teacher dropdown.");
            return;
        }

        let teacherId = teacherSelect.value;

        if (!teacherId) {
            alert("⚠️ Please select a teacher before proceeding!");
            return;
        }

        fetch("<%=request.getContextPath()%>/hod/class-management", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: 'classId=' + classId + '&teacherId=' + teacherId
        })
        .then(response => response.text())
        .then(data => {
            if (data.trim() === "success") {
                alert("✅ Class teacher assigned successfully!");
                location.reload();  // Refresh the page to reflect changes
            } 
            else if(data.trim() === "alreadyAssigned"){
            		alert("⚠️ Selected teacher is already assigned to a class.");
            }
            else {
                alert("❌ Error assigning teacher. Try again.");
            }
        })
        .catch(error => console.error("Error:", error));
    });
});

</script>
<%@ include file="/views/common/footer.jsp" %>
</body>
</html>
