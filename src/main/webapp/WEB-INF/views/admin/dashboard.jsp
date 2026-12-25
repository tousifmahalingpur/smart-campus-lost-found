<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Admin Dashboard | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="admin"/>
                <jsp:param name="active" value="dashboard"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4 mb-4">
                <h3 class="fw-bold mb-1"><i class="bi bi-shield-lock-fill text-primary me-2"></i>Administrator Dashboard</h3>
                <p class="text-muted small mb-0">
                    System overview, pending ownership claims, report verification, and recovery tracking.
                </p>
            </div>

            <!-- 7 Required Stat Cards -->
            <div class="row g-3 mb-4">
                <div class="col-sm-6 col-xl-4">
                    <div class="sc-stat-card">
                        <div class="d-flex align-items-center gap-3">
                            <div class="sc-stat-icon bg-purple-soft"><i class="bi bi-people-fill"></i></div>
                            <div>
                                <h4 class="fw-bold mb-0">${stats.totalUsers}</h4>
                                <small class="text-muted">Total Users (${stats.activeUsers} active)</small>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-4">
                    <div class="sc-stat-card">
                        <div class="d-flex align-items-center gap-3">
                            <div class="sc-stat-icon bg-rose-soft"><i class="bi bi-exclamation-diamond-fill"></i></div>
                            <div>
                                <h4 class="fw-bold mb-0">${stats.totalLostReports}</h4>
                                <small class="text-muted">Total Lost Reports</small>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-4">
                    <div class="sc-stat-card">
                        <div class="d-flex align-items-center gap-3">
                            <div class="sc-stat-icon bg-teal-soft"><i class="bi bi-box2-heart-fill"></i></div>
                            <div>
                                <h4 class="fw-bold mb-0">${stats.totalFoundReports}</h4>
                                <small class="text-muted">Total Found Reports</small>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="sc-stat-card">
                        <div class="d-flex align-items-center gap-3">
                            <div class="sc-stat-icon bg-blue-soft"><i class="bi bi-folder2-open"></i></div>
                            <div>
                                <h4 class="fw-bold mb-0">${stats.openReports}</h4>
                                <small class="text-muted">Open Reports</small>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="sc-stat-card">
                        <div class="d-flex align-items-center gap-3">
                            <div class="sc-stat-icon bg-amber-soft"><i class="bi bi-hourglass-split"></i></div>
                            <div>
                                <h4 class="fw-bold mb-0">${stats.pendingClaims}</h4>
                                <small class="text-muted">Pending Claims</small>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="sc-stat-card">
                        <div class="d-flex align-items-center gap-3">
                            <div class="sc-stat-icon bg-purple-soft"><i class="bi bi-clipboard2-check"></i></div>
                            <div>
                                <h4 class="fw-bold mb-0">${stats.approvedClaims}</h4>
                                <small class="text-muted">Approved Claims</small>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="sc-stat-card">
                        <div class="d-flex align-items-center gap-3">
                            <div class="sc-stat-icon bg-teal-soft"><i class="bi bi-check-circle-fill"></i></div>
                            <div>
                                <h4 class="fw-bold mb-0">${stats.recoveredItems}</h4>
                                <small class="text-muted">Recovered Items</small>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Pending Claims Queue -->
            <div class="sc-card p-4 mb-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h5 class="fw-bold mb-0"><i class="bi bi-clipboard2-pulse text-warning me-2"></i>Pending Ownership Claims</h5>
                    <a href="${pageContext.request.contextPath}/admin/claims" class="btn btn-sm btn-outline-primary">Manage All Claims</a>
                </div>
                <c:choose>
                    <c:when test="${empty pendingClaims}">
                        <p class="text-muted small mb-0">No pending ownership claims right now.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                <tr>
                                    <th>Claim #</th>
                                    <th>Item</th>
                                    <th>Claimant</th>
                                    <th>Submitted</th>
                                    <th></th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="c" items="${pendingClaims}" end="4">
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
                                        <td class="small">${c.createdAt}</td>
                                        <td class="text-end">
                                            <a href="${pageContext.request.contextPath}/admin/claim-review?id=${c.claimId}"
                                               class="btn btn-sm btn-sc-primary">Review</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <!-- Recent System Activity -->
            <div class="sc-card p-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h5 class="fw-bold mb-0"><i class="bi bi-clock-history text-primary me-2"></i>Recent System Activity</h5>
                    <a href="${pageContext.request.contextPath}/admin/activity" class="btn btn-sm btn-outline-secondary">Full Log</a>
                </div>
                <c:choose>
                    <c:when test="${empty recentActivity}">
                        <p class="text-muted small mb-0">No activity recorded yet.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-sm align-middle mb-0">
                                <thead class="table-light">
                                <tr>
                                    <th>Item</th>
                                    <th>Transition</th>
                                    <th>By</th>
                                    <th>Remarks</th>
                                    <th>Time</th>
                                </tr>
                                </thead>
                                <tbody class="small">
                                <c:forEach var="h" items="${recentActivity}">
                                    <tr>
                                        <td><c:out value="${h.itemCode}"/> &mdash; <c:out value="${h.itemName}"/></td>
                                        <td>
                                            <c:if test="${not empty h.previousStatus}"><c:out value="${h.previousStatus}"/> &rarr; </c:if>
                                            <strong><c:out value="${h.newStatus}"/></strong>
                                        </td>
                                        <td><c:out value="${h.changedByName}"/></td>
                                        <td><c:out value="${h.remarks}"/></td>
                                        <td class="text-muted">${h.changedAt}</td>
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
