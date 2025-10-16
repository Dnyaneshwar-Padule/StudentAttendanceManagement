<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ include file="/views/common/header.jsp" %>

<%
  String role = request.getParameter("role") != null ? request.getParameter("role") : "Student";
  String status = request.getParameter("status") != null ? request.getParameter("status") : "All";
%>

<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage users - Admin</title>
   <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>


<body class="d-flex flex-column min-vh-100">
  <main class="flex-grow-1">
<div class="container mt-4">
  <h2 class="mb-4">Manage Users</h2>
 

  <!-- Search Form with Autocomplete -->
<form action="manage-users" method="get" class="position-relative d-flex justify-content-center align-items-center gap-2 mb-4 flex-wrap" autocomplete="off">
  <input type="hidden" name="role" value="<%= role %>">
  <input type="hidden" name="status" value="<%= status %>">

  <div class="search-bar-container position-relative text-center my-3">
  <input type="text" name="emailId" id="searchInput"  placeholder="Search by name..." class="form-control" autocomplete="off" />
  <div id="suggestionBox" class="list-group position-absolute w-100"></div>
</div>
  <button type="submit" class="btn btn-primary">Search</button>
</form>


  <!-- Tabs and Filter -->
  <div class="d-flex justify-content-between align-items-center mb-3 flex-wrap">

    <!-- Role Tabs -->
    <!-- Role Tabs -->
<ul class="nav nav-tabs" id="roleTabs" role="tablist">
  <li class="nav-item" data-role="Student">
    <a class="nav-link <%= "Student".equals(role) ? "active" : "" %>"
       href="manage-users?role=Student&status=<%= status %>">Students</a>
  </li>
  <li class="nav-item" data-role="Teacher">
    <a class="nav-link <%= "Teacher".equals(role) ? "active" : "" %>"
       href="manage-users?role=Teacher&status=<%= status %>">Teachers</a>
  </li>
  <li class="nav-item" data-role="HOD">
    <a class="nav-link <%= "HOD".equals(role) ? "active" : "" %>"
       href="manage-users?role=HOD&status=<%= status %>">HODs</a>
  </li>
</ul>


    <!-- Status Dropdown -->
    <form action="manage-users" method="get" class="d-flex align-items-center ms-auto mt-2 mt-md-0">
      <input type="hidden" name="role" value="<%= role %>">
      <select name="status" class="form-select ms-3" onchange="this.form.submit()">
        <option value="All" <%= "All".equals(status) ? "selected" : "" %>>All</option>
        <option value="Active" <%= "Active".equals(status) ? "selected" : "" %>>Active</option>
        <option value="Inactive" <%= "Inactive".equals(status) ? "selected" : "" %>>Inactive</option>
        <option value="Suspended" <%= "Suspended".equals(status) ? "selected" : "" %>>Suspended</option>
      </select>
    </form>
  </div>

  <!-- User Table -->
  <%
    String userAttribute = role.toLowerCase() + "s"; // e.g. students, teachers, hods
    request.setAttribute("userList", request.getAttribute(userAttribute));
    request.setAttribute("userRole", role);
  %>
  <jsp:include page="partials/user_table.jsp" />
</div>
</main>

<script>

function getSelectedRoleFromTab() {
	  const activeTab = document.querySelector('#roleTabs .nav-link.active');
	  if (activeTab && activeTab.parentElement.dataset.role) {
	    return activeTab.parentElement.dataset.role;
	  }
	  return 'Student'; // Default fallback
	}



const role = getSelectedRoleFromTab();
//if (!role) return;

  const searchInput = document.getElementById('searchInput');
  const suggestionBox = document.getElementById('suggestionBox');
  let currentRequest = null;

  searchInput.addEventListener('input', () => {
    const query = searchInput.value.trim();

    // Clear previous suggestions
    suggestionBox.innerHTML = '';

    if (query.length < 2) return;

    // Cancel any ongoing fetch to avoid race conditions
    if (currentRequest && typeof currentRequest.abort === 'function') {
      currentRequest.abort();
    }

    // Fetch new suggestions
   fetch("<%=request.getContextPath()%>/search-user?query=" + encodeURIComponent(query) + "&role=" + encodeURIComponent(role))
      .then(res => res.json())
      .then(data => {
        suggestionBox.innerHTML = ''; // Clear again just to be safe

        data.forEach(user => {
          const item = document.createElement('button');
          item.type = 'button';
          item.textContent = user.fullName + " ( " + user.email + " )";
          item.className = 'list-group-item list-group-item-action';
          
          item.addEventListener('click', () => {
            searchInput.value = user.email;
            suggestionBox.innerHTML = '';
          });

          suggestionBox.appendChild(item);
        });
      })
      .catch(err => {
        console.error('Error fetching suggestions:', err);
      });
  });

  // Hide suggestions when clicking outside
  document.addEventListener('click', function (e) {
    if (!suggestionBox.contains(e.target) && e.target !== searchInput) {
      suggestionBox.innerHTML = '';
    }
  });
</script>




<%@ include file="/views/common/footer.jsp" %>
</body>

