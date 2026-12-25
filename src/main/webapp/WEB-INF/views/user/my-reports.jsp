<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>My Reports | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="user"/>
                <jsp:param name="active" value="my-reports"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                    <div>
                        <h3 class="fw-bold mb-1">My Submitted Reports</h3>
                        <p class="text-muted small mb-0">Track the status of your lost and found item reports</p>
                    </div>
                    <div class="btn-group">
                        <a href="${pageContext.request.contextPath}/user/my-reports"
                           class="btn btn-sm ${empty typeFilter ? 'btn-primary' : 'btn-outline-primary'}">All</a>
                        <a href="${pageContext.request.contextPath}/user/my-reports?type=LOST"
                           class="btn btn-sm ${typeFilter == 'LOST' ? 'btn-primary' : 'btn-outline-primary'}">Lost</a>
                        <a href="${pageContext.request.contextPath}/user/my-reports?type=FOUND"
                           class="btn btn-sm ${typeFilter == 'FOUND' ? 'btn-primary' : 'btn-outline-primary'}">Found</a>
                    </div>
                </div>

                <c:choose>
                    <c:when test="${empty reports}">
                        <div class="text-center py-5 text-muted">
                            <i class="bi bi-journal-x fs-1 d-block mb-2"></i>
                            <p class="mb-3">No reports found under this filter.</p>
                            <a href="${pageContext.request.contextPath}/user/report-lost" class="btn btn-sc-primary btn-sm">
                                Report a Lost Item
                            </a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle">
                                <thead class="table-light">
                                <tr>
                                    <th>Reference</th>
                                    <th>Item</th>
                                    <th>Category</th>
                                    <th>Location</th>
                                    <th>Date</th>
                                    <th>Type</th>
                                    <th>Status</th>
                                    <th></th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="item" items="${reports}">
                                    <tr>
                                        <td class="small text-muted"><c:out value="${item.itemCode}"/></td>
                                        <td class="fw-semibold"><c:out value="${item.itemName}"/></td>
                                        <td class="small"><c:out value="${item.category}"/></td>
                                        <td class="small"><c:out value="${item.location}"/></td>
                                        <td class="small">${item.itemDate}</td>
                                        <td>
                                            <span class="badge ${item.itemType == 'LOST' ? 'badge-lost' : 'badge-found'}">
                                                ${item.itemType}
                                            </span>
                                        </td>
                                        <td>
                                            <span class="badge badge-status-${item.status.name().toLowerCase()}">
                                                ${item.status}
                                            </span>
                                        </td>
                                        <td class="text-end">
                                            <a href="${pageContext.request.contextPath}/item-details?id=${item.itemId}"
                                               class="btn btn-sm btn-outline-primary">Details</a>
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
