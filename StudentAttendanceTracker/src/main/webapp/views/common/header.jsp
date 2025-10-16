<%@page import="com.attendance.dao.impl.NotificationReadDaoImpl"%>
<%@page import="com.attendance.dao.NotificationReadDao"%>
<%@ page import="com.attendance.models.User" %>
<%@ page import="com.attendance.utils.SessionUtil" %>

<!-- Bootstrap & FontAwesome -->
<link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

<%
    User currentUser = SessionUtil.getUser(request);
	NotificationReadDao notificationReadDao = new NotificationReadDaoImpl();
	int notificationCnt = 0;
	if(currentUser != null && (! currentUser.getRole().equals("Admin")) ){
		notificationCnt = notificationReadDao.getUnreadCountForUser(currentUser);		
	}
%>

<style>
  .app-header {
    margin-top: 1rem; /* space below fixed nav (if any) */
    padding: 1rem 2rem;
    background-color: white;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  }
  .app-header h1 {
    margin: 0;
    font-weight: bold;
    font-size: 1.25rem;
  }
  .app-header .icon {
    font-size: 1.5rem;
    color: #333;
    cursor: pointer;
  }
  .app-header .icon:hover {
    color: #007bff;
  }
  
</style>

<header class="app-header d-flex justify-content-between align-items-center">
	<!-- If there is no user session, then show just 3 Options Student Attendance, Login & Register -->
	
    <h1>
      <% if (currentUser != null) { %>
  		<a href="${pageContext.request.contextPath}/login" class="text-decoration-none text-dark"> 
         Welcome, <font color="danger"> <%= currentUser.getFullName() %> </font> 
  		</a>
      <% } else { %>
  		<a href="${pageContext.request.contextPath}" class="text-decoration-none text-dark">
	        Student Attendance Management
  		 </a>
      <% } %>
    </h1>
  
<div class="d-flex align-items-center gap-3">
  <% if (currentUser == null) { %>
    <!-- Show Login & Register -->
    <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-sm">Login</a>
    <a href="${pageContext.request.contextPath}/register" class="btn btn-outline-primary btn-sm">Register</a>
  <% } else { %>
  
    <!-- Notification Icon -->
    <% if(! currentUser.getRole().equals("Admin")){ %>
  	<a href="${pageContext.request.contextPath}/notifications" title="Notifications" class="btn position-relative">
  		<i class="fas fa-bell icon"></i>
  		<% if (notificationCnt > 0){ %> 
  			<span class="position-absolute top-0 start-75 translate-middle badge rounded-pill bg-danger">
    			<%=notificationCnt%>
    			<span class="visually-hidden">unread messages</span>
  			</span>  		
  		<%}%>
	</a>
     <%}%>
    
    <!-- Profile Dropdown -->
    <div class="dropdown">
      <a class="nav-link dropdown-toggle" href="#" id="profileDropdown" role="button" data-bs-toggle="dropdown" aria-expanded="false" title="Profile">
        <i class="fas fa-user-circle icon"></i>
      </a>
      <ul class="dropdown-menu dropdown-menu-end" aria-labelledby="profileDropdown">
        <li>
          <a class="dropdown-item" href="${pageContext.request.contextPath}/profile">Profile</a>
        </li>
        <li>
          <a class="dropdown-item" href="${pageContext.request.contextPath}/updatePassword">Update Password</a>
        </li>
      </ul>
    </div>
    
    <!-- Logout Icon -->
    <a href="${pageContext.request.contextPath}/logout" title="Logout">
      <i class="fas fa-sign-out-alt icon"></i>
    </a>
  <% } %>
</div>

  
</header>
