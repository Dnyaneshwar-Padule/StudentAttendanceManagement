<%@ page import="com.attendance.models.Department" %>
<%@ page import="com.attendance.models.ClassEntity" %>
<%@ page import="java.util.List" %>
<%@ include file="./views/common/header.jsp" %>
<!DOCTYPE html>
<html lang="en">

    <%
    response.setHeader("Cache-Control","no-cache, no-store, must-revalidate");
    response.setHeader("Pragma","no-cache");
    response.setDateHeader ("Expires", 0);
%>

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register - Student Attendance Management System</title>
    <!-- jQuery, jQuery UI and Bootstrap Bundle with Popper -->
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://code.jquery.com/ui/1.13.2/jquery-ui.min.js"></script>    
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css" rel="stylesheet">
    <!-- jQuery UI CSS for autocomplete -->
    <link rel="stylesheet" href="https://code.jquery.com/ui/1.13.2/themes/base/jquery-ui.css">
    <link href="https://cdn.jsdelivr.net/npm/select2@4.1.0-rc.0/dist/css/select2.min.css" rel="stylesheet" />
	<script src="https://cdn.jsdelivr.net/npm/select2@4.1.0-rc.0/dist/js/select2.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
    
    <style>
        body {
            background: linear-gradient(135deg, #e0f7fa, #f0f4ff);
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        .card {
            border-radius: 16px;
            box-shadow: 0 8px 20px rgba(0,0,0,0.1);
            transition: all 0.3s ease;
        }
        .card:hover {
            transform: scale(1.01);
        }
        .welcome-header {
            font-weight: 700;
            background: linear-gradient(90deg, #3b7ddd, #42a5f5);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
        }
        .hidden-section {
            display: none;
        }
    </style>
    

    
    
</head>
<body class="d-flex flex-column min-vh-100">
<main class="flex-grow-1">
    <div class="container py-5" style="margin-top: 95px">
        <div class="row justify-content-center">
            <div class="col-lg-8">
                <div class="card p-5">
                    <h2 class="text-center welcome-header mb-4">Register</h2>
                    
                    <%-- Check if pricipal exists  --%>
					<%
					Boolean isPrincipalExists = (Boolean) request.getAttribute("isPrincipalExists");
								if (isPrincipalExists == null)
									isPrincipalExists = false; // Default if not set
					%>
					<%-- Display error message if any --%>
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
            				title: 'Registration Successful!',
            				text: '<%=request.getAttribute("success").toString().replace("'", "\\'")%>',
            				confirmButtonText: 'Ok',
            				allowOutsideClick: false
        				}).then((result) => {
            				if (result.isConfirmed) {
                				window.location.href = '<%=request.getContextPath()%>'; // Replace with your actual home page
            				}
        				});
    				</script>
					<%
					}
					%>
					
					<%
					if (request.getAttribute("successForPrincipal") != null) {
					%>
					<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
					<script>
        				Swal.fire({
            				icon: 'success',
            				title: 'Registration Successful!',
            				text: '<%=request.getAttribute("successForPrincipal").toString().replace("'", "\\'")%>',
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


					<form action="${pageContext.request.contextPath}/register" method="post" id="registerForm" enctype="multipart/form-data">
                        <!-- Step 1: Common Information -->
                        <input type="hidden" name="mail" id="mail">
                        <div id="commonInfo">
                            <div class="mb-3">
                                <label for="fullName" class="form-label">Full Name <font color="red"> <strong>*</strong> </font> </label>
                                <input type="text" class="form-control" id="fullName" name="fullName" required>
                            </div>
                            <div class="mb-3">
                            
<div class="mb-3">
    <label for="email" class="form-label">Email <font color="red"><strong>*</strong></font></label>
    <div class="input-group">
        <input type="email" class="form-control" id="email" name="email" required>
        <button type="button" class="btn btn-primary" id="sendOtpBtn">
            <span class="spinner-border spinner-border-sm text-light d-none" role="status" id="otpSpinner"></span>
            <span id="otpBtnText">Send OTP</span>
        </button>
    </div>
</div>


<div class="mb-3">
<div id="otpMessage" class="mt-4 text-sm text-gray-600 bg-yellow-50 border-l-4 border-yellow-400 p-3 rounded-md shadow-sm">
  			<strong>Note:</strong> If you don't see the OTP email in your inbox, please check your <span class="font-medium">Spam</span> or <span class="font-medium">Promotions</span> folder. 
  			Mark it as <span class="italic">"Not Spam"</span> to ensure future emails are delivered to your inbox.
		</div>
</div>

<!-- Email Error Message -->
<div class="form-text text-danger d-none" id="emailErrorMsg"></div>

<!-- OTP Section -->
<div class="mb-3 hidden-section" id="otpSection">
    <div class="input-group">
        <input type="number" class="form-control" id="otpInput" placeholder="Enter the OTP">
        <button class="btn btn-success" type="button" id="verifyOtpBtn">Verify</button>
    </div>
    <div class="form-text text-danger d-none" id="otpErrorMsg"></div>
    <div class="form-text text-success d-none" id="otpVerifiedText">Email verified successfully!</div>
</div>

                            
                    <div class="mb-3">
    <label for="phone" class="form-label">
        Phone Number <font color="red"><strong>*</strong></font>
    </label>
    <input type="tel" class="form-control" id="phone" name="phone" 
           onkeyup="checkValidPhone(this.value)" 
           onkeydown="restrictPhoneInput(event)">
    <div class="invalid-feedback">Please enter a valid 10-digit phone number starting with 6, 7, 8, or 9.</div>
</div>

                            <div class="mb-3">
                                <label for="address" class="form-label">Address</label>
                                <textarea class="form-control" id="address" name="address" rows="2"></textarea>
                            </div>
                            
                            <div class="mb-3">
                                <label for="password" class="form-label">Password <font color="red"> <strong>*</strong> </font></label>
                                <input type="password" class="form-control" id="password" name="password" required minlength="6" maxlength="20">
                                <div class="form-text">Password must be 6-20 characters long</div>
                            </div>
                            
                            <div class="mb-3">
                                <label for="confirmPassword" class="form-label">Confirm Password <font color="red"> <strong>*</strong> </font></label>
                                <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required>
                            </div>
                            
                            <div class="mb-3">
                                <label for="role" class="form-label">Role <font color="red"> <strong>*</strong> </font></label>
                                <select class="form-select" id="role" name="role" onchange="updateFieldRequirements()"  required>
                                    <option value="">Select Role</option>
                                    <option value="Student">Student</option>
                                    <option value="Teacher">Teacher</option>
                                    <option value="HOD">Head of Department (HOD)</option>
                                    
                                    <% if ( ! isPrincipalExists) { %>
                                    <option value="Principal">Principal</option>
                                    <% }%>
                                    
                                </select>
                                <div class="form-text">Note: Your role will need verification.</div>
                            </div>
                        </div>
                        </div>
                        <!-- Step 2: Role-Specific Information -->
                        <!-- For Students -->
                        <div id="studentFields" class="hidden-section">
                            <hr>
                            <h5>Student Details</h5>
                            <div class="mb-3">
                                <label for="classId" class="form-label">Select Class <font color="red"> <strong>*</strong> </font></label>
                                <select class="form-select" id="classId" name="classId">
                                    <option value="">Select Class</option>
                                    <%-- Assume "classes" attribute is set in request scope as List<ClassEntity> --%>
                                    <% List<ClassEntity> classes = (List<ClassEntity>) request.getAttribute("classes");
                                       if (classes != null) {
                                           for (ClassEntity cls : classes) { %>
                                    <option value="<%= cls.getId() %>"><%= cls.getClassName() %></option>
                                    <%    }
                                       }
                                    %>
                                </select>
                            </div>
                            <div class="mb-3">
                                <label for="enrollmentNumber" class="form-label">Enrollment Number <font color="red"> <strong>*</strong> </font></label>
                                <input type="number"  min="1"  class="form-control" id="enrollmentNumber" name="enrollmentNumber" required>
                            </div>
                            <div class="mb-3">
                                <label for="rollNumber" class="form-label">Roll Number <font color="red"> <strong>*</strong> </font></label>
                                <input type="number" min="1" max="2000" class="form-control" id="rollNumber" name="rollNumber" required>
                            </div>
							<div class="mb-3">
								<label for="faceImage" class="form-label">Upload Face
									Image <font color="red"> <strong>*</strong>
								</font>
								</label> <input type="file" class="form-control" id="faceImage"
									name="faceImage" accept="image/jpeg" required>
								<div class="form-text">Only JPEG (.jpg/.jpeg) image is
									allowed. Used for facial attendance.</div>
							</div>

						</div>
                        
                        <!-- For Teachers/HOD -->
                        <div id="teacherFields" class="hidden-section">
                            <hr>
                            <h5>Teacher Details</h5>
                            <div class="mb-3">
                                <label for="departmentId" class="form-label">Department <font color="red"> <strong>*</strong> </font></label>
                                <select class="form-select" id="departmentId" name="departmentId" onchange="clearSelectedSubjects()">
                                    <option value="">Select Department</option>
                                    <% List<Department> departments = (List<Department>) request.getAttribute("departments");
                                       if (departments != null) {
                                           for (Department dept : departments) { %>
                                    	<option value="<%= dept.getDepartmentId() %>"><%= dept.getDepartmentName() %></option>
                                    <%    }
                                       }
                                    %>
                                </select>
                            </div>
                            <div class="mb-3">
    							<label for="subjectSelect" class="form-label">Subjects You Teach (Select One or More)</label>
    								<select class="form-select" id="subjectSelect" name="subjectSelect[]" multiple="multiple" required>
       									 <!-- Options will be loaded dynamically via AJAX or pre-populated -->
    								</select>
							</div>
                           
                        </div>
                        
                        <div class="mt-4">
                            <button type="submit" class="btn btn-primary w-100">Register</button>
                        </div>
                    </form>
                </div>

                <div class="mt-4 text-center">
                    <p>Already have an account? <a href="${pageContext.request.contextPath}/login">Login here</a></p>
                </div>
            </div>
        </div>
    </div>


   </main>
    
    
    <script>
    
    let countdownInterval;
    let verified = false;

    document.addEventListener("DOMContentLoaded", function () {
        const sendOtpBtn = document.getElementById("sendOtpBtn");
        const verifyBtn = document.getElementById("verifyOtpBtn");
        const otpSection = document.getElementById("otpSection");
        const emailField = document.getElementById("email");
        const otpInput = document.getElementById("otpInput");
        const registerBtn = document.getElementById("registerForm").querySelector('button[type="submit"]');
        const otpSpinner = document.getElementById("otpSpinner");
        const otpBtnText = document.getElementById("otpBtnText");
        const otpVerifiedText = document.getElementById("otpVerifiedText");
        const otpMessage = document.getElementById("otpMessage");

        const emailErrorMsg = document.getElementById("emailErrorMsg");
        const otpErrorMsg = document.getElementById("otpErrorMsg");

        registerBtn.disabled = true;
        otpMessage.style.display = 'none';
        
        sendOtpBtn.addEventListener("click", function () {
            const email = emailField.value.trim();
            emailField.disabled = true;
            // Reset error messages
            emailErrorMsg.classList.add("d-none");
            otpErrorMsg.classList.add("d-none");

            if (!email) {
                emailErrorMsg.textContent = "Please enter your email.";
                emailErrorMsg.classList.remove("d-none");
                return;
            }

            sendOtpBtn.disabled = true;
            otpSpinner.classList.remove("d-none");
            otpBtnText.textContent = "Sending...";

            fetch("<%=request.getContextPath()%>/verify-email", {
                method: "POST",
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: 'action=sendOtp&email=' + encodeURIComponent(email)
            })
            .then(response => response.text())
            .then(data => {
                switch (data) {
                    case "sent":
                        otpSection.classList.remove("hidden-section");
                        otpMessage.style.display = 'block';
                        startTimer(sendOtpBtn, otpBtnText, 30);
                        emailField.disabled = true;
                        break;
                    case "account_exists":
                        emailErrorMsg.textContent = "Account already exists with given email address.";
                        emailErrorMsg.classList.remove("d-none");
                        sendOtpBtn.disabled = false;
                        emailField.disabled = false;
                        break;
                    case "failed":
                    case "error":
                    default:
                        emailErrorMsg.textContent = "Failed to send OTP. Please try again later.";
                        emailErrorMsg.classList.remove("d-none");
                        sendOtpBtn.disabled = false;
                        emailField.disabled = false;
                        break;
                }
            })
            .catch(error => {
                emailErrorMsg.textContent = "Server error. Please try again.";
                emailErrorMsg.classList.remove("d-none");
                sendOtpBtn.disabled = false;
                emailField.disabled = false;
            })
            .finally(() => {
                otpSpinner.classList.add("d-none");
                otpBtnText.textContent = "Send OTP";
            });
        });

        verifyBtn.addEventListener("click", function () {
            const email = emailField.value.trim();
            const otp = otpInput.value.trim();

            otpErrorMsg.classList.add("d-none");
            otpVerifiedText.classList.add("d-none");

            if (!otp) {
                otpErrorMsg.textContent = "Please enter the OTP.";
                otpErrorMsg.classList.remove("d-none");
                return;
            }

            fetch("<%=request.getContextPath()%>/verify-email", {
                method: "POST",
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: 'action=verifyOtp&email=' + encodeURIComponent(email) + '&otp=' + encodeURIComponent(otp)
            })
            .then(response => response.text())
            .then(data => {
                switch (data) {
                case "success":
                    verified = true;

                    // Disable inputs
                    otpInput.disabled = true;
                    verifyBtn.disabled = true;
                    emailField.disabled = true;
                    const mail = document.getElementById("mail");
                    
                    mail.value = emailField.value.trim();
                    mail.innerText = emailField.value.trim();
                    mail.innerHTML = emailField.value.trim();
                    
                    console.log(mail.value);
                    
                    // Hide Send OTP button
                    document.getElementById("sendOtpBtn").classList.add("d-none");

                    // Hide label, input field and verify button individually
                    const labelElement = document.querySelector("#otpSection label");
    				if (labelElement) {
        				labelElement.classList.add("d-none");
    				}
                    document.querySelector("#otpSection .input-group").classList.add("d-none");

                    // Hide error message if visible
                    otpErrorMsg.classList.add("d-none");
                    otpMessage.style.display = 'none';
                    
                    // Show success message only
                    otpVerifiedText.classList.remove("d-none");

                    // Enable register button
                    registerBtn.disabled = false;

                    break;
                    case "expired":
                        otpErrorMsg.textContent = "The OTP has expired. Please request a new one.";
                        otpErrorMsg.classList.remove("d-none");
                        break;
                    case "invalid":
                        otpErrorMsg.textContent = "Invalid OTP. Please check and try again.";
                        otpErrorMsg.classList.remove("d-none");
                        break;
                    case "not_found":
                        otpErrorMsg.textContent = "No OTP was sent to this email. Please request it first.";
                        otpErrorMsg.classList.remove("d-none");
                        break;
                    default:
                        otpErrorMsg.textContent = "Verification failed. Try again.";
                        otpErrorMsg.classList.remove("d-none");
                }
            })
            .catch(error => {
            	console.log(error);
                otpErrorMsg.textContent = "Server error during verification.";
                otpErrorMsg.classList.remove("d-none");
            });
        });

        function startTimer(button, label, seconds) {
            let time = seconds;
            label.textContent = 'Retry in '+ time + 's';
            countdownInterval = setInterval(() => {
                time--;
                label.textContent = 'Retry in '+time+'s';
                if (time <= 0) {
                    clearInterval(countdownInterval);
                    button.disabled = false;
                    label.textContent = "Send OTP";
                }
            }, 1000);
        }
    });

    function checkValidPhone(value) {
        const phoneInput = document.getElementById("phone");
        const phoneRegex = /^[6-9]\d{9}$/;

        if (!phoneRegex.test(value)) {
            phoneInput.classList.add("is-invalid");
            phoneInput.classList.remove("is-valid");
        } else {
            phoneInput.classList.remove("is-invalid");
            phoneInput.classList.add("is-valid");
        }
    }

    function restrictPhoneInput(e) {
        const allowedKeys = [
            "Backspace", "Delete", "ArrowLeft", "ArrowRight", "Tab"
        ];
        const phoneInput = document.getElementById("phone");

        // Allow navigation keys and control keys
        if (allowedKeys.includes(e.key)) {
            return;
        }

        // Block non-digits
        if (!/^\d$/.test(e.key)) {
            e.preventDefault();
            return;
        }

        // Block further digits if length is 10
        if (phoneInput.value.length >= 10) {
            e.preventDefault();
        }
    }
   
    function updateFieldRequirements() {
        var roleSelect = document.getElementById("role");
        var selectedRole = roleSelect.value;

        var classField = document.getElementById("classId");
        var enrollmentField = document.getElementById("enrollmentNumber");
        var rollField = document.getElementById("rollNumber");
        var faceInput = document.getElementById("faceImage");
        var departmentField = document.getElementById("departmentId");
        var subjectSelect = document.getElementById("subjectSelect");

        // Helper functions
        function setRequired(field, required) {
            if (field) field.required = required;
        }

        function setDisplay(field, visible) {
            if (field) field.style.display = visible ? "block" : "none";
        }

        function setValue(field, value) {
            if (field) field.value = value;
        }

        if (selectedRole === "Principal") {
            // Nothing is required or visible
            setRequired(classField, false);
            setDisplay(classField, false);

            setRequired(enrollmentField, false);
            setDisplay(enrollmentField, false);
            setValue(enrollmentField, "NA");

            setRequired(rollField, false);
            setDisplay(rollField, false);
            setValue(rollField, "NA");

            setRequired(faceInput, false);
            setDisplay(faceInput, false);

            setRequired(departmentField, false);
            setDisplay(departmentField, false);

            setRequired(subjectSelect, false);
            setDisplay(subjectSelect, false);

        } else if (selectedRole === "Student") {
            // Required: class, enrollment, roll, face
            setRequired(classField, true);
            setDisplay(classField, true);

            setRequired(enrollmentField, true);
            setDisplay(enrollmentField, true);
            setValue(enrollmentField, "");

            setRequired(rollField, true);
            setDisplay(rollField, true);
            setValue(rollField, "");

            setRequired(faceInput, true);
            setDisplay(faceInput, true);

            setRequired(departmentField, false);
            setDisplay(departmentField, false);

            setRequired(subjectSelect, false);
            setDisplay(subjectSelect, false);

        } else if (selectedRole === "Teacher" || selectedRole === "HOD") {
            // Required: department and subject
            setRequired(departmentField, true);
            setDisplay(departmentField, true);

            setRequired(subjectSelect, true);
            setDisplay(subjectSelect, true);
            setValue(subjectSelect, "");

            setRequired(classField, false);
            setDisplay(classField, false);

            setRequired(enrollmentField, false);
            setDisplay(enrollmentField, false);
            setValue(enrollmentField, "NA");

            setRequired(rollField, false);
            setDisplay(rollField, false);
            setValue(rollField, "NA");

            setRequired(faceInput, false);
            setDisplay(faceInput, false);

        } else {
            // Default: show all optional
            setRequired(classField, false);
            setDisplay(classField, true);

            setRequired(enrollmentField, false);
            setDisplay(enrollmentField, true);
            setValue(enrollmentField, "");

            setRequired(rollField, false);
            setDisplay(rollField, true);
            setValue(rollField, "");

            setRequired(faceInput, false);
            setDisplay(faceInput, true);

            setRequired(departmentField, false);
            setDisplay(departmentField, true);

            setRequired(subjectSelect, false);
            setDisplay(subjectSelect, true);
        }
    }



    function clearSelectedSubjects() {
        // Clear all child elements (options) from the subjectSelect element.
        document.getElementById('subjectSelect').innerHTML = '';
    }
    
        $(document).ready(function() {
        	
        	 // Initialize Select2 on the multi-select element
            $("#subjectSelect").select2({
                placeholder: "Search and select subjects",
                allowClear: true,
                minimumInputLength: 2,
                ajax: {
                    url: "${pageContext.request.contextPath}/getSubjectsByDepartment", // Your endpoint to load subjects
                    dataType: 'json',
                    delay: 250,
                    data: function (params) {
                        // You can send additional data like the departmentId here if needed
                        return {
                            term: params.term,
                            departmentId: $("#departmentId").val()
                        };
                    },
                    processResults: function (data) {
                        // Format the response into the format expected by Select2.
                        // Example: [{ id: 'MATH101', text: 'Mathematics (MATH101)' }, ...]
                        return {
                            results: data
                        };
                    },
                    cache: true
                }
            });
            // Initially hide role-specific sections
            // Show hide fields based on role selection
            $('#studentFields, #teacherFields').hide();
            $('#role').change(function() {
                var selectedRole = $(this).val();
                // Hide all role-specific sections initially
                $('#studentFields, #teacherFields').hide();

                if (selectedRole === 'Student') {
                    $('#studentFields').show();
                } else if (selectedRole === 'Teacher' || selectedRole === 'Class Teacher' || selectedRole === 'HOD') {
                    $('#teacherFields').show();
                }
            });

            // Trigger change event on page load to set proper visibility
            $('#role').trigger('change');

            // Validate password confirmation on form submit
            $('#registerForm').submit(function(e) {
                var pass = $('#password').val();
                var confirm = $('#confirmPassword').val();
                if (pass !== confirm) {
                    alert("Passwords do not match!");
                    e.preventDefault();
                }
            });

            // Initialize autocomplete for subject search
            $("#subjectInput").autocomplete({
                source: function(request, response) {
                    $.ajax({
                        url: "${pageContext.request.contextPath}/subjectSearch",
                        dataType: "json",
                        data: { term: request.term },
                        success: function(data) {
                            response(data);
                        }
                    });
                },
                minLength: 2,
                select: function(event, ui) {
                    $("#subjectInput").val(ui.item.label);
                    $("#subjectCode").val(ui.item.value);
                    return false;
                }
            });
        });
    </script>
<%@ include file="./views/common/footer.jsp" %>
</body>
</html>
