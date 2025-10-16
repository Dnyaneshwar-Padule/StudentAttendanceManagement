<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ include file="/views/common/header.jsp"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Recess setup</title>
</head>
<body class="d-flex flex-column min-vh-100">
<main class="flex-grow-1">
<div class="container mt-5"> 
<h2 class="text-xl font-bold mb-4"><i class="fas fa-utensils text-yellow-500"></i> Manage Mid/Lunch Breaks</h2>


<form method="post" action="${pageContext.request.contextPath}/admin/recess" class="grid grid-cols-1 md:grid-cols-3 gap-4">
    <input type="time" name="start_time" required class="form-input">
    <input type="time" name="end_time" required class="form-input">
    <button type="submit" class="btn btn-primary">Add Break</button>
</form>

<hr class="my-6">

<table class="table-auto w-full border mt-4">
    <thead>
        <tr>
            <th class="border px-4 py-2">Start</th>
            <th class="border px-4 py-2">End</th>
            <th class="border px-4 py-2">Academic Year</th>
            <th class="border px-4 py-2">Action</th>
        </tr>
    </thead>
    <tbody>
        <c:forEach var="r" items="${recessList}">
            <tr>
                <td class="border px-4 py-2">${r.startTime}</td>
                <td class="border px-4 py-2">${r.endTime}</td>
                <td class="border px-4 py-2">${r.academicYear}</td>
                <td class="border px-4 py-2">
                    <form method="post" action="${pageContext.request.contextPath}/admin/delete-recess">
                        <input type="hidden" name="recess_id" value="${r.recessId}">
                        <button class="btn btn-sm btn-danger">Delete</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>
</div>
</main>
<%@ include file="/views/common/footer.jsp"%>
</body>
</html>