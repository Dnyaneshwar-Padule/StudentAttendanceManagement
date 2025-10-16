<%@page import="com.attendance.constants.Role"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/views/common/header.jsp" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Enrollment Requests - HOD</title>



    <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
	
	<style>
    .student-face {
        width: 50px; /* Set a fixed width */
        height: 50px; /* Set a fixed height */
        object-fit: cover; /* Ensures the image is properly cropped */
        border-radius: 50%; /* Makes the image rounded */
    }
    th:first-child,
td:first-child {
    min-width: 70px; /* or whatever works best for your image size */
    width: 80px;
}
</style>
</head>
<body class="d-flex flex-column min-vh-100">



<% String currentUserRole = SessionUtil.getUser(request).getRole(); %>

<main class="flex-grow-1">
    <div class="container mt-4">
        <h2 class="text-center">Enrollment Requests</h2>

        <!-- Search Box -->
        <div class="row mb-3 mt-5 justify-content-center">
            <div class="col-12 col-sm-8 col-md-6 col-lg-4">
                <div class="d-flex">
                    <input type="text" id="searchInput" class="form-control" placeholder="Search by Name, Enrollment No, or Phone">
                    <button id="searchButton" class="btn btn-primary ms-2">Search</button>
                </div>
            </div>
        </div>

        <!-- Status Filter Dropdown -->
        <div class="row mb-3">
            <div class="col-12 col-md-3">
                <label for="statusFilter" class="fw-bold">Status:</label>
                <select id="statusFilter" class="form-control">
                    <option value="All" ${selectedStatus == 'All' ? 'selected="selected"' : ''}>All</option>
                    <option value="Pending" ${selectedStatus == 'Pending' ? 'selected="selected"' : ''}>Pending</option>
                    <option value="Approved" ${selectedStatus == 'Approved' ? 'selected="selected"' : ''}>Approved</option>
                    <option value="Rejected" ${selectedStatus == 'Rejected' ? 'selected="selected"' : ''}>Rejected</option>
                </select>
            </div>
        </div>

        <!-- Tabs for Student and Teacher -->
        <ul class="nav nav-tabs flex-wrap" id="enrollmentTabs" role="tablist">
            <li class="nav-item">
                <a class="nav-link ${selectedRole == 'Student' ? 'active' : ''}" data-role="Student" id="student-tab" href="#">Student</a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${selectedRole == 'Teacher' ? 'active' : ''}" data-role="Teacher" id="teacher-tab" href="#">Teacher</a>
            </li>
        </ul>

        <div class="tab-content" id="enrollmentTabsContent">
            <!-- Student Enrollment Requests -->
            <div class="tab-pane fade ${selectedRole == 'Student' ? 'show active' : ''}" id="student" role="tabpanel">
                <div class="table-responsive mt-3">
                    <table id="studentTable" class="table table-bordered text-center">
                        <thead class="table-dark">
                            <tr>
                                <th>Face</th>
                                <th>Name</th>
                                <th>Enrollment No</th>
                                <th>Class</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="enrollmentRequest" items="${studentRequests}">
                                <tr>
                            	   <td>
                                        <img src="${pageContext.request.contextPath}/data/studentFaces/${enrollmentRequest.getStudentEnrollment().getStudentId()}.jpg"
                                             onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/data/studentFaces/default-face.jpg';"
                                             class="rounded-circle student-face" alt="Student Face">
                                    </td>
                                    <td>${enrollmentRequest.getUser().getFullName()}</td>
                                    <td>${enrollmentRequest.getStudentEnrollment().getEnrollmentId()}</td>
                                    <td>${enrollmentRequest.getClassEntity().getClassName()}</td>
                                    <td>
                                        <select class="form-select status-dropdown" data-request-id="${enrollmentRequest.requestId}">
                                            <option value="Pending" <c:if test="${enrollmentRequest.getRequestStatus() eq 'Pending'}">selected="selected"</c:if>>Pending</option>
                                            <option value="Approved" <c:if test="${enrollmentRequest.getRequestStatus() eq 'Approved'}">selected="selected"</c:if>>Approved</option>
                                            <option value="Rejected" <c:if test="${enrollmentRequest.getRequestStatus() eq 'Rejected'}">selected="selected"</c:if>>Rejected</option>
                                        </select>
                                    </td>
                                    <td>
                                        <button class="btn btn-primary btn-sm update-status" data-request-id="${enrollmentRequest.getRequestId()}">Update</button>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Teacher Enrollment Requests -->
            <div class="tab-pane fade ${selectedRole == 'Teacher' ? 'show active' : ''}" id="teacher" role="tabpanel">
                <div class="table-responsive mt-3">
                    <table class="table table-bordered text-center">
                        <thead class="table-dark">
                            <tr>
                                <th>Name</th>
                                <th>Phone No</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="enrollmentRequest" items="${teacherRequests}">
                                <tr>
                                    <td>${enrollmentRequest.getUser().getFullName()}</td>
                                    <td>${enrollmentRequest.getUser().getPhone()}</td>
                                    <td>
                                        <select class="form-select status-dropdown" data-request-id="${enrollmentRequest.requestId}">
                                            <option value="Pending" <c:if test="${enrollmentRequest.getRequestStatus() eq 'Pending'}">selected="selected"</c:if>>Pending</option>
                                            <option value="Approved" <c:if test="${enrollmentRequest.getRequestStatus() eq 'Approved'}">selected="selected"</c:if>>Approved</option>
                                            <option value="Rejected" <c:if test="${enrollmentRequest.getRequestStatus() eq 'Rejected'}">selected="selected"</c:if>>Rejected</option>
                                        </select>
                                    </td>
                                    <td>
                                        <button class="btn btn-primary btn-sm update-status" data-request-id="${enrollmentRequest.getRequestId()}">Update</button>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</main>

<script src="https://code.jquery.com/jquery-3.5.1.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.2/dist/js/bootstrap.bundle.min.js"></script>

<script>
$(document).ready(function(){
    $("#enrollmentTabs a").click(function(e){
        e.preventDefault();
        var role = $(this).data("role");
        var status = $("#statusFilter").val();
        window.location.href = "${pageContext.request.contextPath}/hod/enrollment-requests?role=" + role + "&status=" + status;
    });

    $("#statusFilter").change(function(){
        var status = $(this).val();
        var role = $("#enrollmentTabs a.active").data("role");
        window.location.href = "${pageContext.request.contextPath}/hod/enrollment-requests?role=" + role + "&status=" + status;
    });

    $(".update-status").click(function() {
        var button = $(this);
        var requestId = button.data("request-id");
        var newStatus = button.closest("tr").find(".status-dropdown").val();

        $.ajax({
            type: "POST",
            url: "${pageContext.request.contextPath}/hod/update-enrollment-request",
            data: { request_id: requestId, status: newStatus },
            success: function(response) {
                if($.trim(response) === "success") {
                    alert("Enrollment request updated successfully.");
                    location.reload();
                } else {
                    alert("Failed to update enrollment request.");
                }
            },
            error: function(xhr) {
                alert("Error: " + xhr.responseText);
            }
        });
    });
});

document.getElementById("searchButton").addEventListener("click", function () {
    let input = document.getElementById("searchInput").value.toLowerCase();
    let activeTab = document.querySelector("#enrollmentTabs .nav-link.active").dataset.role;

    let tableId = activeTab === "Student" ? "#studentTable" : "#teacherTable";
    let rows = document.querySelectorAll(`${tableId} tbody tr`);

    rows.forEach(row => {
        let searchMatch = false;

        if (activeTab === "Student") {
            let name = row.cells[1].textContent.toLowerCase();
            let enrollmentNo = row.cells[2].textContent.toLowerCase();
            searchMatch = name.includes(input) || enrollmentNo.includes(input);
        } else if (activeTab === "Teacher") {
            let name = row.cells[0].textContent.toLowerCase();
            let phone = row.cells[1].textContent.toLowerCase();
            searchMatch = name.includes(input) || phone.includes(input);
        }

        row.style.display = searchMatch ? "" : "none";
    });
});



</script>

<%@ include file="/views/common/footer.jsp" %>
</body>
</html>
