<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Browse Items | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
            <h2 class="fw-bold mb-1">Browse Campus Reports</h2>
            <p class="text-muted mb-0">Explore reported lost and found items across campus</p>
        </div>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/items" class="btn btn-sm ${empty itemType ? 'btn-primary' : 'btn-outline-primary'}">All</a>
            <a href="${pageContext.request.contextPath}/items?itemType=LOST" class="btn btn-sm ${itemType == 'LOST' ? 'btn-danger' : 'btn-outline-danger'}">Lost</a>
            <a href="${pageContext.request.contextPath}/items?itemType=FOUND" class="btn btn-sm ${itemType == 'FOUND' ? 'btn-success' : 'btn-outline-success'}">Found</a>
            <a href="${pageContext.request.contextPath}/search" class="btn btn-sm btn-sc-primary">
                <i class="bi bi-funnel me-1"></i>Advanced Search
            </a>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty items}">
            <div class="sc-card p-5 text-center text-muted">
                <i class="bi bi-inbox fs-1 d-block mb-2"></i>
                <h5>No matching item reports found</h5>
                <p class="small mb-3">Try clearing filters or check back later.</p>
                <a href="${pageContext.request.contextPath}/items" class="btn btn-outline-primary btn-sm">Show All Items</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-4">
                <c:forEach var="item" items="${items}">
                    <div class="col-md-6 col-lg-4">
                        <div class="sc-card sc-card-hover h-100 d-flex flex-column">
                            <c:choose>
                                <c:when test="${not empty item.imagePath and (not item.hideImageFromPublic or sessionScope.loggedInUser.admin or sessionScope.loggedInUser.userId == item.userId)}">
                                    <img src="${pageContext.request.contextPath}/uploads/${item.imagePath}"
                                         alt="<c:out value='${item.itemName}'/>" class="sc-item-thumb">
                                </c:when>
                                <c:otherwise>
                                    <div class="sc-item-placeholder">
                                        <i class="bi ${item.hideImageFromPublic ? 'bi-shield-lock' : 'bi-box-seam'} fs-1 mb-1"></i>
                                        <small class="fw-semibold">
                                            <c:out value="${item.hideImageFromPublic ? 'Protected Verification Image' : item.category}"/>
                                        </small>
                                    </div>
                                </c:otherwise>
                            </c:choose>

                            <div class="p-3 d-flex flex-column flex-grow-1">
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <span class="badge ${item.itemType == 'LOST' ? 'badge-lost' : 'badge-found'}">${item.itemType}</span>
                                    <span class="badge badge-status-${item.status.name().toLowerCase()}">${item.status}</span>
                                </div>
                                <h5 class="fw-bold mb-1"><c:out value="${item.itemName}"/></h5>
                                <p class="small text-muted mb-2">
                                    <i class="bi bi-tag me-1"></i><c:out value="${item.category}"/><br>
                                    <i class="bi bi-geo-alt me-1"></i><c:out value="${item.location}"/>
                                </p>
                                <p class="small text-secondary flex-grow-1">
                                    <c:out value="${item.description.length() > 100 ? item.description.substring(0, 100).concat('...') : item.description}"/>
                                </p>
                                <div class="d-flex justify-content-between align-items-center pt-2 border-top">
                                    <small class="text-muted"><i class="bi bi-calendar3 me-1"></i>${item.itemDate}</small>
                                    <a href="${pageContext.request.contextPath}/item-details?id=${item.itemId}"
                                       class="btn btn-sm btn-outline-primary">View Details</a>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
