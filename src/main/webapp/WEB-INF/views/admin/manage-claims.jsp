<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Manage Ownership Claims | Smart Campus Admin</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="admin"/>
                <jsp:param name="active" value="claims"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                    <div>
                        <h3 class="fw-bold mb-1">Ownership Claims</h3>
                        <p class="text-muted small mb-0">Verify claimant evidence against private found-item notes</p>
                    </div>
                    <div class="btn-group">
                        <a href="${pageContext.request.contextPath}/admin/claims"
                           class="btn btn-sm ${empty statusFilter ? 'btn-primary' : 'btn-outline-primary'}">All</a>
                        <a href="${pageContext.request.contextPath}/admin/claims?status=PENDING"
                           class="btn btn-sm ${statusFilter == 'PENDING' ? 'btn-warning' : 'btn-outline-warning'}">Pending</a>
                        <a href="${pageContext.request.contextPath}/admin/claims?status=APPROVED"
                           class="btn btn-sm ${statusFilter == 'APPROVED' ? 'btn-success' : 'btn-outline-success'}">Approved</a>
                        <a href="${pageContext.request.contextPath}/admin/claims?status=REJECTED"
                           class="btn btn-sm ${statusFilter == 'REJECTED' ? 'btn-danger' : 'btn-outline-danger'}">Rejected</a>
                    </div>
                </div>

                <c:choose>
                    <c:when test="${empty claims}">
                        <p class="text-muted text-center py-4 mb-0">No ownership claims match this filter.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle">
                                <thead class="table-light">
                                <tr>
                                    <th>Claim</th>
                                    <th>Found Item</th>
                                    <th>Claimant</th>
                                    <th>Claim Status</th>
                                    <th>Item Status</th>
                                    <th></th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="c" items="${claims}">
                                    <tr>
                                        <td class="small fw-semibold">#${c.claimId}</td>
                                        <td>
                                            <div class="fw-semibold"><c:out value="${c.itemName}"/></div>
                                            <small class="text-muted"><c:out value="${c.itemCode}"/></small>
                                        </td>
                                        <td class="small">
                                            <c:out value="${c.claimantName}"/><br>
                                            <span class="text-muted"><c:out value="${c.claimantEmail}"/></span>
                                        </td>
                                        <td>
                                            <span class="badge ${c.claimStatus == 'APPROVED' ? 'bg-success' : (c.claimStatus == 'REJECTED' ? 'bg-danger' : 'bg-warning text-dark')}">
                                                ${c.claimStatus}
                                            </span>
                                        </td>
                                        <td>
                                            <span class="badge badge-status-${c.itemStatus.name().toLowerCase()}">
                                                ${c.itemStatus}
                                            </span>
                                        </td>
                                        <td class="text-end">
                                            <a href="${pageContext.request.contextPath}/admin/claim-review?id=${c.claimId}"
                                               class="btn btn-sm btn-sc-primary">Review Details</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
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
