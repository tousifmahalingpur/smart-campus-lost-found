<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="sc-sidebar shadow-sm">
    <c:choose>
        <c:when test="${param.mode == 'admin'}">
            <div class="px-2 pb-2 mb-2 border-bottom">
                <small class="text-uppercase fw-bold text-muted" style="font-size: 0.7rem;">Administration</small>
            </div>
            <nav class="nav flex-column gap-1">
                <a class="nav-link ${param.active == 'dashboard' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/dashboard">
                    <i class="bi bi-speedometer2"></i> Admin Dashboard
                </a>
                <a class="nav-link ${param.active == 'users' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/users">
                    <i class="bi bi-people"></i> Manage Users
                </a>
                <a class="nav-link ${param.active == 'lost' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/lost-reports">
                    <i class="bi bi-exclamation-diamond"></i> Lost Reports
                </a>
                <a class="nav-link ${param.active == 'found' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/found-reports">
                    <i class="bi bi-box2-heart"></i> Found Reports
                </a>
                <a class="nav-link ${param.active == 'items' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/items">
                    <i class="bi bi-archive"></i> Manage All Items
                </a>
                <a class="nav-link ${param.active == 'claims' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/claims">
                    <i class="bi bi-clipboard2-check"></i> Ownership Claims
                </a>
                <a class="nav-link ${param.active == 'recovery' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/recovery">
                    <i class="bi bi-hand-thumbs-up"></i> Item Recovery
                </a>
                <a class="nav-link ${param.active == 'activity' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/activity">
                    <i class="bi bi-clock-history"></i> Activity &amp; History
                </a>
                <a class="nav-link ${param.active == 'notifications' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/notifications">
                    <i class="bi bi-bell"></i> System Notifications
                </a>
            </nav>
        </c:when>
        <c:otherwise>
            <div class="px-2 pb-2 mb-2 border-bottom">
                <small class="text-uppercase fw-bold text-muted" style="font-size: 0.7rem;">Campus Portal</small>
            </div>
            <nav class="nav flex-column gap-1">
                <a class="nav-link ${param.active == 'dashboard' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/user/dashboard">
                    <i class="bi bi-speedometer2"></i> Dashboard
                </a>
                <a class="nav-link ${param.active == 'report-lost' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/user/report-lost">
                    <i class="bi bi-plus-circle"></i> Report Lost Item
                </a>
                <a class="nav-link ${param.active == 'report-found' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/user/report-found">
                    <i class="bi bi-box-seam"></i> Report Found Item
                </a>
                <a class="nav-link ${param.active == 'matches' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/user/matches">
                    <i class="bi bi-stars"></i> Potential Matches
                </a>
                <a class="nav-link ${param.active == 'my-reports' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/user/my-reports">
                    <i class="bi bi-journal-text"></i> My Reports
                </a>
                <a class="nav-link ${param.active == 'my-claims' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/user/my-claims">
                    <i class="bi bi-clipboard-check"></i> My Claims
                </a>
                <a class="nav-link ${param.active == 'notifications' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/user/notifications">
                    <i class="bi bi-bell"></i> Notifications
                    <c:if test="${not empty requestScope.unreadCount && requestScope.unreadCount > 0}">
                        <span class="badge bg-danger ms-auto">${requestScope.unreadCount}</span>
                    </c:if>
                </a>
                <a class="nav-link ${param.active == 'profile' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/user/profile">
                    <i class="bi bi-person-gear"></i> Profile &amp; Security
                </a>
            </nav>
        </c:otherwise>
    </c:choose>
</div>
