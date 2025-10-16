<%@page import="org.eclipse.tags.shaded.org.apache.regexp.REUtil"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    <%@ page import="com.attendance.models.User, com.attendance.models.LeaveApplication" %>
<%@ include file="/views/common/header.jsp"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>Review Leave Application </title>

</head>
<body class="d-flex flex-column min-vh-100">
<main class="flex-grow-1">
<%
    User student = (User) request.getAttribute("student");
    LeaveApplication leave = (LeaveApplication) request.getAttribute("leave");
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
            					window.location.href = '<%=request.getContextPath()%>/<%=SessionUtil.getUser(request).getRole().toLowerCase()%>/leave-applications';
							 // Replace with your actual home page
            				}
        				});
    				</script>
					<%
					}
					%>
					
					<%
					if (request.getAttribute("error") != null) {
					%>
					<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
					<script>
        				Swal.fire({
            				icon: 'success',
            				title: 'Failure',
            				text: '<%=request.getAttribute("error").toString().replace("'", "\\'")%>',
            				confirmButtonText: 'Ok',
            				allowOutsideClick: false
        				}).then((result) => {
            				if (result.isConfirmed) {
                				//window.location.href = '';
                				// Replace with your actual home page
            				}
        				});
    				</script>
					<%
					}
					%>


<div class="container" style="max-width: 700px; margin-top: 50px;">
    <div class="card shadow" style="padding: 30px; border-radius: 12px;">
        <div style="display: flex; flex-direction: column; align-items: center; text-align: center;">
    <img 
        src="<%= request.getContextPath() + "/data/studentFaces/" + student.getUserId() + ".jpg" %>"
        onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/data/studentFaces/default-face.jpg';"
        alt="Student Photo"
        style="width: 100px; height: 100px; border-radius: 50%; object-fit: cover; box-shadow: 0 4px 10px rgba(0,0,0,0.1);" />
    
    <h3 style="margin-top: 15px;"><%= student.getFullName() %></h3>
</div>


        <div class="mt-4">
            <p><strong>Start Date:</strong> <%= leave.getStartDate() %></p>
            <p><strong>End Date:</strong> <%= leave.getEndDate() %></p>
            <% if (leave.getRemarks() != null && ! leave.getRemarks().isEmpty() ){ %>
            <p><strong>Student Remark:</strong> <%= leave.getRemarks() %></p>
            <%} %>
            <div class="mt-3">
    <label><strong>Reason:</strong></label>
    <div style="border: 1px solid #ddd; padding: 10px; max-height: 200px; overflow-y: auto; border-radius: 8px; background-color: #f9f9f9;">
        <%= leave.getReason() %>
    </div>
</div>

        </div>

        <form action="<%=request.getContextPath()%>/processLeaveApproval" method="post">
            <input type="hidden" name="leave_id" value="<%= leave.getLeaveId() %>"/>

            <div class="form-group mt-3">
                <label for="remarks">
                	<strong>Remarks (optional):</strong>
                </label>
                <textarea name="remarks" class="form-control" rows="3" placeholder="Add any remarks..."></textarea>
            </div>

            <div class="d-flex justify-content-between mt-4">
                <button type="submit" name="action" value="approve" class="btn btn-success">
                    <i class="fa fa-check"></i> Approve
                </button>
                <button type="submit" name="action" value="reject" class="btn btn-danger">
                    <i class="fa fa-times"></i> Reject
                </button>
            </div>
        </form>
    </div>
</div>
</main>
<%@ include file="/views/common/footer.jsp"%>

</body>
</html>