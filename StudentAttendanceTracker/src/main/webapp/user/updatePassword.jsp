<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ include file="/views/common/header.jsp" %>

<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Update Password</title>

    <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>





<div class="min-h-screen bg-gray-100 flex items-center justify-center px-4 pt-20">
  <div class="bg-white shadow-lg rounded-lg p-8 w-full max-w-md">
    
    <h2 class="text-xl font-bold text-center text-gray-800 mb-6">Update Password</h2>

    <form action="${pageContext.request.contextPath}/updatePassword" method="post" class="space-y-4">
      
      <%
					if (request.getAttribute("error") != null) {
					%>
					<div class="alert alert-danger">
						<%=request.getAttribute("error")%>
					</div>
					<%
					}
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
                				window.location.href = '<%=request.getContextPath()%>/login'; // Replace with your actual home page
            				}
        				});
    				</script>
					<%
					}
					%>
      
      <!-- Current Password -->
      <div>
        <label class="block text-sm font-medium text-gray-600">Current Password</label>
        <input type="password" name="currentPassword" required
               class="mt-1 block w-full px-4 py-2 border rounded-md focus:ring-blue-500 focus:border-blue-500" />
      </div>

      <!-- New Password -->
      <div>
        <label class="block text-sm font-medium text-gray-600">New Password</label>
        <input type="password" name="newPassword" required minlength="6" maxlength="20"
               class="mt-1 block w-full px-4 py-2 border rounded-md focus:ring-blue-500 focus:border-blue-500" />
                <div class="form-text">Password must be 6-20 characters long</div>
      </div>

      <!-- Confirm New Password -->
      <div>
        <label class="block text-sm font-medium text-gray-600">Confirm New Password</label>
        <input type="password" name="confirmPassword" required minlength="6" maxlength="20"
               class="mt-1 block w-full px-4 py-2 border rounded-md focus:ring-blue-500 focus:border-blue-500" />
      </div>

      <!-- Submit -->
      <div class="text-center">
        <button type="submit"
                class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-full transition">
          Update Password
        </button>
      </div>

				<% 
					String forgotPasswordVisibility = (String) request.getAttribute("forgotPasswordVisibility");
					if(forgotPasswordVisibility != null && forgotPasswordVisibility.equals("true")){%> 
				<div class="mt-3 text-center">
					<p>
						Forgot Password ? 
						<a
							href="${pageContext.request.contextPath}/forgot-password">Reset Here
						</a>
					</p>
				</div>
					<%}%>	

    </form>
  </div>
</div>

<%@ include file="/views/common/footer.jsp" %>
