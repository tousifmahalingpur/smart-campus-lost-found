<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>My Ownership Claims | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="user"/>
                <jsp:param name="active" value="my-claims"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4">
                <h3 class="fw-bold mb-1">My Ownership Claims</h3>
                <p class="text-muted small mb-4">Track verification decisions and handover readiness</p>

                <c:choose>
                    <c:when test="${empty claims}">
                        <div class="text-center py-5 text-muted">
                            <i class="bi bi-clipboard-x fs-1 d-block mb-2"></i>
                            <p class="mb-3">You have not submitted any ownership claims yet.</p>
                            <a href="${pageContext.request.contextPath}/items?itemType=FOUND" class="btn btn-sc-primary btn-sm">
                                Browse Found Items
                            </a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="d-flex flex-column gap-3">
                            <c:forEach var="c" items="${claims}">
                                <div class="border rounded-3 p-3">
                                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
                                        <div>
                                            <h5 class="fw-bold mb-0">
                                                <a href="${pageContext.request.contextPath}/item-details?id=${c.itemId}"
                                                   class="text-decoration-none">
                                                    <c:out value="${c.itemName}"/>
                                                </a>
                                            </h5>
                                            <small class="text-muted">
                                                Ref: <c:out value="${c.itemCode}"/> &bull;
                                                Item Status: <span class="badge badge-status-${c.itemStatus.name().toLowerCase()}">${c.itemStatus}</span>
                                            </small>
                                        </div>
                                        <div>
                                            <span class="badge ${c.claimStatus == 'APPROVED' ? 'bg-success' : (c.claimStatus == 'REJECTED' ? 'bg-danger' : 'bg-warning text-dark')} px-3 py-2">
                                                Claim: ${c.claimStatus}
                                            </span>
                                        </div>
                                    </div>
                                    <p class="small text-secondary mb-2">
                                        <strong>Your Claim:</strong> <c:out value="${c.claimDetails}"/>
                                    </p>
                                    <c:if test="${not empty c.adminRemarks}">
                                        <div class="alert alert-light border small py-2 mb-2">
                                            <strong>Admin Remarks:</strong> <c:out value="${c.adminRemarks}"/>
                                        </div>
                                    </c:if>
                                    <small class="text-muted">Submitted: ${c.createdAt}</small>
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
