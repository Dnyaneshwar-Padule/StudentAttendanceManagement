<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ include file="/views/common/header.jsp" %>
<%@ page import="java.util.List" %>
<%@ page import="com.attendance.models.Student" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>


<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Students - Principal</title>


    <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

<!-- Tailwind CSS CDN -->
<link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
<!-- Font Awesome CDN -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">

	<style>
	
@keyframes running-underline {
    0% {
        width: 0;
        left: 0;
    }
    50% {
        width: 100%;
        left: 0;
    }
    100% {
        width: 0;
        left: 100%;
    }
}

.animated-underline {
    position: relative;
    text-decoration: none;
    overflow: hidden;
}

.animated-underline::after {
    content: "";
    position: absolute;
    bottom: -2px;
    height: 2px;
    width: 100%;
    background-color: currentColor;
    transition: 0.3s ease-in-out;
    transform: scaleX(0);
}

/* 🔥 Hover effect when toggle is ON (green) */
.active-toggle:hover::after {
    transform: scaleX(1);
    animation: running-underline 1.5s infinite linear;
}

/* 🔥 Always running when toggle is OFF (red) */
.inactive-toggle::after {
    transform: scaleX(1);
    animation: running-underline 1.5s infinite linear;
}


	
	
/* Toast Styles */
.toast {
    display: flex;
    align-items: center;
    padding: 12px 20px;
    border-radius: 8px;
    font-size: 16px;
    font-weight: 500;
    color: #fff;
    position: relative;
    box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
    margin-bottom: 10px;
    opacity: 0;
    transform: translateX(100%);
    animation: slideIn 0.5s forwards, fadeOut 0.5s 4s forwards;
}
.toast.success { background-color: #28a745; } /* Green for success */
.toast.error { background-color: #dc3545; }   /* Red for error */
.toast i { margin-right: 10px; font-size: 20px; }
.toast .close-btn {
    position: absolute;
    right: 10px;
    top: 50%;
    transform: translateY(-50%);
    cursor: pointer;
}
.toast .close-btn:hover { opacity: 0.8; }

@keyframes slideIn {
    from { opacity: 0; transform: translateX(100%); }
    to { opacity: 1; transform: translateX(0); }
}
@keyframes fadeOut {
    from { opacity: 1; }
    to { opacity: 0; transform: translateX(100%); }
}
			
	</style>
</head>


<%
    String successMessage = (String) request.getSession().getAttribute("successMessage");
    String errorMessage = (String) request.getSession().getAttribute("errorMessage");

    // Clear messages after fetching to prevent showing again on refresh
    request.getSession().setAttribute("successMessage", null);
    request.getSession().setAttribute("errorMessage", null);
%>

<!-- Toast Container -->
<div id="toast-container" style="position: fixed; top: 50%; left: 50%; transform: translate(-50%, -50%); z-index: 1000; text-align: center;"></div>


<div class="min-h-screen bg-gray-100 p-6 pt-24">
    <!-- 1. Welcome Section -->
    <div class="mb-8 flex flex-col md:flex-row items-center justify-center">
        <div>
            <h1 class="text-3xl font-bold text-gray-800">Manage Students</h1>
        </div>
    </div>

    <!-- 2. Search Form with Live Suggestions -->
    <div class="flex justify-center mb-6">
        <form action="<%= request.getContextPath() %>/principal/manage-students" method="GET" class="relative w-full max-w-lg">
            <div class="relative">
                <input type="text" id="searchInput" name="query" class="w-full bg-white border border-gray-300 rounded-full py-2 px-4 shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition" placeholder="Search by Name or Enrollment No" autocomplete="off">
                <div class="absolute inset-y-0 right-4 flex items-center pointer-events-none">
                    <i class="fas fa-search text-gray-400"></i>
                </div>
            </div>
            <div id="suggestionBox" class="absolute w-full bg-white border border-gray-200 rounded-lg shadow-md mt-1 hidden"></div>
        </form>
    </div>

    <!-- 3. Filters: Class (Left) & Academic Year (Right) -->
    <div class="flex justify-between items-center mb-6">
        <!-- Class Dropdown (Left) -->
        <div class="w-1/3">
            <label for="classDropdown" class="block text-sm font-medium text-gray-700">Select Class</label>
            <select id="classDropdown" name="classId" class="mt-1 block w-full py-2 px-3 border border-gray-300 bg-white rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500">
                <option value="">All Classes</option>
                <!-- Options will be populated via JavaScript -->
            </select>
        </div>
        <!-- Academic Year Dropdown (Right) -->
        <div class="w-1/3">
            <label for="yearDropdown" class="block text-sm font-medium text-gray-700">Select Academic Year</label>
            <select id="yearDropdown" name="academicYear" class="mt-1 block w-full py-2 px-3 border border-gray-300 bg-white rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500">
                <option value="">All Years</option>
                <!-- Options will be populated via JavaScript -->
            </select>
        </div>
    </div>

    <!-- 4. Students Table -->
    <div class="overflow-x-auto">
        <table class="min-w-full bg-white shadow-md rounded-lg overflow-hidden">
            <thead class="bg-gray-800 text-white">
                <tr>
                    <th class="w-1/6 py-3 px-4 uppercase font-semibold text-sm">Enrollment No</th>
                    <th class="w-1/4 py-3 px-4 uppercase font-semibold text-sm">Name</th>
                    <th class="w-1/6 py-3 px-4 uppercase font-semibold text-sm">Roll Number</th>
                    <th class="w-1/6 py-3 px-4 uppercase font-semibold text-sm">Department</th>
                    <th class="w-1/6 py-3 px-4 uppercase font-semibold text-sm">Class</th>
                    <th class="w-1/6 py-3 px-4 uppercase font-semibold text-sm">Academic Year</th>
                    <th class="w-1/6 py-3 px-4 uppercase font-semibold text-sm">Status</th>
                    <th class="w-1/6 py-3 px-4 uppercase font-semibold text-sm">Actions</th>
                </tr>
            </thead>
            <tbody class="text-gray-700">
                <% 
                    List<Student> students = (List<Student>) request.getAttribute("students");
                    if (students != null && !students.isEmpty()) {
                        for (Student student : students) { 
                %>
                    <tr class="border-b hover:bg-gray-100" id="<%= student.getStudentEnrollmentId() %>">
                        <td class="py-3 px-4"><%= student.getStudentEnrollmentId() %></td>
                        <td class="py-3 px-4"><%= student.getName() %></td>
                        <td class="py-3 px-4"><%= student.getStudentRollNumber() %></td>
                        <td class="py-3 px-4"><%= student.getDepartmentName() %></td>
                        <td class="py-3 px-4"><%= student.getClassName() %></td>
                        <td class="py-3 px-4"><%= student.getAcademicYear() %></td>
                        <td class="py-3 px-4"><%= student.getStudentEnrollmentStatus() %></td>
                        <td class="py-3 px-4 text-center">    
                            <a  href="${pageContext.request.contextPath}/principal/edit-student?id=${student.getStudentEnrollmentId()}"
 								class="text-blue-500 hover:underline mr-2">  
                                <i class="fas fa-edit"></i>
                            </a>
                            <a  href="javascript:void(0);"
								class="text-<%=student.getStudentEnrollmentStatus().equals("Active") ? "green" : "red"%>-500 animated-underline <%=student.getStudentEnrollmentStatus().equals("Active") ? "active-toggle" : "inactive-toggle"%>   change-status"
								data-id="<%=student.getStudentEnrollmentId()%>">
								 	<i
										class="fas fa-toggle-<%=student.getStudentEnrollmentStatus().equals("Active") ? "on" : "off"%>">
									</i>
							</a>
					</td>
                    </tr>
                <%      } 
                    } else { 
                %>
                    <tr>
                        <td colspan="8" class="py-4 px-4 text-center text-gray-500">No students found</td>
                    </tr>
                <% } %>
            </tbody>
        </table>
    </div>
</div>

<!-- JavaScript to Populate Dropdowns and Update Table -->
<script>
document.addEventListener("DOMContentLoaded", function () {
	
	
	let successMessage = "<%= successMessage != null ? successMessage : "" %>";
    let errorMessage = "<%= errorMessage != null ? errorMessage : "" %>";

    function showToast(message, type) {
        let toastContainer = document.getElementById("toast-container");
        let toast = document.createElement("div");

        toast.innerHTML = message;
        toast.style.padding = "12px 20px";
        toast.style.marginBottom = "10px";
        toast.style.borderRadius = "5px";
        toast.style.color = "#fff";
        toast.style.fontSize = "16px";
        toast.style.boxShadow = "0 4px 6px rgba(0,0,0,0.1)";
        toast.style.transition = "opacity 0.5s ease-in-out";
        
        if (type === "success") {
            toast.style.backgroundColor = "#28a745"; // Green
        } else if (type === "error") {
            toast.style.backgroundColor = "#dc3545"; // Red
        }

        toastContainer.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = "0";
            setTimeout(() => {
                toast.remove();
            }, 500);
        }, 3000); // Hide after 3 sec
    }

    if (successMessage.trim() !== "") {
        showToast(successMessage, "success");
    }
    if (errorMessage.trim() !== "") {
        showToast(errorMessage, "error");
    }
	
	
    // Populate Class Dropdown
    fetch("<%= request.getContextPath() %>/get-classes")
        .then(response => response.json())
        .then(data => {
            let classDropdown = document.getElementById("classDropdown");
            data.forEach(classObj => {
                let option = document.createElement("option");
                option.value = classObj.id;
                option.textContent = classObj.className;
                classDropdown.appendChild(option);
            });
            // Set the selected value if provided
            const urlParams = new URLSearchParams(window.location.search);
            if(urlParams.has("classId")) {
                classDropdown.value = urlParams.get("classId");
            }
        })
        .catch(error => console.error("Error fetching class data:", error));

    // Populate Academic Year Dropdown
    fetch("<%= request.getContextPath() %>/get-academic-years")
        .then(response => response.json())
        .then(data => {
            let yearDropdown = document.getElementById("yearDropdown");
            data.forEach(year => {
                let option = document.createElement("option");
                option.value = year;
                option.textContent = year;
                yearDropdown.appendChild(option);
            });
            // Set the selected value if provided
            const urlParams = new URLSearchParams(window.location.search);
            if(urlParams.has("academicYear")) {
                yearDropdown.value = urlParams.get("academicYear");
            }
        })
        .catch(error => console.error("Error fetching academic year data:", error));

    // Function to fetch and update student data
    function fetchStudentData() {
        let classId = document.getElementById("classDropdown").value;
        let academicYear = document.getElementById("yearDropdown").value;
        let searchQuery = document.getElementById("searchInput").value.trim();
        
        let url = "<%= request.getContextPath() %>/principal/manage-students?";
        if (classId) url += "classId=" + encodeURIComponent(classId) + "&";
        if (academicYear) url += "academicYear=" + encodeURIComponent(academicYear) + "&";
        if (searchQuery) url += "query=" + encodeURIComponent(searchQuery) + "&";

        // Remove trailing '&' if any
        url = url.replace(/[&?]$/, "");

        fetch(url,
        		{
    		headers: { "X-Requested-With": "XMLHttpRequest" }
		})
            .then(response => response.json())
            .then(data => {
                let tbody = document.querySelector("tbody");
                tbody.innerHTML = "";
                if (data.length === 0) {
                    tbody.innerHTML = `<tr>
                        <td colspan="8" class="py-4 px-4 text-center text-gray-500">No students found</td>
                    </tr>`;
                    return;
                }
                data.forEach(student => {
                	let row = '';
                	if(student.studentEnrollmentStatus == 'Active'){
                		row = '<tr class="border-b hover:bg-gray-100">' +
                        '<td class="py-3 px-4"> '+ student.studentEnrollmentId +'</td> '+
                        '<td class="py-3 px-4"> '+ student.name +'</td> '+
                        '<td class="py-3 px-4"> '+ student.studentRollNumber +'</td> '+
                        '<td class="py-3 px-4"> '+ student.departmentName +'</td> '+
                        '<td class="py-3 px-4"> '+ student.className +'</td> '+
                        '<td class="py-3 px-4"> '+ student.academicYear +'</td> '+
                        '<td class="py-3 px-4"> '+ student.studentEnrollmentStatus +'</td> '+
                        '<td class="py-3 px-4 text-center"> '+
                            '<a href="<%= request.getContextPath() %>/principal/edit-student?id=' + student.studentEnrollmentId + '" class="text-blue-500 hover:underline mr-2"><i class="fas fa-edit"></i></a>' +
                            '<a href="javascript:void(0);" class="text-green-500 animated-underline  active-toggle  change-status"  data-id="' + student.studentEnrollmentId + '"> <i class="fas fa-toggle-on"></i></a>' +
                        '</td>' +
                    '</tr>';
                	}else{
                		row = '<tr class="border-b hover:bg-gray-100">' +
                        '<td class="py-3 px-4"> '+ student.studentEnrollmentId +'</td> '+
                        '<td class="py-3 px-4"> '+ student.name +'</td> '+
                        '<td class="py-3 px-4"> '+ student.studentRollNumber +'</td> '+
                        '<td class="py-3 px-4"> '+ student.departmentName +'</td> '+
                        '<td class="py-3 px-4"> '+ student.className +'</td> '+
                        '<td class="py-3 px-4"> '+ student.academicYear +'</td> '+
                        '<td class="py-3 px-4"> '+ student.studentEnrollmentStatus +'</td> '+
                        '<td class="py-3 px-4 text-center"> '+
                            '<a href="<%= request.getContextPath() %>/principal/edit-student?id=' + student.studentEnrollmentId + '" class="text-blue-500 hover:underline mr-2"><i class="fas fa-edit"></i></a>' +
                            '<a href="javascript:void(0);" class="text-red-500 animated-underline inactive-toggle  change-status"  data-id="' + student.studentEnrollmentId + '"> <i class="fas fa-toggle-off"></i></a>' +
                        '</td>' +
                    '</tr>';
                	}       	

                    tbody.innerHTML += row;
                });
            })
            .catch(error => console.error("Error fetching student data:", error));
    }

    // Listen for changes in dropdowns
    document.getElementById("classDropdown").addEventListener("change", fetchStudentData);
    document.getElementById("yearDropdown").addEventListener("change", fetchStudentData);

    // Listen for search input keyup events to trigger fetching (if needed)
    document.getElementById("searchInput").addEventListener("keyup", function() {
        // You can debounce this if desired
        fetchStudentData();
    });

    // Initial fetch on page load
    fetchStudentData();
});

// Live Search Suggestions (Optional)
// You can remove this if you don't need live suggestions.
document.getElementById("searchInput").addEventListener("keyup", function() {
    let query = this.value.trim();
    let suggestionBox = document.getElementById("suggestionBox");

    if (query.length < 2) {
        suggestionBox.style.display = "none";
        return;
    }

    fetch("<%= request.getContextPath() %>/principal/manage-students?query=" + encodeURIComponent(query))
        .then(response => response.json())
        .then(data => {
            suggestionBox.innerHTML = "";
            if (data.length > 0) {
                data.forEach(item => {
                    let div = document.createElement("div");
                    div.classList.add("px-4", "py-2", "cursor-pointer", "hover:bg-gray-100", "transition");
                    div.innerHTML = `<strong>${item.name}</strong> (${item.enrollmentNo})`;
                    div.onclick = function() {
                        document.getElementById("searchInput").value = item.name;
                        suggestionBox.style.display = "none";
                        fetchStudentData();
                    };
                    suggestionBox.appendChild(div);
                });
                suggestionBox.style.display = "block";
            } else {
                suggestionBox.style.display = "none";
            }
        })
        .catch(error => console.error("Error fetching suggestions:", error));
});


document.addEventListener("click", function (event) {
    if (event.target.closest(".change-status")) {
        let button = event.target.closest(".change-status");
        let studentId = button.getAttribute("data-id");
        let row = button.closest("tr");  // Get the row of the student

        fetch("<%= request.getContextPath() %>/principal/change-student-status", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: "id=" + studentId
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                // Update status text
                let statusCell = row.querySelector("td:nth-child(7)");
                statusCell.textContent = data.newStatus;

                // Change toggle icon and color
                let icon = button.querySelector("i");
                
                if (data.newStatus === "Active") {
                    icon.classList.replace("fa-toggle-off", "fa-toggle-on");
                    button.classList.replace("text-red-500", "text-green-500");
                } else {
                    icon.classList.replace("fa-toggle-on", "fa-toggle-off");
                    button.classList.replace("text-green-500", "text-red-500");
                }

                // Change row color (optional)
                row.style.backgroundColor = data.newStatus === "Active" ? "#d4edda" : "#f8d7da";
            } else {
                alert("Error: " + data.message);
            }
        })
        .catch(error => console.error("Error:", error));
    }
});




</script>

<%@ include file="/views/common/footer.jsp" %>
