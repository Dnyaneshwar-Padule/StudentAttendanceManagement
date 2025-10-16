<%@ page import="com.attendance.models.User" %>
<%@ page import="com.attendance.utils.SessionUtil" %>
<%@ page import="java.lang.Boolean" %>
<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ include file="/views/common/header.jsp" %>
<!DOCTYPE html>
<html lang="en">

<%
    User student = (User) SessionUtil.getUser(request);
    Boolean eligible = (Boolean) request.getAttribute("canApplyForLeave") ;
    String eligibilityReason = (String) request.getAttribute("eligibilityReason");    	   
    String error = (String) request.getAttribute("error");
    String success = (String) request.getAttribute("success");
%>

<head>
    <meta charset="UTF-8">
    <title>Apply for Leave</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css" rel="stylesheet">
</head>
<body class="bg-light d-flex flex-column min-vh-100">
<main class="flex-grow-1">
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


<div class="container mt-5">
    <div class="row justify-content-center">
        <div class="col-lg-6 col-md-8 col-sm-10">
            <div class="card shadow-sm">
                <div class="card-header bg-success text-white text-center">
                    <h5 class="mb-0"><i class="bi bi-calendar-plus"></i> Leave Application</h5>
                </div>
                <div class="card-body">

                    <% if (success != null) { %>
                        <div class="alert alert-success d-flex align-items-center" role="alert">
                            <i class="bi bi-check-circle-fill me-2"></i>
                            <div><%= success %></div>
                        </div>
                    <% } %>

                    <% if (error != null) { %>
                        <div class="alert alert-danger d-flex align-items-center" role="alert">
                            <i class="bi bi-exclamation-triangle-fill me-2"></i>
                            <div><%= error %></div>
                        </div>
                    <% } %>

                    <% if ( eligible != null && !eligible) { %>
                        <div class="alert alert-warning d-flex align-items-center" role="alert">
                            <i class="bi bi-info-circle-fill me-2"></i>
                            <div><strong>Not Eligible:</strong> <%= eligibilityReason %></div>
                        </div>
                    <% } else { %>

                    <form method="post" action="<%= request.getContextPath() %>/student/apply-for-leave">
                        <div class="mb-3">
                            <label for="start_date" class="form-label">Start Date</label>
                            <input type="date" class="form-control" id="start_date" name="start_date" required>
                        </div>

                        <div class="mb-3">
                            <label for="end_date" class="form-label">End Date</label>
                            <input type="date" class="form-control" id="end_date" name="end_date" required>
                        </div>

                        <div class="mb-3">
                            <label for="reason" class="form-label">Leave Reason</label>
                            <textarea class="form-control" id="reason" inputmode="text"  maxlength="1512" name="reason" rows="4" placeholder="E.g. Sick leave, personal reason, emergency..." required></textarea>
                        </div>

                        <div class="mb-3">
                            <label for="remark" class="form-label">Remarks (Optional)</label>
                            <input type="text" class="form-control" id="remark" name="remark" placeholder="Any additional comment...">
                        </div>

                        <button type="submit" class="btn btn-success w-100">
                            <i class="bi bi-send-check me-1"></i> Submit Leave Request
                        </button>
                    </form>

                    <% } %>
                </div>
            </div>
        </div>
    </div>
</div>
</main>


<script>
    document.addEventListener("DOMContentLoaded", function () {
        const startDateInput = document.getElementById("start_date");
        const endDateInput = document.getElementById("end_date");

        const today = new Date();
        const todayStr = today.toISOString().split("T")[0];

        // Calculate date 10 days from today
        const maxStart = new Date();
        maxStart.setDate(today.getDate() + 10);
        const maxStartStr = maxStart.toISOString().split("T")[0];

        // Set min & max for start date
        startDateInput.setAttribute("min", todayStr);
        startDateInput.setAttribute("max", maxStartStr);

        // Update end date constraints dynamically when start date changes
        startDateInput.addEventListener("change", function () {
            const selectedStart = new Date(startDateInput.value);

            if (!startDateInput.value) {
                endDateInput.value = "";
                endDateInput.removeAttribute("min");
                endDateInput.removeAttribute("max");
                return;
            }

            const minEnd = new Date(selectedStart);
            const maxEnd = new Date(selectedStart);
            minEnd.setDate(minEnd.getDate() + 1);
            maxEnd.setDate(minEnd.getDate() + 10);

            const minEndStr = minEnd.toISOString().split("T")[0];
            const maxEndStr = maxEnd.toISOString().split("T")[0];

            endDateInput.setAttribute("min", minEndStr);
            endDateInput.setAttribute("max", maxEndStr);

            // If previously selected end date is now invalid, clear it
            if (endDateInput.value) {
                const currentEnd = new Date(endDateInput.value);
                if (currentEnd < minEnd || currentEnd > maxEnd) {
                    endDateInput.value = "";
                }
            }
        });
    });
</script>


<%@ include file="/views/common/footer.jsp" %>
</body>
</html>
