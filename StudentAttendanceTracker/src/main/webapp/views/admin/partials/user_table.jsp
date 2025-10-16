<%@ page contentType="text/html; charset=UTF-8" language="java" import="java.util.*, com.attendance.models.User" %>

<div class="table-responsive">
  <table class="table table-striped table-hover table-bordered align-middle text-nowrap">
  
    <thead class="table-light">
      <tr>
        <th>ID</th>
        <th>Name</th>
        <th class="d-none d-md-table-cell">Email</th>
        <th>Mobile</th>
        <th>Status</th>
        <th>Actions</th>
      </tr>
    </thead>
    <tbody>
      <%
        List<User> users = (List<User>) request.getAttribute("userList");
        String userRole = (String) request.getAttribute("userRole");

        if (users != null && !users.isEmpty()) {
          for (User user : users) {
      %>
        <tr>
          <td><%= user.getUserId() %></td>
          <td><%= user.getFullName() %></td>
          <td class="d-none d-md-table-cell"><%= user.getEmail() %></td>
          <td><%= user.getPhone() %></td>
          <td>
           <form action="changeStatus" method="post" class="d-inline">
  <input type="hidden" name="userId" value="<%= user.getUserId() %>">
  <input type="hidden" name="role" value="<%= request.getAttribute("userRole") %>">
  <input type="hidden" name="currentStatus" value="<%= request.getParameter("status") %>">
  <select name="status" onchange="this.form.submit()" class="form-select form-select-sm">
    <option value="Active" <%= "Active".equals(user.getStatus()) ? "selected" : "" %>>Active</option>
    <option value="Inactive" <%= "Inactive".equals(user.getStatus()) ? "selected" : "" %>>Inactive</option>
    <option value="Suspended" <%= "Suspended".equals(user.getStatus()) ? "selected" : "" %>>Suspended</option>
  </select>
</form>

          </td>
          <td>
            <a href="editUser?userId=<%= user.getUserId() %>" class="btn btn-sm btn-warning">Edit</a>
          </td>
        </tr>
      <%
          }
        } else {
      %>
        <tr>
          <td colspan="6" class="text-center text-muted">No users found.</td>
        </tr>
      <%
        }
      %>
    </tbody>
  </table>
</div>
