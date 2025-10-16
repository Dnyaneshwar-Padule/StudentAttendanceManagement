<%@page import="com.attendance.models.TeacherAssignment"%>
<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ include file="/views/common/header.jsp"%>
<%@ page import="java.util.List" %>
<%@ page import="com.attendance.models.Department" %>
<%@ page import="com.attendance.models.User" %>

<%
    List<Department> departments = (List<Department>) request.getAttribute("departments");
    List<TeacherAssignment> teachers = (List<TeacherAssignment>) request.getAttribute("teachers"); // Fetching all teachers
    String error = (String) request.getAttribute("error");
    String userRole = (String) session.getAttribute("role");
%>

<!DOCTYPE html>
<html lang="en">
<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Department Management</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

</head>
<body class="d-flex flex-column min-vh-100">
  <main class="flex-grow-1">

    <div class="container mt-4">
        <h2 class="text-center mb-4">Department Management</h2>

        <% if (error != null) { %>
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <%= error %>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        <% } %>

        <% if ("Admin".equals(userRole) || "Principal".equals(userRole)) { %>
            <div class="card mb-4">
                <div class="card-header">Add New Department</div>
                <div class="card-body">
                    <form action="departments" method="POST">
                        <input type="hidden" name="action" value="add">
                        <div class="mb-3">
                            <label for="departmentName" class="form-label">Department Name</label>
                            <input type="text" class="form-control" id="departmentName" name="departmentName" required>
                        </div>
                        <button type="submit" class="btn btn-success w-100">Add Department</button>
                    </form>
                </div>
            </div>
        <% } %>

        <div class="card">
            <div class="card-header">Existing Departments</div>
            <div class="card-body" style="overflow-x: auto;">
                <table class="table table-striped table-responsive">
                    <thead class="table-dark">
                        <tr>
                            <th>#</th>
                            <th>Department Name</th>
                            <th>HOD</th>
                            <% if ("Admin".equals(userRole) || "Principal".equals(userRole)) { %>
                                <th>Actions</th>
                            <% } %>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (departments != null && !departments.isEmpty()) { 
                            int index = 1;
                            for (Department dept : departments) { %>
                                <tr>
                                    <td><%= index++ %></td>
                                    <td><%= dept.getDepartmentName() %></td>
                                    <td>
                                        <% if (dept.getHodId() != null && dept.getHodId() != 0) { %>
                                            <span class="badge bg-success">HOD Assigned</span>
                                            <form action="departments" method="POST" style="display:inline;">
                                            <input type="hidden" name="action" value="removeHOD">
                                            <input type="hidden" name="departmentId" value="<%= dept.getDepartmentId() %>">
                                            <button type="submit" class="btn mt-1 btn-danger btn-sm ms-2" onclick="return confirm('Are you sure?')">Remove</button>
                                            </form>
                                        <% } else { %>
                                            <span class="badge bg-warning">No HOD Assigned</span>
                                        <% } %>
                                    </td>
                                    <% if ("Admin".equals(userRole) || "Principal".equals(userRole)) { %>
                                        <td>
                                            <button class="btn btn-primary btn-sm" onclick="editDepartment(<%= dept.getDepartmentId() %>, '<%= dept.getDepartmentName() %>')">Edit</button>
                                            <% if ("Admin".equals(userRole)) { %>
                                                <form action="departments" method="POST" style="display:inline;">
                                                    <input type="hidden" name="action" value="delete">
                                                    <input type="hidden" name="departmentId" value="<%= dept.getDepartmentId() %>">
                                                    <button type="submit" class="btn btn-danger btn-sm mt-2" onclick="return confirm('Are you sure?')">Delete</button>
                                                </form>
                                            <% } %>
                                            <button class="btn btn-warning btn-sm mt-2" onclick="assignHOD(<%= dept.getDepartmentId() %>)">Assign HOD</button>
                                        </td>
                                    <% } %>
                                </tr>
                        <% } } else { %>
                            <tr>
                                <td colspan="4" class="text-center text-muted">No departments found.</td>
                            </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Edit Department Modal -->
    <div class="modal fade" id="editDepartmentModal" tabindex="-1" aria-labelledby="editDepartmentModalLabel" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="editDepartmentModalLabel">Edit Department</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <form action="departments" method="POST">
                        <input type="hidden" name="action" value="edit">
                        <input type="hidden" id="editDepartmentId" name="departmentId">
                        <div class="mb-3">
                            <label for="editDepartmentName" class="form-label">Department Name</label>
                            <input type="text" class="form-control" id="editDepartmentName" name="departmentName" required>
                        </div>
                        <button type="submit" class="btn btn-primary w-100">Update Department</button>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <!-- Assign HOD Modal -->
    <div class="modal fade" id="assignHODModal" tabindex="-1" aria-labelledby="assignHODModalLabel" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="assignHODModalLabel">Assign HOD</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <form action="departments" method="POST">
                        <input type="hidden" name="action" value="assignHOD">
                        <input type="hidden" id="assignDepartmentId" name="departmentId">

                        <div class="mb-3">
                            <label for="hodSelect" class="form-label">Select HOD</label>
                            <select class="form-select" id="hodSelect" name="hodId" required>
                                <option value="">-- Select a Teacher --</option>
                                <% if (teachers != null) {
                                    for (TeacherAssignment teacher : teachers) { %>
                                        <option value="<%= teacher.getTeacherId() %>"><%= teacher.getTeacher().getFullName() %></option>
                                <% } } %>
                            </select>
                        </div>

                        <button type="submit" class="btn btn-primary w-100">Assign HOD</button>
                    </form>
                </div>
            </div>
        </div>
    </div>

  </main>
  <script>
    function editDepartment(id, name) {
        document.getElementById('editDepartmentId').value = id;
        document.getElementById('editDepartmentName').value = name;
        var editModal = new bootstrap.Modal(document.getElementById('editDepartmentModal'));
        editModal.show();
    }

    function assignHOD(departmentId) {
        document.getElementById('assignDepartmentId').value = departmentId;
        var assignModal = new bootstrap.Modal(document.getElementById('assignHODModal'));
        assignModal.show();
    }

    function removeHOD(departmentId) {
        if (confirm("Are you sure you want to remove the HOD?")) {
            window.location.href = "departments?action=removeHOD&departmentId=" + departmentId;
        }
    }
  </script>
  <footer>
    <%@ include file="/views/common/footer.jsp"%>
  </footer>
</body>
</html>
