<%@ page import="com.attendance.dao.impl.ClassDaoImpl"%>
<%@ page import="com.attendance.dao.ClassDao"%>
<%@ page import="com.attendance.dao.impl.TeacherAssignmentDaoImpl"%>
<%@ page import="com.attendance.dao.TeacherAssignmentDao"%>
<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.attendance.models.Subject"%>
<%@ page import="com.attendance.models.ClassEntity"%>
<%@ page import="com.attendance.models.Department"%>
<%@ page import="com.attendance.models.TeacherAssignment"%>
<%@ include file="/views/common/header.jsp" %>


<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Subject Management - Admin</title>
   <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>

<%
    List<Subject> subjects = (List<Subject>) request.getAttribute("subjects");
    List<Department> departments = (List<Department>) request.getAttribute("departments");
    List<ClassEntity> classes = (List<ClassEntity>) request.getAttribute("classes");
    List<TeacherAssignment> teacherAssignments = (List<TeacherAssignment>) request.getAttribute("teacherAssignments");

    String selectedDept = request.getParameter("departmentId");
    String selectedClass = request.getParameter("classId");
%>

<style>
    @media (max-width: 576px) {
        .btn-sm {
            font-size: 0.75rem;
            padding: 0.4rem 0.6rem;
        }

        select.form-select {
            font-size: 0.9rem;
        }

        table td, table th {
            font-size: 0.85rem;
        }
    }
</style>

<body class="d-flex flex-column min-vh-100">
  <main class="flex-grow-1">

<!-- Add Subject Modal -->
<div class="modal fade" id="addSubjectModal" tabindex="-1">
  <div class="modal-dialog">
    <form class="modal-content" action="subjects" method="POST">
      <input type="hidden" name="action" value="add">
      <div class="modal-header">
        <h5 class="modal-title">Add Subject</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
      </div>
      <div class="modal-body">
        <div class="mb-2">
          <label>Subject Code</label>
          <input type="text" name="subjectCode" class="form-control" required>
        </div>
        <div class="mb-2">
          <label>Subject Name</label>
          <input type="text" name="subjectName" class="form-control" required>
        </div>
        <div class="mb-2">
          <label>Semester</label>
          <select name="semester" class="form-select" required>
            <option value="">-- Select Semester --</option>
            <% for (int i = 1; i <= 6; i++) { %>
              <option value="<%= i %>">Semester <%= i %></option>
            <% } %>
          </select>
        </div>
        <div class="mb-2">
          <label>Department</label>
          <select name="departmentId" class="form-select" required>
            <option value="">-- Select Department --</option>
            <% for (Department d : departments) { %>
              <option value="<%= d.getDepartmentId() %>"><%= d.getDepartmentName() %></option>
            <% } %>
          </select>
        </div>
      </div>
      <div class="modal-footer">
        <button type="submit" class="btn btn-success">Add Subject</button>
        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
      </div>
    </form>
  </div>
</div>

<!-- Edit Subject Modal -->
<div class="modal fade" id="editSubjectModal" tabindex="-1">
  <div class="modal-dialog">
    <form class="modal-content" action="subjects" method="POST">
      <input type="hidden" name="action" value="edit">
      <input type="hidden" name="subjectCode" id="editSubjectCode">

      <div class="modal-header">
        <h5 class="modal-title">Edit Subject</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
      </div>

      <div class="modal-body">
        <div class="mb-2">
          <label>Subject Name</label>
          <input type="text" name="subjectName" id="editSubjectName" class="form-control" required>
        </div>

        <div class="mb-2">
          <label>Semester</label>
          <select name="semester" id="editSemester" class="form-select" required>
            <% for (int i = 1; i <= 6; i++) { %>
              <option value="<%= i %>">Semester <%= i %></option>
            <% } %>
          </select>
        </div>

        <div class="mb-2">
          <label>Department</label>
          <select name="departmentId" id="editDepartment" class="form-select" required>
            <% for (Department d : departments) { %>
              <option value="<%= d.getDepartmentId() %>"><%= d.getDepartmentName() %></option>
            <% } %>
          </select>
        </div>
      </div>

      <div class="modal-footer">
        <button type="submit" class="btn btn-primary">Update</button>
        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
      </div>
    </form>
  </div>
</div>

<!-- Assign Teacher Modal HTML (Bootstrap) -->
<div class="modal fade" id="assignTeacherModal" tabindex="-1">
  <div class="modal-dialog">
    <form method="post" action="assignTeacher">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title">Assign Teacher</h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
        </div>
        <div class="modal-body">
          <input type="hidden" name="action" value="assign">
          <input type="hidden" name="subjectCode" id="assignSubjectCode">

          <!-- Department Selection -->
          <label for="departmentId" class="form-label">Select Department</label>
          <select class="form-select" name="departmentId" id="departmentDropdown" required>
            <option value="">Loading...</option>
          </select>

          <!-- Teacher Selection -->
          <label for="teacherId" class="form-label mt-3">Select Teacher</label>
          <select class="form-select" name="teacherId" id="teacherDropdown" required>
            <option value="">Select a department first</option>
          </select>

        </div>
        <div class="modal-footer">
          <button type="submit" class="btn btn-primary">Assign</button>
          <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
        </div>
      </div>
    </form>
  </div>
</div>

<div class="container mt-4">
    <!-- Header with Add + Filters (Stack on small screens) -->
    <div class="row mb-3">
        <div class="col-md-4 col-sm-12 mb-2">
           <button class="btn btn-success mb-2" data-bs-toggle="modal" data-bs-target="#addSubjectModal">
  ➕ Add Subject
</button>

        </div>
        <div class="col-md-4 col-sm-12 mb-2">
            <form class="d-flex" method="GET" action="subjects">
                <input class="form-control me-2" type="text" name="search" placeholder="Search subjects..." id="subjectSearch">
                <button class="btn btn-outline-primary" type="submit">Search</button>
            </form>
        </div>
        <div class="col-md-4 col-sm-12">
            <form method="GET" action="subjects" class="d-flex flex-wrap gap-2">
                <select name="departmentId" class="form-select" onchange="this.form.submit()">
                    <option value="">All Departments</option>
                    <% for (Department d : departments) { %>
                        <option value="<%= d.getDepartmentId() %>" <%= (""+d.getDepartmentId()).equals(selectedDept) ? "selected" : "" %>>
                            <%= d.getDepartmentName() %>
                        </option>
                    <% } %>
                </select>

                <select name="classId" class="form-select" onchange="this.form.submit()">
                    <option value="">All Classes</option>
                    <% for (ClassEntity c : classes) { %>
                        <option value="<%= c.getId() %>" <%= (""+c.getId()).equals(selectedClass) ? "selected" : "" %>>
                            <%= c.getClassName() %>
                        </option>
                    <% } %>
                </select>
            </form>
        </div>
    </div>

    <!-- Subject Table -->
    <div class="card">
        <div class="card-header">Subjects</div>
        <div class="card-body table-responsive">
            <table class="table table-striped align-middle">
                <thead class="table-dark">
                    <tr>
                        <th>Subject Code</th>
                        <th>Subject Name</th>
                        <th>Assigned Teacher</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% if (subjects != null && !subjects.isEmpty()) {
                        for (Subject s : subjects) { %>
                            <tr>
                                <td><%= s.getSubjectCode() %></td>
                                <td><%= s.getSubjectName() %></td>
                                <td>
                                    <% 
                                        TeacherAssignment assignedTeacher = null;
                                        for (TeacherAssignment ta : teacherAssignments) {
                                            if (ta.getSubjectCode().equals(s.getSubjectCode())) {
                                                assignedTeacher = ta;
                                                break;
                                            }
                                        }
                                    %>
                                    <% if (assignedTeacher != null) { %>
                                        <%= assignedTeacher.getTeacher().getFullName() %>
                                    <% } else { %>
                                        <span class="badge bg-warning text-dark">Not Assigned</span>
                                    <% } %>
                                </td>
                                <td>
                                    <!-- Responsive Button Group -->
                                    <div class="d-grid gap-1 d-md-flex">
                                        <button class="btn btn-sm btn-primary"  onclick="showEditSubjectModal('<%= s.getSubjectCode() %>', '<%= s.getSubjectName() %>', <%= s.getSemester() %> , <%= s.getDepartmentId() %>)">Edit</button>
                                        <button class="btn btn-sm btn-secondary" onclick="showAssignTeacherModal('<%= s.getSubjectCode() %>')">Assign</button>
                                        <form action="subjects" method="POST" style="display:inline;">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="subjectCode" value="<%= s.getSubjectCode() %>">
                                            <button class="btn btn-sm btn-danger" onclick="return confirm('Delete this subject?')">Delete</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                    <% } } else { %>
                        <tr>
                            <td colspan="4" class="text-center text-muted">No subjects found.</td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>
</main>
<script>
function showAssignTeacherModal(subjectCode) {
    document.getElementById("assignSubjectCode").value = subjectCode;

    
    // Fetch departments where the subject is present
    fetch("<%=request.getContextPath()%>/getDepartments?subjectCode=" + encodeURIComponent(subjectCode) )
        .then(response => response.json())
        .then(departments => {
            let departmentDropdown = document.getElementById("departmentDropdown");
            departmentDropdown.innerHTML = ""; // Clear previous data
            
            if (departments.length === 0) {
                departmentDropdown.innerHTML = `<option value="">No departments found</option>`;
                return;
            }

            departments.forEach(dept => {
            	console.log(dept.departmentId);
                let option = document.createElement("option");
                option.value = dept.departmentId;
                option.textContent = dept.departmentName;
                departmentDropdown.appendChild(option);
            });

            // Fetch teachers when department is selected
            departmentDropdown.addEventListener("change", function () {
                let departmentId = this.value;
                loadTeachers(departmentId);
            });
        })
        .catch(error => console.error("Error fetching departments:", error));

    // Show Modal
    new bootstrap.Modal(document.getElementById('assignTeacherModal')).show();
}

// Fetch teachers for selected department
function loadTeachers(departmentId) {
	
    fetch("<%=request.getContextPath()%>/getTeachers?departmentId=" + encodeURIComponent(departmentId))
        .then(response => response.json())
        .then(teachers => {
            let teacherDropdown = document.getElementById("teacherDropdown");
            teacherDropdown.innerHTML = ""; // Clear previous options

            if (teachers.length === 0) {
                teacherDropdown.innerHTML = `<option value="">No teachers available</option>`;
                return;
            }

            teachers.forEach(teacher => {
                let option = document.createElement("option");
                option.value = teacher.userId;
                option.textContent = teacher.fullName + ' (' + teacher.email + ')';
                teacherDropdown.appendChild(option);
            });
        })
        .catch(error => console.error("Error fetching teachers:", error));
}



function showEditSubjectModal(subjectCode, subjectName, semesterId, departmentId) {
    document.getElementById('editSubjectCode').value = subjectCode;
    document.getElementById('editSubjectName').value = subjectName;
    document.getElementById('editSemester').value = semesterId;
    document.getElementById('editDepartment').value = departmentId;

    new bootstrap.Modal(document.getElementById('editSubjectModal')).show();
}
</script>

<%@ include file="/views/common/footer.jsp"%>
</body>