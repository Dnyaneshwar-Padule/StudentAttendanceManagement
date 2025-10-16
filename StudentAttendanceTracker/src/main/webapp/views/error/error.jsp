<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Something Went Wrong - Student Attendance Management System</title>
  <!-- Bootstrap CSS -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet">
  <!-- Font Awesome Icons -->
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.3/css/all.min.css">
  <style>
    body, html {
      margin: 0;
      padding: 0;
      height: 100%;
      font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
      background: linear-gradient(135deg, #fff1f0, #ffe5e5);
    }

    #loaderOverlay {
      position: fixed;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background-color: rgba(255,255,255,0.9);
      display: flex;
      justify-content: center;
      align-items: center;
      z-index: 9999;
    }

    #loaderVideo {
      width: 200px;
      max-width: 100%;
    }

    .fade-out {
      animation: fadeOut 1s forwards;
    }

    @keyframes fadeOut {
      from { opacity: 1; }
      to { opacity: 0; visibility: hidden; }
    }

    .error-card {
      border: none;
      border-radius: 16px;
      box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
      margin-top: 80px;
      background-color: #ffffff;
    }

    .error-icon {
      font-size: 4rem;
      color: #dc3545;
      animation: pulse 2s infinite;
    }

    @keyframes pulse {
      0% { transform: scale(1); opacity: 0.8; }
      50% { transform: scale(1.1); opacity: 1; }
      100% { transform: scale(1); opacity: 0.8; }
    }

    .btn-custom {
      border-radius: 50px;
      padding: 10px 20px;
      font-weight: 500;
    }
  </style>
</head>
<body>

	<%Exception e = (Exception)request.getAttribute("exception");
		if(e == null){
			e = new NullPointerException(" Cannot invoke \"java.lang.Exception.getMessage()\" because \"e\" is null");
		}
			
	%>

  <!-- Loader Overlay -->
  <div id="loaderOverlay">
    <video id="loaderVideo" autoplay muted>
      <source src="${pageContext.request.contextPath}/assets/videos/vid.webm" type="video/webm">
      Your browser does not support the video tag.
    </video>
  </div>

  <div class="container">
    <div class="row justify-content-center">
      <div class="col-md-8 text-center">
        <div class="card error-card p-5">
          <div class="card-body">
            <div class="error-icon mb-4">
              <i class="fas fa-exclamation-circle"></i>
            <h2 class="mb-3 text-danger">Something went wrong!</h2>
            </div>
           <p><strong>Exception:</strong> <%=e%></p>
<p><strong>Message:</strong> <%=e.getMessage() %></p>

            <div class="d-flex justify-content-center gap-3">
              <a href="<%= request.getContextPath() %>/login.jsp" class="btn btn-danger btn-custom">
                <i class="fas fa-sign-in-alt"></i> Back to Login
              </a>
              <button onclick="window.history.back()" class="btn btn-outline-secondary btn-custom">
                <i class="fas fa-arrow-left"></i> Go Back
              </button>
            </div>
          </div>
        </div>
        <footer class="mt-4">
          <p class="text-muted">&copy; <%= java.time.Year.now().getValue() %> Student Attendance Management System. All rights reserved.</p>
        </footer>
      </div>
    </div>
  </div>

  <!-- Bootstrap Bundle -->
  <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.bundle.min.js"></script>
  <script>
    window.addEventListener("load", function() {
      setTimeout(function(){
        var loader = document.getElementById("loaderOverlay");
        if (loader) {
          loader.classList.add("fade-out");
          setTimeout(function(){ loader.remove(); }, 450);
        }
      }, 450);
    });
  </script>
</body>
</html>
