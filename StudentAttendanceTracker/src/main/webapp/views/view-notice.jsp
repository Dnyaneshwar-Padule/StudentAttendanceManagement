<%@page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@include file="/views/common/header.jsp" %>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Notifications</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
<!-- Tailwind CSS CDN -->
<link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
<!-- Font Awesome CDN -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <!-- Bootstrap CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <!-- SweetAlert -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
<style>
    .rotate-icon {
        transition: transform 0.3s ease;
    }
    .rotate-icon.rotated {
        transform: rotate(180deg);
    }
</style>

</head>

	<c:if test="${count <= 10}">
        <c:set var="count" value="${count - 10}" />
    </c:if>

<body class="d-flex flex-column min-vh-100">
<main class="flex-grow-1 container">
		<div class="mt-5">
    <h3 class="mb-3">Notifications</h3>
	<p class="mb-3">Displaying Notifications from the Past 5 Months Only</p>
<c:set var="count" value="${unreadMessageCnt}" />

<c:forEach var="notice" items="${notificationList}">
    <div class="card mb-3 shadow-sm">
        <div class="card-body ${(count >= 1 && count != 0 && count > 0) ? 'bg-yellow-100' : ''}">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <h5 class="card-title mb-1">${notice.title}</h5>
                    <small class="text-muted">
                        Sent on: ${notice.createdAt}
                        | Sent by: ${notice.role}
                        (Sender name: ${userDao.getById(notice.senderId).fullName})
                    </small>
                </div>
                <button class="btn btn-sm btn-outline-primary toggle-btn" type="button"
                    data-bs-toggle="collapse" 
                    data-bs-target="#collapse-${notice.notificationId}" 
                    aria-expanded="false" 
                    aria-controls="collapse-${notice.notificationId}">
                    <i class="fa-solid fa-chevron-down rotate-icon" id="icon-${notice.notificationId}"></i>
                </button>
            </div>

            <div class="collapse mt-3" id="collapse-${notice.notificationId}">
                <p class="mt-2 mb-2"><strong>Message:</strong></p>
                <div class="p-2 bg-light rounded border">
                    <pre class="m-0" style="white-space: pre-wrap;">${notice.message}</pre>
                </div>

                <div class="d-flex justify-content-between align-items-center mt-3">
                    <small class="text-muted">
                        Sent to: ${notice.targetRole}

                        <c:if test="${notice.departmentId > 0}">
                            <c:set var="dept" value="${departmentDao.getDepartmentById(notice.departmentId)}" />
                            | Dept. Name: ${dept.departmentName}
                        </c:if>

                        <c:if test="${notice.classId > 0}">
                            <c:set var="cls" value="${classDao.getClassById(notice.classId)}" />
                            | Class Name: ${cls.className}
                        </c:if>
                    </small>
                </div>
            </div>
        </div>
    </div>

    <c:if test="${count >= 0}">
        <c:set var="count" value="${count - 1}" />
    </c:if>
</c:forEach>


</div>
</main>

<script>
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.collapse').forEach(collapseEl => {
        const id = collapseEl.id;
        const icon = document.querySelector('#icon-' + id.split('-')[1]);

        collapseEl.addEventListener('shown.bs.collapse', () => {
            icon.classList.remove('fa-chevron-down');
            icon.classList.add('fa-chevron-up');
        });

        collapseEl.addEventListener('hidden.bs.collapse', () => {
            icon.classList.remove('fa-chevron-up');
            icon.classList.add('fa-chevron-down');
        });
    });
});s
</script>
<%@ include file="/views/common/footer.jsp" %>
</body>
</html>