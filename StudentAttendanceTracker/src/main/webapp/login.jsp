<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ include file="./views/common/header.jsp" %>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>Login - Student Attendance Management System</title>
<meta name="viewport" content="width=device-width, initial-scale=1.0">


<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css"
	rel="stylesheet"
	integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65"
	crossorigin="anonymous">

<!-- Font Awesome Icons -->
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.2.0/css/all.min.css"
	integrity="sha512-HHsOCqY4nK5+VnW+T7gM1H4kMcl0ZB7DkBB1z6Ej5clOiDfj9zUhZ9S5r33GJ7RzU+R6Wf+Z1DwJ7ip9H+e1rQ=="
	crossorigin="anonymous" referrerpolicy="no-referrer" />
<style>
/* Make the page take full height and use flex layout */
html, body {
	height: 100%;
	margin: 0;
	padding: 0;
	font-family: 'Segoe UI', sans-serif;
	background: linear-gradient(135deg, #e0f7fa, #f0f4ff);
	display: flex;
	flex-direction: column;
}

/* Container that holds header + main content + footer */
.page-container {
	display: flex;
	flex-direction: column;
	flex: 1; /* so it expands to fill remaining vertical space */
}

/* Main content flex:1 so it expands, then center card with flexbox */
.main-content {
	display: flex;
	flex: 1;
	justify-content: center;
	align-items: center;
	padding: 20px; /* Some spacing above/below */
}

.login-container {
	background: #fff;
	border-radius: 15px;
	padding: 40px;
	max-width: 400px;
	width: 100%;
	box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
	position: relative;
	/* Slight floating animation (optional) */
	animation: float 3s ease-in-out infinite;
}

@
keyframes float { 0% {
	transform: translateY(0px);
}

50
%
{
transform
:
translateY(
-10px
);
}
100
%
{
transform
:
translateY(
0px
);
}
}
.logo {
	font-size: 3rem;
	color: #4a6fdc;
	margin-bottom: 20px;
}

.form-control:focus {
	border-color: #4a6fdc;
	box-shadow: 0 0 0 0.2rem rgba(74, 111, 220, 0.25);
}

.btn-login {
	background-color: #4a6fdc;
	border-color: #4a6fdc;
	transition: background-color 0.3s ease;
}

.btn-login:hover {
	background-color: #3a58b2;
}

/* Loader overlay for form submission */
.loader-overlay {
	position: absolute;
	top: 0;
	left: 0;
	width: 100%;
	height: 100%;
	background: rgba(255, 255, 255, 0.8);
	display: flex;
	justify-content: center;
	align-items: center;
	z-index: 999;
	display: none;
}

.spinner-border {
	width: 3rem;
	height: 3rem;
}
</style>
</head>
<body>



	<div class="page-container" style="margin-top: 95px">
		<div class="main-content">
			<!-- flex container for the center -->

			<!-- Login card -->
			<div class="login-container">
				<!-- Loader overlay -->
				<div class="loader-overlay" id="loaderOverlay">
					<div class="spinner-border text-primary" role="status">
						<span class="visually-hidden">Loading...</span>
					</div>
				</div>

				<div class="text-center">
					<div class="logo">
						<i class="fas fa-calendar-check"></i>
					</div>
					<h2 class="mb-4" style="color: #4a6fdc;">Login</h2>
				</div>

				<!-- Display error message if any -->
				<% if(request.getAttribute("message") != null) {%>
				<div class="alert alert-danger">${message}</div>
				<%}%>

				<form action="${pageContext.request.contextPath}/login"
					method="post" onsubmit="showLoader()">
					<div class="mb-3">
						<label for="email" class="form-label">Email Address</label> <input
							type="email" class="form-control" id="email" name="email"
							placeholder="Enter your email" required>
					</div>
					<div class="mb-3">
						<label for="password" class="form-label">Password</label> <input
							type="password" class="form-control" id="password"
							name="password" placeholder="Enter your password" required>
					</div>
					<div class="mb-3 form-check">
						<input type="checkbox" class="form-check-input" id="rememberMe"
							name="rememberMe"> <label class="form-check-label"
							for="rememberMe">Remember Me</label>
					</div>
					<div class="d-grid">
						<button type="submit" class="btn btn-primary btn-lg">Login</button>
					</div>
				</form>

				<% 
					String registerVisibility = (String) request.getAttribute("registerVisibility");
					if(registerVisibility != null && registerVisibility.equals("true")){%> 
				<div class="mt-3 text-center">
					<p>
						Don't have an account? <a
							href="${pageContext.request.contextPath}/register">Register
							here</a>
					</p>
				</div>
					<%}%>				
				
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
			</div>
			<!-- end login-container -->

		</div>
		<!-- end main-content -->
	</div>
	<!-- end page-container -->

	<!-- Include footer at bottom -->
<%@ include file="./views/common/footer.jsp" %>

	<%
	String errorMessage = (String) request.getAttribute("errorMessage");
	%>
	<%
	if (errorMessage != null && !errorMessage.isEmpty()) {
	%>
	<script>
  // Wait for the DOM to load
  document.addEventListener("DOMContentLoaded", function() {
      Swal.fire({
          icon: 'error',
          title: 'Error',
          text: '<%=errorMessage%>',
				confirmButtonText : 'OK'
			});
		});
	</script>
	<% } %>

	<%
	String cautionMessage = (String) request.getAttribute("cautionMessage");
	%>
	<%
	if (cautionMessage != null && !cautionMessage.isEmpty()) {
	%>
	<script>
  document.addEventListener("DOMContentLoaded", function() {
      Swal.fire({
          icon: 'warning',
          title: 'Caution',
          text: '<%=cautionMessage%>',
          confirmButtonText: 'OK'
      });
  });
</script>
	<%
	}
	%>


	<script>
  function showLoader() {
    // Show loader overlay on form submission
    document.getElementById("loaderOverlay").style.display = "flex";
    // Optionally hide loader after 2 seconds
    setTimeout(function() {
      document.getElementById("loaderOverlay").style.display = "none";
    }, 2000);
  }
</script>
</body>
</html>
