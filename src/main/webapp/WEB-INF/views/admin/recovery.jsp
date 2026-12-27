<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Item Recovery Management | Smart Campus Admin</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jsp">
                <jsp:param name="mode" value="admin"/>
                <jsp:param name="active" value="recovery"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <!-- Pending Physical Handover (CLAIM_APPROVED) -->
            <div class="sc-card p-4 mb-4">
                <h3 class="fw-bold mb-1">Awaiting Physical Handover (CLAIM_APPROVED)</h3>
                <p class="text-muted small mb-4">
                    After verifying the claimant's college ID and handing over the physical item, mark it as RECOVERED.
                </p>

                <c:choose>
                    <c:when test="${empty handoverItems}">
                        <p class="text-muted small mb-0">No items are currently awaiting physical handover.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle">
                                <thead class="table-light">
                                <tr>
                                    <th>Item</th>
                                    <th>Category &amp; Location</th>
                                    <th>Date</th>
                                    <th>Confirm Handover</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="item" items="${handoverItems}">
                                    <tr>
                                        <td>
                                            <div class="fw-semibold"><c:out value="${item.itemName}"/></div>
                                            <small class="text-muted"><c:out value="${item.itemCode}"/></small>
                                        </td>
                                        <td class="small">
                                            <c:out value="${item.category}"/><br>
                                            <span class="text-muted"><c:out value="${item.location}"/></span>
                                        </td>
                                        <td class="small">${item.itemDate}</td>
                                        <td>
                                            <form method="post" action="${pageContext.request.contextPath}/admin/recovery" class="d-flex gap-2">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="action" value="recover">
                                                <input type="hidden" name="itemId" value="${item.itemId}">
                                                <input type="hidden" name="returnTo" value="/admin/recovery">
                                                <input type="text" name="remarks" class="form-control form-control-sm"
                                                       placeholder="Handover note (e.g. ID verified)">
                                                <button type="submit" class="btn btn-sm btn-sc-teal text-nowrap">
                                                    <i class="bi bi-check2-circle me-1"></i>Mark Recovered
                                                </button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <!-- Recovered History -->
            <div class="sc-card p-4">
                <h5 class="fw-bold mb-3"><i class="bi bi-check-circle-fill text-success me-2"></i>Completed Recoveries</h5>
                <c:choose>
                    <c:when test="${empty recoveredItems}">
                        <p class="text-muted small mb-0">No items have been marked as recovered yet.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-sm align-middle mb-0">
                                <thead class="table-light">
                                <tr>
                                    <th>Code</th>
                                    <th>Item</th>
                                    <th>Type</th>
                                    <th>Category</th>
                                    <th>Last Updated</th>
                                    <th>Action</th>
                                </tr>
                                </thead>
                                <tbody class="small">
                                <c:forEach var="item" items="${recoveredItems}">
                                    <tr>
                                        <td><c:out value="${item.itemCode}"/></td>
                                        <td class="fw-semibold">
                                            <a href="${pageContext.request.contextPath}/item-details?id=${item.itemId}">
                                                <c:out value="${item.itemName}"/>
                                            </a>
                                        </td>
                                        <td><span class="badge ${item.itemType == 'LOST' ? 'badge-lost' : 'badge-found'}">${item.itemType}</span></td>
                                        <td><c:out value="${item.category}"/></td>
                                        <td class="text-muted">${item.updatedAt}</td>
                                        <td>
                                            <form method="post" action="${pageContext.request.contextPath}/admin/recovery"
                                                  onsubmit="return confirm('Permanently delete this recovered item and its related records?');">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="action" value="delete-recovered">
                                                <input type="hidden" name="itemId" value="${item.itemId}">
                                                <input type="hidden" name="returnTo" value="/admin/recovery">
                                                <button type="submit" class="btn btn-sm btn-outline-danger text-nowrap">
                                                    <i class="bi bi-trash me-1"></i>Delete
                                                </button>
                                            </form>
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
