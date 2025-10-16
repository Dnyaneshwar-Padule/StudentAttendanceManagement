<%@page import="com.attendance.models.LeaveApplication"%>
<%@ page import="java.util.Date, java.text.SimpleDateFormat" %>
<%@ page import="java.util.Map"%>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@page import="com.attendance.models.Timetable"%>
<%@ include file="/views/common/header.jsp" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Student | Dashboard</title>



  <!-- Bootstrap CSS -->
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
  <!-- Bootstrap Icons -->
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons/font/bootstrap-icons.css">
  <!-- SweetAlert -->
  <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

  <style>
    .dashboard-card {
      border-radius: 16px;
      box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
      transition: transform 0.2s, box-shadow 0.2s;
      background: #fff;
      padding: 20px;
      text-align: center;
      height: 100%;
    }

    .dashboard-card:hover {
      transform: scale(1.02);
      box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
    }

    .card-icon {
      font-size: 3rem;
      margin-bottom: 10px;
    }

    .section-title {
      margin-top: 40px;
      font-weight: 600;
      color: #333;
    }

    .progress {
      height: 10px;
      border-radius: 5px;
    }

    .calendar {
      background: #f8f9fa;
      padding: 10px;
      border-radius: 10px;
      text-align: center;
    }

    .calendar .date-box {
      display: inline-block;
      width: 40px;
      height: 40px;
      line-height: 40px;
      margin: 2px;
      border-radius: 5px;
      font-weight: bold;
      cursor: pointer;
    }

    .present { background: #28a745; color: white; }
    .absent { background: #dc3545; color: white; }
    .leave { background: #ffc107; color: black; }

    @media (max-width: 576px) {
      .card-icon { font-size: 2.5rem; }
      .dashboard-card { padding: 15px; }
    }
  </style>
</head>
<body>

	<% 

  		Timetable currentLecture  = (Timetable)request.getAttribute("currentLecture") ;
   		String currentSubjectName = (String)request.getAttribute("currentSubjectName");
   		String currentTeacherName = (String)request.getAttribute("currentTeacherName");

   		Timetable nextLecture = (Timetable)request.getAttribute("nextLecture") ;
   		String nextSubjectName  = (String)request.getAttribute("nextSubjectName") ;
   		String nextTeacherName  = (String)request.getAttribute("nextTeacherName") ;
	
		String rank =  String.valueOf( (Integer) request.getAttribute("studentRank")); 
		String trophyColor = null;
		if(rank != null && ! rank.isEmpty()){
			if(rank.charAt(rank.length()-1) == '1'){
				rank = rank + "st";
				trophyColor = "warning";
			}
			else if( rank.charAt(rank.length()-1) == '2' ){
				rank = rank + "nd";
				trophyColor = "gray-400";
			}
			else if( rank.charAt(rank.length()-1) == '3' ){
				rank = rank + "rd";
				trophyColor =  "style='color: #cd7f32;'";
			}
			else{
				rank = rank + "th";
				trophyColor = "success";
			}
		}
	%>

  <div class="container py-5">

    <!-- Greeting and Date -->
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2 style="font-family: Arial, sans-serif;">
        Welcome, <%= request.getAttribute("studentName")%>!
      </h2>
      <div class="text-muted" style="font-size: 0.9rem;">
        <%= new SimpleDateFormat("EEEE, dd MMMM yyyy").format(new Date()) %>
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
          <p class="mt-2 text-gray-700"> <%=currentLecture.getStartTime()%> to <%=currentLecture.getEndTime() %> : <%=currentSubjectName%> <br> Teacher : <%=currentTeacherName %> <br> in Hall : <%=currentLecture.getRoom()%> </p>
        </div>
      <%}%>
      
      <% if(nextLecture != null ){ %> 
       <!-- Upcoming Class -->
        <div class="bg-white shadow-md rounded-2xl p-4">
          <div class="flex items-center gap-3 text-purple-600">
            <i class="fas fa-calendar-alt text-2xl"></i>
            <h3 class="text-lg font-semibold">Upcoming Lecture</h3>
          </div>
          <p class="mt-2 text-gray-700"> <%=nextLecture.getStartTime()%> : <%=nextSubjectName%>  <br> Teacher : <%= nextTeacherName %> <br> in Hall : <%=nextLecture.getRoom()%> </p>
        </div>
      <%}%>
    
    </div>
	    

    <!-- Attendance Overview -->
    <h4 class="section-title <%= (currentLecture == null && nextLecture == null) ? "" : "mt-5"%>">Attendance Overview</h4>
    <div class="row g-4">
      <%
  double attendanceProgress = (double) request.getAttribute("attendancePercentage"); // Or however you get it
  String progressBarColor = "success"; // Default or dynamically set
 
		if(attendanceProgress > 75){
			progressBarColor = "success";
		}
		else if(attendanceProgress > 45){
			progressBarColor = "warning";
		}
		else{
			progressBarColor = "danger";				
		}
  
%>
<div class="col-md-6">
  <div class="dashboard-card">
    <div class="card-icon text-success"><i class="bi bi-graph-up"></i></div>
    <h5>Attendance Percentage</h5>
    <p>Current Semester</p>
    <div class="progress">
      <div class="progress-bar bg-<%= progressBarColor %>" role="progressbar"
           style="width: <%= attendanceProgress %>%;" 
           aria-valuenow="<%= attendanceProgress %>" aria-valuemin="0" aria-valuemax="100">
      </div>
    </div>
    <p class="mt-2"><strong><%= String.format("%.2f", attendanceProgress) %>% Present</strong></p>
  </div>
</div>

      <div class="col-md-6">
        <div class="dashboard-card">
        
        <% if(rank.equalsIgnoreCase("3rd")){ %> 
          <div class="card-icon" <%=trophyColor%>><i class="bi bi-trophy-fill"></i></div>                
        <%}else {%>
          <div class="card-icon text-<%=trophyColor%>"><i class="bi bi-trophy-fill"></i></div>        
        <%} %>
        
          <h5>Class Rank</h5>
          <p>Based on Attendance</p>
          <h4><%=rank%> /${totalStudents}</h4>
          <p class="text-muted">Keep up the good work!</p>
        </div>
      </div>
    </div>


    <!-- Quick Access -->
    <h4 class="section-title">Quick Access</h4>
    <div class="row g-4">
      <div class="col-md-4">
        <div class="dashboard-card">
          <div class="card-icon text-info"><i class="bi bi-calendar-check"></i></div>
          <h5>View Attendance</h5>
          <p>See subject-wise attendance records.</p>
          <a href="${pageContext.request.contextPath}/student/view-attendance" class="btn btn-outline-success">Go</a>
        </div>
      </div>
      <div class="col-md-4">
        <div class="dashboard-card">
          <div class="card-icon text-danger"><i class="bi bi-envelope"></i></div>
          <h5>Apply for Leave</h5>
          <p>Submit a leave request easily.</p>
          <a href="${pageContext.request.contextPath}/student/apply-for-leave" class="btn btn-outline-warning">Apply</a>
        </div>
      </div>
      <div class="col-md-4">
        <div class="dashboard-card">
          <div class="card-icon text-primary"><i class="bi bi-megaphone"></i></div>
          <h5>Notices</h5>
          <p>Check latest updates & announcements.</p>
          <a href="${pageContext.request.contextPath}/notifications" class="btn btn-outline-primary">View</a>
        </div>
      </div>
    </div>

<!-- Today's Attendance Section -->
<%
  Map<String, String> attendanceToday = (Map<String, String>) request.getAttribute("todaysAttendanceSummary");
  if (attendanceToday != null && !attendanceToday.isEmpty()) {
%>
  <h4 class="section-title">Today's Attendance Summary</h4>
  <div class="row g-4">
    <%
      for (Map.Entry<String, String> entry : attendanceToday.entrySet()) {
        String subject = entry.getKey();
        String status = entry.getValue();
        String icon = "";
        String statusClass = "";

        if ("Present".equalsIgnoreCase(status)) {
          icon = "bi-check-circle-fill";
          statusClass = "text-success";
        } else if ("Absent".equalsIgnoreCase(status)) {
          icon = "bi-x-circle-fill";
          statusClass = "text-danger";
        } else {
          icon = "bi-exclamation-circle-fill";
          statusClass = "text-warning";
        }
    %>
      <div class="col-md-4">
        <div class="dashboard-card">
          <div class="card-icon <%= statusClass %>">
            <i class="bi <%= icon %>"></i>
          </div>
          <h5><%= subject %></h5>
          <p>Status: <span class="fw-bold <%= statusClass %>"><%= status %></span></p>
        </div>
      </div>
    <%
      } // end for
    %>
  </div>
<%
  } // end if
%>


<!-- Leave Request Progress Section -->
<%
    LeaveApplication studentLeave = (LeaveApplication) request.getAttribute("studentLeave");
    String leaveReviewedBy = (String) request.getAttribute("leaveReviewedBy");
    Double leaveProgress = (Double) request.getAttribute("leaveProgress");
    String leaveReviewerRole = (String)request.getAttribute("leaveReviewerRole");

    if (studentLeave != null) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
        String startDateFormatted = studentLeave.getStartDate().format(formatter);
        String endDateFormatted = studentLeave.getEndDate().format(formatter);
        String status = studentLeave.getStatus();
		String remarks = studentLeave.getRemarks();
        
        String iconClass = "bi-hourglass-split";
        String badgeClass = "bg-secondary";
        String badgeText = "Unknown";
        String cardTextClass = "text-secondary";
        String progressBarClass = "bg-secondary";
        String progressBarLabel = "In Progress";

        if(remarks != null && remarks.isEmpty()){
        	remarks = "(No remark.)";
        }
        
        
        if ("Pending".equalsIgnoreCase(status)) {
            iconClass = "bi-hourglass-split";
            badgeClass = "bg-warning text-dark";
            cardTextClass = "text-warning";
            progressBarClass = "bg-warning";
            badgeText = "Pending";
            progressBarLabel = "Waiting Approval";
        } else if ("Approved".equalsIgnoreCase(status)) {
            iconClass = "bi-check-circle-fill";
            badgeClass = "bg-success";
            cardTextClass = "text-success";
            progressBarClass = "bg-success";
            badgeText = "Approved";
            progressBarLabel = "Leave In Progress";
        } else if ("Rejected".equalsIgnoreCase(status)) {
            iconClass = "bi-x-circle-fill";
            badgeClass = "bg-danger";
            cardTextClass = "text-danger";
            progressBarClass = "bg-danger";
            badgeText = "Rejected";
            progressBarLabel = "Rejected by " + leaveReviewerRole;
        }

        if (leaveProgress == null) {
            leaveProgress = 0.0;
        }
%>
<h4 class="section-title">Leave Request Status</h4>
<div class="dashboard-card mb-4" style="height: 220px;">
    <div class="card-icon <%= cardTextClass %>">
        <i class="bi <%= iconClass %>"></i>
    </div>
    <h5>Leave from <%= startDateFormatted %> to <%= endDateFormatted %></h5>
    	<p>Status: 
    		<span class="fw-bold <%= cardTextClass %>">
        		<span class="badge <%= badgeClass %>"><%= badgeText %></span>
        			<% if (leaveReviewedBy != null && !"Pending".equalsIgnoreCase(status)) { %>
            			by <%= leaveReviewedBy %>
        			<% } if(status.equals("Rejected") && remarks != null){ %> 
        				<i 	class="bi bi-info-circle text-muted" 
          					data-bs-toggle="tooltip"
     						title="Remark by <%=leaveReviewedBy%> : <%=remarks%>">
     					</i>
        			<%}%>
    		</span>
    	</p>

    <div class="progress">
        <div class="progress-bar <%= progressBarClass %>" role="progressbar"
             style="width: <%= leaveProgress.intValue() %>%;" 
             aria-valuenow="<%= leaveProgress.intValue() %>" aria-valuemin="0" aria-valuemax="100">
            <%= progressBarLabel %>
        </div>
    </div>
</div>
<%
    }
%>

  </div>

  <!-- Optional SweetAlert Greeting -->
  <script>
    <% if (request.getAttribute("studentName") != null) { %>
      Swal.fire({
        icon: 'success',
        title: 'Welcome!',
        text: 'Glad to see you back, <%= request.getAttribute("studentName") %>!',
        timer: 2500,
        showConfirmButton: false
      });
    <% } %>
  </script>
</body>
</html>
<%@ include file="/views/common/footer.jsp" %>
