<%@ page contentType="text/html; charset=UTF-8" language="java"%>
<%@ include file="/views/common/header.jsp"%>


<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Principal | Dashboard</title>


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
    // Date formatting logic
    java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
    String formattedDate = java.time.LocalDate.now().format(formatter);
%>

<div class="min-h-screen bg-gray-100 p-6 pt-24">
    <!-- 1. Welcome Section -->
    <div class="mb-8 flex flex-col md:flex-row items-center justify-between">
        <div>
            <h1 class="text-3xl font-bold text-gray-800">Welcome, ${principalName} !</h1>
            <p class="text-gray-600">Today is <%= formattedDate %></p>
        </div>
        
    </div>

    <!-- 2. Key Performance Indicators (KPIs) -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6 mb-12">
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
                    <p class="text-gray-500">Total Teachers</p>
                </div>
            </div>
        </div>
                <!-- Total HODs -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-user-tie text-4xl text-purple-500 mr-4"></i>
                <div>
                    <h2 class="text-xl font-semibold text-gray-700">${totalHODs}</h2>
                    <p class="text-gray-500">Total HODs</p>
                </div>
            </div>
        </div>
        
        <!-- Total Departments -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-building text-4xl text-indigo-500 mr-4"></i>
                <div>
                    <h2 class="text-2xl font-semibold text-gray-700">${totalDepartments}</h2>
                    <p class="text-gray-500">Total Departments</p>
                </div>
            </div>
        </div>
        <!-- Active Users -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-users text-4xl text-red-500 mr-4"></i>
                <div>
                    <h2 class="text-2xl font-semibold text-gray-700">${activeUsers}</h2>
                    <p class="text-gray-500">Active Users</p>
                </div>
            </div>
        </div>
        <!-- Pending Approvals -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-tasks text-4xl text-yellow-500 mr-4"></i>
                <div>
                    <h2 class="text-2xl font-semibold text-gray-700">${pendingEnrollmentRequests}</h2>
                    <p class="text-gray-500">Pending Approvals</p>
                </div>
            </div>
        </div>
    </div>

    <!-- 3. Pending Tasks and Requests -->
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-12">
        <!-- Enrollment Requests -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-check-double text-2xl text-purple-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Enrollment Requests</h3>
            </div>
            <ul class="list-disc list-inside text-gray-600">
                <li>Pending Enrollment Approvals: ${pendingEnrollmentRequests}</li>
            </ul>
            <a href="${pageContext.request.contextPath}/principal/enrollment-requests" class="text-purple-600 hover:underline font-medium mt-2 block">Review Requests</a>
        </div>
        
                <!-- System Notifications -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-bell text-2xl text-red-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Notice</h3>
            </div>
            <ul class="list-disc list-inside text-gray-600">
                <li>View or create new notice</li>
            </ul>
           <a href="${pageContext.request.contextPath}/principal/create-notice" class="text-purple-600 hover:underline font-medium mt-2 block">Review Notifications</a>
        </div>
        
    </div>

    

    <!-- 5. Quick Actions/Shortcuts -->
    <div class="mb-12">
        <h3 class="text-xl font-semibold text-gray-800 mb-4">Quick Actions</h3>
        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
            <a href="${pageContext.request.contextPath}/admin/enrollment-requests" class="bg-blue-500 text-white p-4 rounded-xl text-center hover:bg-blue-600">Approve/Reject Enrollment</a>
            <a href="${pageContext.request.contextPath}/departments" class="bg-green-500 text-white p-4 rounded-xl text-center hover:bg-green-600">Manage Departments</a>
            <a href="${pageContext.request.contextPath}/attendance-reports" class="bg-indigo-500 text-white p-4 rounded-xl text-center hover:bg-indigo-600">View Attendance Reports</a>
        </div>
    </div>
 	
    <!-- 6. Student and Teacher Management -->
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-12">
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-users text-2xl text-blue-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Manage Students</h3>
            </div>
            <p class="text-gray-600 mb-2">View, filter, and manage student records.</p>
            <a href="${pageContext.request.contextPath}/principal/manage-students" class="text-blue-600 hover:underline font-medium">Manage Students</a>
        </div>

        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-chalkboard-teacher text-2xl text-green-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Manage Teachers</h3>
            </div>
            <p class="text-gray-600 mb-2">View, filter, and manage teacher records.</p>
            <a href="${pageContext.request.contextPath}/principal/manage-teachers" class="text-green-600 hover:underline font-medium">Manage Teachers</a>
        </div>
    </div>
</div>

<%@ include file="/views/common/footer.jsp"%>
