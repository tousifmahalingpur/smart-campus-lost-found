<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Activity &amp; Status History | Smart Campus Admin</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="admin"/>
                <jsp:param name="active" value="activity"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <div class="sc-card p-4">
                <h3 class="fw-bold mb-1">System Activity &amp; Status History</h3>
                <p class="text-muted small mb-4">Complete audit log of item report creations, claim approvals, and recoveries</p>

                <c:choose>
                    <c:when test="${empty activity}">
                        <p class="text-muted text-center py-4 mb-0">No status transitions recorded yet.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle">
                                <thead class="table-light">
                                <tr>
                                    <th>Timestamp</th>
                                    <th>Item</th>
                                    <th>Status Change</th>
                                    <th>Changed By</th>
                                    <th>Remarks</th>
                                </tr>
                                </thead>
                                <tbody class="small">
                                <c:forEach var="h" items="${activity}">
                                    <tr>
                                        <td class="text-muted">${h.changedAt}</td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/item-details?id=${h.itemId}"
                                               class="fw-semibold text-decoration-none">
                                                <c:out value="${h.itemName}"/>
                                            </a><br>
                                            <span class="text-muted"><c:out value="${h.itemCode}"/></span>
                                        </td>
                                        <td>
                                            <c:if test="${not empty h.previousStatus}">
                                                <span class="badge bg-light text-dark border"><c:out value="${h.previousStatus}"/></span> &rarr;
                                            </c:if>
                                            <span class="badge bg-primary"><c:out value="${h.newStatus}"/></span>
                                        </td>
                                        <td><c:out value="${h.changedByName}"/></td>
                                        <td><c:out value="${h.remarks}"/></td>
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
