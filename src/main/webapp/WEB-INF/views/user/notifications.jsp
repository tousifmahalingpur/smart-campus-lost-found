<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Notifications | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="user"/>
                <jsp:param name="active" value="notifications"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
                    <div>
                        <h3 class="fw-bold mb-1">Notifications</h3>
                        <p class="text-muted small mb-0">Updates on your reports, potential matches, claims, and recoveries</p>
                    </div>
                    <c:if test="${not empty notifications}">
                        <form method="post" action="${pageContext.request.contextPath}/user/notifications/read">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="all">
                            <button type="submit" class="btn btn-sm btn-outline-primary">
                                <i class="bi bi-check2-all me-1"></i>Mark All as Read
                            </button>
                        </form>
                    </c:if>
                </div>

                <c:choose>
                    <c:when test="${empty notifications}">
                        <div class="text-center py-5 text-muted">
                            <i class="bi bi-bell-slash fs-1 d-block mb-2"></i>
                            <p class="mb-0">You have no notifications yet.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="list-group list-group-flush">
                            <c:forEach var="n" items="${notifications}">
                                <div class="list-group-item px-3 py-3 ${not n.readStatus ? 'bg-light border-start border-4 border-primary' : ''}">
                                    <div class="d-flex justify-content-between align-items-start gap-2">
                                        <div>
                                            <div class="d-flex align-items-center gap-2 mb-1">
                                                <h6 class="fw-bold mb-0"><c:out value="${n.title}"/></h6>
                                                <c:if test="${not n.readStatus}">
                                                    <span class="badge bg-primary">Unread</span>
                                                </c:if>
                                                <span class="badge bg-secondary-subtle text-secondary small">
                                                    <c:out value="${n.notificationType}"/>
                                                </span>
                                            </div>
                                            <p class="small text-secondary mb-1"><c:out value="${n.message}"/></p>
                                            <small class="text-muted">${n.createdAt}</small>
                                            <c:if test="${not empty n.relatedItemId}">
                                                <a href="${pageContext.request.contextPath}/item-details?id=${n.relatedItemId}"
                                                   class="ms-2 small text-decoration-none">View Item</a>
                                            </c:if>
                                        </div>
                                        <c:if test="${not n.readStatus}">
                                            <form method="post" action="${pageContext.request.contextPath}/user/notifications/read">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="notificationId" value="${n.notificationId}">
                                                <button type="submit" class="btn btn-sm btn-outline-secondary">Mark Read</button>
                                            </form>
                                        </c:if>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
