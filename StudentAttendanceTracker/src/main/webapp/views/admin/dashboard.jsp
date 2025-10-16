<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ include file="/views/common/header.jsp" %>


<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin | Dashboard</title>

    <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
	<!-- Tailwind CSS CDN -->
	<link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
	<!-- Font Awesome CDN -->
	<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
</head>


<div class="min-h-screen bg-gray-100 p-6 pt-24">
    <!-- Welcome Section -->
    <div class="mb-8">
        <h1 class="text-3xl font-bold text-gray-800">Welcome, ${adminName}!</h1>
       <%
    java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
    String formattedDate = java.time.LocalDate.now().format(formatter);
%>
<p class="text-gray-600">Today is <%= formattedDate %></p>

    </div>

    <!-- Overview Cards -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-12">
        <!-- Total Students -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-user-graduate text-4xl text-blue-500 mr-4"></i>
                <div>
                    <h2 class="text-xl font-semibold text-gray-700">${totalStudents}</h2>
                    <p class="text-gray-500">Total Students</p>
                </div>
            </div>
        </div>
        <!-- Total Teachers -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-chalkboard-teacher text-4xl text-green-500 mr-4"></i>
                <div>
                    <h2 class="text-xl font-semibold text-gray-700">${totalTeachers}</h2>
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
        <!-- Total Classes -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-building text-4xl text-indigo-500 mr-4"></i>
                <div>
                    <h2 class="text-xl font-semibold text-gray-700">${totalClasses}</h2>
                    <p class="text-gray-500">Total Classes</p>
                </div>
            </div>
        </div>
        <!-- Total Subjects -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-book-open text-4xl text-yellow-500 mr-4"></i>
                <div>
                    <h2 class="text-xl font-semibold text-gray-700">${totalSubjects}</h2>
                    <p class="text-gray-500">Total Subjects</p>
                </div>
            </div>
        </div>
        <!-- Total Active Users -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center">
                <i class="fas fa-users text-4xl text-red-500 mr-4"></i>
                <div>
                    <h2 class="text-xl font-semibold text-gray-700">${totalActiveUsers}</h2>
                    <p class="text-gray-500">Active Users</p>
                </div>
            </div>
        </div>
    </div>

    <!-- Dashboard Sections -->
    <div class="grid grid-cols-1 gap-6">
        <!-- Manage Users -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-users-cog text-2xl text-blue-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Manage Users</h3>
            </div>
            <p class="text-gray-600 mb-2">View, search, and manage all user accounts and pending enrollment requests.</p>
            <a href="${pageContext.request.contextPath}/admin/manage-users" class="text-blue-600 hover:underline font-medium">Go to User Management</a>
        </div>

        <!-- Departments & Classes -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-building text-2xl text-green-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Departments & Classes</h3>
            </div>
            <p class="text-gray-600 mb-2">Manage departments and classes, and assign class teachers.</p>
            <a href="${pageContext.request.contextPath}/departments" class="text-green-600 hover:underline font-medium">Manage Departments</a>
        </div>

        <!-- Subject Management -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-book text-2xl text-yellow-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Subject Management</h3>
            </div>
            <p class="text-gray-600 mb-2">Add, update, or delete subjects, and assign them to departments.</p>
            <a href="${pageContext.request.contextPath}/subjects" class="text-yellow-600 hover:underline font-medium">Manage Subjects</a>
        </div>

        <!-- Enrollment Requests -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-check-double text-2xl text-purple-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">Enrollment Requests</h3>
            </div>
            <p class="text-gray-600 mb-2">Approve or reject enrollment requests from users.</p>
            <a href="${pageContext.request.contextPath}/admin/enrollment-requests" class="text-purple-600 hover:underline font-medium">View Requests</a>
        </div>

        <!-- Notices / Announcements -->
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-utensils text-3xl text-green-500"></i>

                <h3 class="text-xl font-semibold text-gray-800">Schedule Recess</h3>
            </div>
            <p class="text-gray-600 mb-2">Add, Delete Recess</p>
            <a href="${pageContext.request.contextPath}/admin/recess" class="text-indigo-600 hover:underline font-medium">Manage Recess Time</a>
        </div>

        <!-- System Settings 
        <div class="bg-white rounded-xl shadow-lg p-6">
            <div class="flex items-center gap-4 mb-4">
                <i class="fas fa-cogs text-2xl text-red-600"></i>
                <h3 class="text-xl font-semibold text-gray-800">System Settings</h3>
            </div>
            <p class="text-gray-600 mb-2">Configure academic years, semesters, and perform system backups.</p>
            <a href="${pageContext.request.contextPath}/admin/settings" class="text-red-600 hover:underline font-medium">Go to Settings</a>
        </div>
        -->
        
    </div>
</div>

<%@ include file="/views/common/footer.jsp" %>
