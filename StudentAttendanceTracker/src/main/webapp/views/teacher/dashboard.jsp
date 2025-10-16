<%@page import="com.attendance.models.Timetable"%>
<%@ include file="/views/common/header.jsp"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
	 <title>Teacher Dashboard</title>
 	 <script src="https://cdn.tailwindcss.com"></script>
 	 <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">

    <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
	<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
	
    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>
<body class="bg-gray-100 text-gray-800">


  
    	<%-- Display success message if any --%>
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
                				window.location.href = '<%=request.getContextPath()%>/login'; // Replace with your actual home page
            				}
        				});
    				</script>
					<%}%>

  <main class="p-6 space-y-6">


<%
    // Date Formatting
    java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
    String formattedDate = java.time.LocalDate.now().format(formatter);
    Boolean isClassTeacher = (Boolean)request.getAttribute("isClassTeacher");
    
   	Timetable currentLecture  = (Timetable)request.getAttribute("currentLecture") ;
   	String currentLectureSubject = (String)request.getAttribute("currentLectureSubject");

   	Timetable nextLecture = (Timetable)request.getAttribute("nextLecture") ;
   	String nextLectureSubject  = (String)request.getAttribute("nextLectureSubject") ;
%>

    <!-- Teaching Overview -->
    <section class="mt-5">
 <!-- 1. Welcome Section -->
    <div class="mb-8 flex flex-col md:flex-row items-center justify-between">
        <div>
            <h1 class="text-3xl font-bold text-gray-800">Welcome, ${teacherName}!</h1>
            <p class="text-gray-600">Today is <%= formattedDate %></p>
        </div>
    </div>      
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
      
      
      <% if(currentLecture != null) { %> 
       <!-- Upcoming Class -->
        <div class="bg-white shadow-md rounded-2xl p-4">
          <div class="flex items-center gap-3 text-purple-600">
           <i class="fas fa-clock text-2xl text-blue-500"></i>
            <h3 class="text-lg font-semibold">current Lecture</h3>
          </div>
          <p class="mt-2 text-gray-700"> <%=currentLecture.getStartTime()%>  to  <%=currentLecture.getEndTime() %> – <%=currentLectureSubject%> <br> in Hall : <%=currentLecture.getRoom()%> </p>
        </div>
      <%}%>
      
      <% if(nextLecture != null ){ %> 
       <!-- Upcoming Class -->
        <div class="bg-white shadow-md rounded-2xl p-4">
          <div class="flex items-center gap-3 text-purple-600">
            <i class="fas fa-calendar-alt text-2xl"></i>
            <h3 class="text-lg font-semibold">Upcoming Lecture</h3>
          </div>
          <p class="mt-2 text-gray-700"> <%=nextLecture.getStartTime()%> – <%=nextLectureSubject%> <br> in Hall : <%=nextLecture.getRoom()%> </p>
        </div>
      <%}%>
      
        <!-- Subjects Taught -->
        <div class="bg-white shadow-md rounded-2xl p-4">
          <div class="flex items-center gap-3 text-green-600">
            <i class="fas fa-book text-2xl"></i>
            <h3 class="text-lg font-semibold">Subjects Taught</h3>
          </div>
          <p class="mt-2 text-gray-700">${subjects}</p>
        </div>

		<% if(isClassTeacher != null && isClassTeacher ){ %>
        <!-- Total Students -->
        <div class="bg-white shadow-md rounded-2xl p-4">
          <div class="flex items-center gap-3 text-blue-600">
            <i class="fas fa-users text-2xl"></i>
            <h3 class="text-lg font-semibold">Total Students</h3>
          </div>
          <p class="mt-2 text-gray-700">${studentsCnt} Enrolled</p>
        </div>
		<%}%>

       
        
      </div>  
    </section>

    <!-- Quick Actions -->
    <section>
      <h2 class="text-lg font-semibold mb-2">Quick Actions</h2>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
        <!-- Mark Attendance -->
        <a href="${pageContext.request.contextPath}/teacher/take-attendance" class="bg-white rounded-2xl shadow-md p-4 text-center hover:bg-green-50 transition">
          <i class="fas fa-clipboard-check text-3xl text-green-600"></i>
          <p class="mt-2 font-medium">Mark Attendance</p>
        </a>

        <!-- View Reports -->
        <a href="#" class="bg-white rounded-2xl shadow-md p-4 text-center hover:bg-blue-50 transition">
          <i class="fas fa-chart-line text-3xl text-blue-600"></i>
          <p class="mt-2 font-medium">View Reports</p>
        </a>

		
		<% if(isClassTeacher != null && isClassTeacher ){ %>
        <!-- Student List -->
        <a href="${pageContext.request.contextPath}/teacher/manage-students" class="bg-white rounded-2xl shadow-md p-4 text-center hover:bg-yellow-50 transition">
          <i class="fas fa-user-graduate text-3xl text-yellow-500"></i>
          <p class="mt-2 font-medium">Student List</p>
        </a>

        <!-- Student Leave Applications  -->
        <a href="<%=request.getContextPath()%>/teacher/leave-applications" class="bg-white rounded-2xl shadow-md p-4 text-center hover:bg-purple-50 transition">
          <i class="fas fa-file-alt text-3xl text-red-500"></i>
          <p class="mt-2 font-medium">Leave Applications</p>
        </a>
        
        <!-- Student Enrollment Requests  -->
        <a href="${pageContext.request.contextPath}/teacher/enrollment-requests" class="bg-white rounded-2xl shadow-md p-4 text-center hover:bg-purple-50 transition">
<i class="fas fa-user-clock text-3xl text-yellow-400"></i>
          <p class="mt-2 font-medium">Enrollment Requests</p>
        </a>
        
        <!-- Class Schedular  -->
        <a href="${pageContext.request.contextPath}/classSchedular" class="bg-white rounded-2xl shadow-md p-4 text-center hover:bg-purple-50 transition">
			<i class="fas fa-calendar-days text-3xl text-orange-500"></i>
          <p class="mt-2 font-medium">Schedule Classes</p>
        </a>
        
		<%}%>
        
		
		<!-- Create notice  -->
        <a href="${pageContext.request.contextPath}/teacher/create-notice" class="bg-white rounded-2xl shadow-md p-4 text-center hover:bg-purple-50 transition">
<i class="fas fa-bullhorn text-3xl text-green-500"></i>
          <p class="mt-2 font-medium">Create Notice</p>
        </a>
		
      </div>
    </section>


  </main>

</body>
</html>

<%@ include file="/views/common/footer.jsp"%>