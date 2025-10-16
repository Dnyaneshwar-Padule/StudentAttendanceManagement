<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ include file="/views/common/header.jsp" %>

<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Forgot Password</title>

    <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>

<body class="d-flex flex-column min-vh-100">
<main class="flex-grow-1">
<div class="min-h-screen bg-gradient-to-br from-blue-50 to-blue-100 flex items-center justify-center">
  <div class=" bg-white shadow-2xl rounded-2xl p-8 sm:p-10 w-full max-w-lg border border-blue-200">
    
    <h2 class="text-2xl font-bold text-center text-blue-800 mb-6">Forgot Password</h2>

    <form id="forgotPasswordForm" class=" space-y-6">
<!-- Email + Send OTP (attached like input-group) -->
<div class="mb-3">
  <label for="email" class="form-label">Registered Email <font color="red"><strong>*</strong></font></label>
  <div class="input-group">
    <input type="email" class="form-control" id="emailInput" name="email" required>
    <button type="button" class="btn btn-primary" id="sendOtpBtn">
      <span class="spinner-border spinner-border-sm text-light d-none" role="status" id="otpSpinner"></span>
      <span id="otpBtnText">Send OTP</span>
    </button>
  </div>
</div>


      
        <div id="otpMessage" class="mt-4 text-sm text-gray-600 bg-yellow-50 border-l-4 border-yellow-400 p-3 rounded-md shadow-sm">
  			<strong>Note:</strong> If you don't see the OTP email in your inbox, please check your <span class="font-medium">Spam</span> or <span class="font-medium">Promotions</span> folder. 
  			Mark it as <span class="italic">"Not Spam"</span> to ensure future emails are delivered to your inbox.
		</div>

<!-- OTP Verification -->
<div id="otpSection" class="d-none space-y-2">
  <label class="block text-sm font-semibold text-gray-700 mb-1">Enter OTP</label>
  <div class="flex">
    <input type="text" id="otpInput"
           class="flex-1 h-11 px-4 border border-gray-300 rounded-l-md shadow-sm focus:ring-2 focus:ring-blue-400 focus:outline-none transition" />
    <button type="button" id="verifyOtpBtn"
            class="h-11 px-4 bg-green-600 hover:bg-green-700 text-white rounded-r-md font-semibold shadow-md transition duration-300 ease-in-out flex items-center justify-center whitespace-nowrap">
      Verify OTP
    </button>
  </div>
</div>




      <!-- Reset Password -->
      <div id="newPasswordSection" class="d-none space-y-4">
        <div>
          <label class="block text-sm font-semibold text-gray-700 mb-1">New Password</label>
          <input type="password" id="newPassword" required minlength="6" maxlength="20"
                 class="block w-full px-4 py-2 border border-gray-300 rounded-lg shadow-sm focus:ring-2 focus:ring-blue-400 focus:outline-none transition" />
          <p class="text-xs text-gray-500 mt-1">Password must be 6–20 characters</p>
        </div>

        <div>
          <label class="block text-sm font-semibold text-gray-700 mb-1">Confirm Password</label>
          <input type="password" id="confirmPassword" required minlength="6" maxlength="20"
                 class="block w-full px-4 py-2 border border-gray-300 rounded-lg shadow-sm focus:ring-2 focus:ring-blue-400 focus:outline-none transition" />
        </div>

        <div class="text-center pt-2">
          <button type="button" id="resetPasswordBtn"
                  class="bg-yellow-500 hover:bg-yellow-600 text-white px-6 py-2.5 rounded-full font-semibold shadow-md transition duration-300 ease-in-out">
            Reset Password
          </button>
        </div>
      </div>
    </form>
  </div>
  </div>

</main>
<script>
  const emailInput = document.getElementById("emailInput");
  const sendOtpBtn = document.getElementById("sendOtpBtn");
  const otpSection = document.getElementById("otpSection");
  const otpInput = document.getElementById("otpInput");
  const verifyOtpBtn = document.getElementById("verifyOtpBtn");
  const newPasswordSection = document.getElementById("newPasswordSection");
  const newPassword = document.getElementById("newPassword");
  const confirmPassword = document.getElementById("confirmPassword");
  const resetPasswordBtn = document.getElementById("resetPasswordBtn");
  const otpTimerLabel = document.getElementById("otpTimerLabel");
  const otpMessage = document.getElementById("otpMessage");
  const otpBtnText = document.getElementById("otpBtnText");
  const otpSpinner = document.getElementById("otpSpinner");

  otpMessage.style.display = 'none';
  let verifiedEmail = "";
  let countdownInterval;

  sendOtpBtn.addEventListener("click", () => {
 	 emailInput.disabled = true;
    const email = emailInput.value.trim();
    if (!email) {
      Swal.fire("Error", "Please enter a valid email.", "error");
      return;
    }

    sendOtpBtn.disabled = true;
    
    otpSpinner.classList.remove("d-none");
    otpBtnText.textContent = "Sending...";

    fetch("<%=request.getContextPath()%>/forgot-password", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: 'action=send-otp&email=' + encodeURIComponent(email)
    })
    .then(res => res.text())
    .then(data => {
      if (data === "sent") {
        Swal.fire("OTP Sent", "Check your email for the OTP.", "success");
        sendOtpBtn.disabled = true;
        otpMessage.style.display = 'block';
        otpSection.classList.remove("d-none");
        otpSpinner.classList.add("d-none");
        startTimer(sendOtpBtn, otpBtnText, 60);
      } else if (data === "account_not_exists") {
        Swal.fire("Error", "No account found with this email.", "error");
        sendOtpBtn.disabled = false;
    	 emailInput.disabled = false;
        otpTimerLabel.textContent = "";
      } else {
        Swal.fire("Error", "Something went wrong. Please try again.", "error");
        sendOtpBtn.disabled = false;
    	 emailInput.disabled = false;
        otpTimerLabel.textContent = "";
      }
    })
    .catch(() => {
      Swal.fire("Error", "Network error. Try again later.", "error");
      sendOtpBtn.disabled = false;
 	 emailInput.disabled = false;
      otpTimerLabel.textContent = "";
    });
  });

  verifyOtpBtn.addEventListener("click", () => {
    const email = emailInput.value.trim();
    const otp = otpInput.value.trim();

    if (!otp) {
      Swal.fire("Error", "Please enter the OTP.", "warning");
      return;
    }

    fetch("<%=request.getContextPath()%>/forgot-password", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: 'action=verify-otp&email=' + encodeURIComponent(email) + '&otp=' + encodeURIComponent(otp)
    })
    .then(res => res.text())
    .then(data => {
      if (data === "success") {
    	 //Disable email input
    	  emailInput.disabled = true;
          otpMessage.style.display = 'none';
    	 //Hide send OTP button
    	 sendOtpBtn.hidden = true;

    	 //Hide OTP section
    	 otpSection.hidden = true;
    	 verifyOtpBtn.hidden = true;
    	 otpInput.hidden = true;
    	 
    	 
        Swal.fire("Verified", "OTP verified. You can now reset your password.", "success");
        newPasswordSection.classList.remove("d-none");
        verifiedEmail = email;
      } else if (data === "expired") {
        Swal.fire("Expired", "OTP has expired. Please request a new one.", "warning");
      } else if (data === "invalid") {
        Swal.fire("Invalid", "OTP is incorrect. Please try again.", "error");
      } else {
        Swal.fire("Error", "Something went wrong.", "error");
      }
    });
  });

  resetPasswordBtn.addEventListener("click", () => {
    const pass = newPassword.value;
    const confirm = confirmPassword.value;

    if (!pass || !confirm || pass.length < 6 || pass.length > 20) {
      Swal.fire("Error", "Password must be 6–20 characters.", "warning");
      return;
    }

    if (pass !== confirm) {
      Swal.fire("Mismatch", "Passwords do not match.", "error");
      return;
    }

    fetch("<%=request.getContextPath()%>/forgot-password", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: 'action=reset-password&email=' + encodeURIComponent(verifiedEmail) + '&newPassword=' + encodeURIComponent(pass)
    })
    .then(res => res.text())
    .then(data => {
      if (data === "success") {
        Swal.fire("Success", "Password has been reset successfully.", "success")
          .then(() => {
            window.location.href = "<%=request.getContextPath()%>/login";
          });
      } else {
        Swal.fire("Error", "Unable to reset password. Please try again.", "error");
      }
    });
  });

  function startTimer(button, label, seconds) {
    let time = seconds;
    sendOtpBtn.disabled = true;
    label.textContent = 'Retry in ' + time + 's';
    countdownInterval = setInterval(() => {
      time--;
      label.textContent = 'Retry in ' + time + 's';
      if (time <= 0) {
        clearInterval(countdownInterval);
        sendOtpBtn.disabled = false;
        label.textContent = "Send OTP";
      }
    }, 1000);
  }
</script>

<%@ include file="/views/common/footer.jsp" %>
</body>
</html>
