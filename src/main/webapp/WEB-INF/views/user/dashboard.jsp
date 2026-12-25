<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>User Dashboard | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="user"/>
                <jsp:param name="active" value="dashboard"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4 mb-4 d-flex flex-wrap justify-content-between align-items-center gap-3">
                <div>
                    <h3 class="fw-bold mb-1">Welcome, <c:out value="${sessionScope.loggedInUser.name}"/>!</h3>
                    <p class="text-muted small mb-0">
                        Manage your lost and found reports, check intelligent match suggestions, and track claims.
                    </p>
                </div>
                <div class="d-flex gap-2">
                    <a href="${pageContext.request.contextPath}/user/report-lost" class="btn btn-sc-primary">
                        <i class="bi bi-plus-circle me-1"></i>Report Lost
                    </a>
                    <a href="${pageContext.request.contextPath}/user/report-found" class="btn btn-sc-teal">
                        <i class="bi bi-box-seam me-1"></i>Report Found
                    </a>
                </div>
            </div>

            <!-- Stats Cards -->
            <div class="row g-3 mb-4">
                <div class="col-sm-6 col-xl-3">
                    <div class="sc-stat-card">
                        <div class="d-flex align-items-center gap-3">
                            <div class="sc-stat-icon bg-rose-soft"><i class="bi bi-exclamation-circle"></i></div>
                            <div>
                                <h4 class="fw-bold mb-0">${stats.totalLostReports}</h4>
                                <small class="text-muted">My Lost Reports</small>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="sc-stat-card">
                        <div class="d-flex align-items-center gap-3">
                            <div class="sc-stat-icon bg-teal-soft"><i class="bi bi-box2-heart"></i></div>
                            <div>
                                <h4 class="fw-bold mb-0">${stats.totalFoundReports}</h4>
                                <small class="text-muted">My Found Reports</small>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="sc-stat-card">
                        <div class="d-flex align-items-center gap-3">
                            <div class="sc-stat-icon bg-purple-soft"><i class="bi bi-stars"></i></div>
                            <div>
                                <h4 class="fw-bold mb-0">${potentialMatches.size()}</h4>
                                <small class="text-muted">Potential Matches</small>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="sc-stat-card">
                        <div class="d-flex align-items-center gap-3">
                            <div class="sc-stat-icon bg-blue-soft"><i class="bi bi-clipboard-check"></i></div>
                            <div>
                                <h4 class="fw-bold mb-0">${myClaims.size()}</h4>
                                <small class="text-muted">My Claims</small>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Potential Matches Preview -->
            <div class="sc-card p-4 mb-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h5 class="fw-bold mb-0"><i class="bi bi-stars text-primary me-2"></i>Top Potential Matches</h5>
                    <a href="${pageContext.request.contextPath}/user/matches" class="btn btn-sm btn-outline-primary">
                        View All Matches
                    </a>
                </div>
                <c:choose>
                    <c:when test="${empty potentialMatches}">
                        <p class="text-muted small mb-0">
                            No potential matches above the threshold yet. We will notify you automatically when a match is detected.
                        </p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                <tr>
                                    <th>Your Lost Item</th>
                                    <th>Matching Found Item</th>
                                    <th>Location &amp; Date</th>
                                    <th>Match Score</th>
                                    <th>Action</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="m" items="${potentialMatches}" end="3">
                                    <tr>
                                        <td>
                                            <div class="fw-semibold"><c:out value="${m.lostItem.itemName}"/></div>
                                            <small class="text-muted"><c:out value="${m.lostItem.itemCode}"/></small>
                                        </td>
                                        <td>
                                            <div class="fw-semibold"><c:out value="${m.foundItem.itemName}"/></div>
                                            <small class="text-muted"><c:out value="${m.foundItem.category}"/></small>
                                        </td>
                                        <td class="small">
                                            <c:out value="${m.foundItem.location}"/><br>
                                            <span class="text-muted">${m.foundItem.itemDate}</span>
                                        </td>
                                        <td>
                                            <span class="badge bg-success-subtle text-success sc-score-pill">
                                                ${m.totalScore}%
                                            </span>
                                        </td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/item-details?id=${m.foundItem.itemId}"
                                               class="btn btn-sm btn-outline-primary">Inspect</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <!-- Recent Reports -->
            <div class="sc-card p-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h5 class="fw-bold mb-0"><i class="bi bi-journal-text text-teal me-2"></i>Recent My Reports</h5>
                    <a href="${pageContext.request.contextPath}/user/my-reports" class="btn btn-sm btn-outline-secondary">
                        All Reports
                    </a>
                </div>
                <c:choose>
                    <c:when test="${empty myReports}">
                        <p class="text-muted small mb-0">You have not submitted any lost or found reports yet.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                <tr>
                                    <th>Code</th>
                                    <th>Item</th>
                                    <th>Type</th>
                                    <th>Date</th>
                                    <th>Status</th>
                                    <th></th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="r" items="${myReports}" end="4">
                                    <tr>
                                        <td class="small text-muted"><c:out value="${r.itemCode}"/></td>
                                        <td class="fw-semibold"><c:out value="${r.itemName}"/></td>
                                        <td>
                                            <span class="badge ${r.itemType == 'LOST' ? 'badge-lost' : 'badge-found'}">
                                                ${r.itemType}
                                            </span>
                                        </td>
                                        <td class="small">${r.itemDate}</td>
                                        <td>
                                            <span class="badge badge-status-${r.status.name().toLowerCase()}">
                                                ${r.status}
                                            </span>
                                        </td>
                                        <td class="text-end">
                                            <a href="${pageContext.request.contextPath}/item-details?id=${r.itemId}"
                                               class="btn btn-sm btn-light">View</a>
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
