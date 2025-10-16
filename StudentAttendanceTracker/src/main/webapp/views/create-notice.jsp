<%@page import="com.attendance.utils.SessionUtil"%>
<%@page import="com.attendance.models.User"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ include file="/views/common/header.jsp" %>
<!DOCTYPE html>
<html>
<% 
	User user =  SessionUtil.getUser(request);
%>
<head>
<meta charset="UTF-8">
<title><%=user.getRole()%> - Create notice</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

<!-- Tailwind CSS CDN -->
<link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">

<!-- Font Awesome CDN -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

<style>
    .rotate-icon {
        transition: transform 0.3s ease;
    }
    .rotate-icon.rotated {
        transform: rotate(180deg);
    }
    
</style>

</head>
<body class="d-flex flex-column min-vh-100">
<main class="flex-grow-1 container">

			
				<%
					if (request.getAttribute("success") != null) {
					%>
					<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
					
					<script>
        				Swal.fire({
            				icon: 'success',
            				title: 'Success',
            				text: '<%=request.getAttribute("success").toString().replace("'", "\\'")%>',
            				confirmButtonText: 'Ok',
            				allowOutsideClick: false
        				}).then((result) => {
            				if (result.isConfirmed) {
                				window.location.href = '<%=request.getContextPath()%>/<%=user.getRole().toLowerCase()%>/create-notice'; // Replace with your actual home page
            				}
        				});
    				</script>
					<%}%>
			

<div class="card shadow-sm my-4">
    <div class="card-body">
        <h4 class="card-title mb-4">Create New Notice</h4>

        <form action="${pageContext.request.contextPath}/<%=user.getRole().toLowerCase()%>/create-notice" method="post">
			<input type="hidden" id="action" name="action" value="save">
            <!-- Title -->
            <div class="mb-3">
                <label for="title" class="form-label">Title</label>
                <input type="text" name="title" id="title" class="form-control" maxlength="255" required placeholder="Enter a title">
            </div>

            <!-- Message -->
            <div class="mb-3">
                <label for="message" class="form-label">Message</label>
                <textarea name="message" id="message" rows="4" class="form-control" maxlength="1512" required placeholder="Write your message..."></textarea>
            </div>

            <!-- Target Role Dropdown -->
            <c:choose>
                <c:when test="${user.getRole() == 'Principal'}">
                    <div class="mb-3">
                        <label for="targetRole" class="form-label">Send To:</label>
                        <select name="targetRole" id="targetRole" class="form-select" required>
                            <option disabled selected value="">-- Select Target --</option>
                            <option value="All">All</option>
                            <option value="Teacher">Staff</option>
                            <option value="Student">Students</option>
                        </select>
                    </div>
                </c:when>

                <c:when test="${user.getRole() == 'HOD'}">
                    <div class="mb-3">
                        <label for="targetRole" class="form-label">Send To:</label>
                        <select name="targetRole" id="targetRole" class="form-select" required>
                            <option disabled selected value="">-- Select Target --</option>
                            <option value="All">All</option>
                            <option value="Teacher">Teachers</option>
                            <option value="Student">Students</option>
                        </select>
                    </div>
                </c:when>

                <c:when test="${user.getRole() == 'Teacher'}">
                    <!-- Teacher can only send to students -->
                    <input type="hidden" name="targetRole" value="Student" />
                    <div class="mb-3">
                        <label for="classId" class="form-label">Send To (Class)</label>
                        <select name="classId" id="classId" class="form-select" required>
                            <option disabled selected value="">-- Select Class --</option>
                            <c:forEach var="cls" items="${teacherClasses}">
                                <option value="${cls.getId()}">${cls.getClassName()}</option>
                            </c:forEach>
                        </select>
                    </div>
                </c:when>
            </c:choose>

            <!-- Submit Button -->
            <div class="text-end">
                <button type="submit" class="btn btn-primary">Send Notice</button>
            </div>
        </form>
    </div>
</div>

<!-- Notification List -->
<div class="mt-5">
    <h3 class="mb-3">Previous Notices</h3>
	<h6 class="mb-3">Displaying Notifications from the Past 5 Months Only</h6>
    <c:forEach var="notice" items="${notificationList}">
        <div class="card mb-3 shadow-sm">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <h5 class="card-title mb-1">${notice.title}</h5>
                        <small class="text-muted">Sent on: ${notice.createdAt}</small>
                    </div>
					<button class="btn btn-sm btn-outline-primary toggle-btn" type="button"
    					data-bs-toggle="collapse" 
    					data-bs-target="#collapse-${notice.notificationId}" 
    					aria-expanded="false" 
    					aria-controls="collapse-${notice.notificationId}">
    					<i class="fa-solid fa-chevron-down rotate-icon" id="icon-${notice.notificationId}"></i>
					</button>

                </div>

                <div class="collapse mt-3" id="collapse-${notice.notificationId}">
                    <p class="mt-2 mb-2"><strong>Message:</strong></p>
                    <div class="p-2 bg-light rounded border">
                        <pre class="m-0" style="white-space: pre-wrap;">${notice.message}</pre>
                    </div>

                    <div class="d-flex justify-content-between align-items-center mt-3">
                        <small class="text-muted">
                            From: ${notice.role} (User ID: ${notice.senderId})<br/>
                            Sent to: ${notice.targetRole}
                            <c:if test="${notice.departmentId > 0}"> | Dept. Name: ${departmentDao.getDepartmentById(notice.departmentId).getDepartmentName()}</c:if>
                            <c:if test="${notice.classId > 0}"> | Class Name: ${classDao.getClassById(notice.classId).getClassName()}</c:if>
                        </small>

                        <!-- Delete Button -->
					<form onsubmit="deleteNotice(event, ${notice.notificationId})" class="m-0">
    						<button type="submit" class="btn btn-sm btn-danger">
       							 <i class="fa fa-trash"></i> Delete
    						</button>
					</form>
                    </div>
                </div>
            </div>
        </div>
    </c:forEach>
</div>
</main>

<script>

function deleteNotice(event, notificationId) {
    event.preventDefault(); // Prevent form submission

    // Optional: Ask for confirmation
    Swal.fire({
        title: "Are you sure?",
        text: "This notice will be permanently deleted.",
        icon: "warning",
        showCancelButton: true,
        confirmButtonText: "Yes, delete it!"
    }).then((result) => {
        if (result.isConfirmed) {
            fetch('<%=request.getContextPath()%>/<%=user.getRole().toLowerCase()%>/create-notice', 
            	{
                	method: 'POST',
                	headers: {
                    	'Content-Type': 'application/x-www-form-urlencoded'
                	},
                	body: 'notificationId=' + notificationId + '&action=delete'
            })
            .then(response => response.text())
            .then(data => {
            	
                if (data.trim() === "success") {
                    // Remove the card from the DOM
                    const card = document.querySelector('#collapse-' + notificationId).closest('.card');
                    card.remove();

                    Swal.fire("Deleted!", "The notice has been deleted.", "success");
                } else {
                    Swal.fire("Error", "Failed to delete the notice.", "error");
                }
            })
            .catch(err => {
                console.error(err);
                Swal.fire("Error", "Something went wrong.", "error");
            });
        }
    });
}

    document.addEventListener('DOMContentLoaded', function () {
        document.querySelectorAll('.collapse').forEach(collapseEl => {
            const id = collapseEl.id;
            const icon = document.querySelector('#icon-' + id.split('-')[1]);

            collapseEl.addEventListener('shown.bs.collapse', () => {
                icon.classList.remove('fa-chevron-down');
                icon.classList.add('fa-chevron-up');
            });

            collapseEl.addEventListener('hidden.bs.collapse', () => {
                icon.classList.remove('fa-chevron-up');
                icon.classList.add('fa-chevron-down');
            });
        });
    });
</script>
<%@ include file="/views/common/footer.jsp"%>
</body>
</html>