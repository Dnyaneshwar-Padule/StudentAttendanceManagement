<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.attendance.models.StudentEnrollment" %>
<%@ page import="com.attendance.models.ClassEntity" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Objects" %>
<%@ page import="jakarta.servlet.http.HttpSession" %>
<%@ page import="jakarta.servlet.http.HttpServletRequest" %>
<%@ include file="/views/common/header.jsp" %>
<jsp:useBean id="student" scope="request" type="com.attendance.models.Student"/>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Student</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/bootstrap.min.css">
</head>
<body>


<div class="container mt-4">
    <div class="card">
        <div class="card-header bg-primary text-white">
            <h4>Edit Student Details</h4>
        </div>
        <div class="card-body">

            <!-- Success & Error Messages -->
            <% String successMessage = (String) session.getAttribute("successMessage");
               String errorMessage = (String) session.getAttribute("errorMessage");
               if (successMessage != null) { %>
                <div class="alert alert-success"><%= successMessage %></div>
                <% session.removeAttribute("successMessage");
               }
               if (errorMessage != null) { %>
                <div class="alert alert-danger"><%= errorMessage %></div>
                <% session.removeAttribute("errorMessage");
               }
            %>

            <form action="${pageContext.request.contextPath}/principal/edit-student" method="post">
                <input type="hidden" name="studentId" value="${student.getUserId()}">
                
                <!-- Name -->
                <div class="mb-3">
                    <label class="form-label">Full Name</label>
                    <input type="text" name="name" class="form-control" value="${student.getName()}" required>
                </div>

                <!-- Roll Number -->
                <div class="mb-3">
                    <label class="form-label">Roll Number</label>
                    <input type="number" name="rollNumber" class="form-control" value="${student.getStudentRollNumber()}" required>
                </div>

                <!-- Academic Year -->
                <div class="mb-3">
                    <label class="form-label">Academic Year</label>
                    <input type="text" name="academicYear" class="form-control" value="${student.getAcademicYear()}" required>
                </div>
					<!-- Class -->
					<div class="mb-3">
						<label class="form-label">Class</label> <select name="classId"
							class="form-control" required>
							<%
							List<ClassEntity> classList = (List<ClassEntity>) request.getAttribute("classes");
							int selectedClassId = student.getClassId(); // Get student's current classId
							if (classList != null) {
								for (ClassEntity classEntity : classList) {
									int classId = classEntity.getId();
									String className = classEntity.getClassName();
									String selected = (classId == selectedClassId) ? "selected" : "";
							%>
							<option value="<%=classId%>" <%=selected%>><%=className%></option>
							<%
							}
							}
							%>
						</select>
					</div>


					<!-- Status -->
                <div class="mb-3">
                    <label class="form-label">Status</label>
                    <select name="status" class="form-control" required>
                        <option value="Active" ${student.getEnrollmentRequestStatus() == 'Active' ? 'selected' : ''}>Active</option>
                        <option value="Inactive" ${student.getEnrollmentRequestStatus() == 'Inactive' ? 'selected' : ''}>Inactive</option>
                    </select>
                </div>

                <!-- Submit & Back Buttons -->
                <button type="submit" class="btn btn-success">Save Changes</button>
                <a href="${pageContext.request.contextPath}/principal/manage-students" class="btn btn-secondary">Cancel</a>
            </form>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/assets/js/bootstrap.bundle.min.js"></script>
<%@ include file="/views/common/footer.jsp" %>
</body>
</html>
