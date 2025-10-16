<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ include file="/views/common/header.jsp" %>
<%@ page import="com.attendance.constants.Role" %>
<%@ page import="com.attendance.models.User" %>
<%@ page import="com.attendance.models.StudentEnrollment" %>
<%@ page import="com.attendance.models.ClassEntity" %>
<%@ page import="com.attendance.models.Subject" %>
<%@ page import="com.attendance.models.Department" %>
<%@ page import="com.attendance.models.TeacherAssignment" %>
<%@ page import="com.attendance.dao.StudentEnrollmentDao" %>
<%@ page import="com.attendance.dao.impl.StudentEnrollmentDaoImpl" %>
<%@ page import="com.attendance.dao.ClassDao" %>
<%@ page import="com.attendance.dao.impl.ClassDaoImpl" %>
<%@ page import="com.attendance.dao.SubjectDao" %>
<%@ page import="com.attendance.dao.impl.SubjectDaoImpl" %>
<%@ page import="com.attendance.dao.DepartmentDao" %>
<%@ page import="com.attendance.dao.impl.DepartmentDaoImpl" %>
<%@ page import="com.attendance.dao.TeacherAssignmentDao" %>
<%@ page import="com.attendance.dao.impl.TeacherAssignmentDaoImpl" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="java.util.List" %>

<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Profile</title>

    <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">

    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>

<%
    User user = (User) session.getAttribute("user");
    if(user == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<div class="min-h-screen bg-gray-100 flex items-center justify-center px-4 pt-0">
  <div class="bg-white shadow-xl rounded-xl p-8 w-full max-w-md relative hover:shadow-2xl transition-all duration-300">
    
    <!-- Profile Picture -->
    <div class="flex justify-center -mt-20"> 
      <img src="${pageContext.request.contextPath}/data/studentFaces/${user.getUserId()}.jpg" 
           onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/data/studentFaces/default-face.jpg';"
           alt="Profile" 
           class="w-32 h-32 object-cover rounded-full border-4 border-white shadow-md"
           onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/assets/img/default-profile.png';">
    </div>

    <!-- Name and Role -->
    <div class="text-center mt-4">
      <h2 class="text-2xl font-bold text-gray-800">${user.getFullName()}</h2>
      <p class="text-sm text-gray-500 capitalize mt-1">${user.getRole()}</p>
    </div>

    <!-- Common Info for all roles -->
    <div class="mt-6 space-y-3">
      <div class="flex items-center gap-2">
        <i class="fas fa-id-badge text-blue-600"></i>
        <span class="text-gray-600 text-sm">User ID: <strong>${user.getUserId()}</strong></span>
      </div>
      <div class="flex items-center gap-2">
        <i class="fas fa-envelope text-blue-600"></i>
        <span class="text-gray-600 text-sm">${user.getEmail()}</span>
      </div>
      <div class="flex items-center gap-2">
        <i class="fas fa-phone-alt text-blue-600"></i>
        <span class="text-gray-600 text-sm">${user.getPhone()}</span>
      </div>
      <% if ( ! (user.getRole().equalsIgnoreCase(Role.ADMIN) || user.getRole().equalsIgnoreCase(Role.PRINCIPAL) ) ) {%> 
      <hr>
      <%}%>
    </div>

    <%-- Student specific info --%>
    <% if(user.getRole().equalsIgnoreCase(Role.STUDENT)) { 
         StudentEnrollmentDao studentEnrollmentDao = new StudentEnrollmentDaoImpl();
         StudentEnrollment student = studentEnrollmentDao.findByStudent(user.getUserId());
         ClassDao classDao = new ClassDaoImpl();
    %>
    <div class="mt-6 space-y-3">
      <div class="flex items-center gap-2">
        <i class="fas fa-id-card text-blue-600"></i>
        <span class="text-gray-600 text-sm">Enrollment No: <strong><%= student.getEnrollmentId() %></strong></span>
      </div>
      <div class="flex items-center gap-2">
        <i class="fas fa-hashtag text-blue-600"></i>
        <span class="text-gray-600 text-sm">Roll No: <strong><%= student.getRollNumber() %></strong></span>
      </div>
      <div class="flex items-center gap-2">
        <i class="fas fa-chalkboard-teacher text-blue-600"></i>
        <span class="text-gray-600 text-sm">Class: <strong><%= classDao.getClassById(student.getClassId()).getClassName() %></strong></span>
      </div>
      <hr>
    </div>
    <div class="mt-6 space-y-3">
      <div class="flex items-center gap-2">
        <i class="fas fa-calendar-plus text-blue-600"></i>
        <span class="text-gray-600 text-sm">Enrollment Date: <strong><%= student.getEnrollmentDate() %></strong></span>
      </div>
      <div class="flex items-center gap-2">
        <i class="fas fa-clock text-blue-600"></i>
        <span class="text-gray-600 text-sm">Created at: <strong><%= student.getCreatedAt().format(DateTimeFormatter.ofPattern("hh:mm, dd MMM, yyyy")) %></strong></span>
      </div>
      <div class="flex items-center gap-2">
        <i class="fas fa-clock text-blue-600"></i>
        <span class="text-gray-600 text-sm">Updated at: <strong><%= student.getUpdatedAt().format(DateTimeFormatter.ofPattern("hh:mm, dd MMM, yyyy")) %></strong></span>
      </div>
    </div>

    <% } else if(user.getRole().equalsIgnoreCase(Role.TEACHER)) { 
           // Teacher specific info (existing code) can be placed here.
           ClassDao classDao = new ClassDaoImpl();
           SubjectDao subjectDao = new SubjectDaoImpl();
           
           TeacherAssignmentDao taDao = new TeacherAssignmentDaoImpl();
           List<TeacherAssignment> assignments = taDao.findDistinctByTeacher(user.getUserId());
           
           StringBuilder classTeacherOf = new StringBuilder();
           boolean isClassTeacher = classDao.isClassTeacher(user.getUserId());
           if(isClassTeacher) {
              List<ClassEntity> classes = classDao.getClassesByClassTeacherId(user.getUserId());
              for(ClassEntity c : classes){
                  classTeacherOf.append(c.getClassName()).append(" | ");
              }
              if(classTeacherOf.length() > 0) {
                  classTeacherOf.setLength(classTeacherOf.length()-3); // remove trailing separator
              }
           }
           
           StringBuilder subjectsTaughtByTeacher = new StringBuilder();
           List<Subject> subjectList = subjectDao.getSubjectsByTeacherId(user.getUserId());
           if(subjectList != null && !subjectList.isEmpty()){
              for(Subject s : subjectList){
                  subjectsTaughtByTeacher.append(s.getName()).append(" | ");
              }
              if(subjectsTaughtByTeacher.length() > 0) {
                  subjectsTaughtByTeacher.setLength(subjectsTaughtByTeacher.length()-3);
              }
           }
    %>
   
    <div class="mt-6 space-y-3">
      <% if(isClassTeacher) { %>
      <div class="flex items-center gap-2">
        <i class="fas fa-chalkboard-teacher text-blue-600"></i>
        <span class="text-gray-600 text-sm">Class Teacher Of: <strong><%= classTeacherOf.toString() %></strong></span>
      </div>
      <% } %>
      <div class="flex items-center gap-2">
        <i class="fas fa-book-open text-blue-600"></i>
        <span class="text-gray-600 text-sm">Subjects Taught: <strong><%= subjectsTaughtByTeacher.toString() %></strong></span>
      </div>
    </div>
    
    <div class="flex items-center gap-2 mt-2">
        <i class="fas fa-tasks text-blue-600"></i>
        <span class="text-gray-600 text-sm">
          Teacher Assignments: 
          <strong>
            <%
              if(assignments != null && !assignments.isEmpty()){
                  for(TeacherAssignment ta : assignments){
                      out.print("Created: " + ta.getCreatedAt().format(DateTimeFormatter.ofPattern("hh:mm, dd MMM, yyyy"))
                              + " <br>  Updated: " + (ta.getUpdatedAt() != null ? ta.getUpdatedAt().format(DateTimeFormatter.ofPattern("hh:mm, dd MMM, yyyy")) : "N/A")
                              + "");
                  }
              } else {
                  out.print("N/A");
              }
            %>
          </strong>
        </span>
      </div>
    
    <% } else if(user.getRole().equalsIgnoreCase(Role.HOD)) { 
           // HOD specific info
           DepartmentDao departmentDao = new DepartmentDaoImpl();
           Department dept = departmentDao.getDepartmentsByHodId(user.getUserId());
           SubjectDao subjectDao = new SubjectDaoImpl();
           List<Subject> subjects = subjectDao.getSubjectsByTeacherId(user.getUserId());
           TeacherAssignmentDao taDao = new TeacherAssignmentDaoImpl();
           List<TeacherAssignment> assignments = taDao.findDistinctByTeacher(user.getUserId());
           
           StringBuilder subjectsTaughtByHOD = new StringBuilder();
           List<Subject> subjectList = subjectDao.getSubjectsByTeacherId(user.getUserId());
           if(subjectList != null && !subjectList.isEmpty()){
              for(Subject s : subjectList){
            	  subjectsTaughtByHOD.append(s.getName()).append(" | ");
              }
              if(subjectsTaughtByHOD.length() > 0) {
            	  subjectsTaughtByHOD.setLength(subjectsTaughtByHOD.length()-3);
              }
           }
           
    %>
    
    <script type="text/javascript">console.log(<%=assignments.get(0).getCreatedAt()%>)</script>
    
    <div class="mt-6 space-y-3">
      <div class="flex items-center gap-2">
        <i class="fas fa-building text-blue-600"></i>
        <span class="text-gray-600 text-sm">HOD of: <strong><%= dept.getDepartmentName() %></strong></span>
      </div>
      <div class="flex items-center gap-2">
        <i class="fas fa-book-open text-blue-600"></i>
        <span class="text-gray-600 text-sm">
          Subjects Taught: 
            <strong><%= subjectsTaughtByHOD.toString() %></strong>
        </span>
      </div>
      <div class="flex items-center gap-2">
        <i class="fas fa-tasks text-blue-600"></i>
        <span class="text-gray-600 text-sm">
          Teacher Assignments: 
          <strong>
            <%
              if(assignments != null && !assignments.isEmpty()){
                  for(TeacherAssignment ta : assignments){
                      out.print("Created: " + ta.getCreatedAt().format(DateTimeFormatter.ofPattern("hh:mm, dd MMM, yyyy"))
                              + " <br>  Updated: " + (ta.getUpdatedAt() != null ? ta.getUpdatedAt().format(DateTimeFormatter.ofPattern("hh:mm, dd MMM, yyyy")) : "N/A")
                              + "");
                  }
              } else {
                  out.print("N/A");
              }
            %>
          </strong>
        </span>
      </div>
      <hr>
    </div>
    
    <% }%>

   

  </div>
</div>

<%@ include file="/views/common/footer.jsp" %>
