<%@page import="com.attendance.utils.SessionUtil"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<footer class="bg-dark text-light mt-5 pt-4 pb-3">
    <div class="container-fluid">
        <div class="row px-5">
            <!-- About Section -->
            <div class="col-md-5 mb-4">
                <h5 class="text-uppercase font-weight-bold">
                    <i class="fas fa-university mr-2"></i>Student Attendance Management
                </h5>
                <p class="text-light opacity-75 small">
                    A centralized system to manage student attendance efficiently across departments, classes, and subjects. Built with modern web technologies.
                </p>
            </div>
            
            <%
            	if(! SessionUtil.isLoggedIn(request)){
            %>
            <!-- Quick Links -->
            <div class="col-md-3 mb-4">
                <h6 class="text-uppercase">Quick Links</h6>
                <ul class="list-unstyled">
                    <li><a href="${pageContext.request.contextPath}/" class="text-light opacity-75"><i class="fas fa-home mr-1"></i> Home</a></li>
                    <li><a href="${pageContext.request.contextPath}/login" class="text-light opacity-75"><i class="fas fa-sign-in-alt mr-1"></i> Login</a></li>
                    <li><a href="${pageContext.request.contextPath}/register" class="text-light opacity-75"><i class="fas fa-user-plus mr-1"></i> Register</a></li>
                </ul>
            </div>
            <%} %>

            <!-- Support Section -->
            <div class="col-md-4 mb-4">
                <h6 class="text-uppercase">Support</h6>
                <ul class="list-unstyled">
                    <li><a href="#" class="text-light opacity-75"><i class="fas fa-question-circle mr-1"></i> Help Center</a></li>
                    <li><a href="#" class="text-light opacity-75"><i class="fas fa-envelope mr-1"></i> Contact Us</a></li>
                    <li><a href="${pageContext.request.contextPath}/aboutus" class="text-light opacity-75"><i class="fas fa-info-circle mr-1"></i> About Us</a></li>
                </ul>
            </div>
        </div>

        <hr class="bg-secondary mx-5">

        <div class="row text-center">
            <div class="col-12">
                <small class="text-light opacity-75">
                    &copy; <%= java.time.Year.now().getValue() %> Student Attendance Management System.
                    All rights reserved.
                </small>
            </div>
        </div>
    </div>
</footer>
