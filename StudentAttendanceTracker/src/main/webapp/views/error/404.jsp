<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>404 Not Found - Student Attendance Management System</title>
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
      background: linear-gradient(135deg, #f0f4ff, #e0f7fa);
    }
    /* Loader overlay styles */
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
    /* Loader video container */
    #loaderVideo {
      width: 200px;
      max-width: 100%;
    }
    /* Fade-out animation for loader */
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
    }
    .error-header {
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
    <!-- Loader Overlay -->
    <div id="loaderOverlay">
      <video id="loaderVideo" autoplay muted width="200" height="200">
          <source src="${pageContext.request.contextPath}/assets/videos/vid.webm" type="video/webm">
          
          Your browser does not support the video tag.
      </video>
    </div>

    <div class="container">
      <div class="row justify-content-center">
          <div class="col-md-8 text-center">
              <div class="card error-card p-5">
                  <div class="card-body">
                      <div class="error-header mb-4">
                          <i class="fas fa-exclamation-triangle"></i> 404
                      </div>
                      <h1 class="mb-3">Oops! Page Not Found</h1>
                      <p class="lead mb-4">
                          The page you are trying to access might have been removed, renamed, or is temporarily unavailable.
                      </p>
                      <div class="d-flex justify-content-center gap-3">
                          <a href="${pageContext.request.contextPath}/logout" class="btn btn-primary btn-custom">
                              <i class="fas fa-home"></i> Home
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

    <!-- jQuery and Bootstrap Bundle with Popper -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
      // Wait for the document to load fully
      window.addEventListener("load", function() {
          // Hide the loader overlay after 2 seconds
          setTimeout(function(){
              var loader = document.getElementById("loaderOverlay");
              if (loader) {
                  loader.classList.add("fade-out");
                  // Optionally, remove the element from the DOM after fade-out
                  setTimeout(function(){ loader.remove(); }, 450);
              }
          }, 450);
      });
    </script>
</body>
</html>
