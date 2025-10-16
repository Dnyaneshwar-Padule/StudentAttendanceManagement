<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.attendance.models.LeaveApplication" %>
<%@ page import="com.attendance.models.User" %>
<%@ page import="com.attendance.dao.UserDao" %>
<%@ page import="com.attendance.dao.impl.UserDaoImpl" %>
<%@ include file="/views/common/header.jsp"%>

<%
	UserDao userDao = new UserDaoImpl(); 
    List<LeaveApplication> leaveList = (List<LeaveApplication>) request.getAttribute("leaveList");
%>

<html>
<head>
<meta charset="UTF-8">
 <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pending Leave Requests</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        .leave-table th, .leave-table td {
            vertical-align: middle;
            text-align: center;
        }
        .profile-img {
            width: 60px;
            height: 60px;
            border-radius: 50%;
            object-fit: cover;
        }
        .action-btn {
            padding: 6px 14px;
        }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">
<main class="flex-grow-1">
<div class="container mt-5">
    <h3 class="mb-4 text-center">Pending Leave Requests</h3>

    <table class="table table-bordered table-hover shadow-sm leave-table">
        <thead class="table-dark">
            <tr>
                <th>Student Image</th>
                <th>Name</th>
                <th>Action</th>
            </tr>
        </thead>
        <tbody>
        <%
            if (leaveList != null && !leaveList.isEmpty()) {
                for (LeaveApplication leave : leaveList) {
                    // assuming LeaveApplication has getStudent()
                    User student =  userDao.getById( leave.getStudentId() ); 
                    if(student != null) {
        %>
            <tr>
               <td style="display: flex; justify-content: center; align-items: center;">
    <img src="<%= request.getContextPath() + "/data/studentFaces/" + student.getUserId() + ".jpg" %>" 
         class="profile-img"
         onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/data/studentFaces/default-face.jpg';"
         alt="Student Face"
         style="width: 60px; height: 60px; border-radius: 50%;">
</td>

                <td><%= student.getFullName() %></td>
                <td>
                    <a href="<%=request.getContextPath()%>/review-leave-application?leave_id=<%= leave.getLeaveId() %>" class="btn btn-primary action-btn">Review</a>
                </td>
            </tr>
        <%
                }}
            } else {
        %>
            <tr>
                <td colspan="3" class="text-center text-muted">No pending leave requests found.</td>
            </tr>
        <%
            }
        %>
        </tbody>
    </table>
</div>
</main>

<%@ include file="/views/common/footer.jsp"%>
</body>
</html>


