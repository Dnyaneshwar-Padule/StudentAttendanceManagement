<%@page import="com.attendance.constants.Role"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/views/common/header.jsp" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
<!-- Bootstrap CSS -->
    <title>Enrollment Requests - Admin</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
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

        <!-- Tabs for Student, Teacher, HOD -->
        <ul class="nav nav-tabs flex-wrap" id="enrollmentTabs" role="tablist">
            <li class="nav-item">
                <a class="nav-link ${selectedRole == 'Student' ? 'active' : ''}" data-role="Student" id="student-tab" href="#">Student</a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${selectedRole == 'Teacher' ? 'active' : ''}" data-role="Teacher" id="teacher-tab" href="#">Teacher</a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${selectedRole == 'HOD' ? 'active' : ''}" data-role="HOD" id="hod-tab" href="#">HOD</a>
            </li>
        </ul>

        <div class="tab-content" id="enrollmentTabsContent">
            <!-- Student Enrollment Requests -->
            <div class="tab-pane fade ${selectedRole == 'Student' ? 'show active' : ''}" id="student" role="tabpanel">
                <div class="table-responsive mt-3">
                    <table id="studentTable" class="table table-bordered text-center">
                        <thead class="table-dark">
                            <tr>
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

            <!-- HOD Enrollment Requests -->
            <div class="tab-pane fade ${selectedRole == 'HOD' ? 'show active' : ''}" id="hod" role="tabpanel">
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
                            <c:forEach var="enrollmentRequest" items="${hodRequests}">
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

    
    <!-- Include full jQuery and Bootstrap JS for tab functionality and AJAX -->
    <script src="https://code.jquery.com/jquery-3.5.1.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.2/dist/js/bootstrap.bundle.min.js"></script>
    
    <script>
    $(document).ready(function(){
        // When a tab is clicked, reload the page with the selected role and current status filter.
        $("#enrollmentTabs a").click(function(e){
            e.preventDefault();
            var role = $(this).data("role");
            var status = $("#statusFilter").val();
            
            <% if (currentUserRole.equals(Role.PRINCIPAL) ){%>
		            window.location.href = "${pageContext.request.contextPath}/principal/enrollment-requests?role=" + role + "&status=" + status;            
            <%} else {%> 
		            window.location.href = "${pageContext.request.contextPath}/admin/enrollment-requests?role=" + role + "&status=" + status;
            <%}%>
            
        });
    
        // When the status filter changes, reload the page with the current tab's role and the new status.
        $("#statusFilter").change(function(){
            var status = $(this).val();
            var role = $("#enrollmentTabs a.active").data("role");
            
            <% if (currentUserRole.equals(Role.PRINCIPAL) ){%>
	            window.location.href = "${pageContext.request.contextPath}/principal/enrollment-requests?role=" + role + "&status=" + status;
    		<%} else {%> 
	            window.location.href = "${pageContext.request.contextPath}/admin/enrollment-requests?role=" + role + "&status=" + status;
    		<%}%>
            
        });
    
        // Handle the update status button click with an AJAX call.
        $(".update-status").click(function() {
            var button = $(this);
            var requestId = button.data("request-id");
            var newStatus = button.closest("tr").find(".status-dropdown").val();

            console.log("Updating Request ID:", requestId, "New Status:", newStatus); // Debugging

            $.ajax({
                type: "POST",                
                	<% if (currentUserRole.equals(Role.PRINCIPAL) ){%>
		                url: "${pageContext.request.contextPath}/principal/update-enrollment-request",
    				<%} else {%> 
		                url: "${pageContext.request.contextPath}/admin/update-enrollment-request",
    				<%}%>
                data: {
                    request_id: requestId,
                    status: newStatus
                },
                success: function(response) {
                    console.log("Server Response:", response); // Debugging
                    if($.trim(response) === "success") {
                        alert("Enrollment request updated successfully.");
                        location.reload();
                    } else {
                        alert("Failed to update enrollment request.");
                    }
                },
                error: function(xhr, status, error) {
                    console.error("AJAX Error:", error, xhr.responseText);
                    alert("Error: " + xhr.responseText);
                }
            });
        });

    });
    
    document.getElementById("searchButton").addEventListener("click", function () {
        let input = document.getElementById("searchInput").value.toLowerCase();
        let activeTab = document.querySelector("#enrollmentTabs .nav-link.active").dataset.role;

        let tableId = "";
        if (activeTab === "Student") {
            tableId = "#studentTable";
        } else if (activeTab === "Teacher") {
            tableId = "#teacherTable";
        } else if (activeTab === "HOD") {
            tableId = "#hodTable";
        }

        let rows = document.querySelectorAll(`${tableId} tbody tr`);

        rows.forEach(row => {
            let name = row.cells[0].textContent.toLowerCase(); // Name column (common for all)
            let searchMatch = name.includes(input);

            // If the tab is Student, check Enrollment Number (2nd column)
            if (activeTab === "Student") {
                let enrollmentNo = row.cells[1].textContent.toLowerCase();
                searchMatch = searchMatch || enrollmentNo.includes(input);
            }

            // If the tab is Teacher or HOD, check Phone Number (2nd column)
            if (activeTab === "Teacher" || activeTab === "HOD") {
                let phone = row.cells[1].textContent.toLowerCase();
                searchMatch = searchMatch || phone.includes(input);
            }

            // Show or hide rows based on the search match
            row.style.display = searchMatch ? "" : "none";
        });
    });



    </script>
    
<%@ include file="/views/common/footer.jsp" %>
</body>
</html>
