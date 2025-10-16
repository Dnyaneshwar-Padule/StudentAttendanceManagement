<%@ page contentType="text/html; charset=UTF-8" language="java"%>
<%@ include file="/views/common/header.jsp"%>
<%@page import="com.attendance.models.Timetable"%>


<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>HOD | Dashboard</title>


<!-- Tailwind CSS CDN -->
<link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">

<!-- Font Awesome CDN -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>


<%
    // Date Formatting
    java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
    String formattedDate = java.time.LocalDate.now().format(formatter);
  	Timetable currentLecture  = (Timetable)request.getAttribute("currentLecture") ;
   	String currentLectureSubject = (String)request.getAttribute("currentLectureSubject");

   	Timetable nextLecture = (Timetable)request.getAttribute("nextLecture") ;
   	String nextLectureSubject  = (String)request.getAttribute("nextLectureSubject") ;
%>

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

<div class="min-h-screen bg-gray-100 p-6 pt-24">
    <!-- 1. Welcome Section -->
    <div class="mb-8 flex flex-col md:flex-row items-center justify-between">
        <div>
            <h1 class="text-3xl font-bold text-gray-800">Welcome, ${hodName}!</h1>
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
    
    </div>

    <!-- 2. Key Performance Indicators (KPIs) -->
    <div class="grid grid-cols-1 sm:grid-cols-2 <%= (currentLecture == null && nextLecture == null) ? "" : "mt-5"%> lg:grid-cols-3 gap-6 mb-12">
        <!-- Total Students -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-user-graduate text-4xl text-blue-500 mr-4"></i>
                <div>
                    <h2 class="text-2xl font-semibold text-gray-700">${totalStudents}</h2>
                    <p class="text-gray-500">Total Students</p>
                </div>
            </div>
        </div>

        <!-- Total Teachers -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-chalkboard-teacher text-4xl text-green-500 mr-4"></i>
                <div>
                    <h2 class="text-2xl font-semibold text-gray-700">${totalTeachers}</h2>
                    <p class="text-gray-500">Total Faculty Members</p>
                </div>
            </div>
        </div>

        <!-- Total Subjects -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-book text-4xl text-indigo-500 mr-4"></i>
                <div>
                    <h2 class="text-2xl font-semibold text-gray-700">${totalSubjects}</h2>
                    <p class="text-gray-500">Total Subjects</p>
                </div>
            </div>
        </div>

        <!-- Pending Enrollment Approvals -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-user-check text-4xl text-yellow-500 mr-4"></i>
                <div>
                    <h2 class="text-2xl font-semibold text-gray-700">${pendingApprovals}</h2>
                    <p class="text-gray-500">Pending Enrollment Approvals</p>
                </div>
            </div>
        </div>
    </div>

    <!-- 3. Pending Tasks & Notifications -->
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-12">
    
        <!-- Take Attendance -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
             <i class="fas fa-clipboard-check text-2xl text-purple-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Take Attendance</h3>
            </div>
            <a href="${pageContext.request.contextPath}/hod/take-attendance" class="text-purple-600 hover:underline font-medium mt-2 block">Take Today's Attendance</a>
        </div>
        
        <!-- Enrollment Requests -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-user-plus text-2xl text-purple-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Pending Enrollment Requests</h3>
            </div>
            <a href="${pageContext.request.contextPath}/hod/enrollment-requests" class="text-purple-600 hover:underline font-medium mt-2 block">Review Requests</a>
        </div>

        <!-- Leave Requests -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-calendar-times text-2xl text-red-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Pending Leave Requests</h3>
            </div>
            <a href="${pageContext.request.contextPath}/hod/leave-applications" class="text-red-600 hover:underline font-medium mt-2 block">Manage Leave Requests</a>
        </div>

        <!-- Notifications -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-bell text-2xl text-yellow-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Notice</h3>
            </div>
            <a href="${pageContext.request.contextPath}/hod/create-notice" class="text-yellow-600 hover:underline font-medium mt-2 block">Create a notice</a>
        </div>
    </div>

    <!-- 4. Quick Actions -->
    <h3 class="text-xl font-semibold text-gray-800 mb-4">Quick Actions</h3>
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 mb-12">
        <a href="${pageContext.request.contextPath}/hod/enrollment-requests" class="bg-blue-500 text-white p-4 rounded-xl text-center hover:bg-blue-600">Approve/Reject Enrollment</a>
        <a href="${pageContext.request.contextPath}/hod/class-management" class="bg-green-500 text-white p-4 rounded-xl text-center hover:bg-green-600">Manage Classes</a>
        <a href="${pageContext.request.contextPath}/hod/attendance-reports" class="bg-indigo-500 text-white p-4 rounded-xl text-center hover:bg-indigo-600">View Attendance Reports</a>
        <a href="${pageContext.request.contextPath}/hod/manage-students" class="bg-yellow-500 text-white p-4 rounded-xl text-center hover:bg-yellow-600">Manage Students</a>
        <a href="${pageContext.request.contextPath}/hod/manage-teachers" class="bg-red-500 text-white p-4 rounded-xl text-center hover:bg-red-600">Manage Faculty</a>
        <a href="${pageContext.request.contextPath}/hod/create-notice" class="bg-purple-500 text-white p-4 rounded-xl text-center hover:bg-purple-600">Create Notices</a>
    </div>
</div>

<%@ include file="/views/common/footer.jsp"%>
