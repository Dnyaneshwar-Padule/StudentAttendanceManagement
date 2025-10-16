<%@ page contentType="text/html; charset=UTF-8" language="java" import="com.attendance.models.User" %>
<%@ include file="/views/common/header.jsp" %>

<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit User</title>
   <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>

<%
    User user = (User) request.getAttribute("user");
%>

<div class="container mt-5">
  <h3 class="mb-4">Edit User</h3>

  <form method="post" action="editUser">
    <input type="hidden" name="userId" value="<%= user.getUserId() %>">

    <div class="mb-3">
      <label for="fullName" class="form-label">Full Name</label>
      <input type="text" class="form-control" id="fullName" name="fullName" value="<%= user.getFullName() %>" required>
    </div>

    <div class="mb-3">
      <label for="email" class="form-label">Email</label>
      <input type="email" class="form-control" id="email" name="email" value="<%= user.getEmail() %>" required>
    </div>

    <div class="mb-3">
      <label for="phone" class="form-label">Phone</label>
      <input type="text" class="form-control" id="phone" name="phone" value="<%= user.getPhone() %>" required>
    </div>

    <button type="submit" class="btn btn-primary">Update</button>
    <a href="manage-users?role=<%= user.getRole() %>&status=All" class="btn btn-secondary ms-2">Cancel</a>
  </form>
</div>

<%@ include file="/views/common/footer.jsp" %>
