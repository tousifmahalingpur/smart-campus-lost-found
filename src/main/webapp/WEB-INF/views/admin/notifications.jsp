<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>System Notifications | Smart Campus Admin</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="admin"/>
                <jsp:param name="active" value="notifications"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4 mb-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h4 class="fw-bold mb-0">My Administrator Alerts</h4>
                    <c:if test="${not empty myNotifications}">
                        <form method="post" action="${pageContext.request.contextPath}/admin/notifications">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="all">
                            <button type="submit" class="btn btn-sm btn-outline-primary">Mark All Read</button>
                        </form>
                    </c:if>
                </div>
                <c:choose>
                    <c:when test="${empty myNotifications}">
                        <p class="text-muted small mb-0">No administrator alerts.</p>
                    </c:when>
                    <c:otherwise>
                        <ul class="list-group list-group-flush">
                            <c:forEach var="n" items="${myNotifications}" end="14">
                                <li class="list-group-item px-0 ${not n.readStatus ? 'fw-semibold' : ''}">
                                    <div class="d-flex justify-content-between">
                                        <span><c:out value="${n.title}"/></span>
                                        <small class="text-muted">${n.createdAt}</small>
                                    </div>
                                    <div class="small text-secondary"><c:out value="${n.message}"/></div>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="sc-card p-4">
                <h5 class="fw-bold mb-3">Recent Platform Notifications Log</h5>
                <div class="table-responsive">
                    <table class="table table-sm align-middle mb-0 small">
                        <thead class="table-light">
                        <tr>
                            <th>Recipient</th>
                            <th>Type</th>
                            <th>Message</th>
                            <th>Status</th>
                            <th>Time</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="sn" items="${systemNotifications}">
                            <tr>
                                <td><c:out value="${sn.recipientName}"/></td>
                                <td><span class="badge bg-secondary-subtle text-secondary"><c:out value="${sn.notificationType}"/></span></td>
                                <td><c:out value="${sn.message}"/></td>
                                <td>${sn.readStatus ? 'Read' : 'Unread'}</td>
                                <td class="text-muted">${sn.createdAt}</td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
