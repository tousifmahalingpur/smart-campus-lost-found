<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title><c:out value="${item.itemName}"/> | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

    <div class="mb-3">
        <a href="javascript:history.back()" class="btn btn-sm btn-outline-secondary">
            <i class="bi bi-arrow-left me-1"></i>Back
        </a>
    </div>

    <div class="row g-4">
        <div class="col-lg-5">
            <div class="sc-card p-3">
                <c:choose>
                    <c:when test="${not empty item.imagePath and (not item.hideImageFromPublic or canViewPrivate)}">
                        <img src="${pageContext.request.contextPath}/uploads/${item.imagePath}"
                             alt="<c:out value='${item.itemName}'/>"
                             class="img-fluid rounded-3 w-100" style="max-height: 360px; object-fit: cover;">
                    </c:when>
                    <c:otherwise>
                        <div class="sc-item-placeholder rounded-3" style="height: 280px;">
                            <i class="bi ${item.hideImageFromPublic ? 'bi-shield-lock' : 'bi-image'} fs-1 mb-2"></i>
                            <span class="fw-semibold">
                                <c:out value="${item.hideImageFromPublic ? 'Image restricted to Admin &amp; Reporter for verification' : 'No image uploaded'}"/>
                            </span>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="col-lg-7">
            <div class="sc-card p-4">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                    <div class="d-flex gap-2">
                        <span class="badge ${item.itemType == 'LOST' ? 'badge-lost' : 'badge-found'} px-3 py-2">
                            ${item.itemType}
                        </span>
                        <span class="badge badge-status-${item.status.name().toLowerCase()} px-3 py-2">
                            ${item.status}
                        </span>
                    </div>
                    <span class="text-muted small fw-semibold">Ref: <c:out value="${item.itemCode}"/></span>
                </div>

                <h2 class="fw-bold mb-3"><c:out value="${item.itemName}"/></h2>

                <div class="row g-3 mb-3 small">
                    <div class="col-sm-6">
                        <div class="p-2 bg-light rounded">
                            <span class="text-muted d-block">Category</span>
                            <strong><c:out value="${item.category}"/></strong>
                        </div>
                    </div>
                    <div class="col-sm-6">
                        <div class="p-2 bg-light rounded">
                            <span class="text-muted d-block">${item.itemType == 'LOST' ? 'Last Seen Date' : 'Found Date'}</span>
                            <strong>${item.itemDate}</strong>
                        </div>
                    </div>
                    <div class="col-12">
                        <div class="p-2 bg-light rounded">
                            <span class="text-muted d-block">${item.itemType == 'LOST' ? 'Last Seen Location' : 'Found Location'}</span>
                            <strong><c:out value="${item.location}"/></strong>
                        </div>
                    </div>
                </div>

                <h6 class="fw-bold">Description</h6>
                <p class="text-secondary"><c:out value="${item.description}"/></p>

                <c:if test="${not empty item.additionalInfo}">
                    <h6 class="fw-bold">Additional Information</h6>
                    <p class="text-secondary"><c:out value="${item.additionalInfo}"/></p>
                </c:if>

                <c:if test="${canViewPrivate and not empty item.privateNotes}">
                    <div class="alert alert-warning mt-3">
                        <h6 class="fw-bold mb-1"><i class="bi bi-shield-lock me-1"></i>Private Verification Notes</h6>
                        <p class="mb-0 small"><c:out value="${item.privateNotes}"/></p>
                    </div>
                </c:if>

                <c:if test="${canViewPrivate}">
                    <div class="small text-muted border-top pt-3 mt-3">
                        <strong>Reported By:</strong> <c:out value="${item.reporterName}"/>
                        (<c:out value="${item.reporterEmail}"/>)
                    </div>
                </c:if>

                <!-- Claim CTA for eligible FOUND items -->
                <div class="mt-4 d-flex flex-wrap gap-2">
                    <c:if test="${item.itemType == 'FOUND' and item.status == 'OPEN'}">
                        <c:choose>
                            <c:when test="${empty sessionScope.loggedInUser}">
                                <a href="${pageContext.request.contextPath}/login" class="btn btn-sc-primary">
                                    <i class="bi bi-box-arrow-in-right me-1"></i>Sign In to Submit Ownership Claim
                                </a>
                            </c:when>
                            <c:when test="${sessionScope.loggedInUser.userId != item.userId}">
                                <a href="${pageContext.request.contextPath}/user/claim?itemId=${item.itemId}"
                                   class="btn btn-sc-teal px-4">
                                    <i class="bi bi-hand-index-thumb me-1"></i>Submit Ownership Claim
                                </a>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-info-subtle text-info p-2">You reported this found item</span>
                            </c:otherwise>
                        </c:choose>
                    </c:if>
                    <c:if test="${sessionScope.loggedInUser.admin}">
                        <a href="${pageContext.request.contextPath}/admin/items" class="btn btn-outline-dark">
                            <i class="bi bi-shield-lock me-1"></i>Manage in Admin Panel
                        </a>
                    </c:if>
                </div>

                <c:if test="${sessionScope.loggedInUser.admin}">
                    <div class="mt-4 p-3 rounded-3 border bg-light">
                        <h6 class="fw-bold mb-2">
                            <i class="bi bi-shield-lock text-primary me-1"></i>Admin Privacy &amp; Verification Controls
                        </h6>
                        <form method="post" action="${pageContext.request.contextPath}/admin/items">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="privacy">
                            <input type="hidden" name="itemId" value="${item.itemId}">
                            <input type="hidden" name="returnTo" value="/admin/found-reports">
                            <div class="mb-2">
                                <label for="adminPrivateNotes" class="form-label small fw-semibold">Private Verification Notes</label>
                                <textarea class="form-control form-control-sm" id="adminPrivateNotes" name="privateNotes"
                                          rows="2" placeholder="Sensitive identifying details kept hidden from public..."><c:out value="${item.privateNotes}"/></textarea>
                            </div>
                            <div class="form-check mb-2">
                                <input class="form-check-input" type="checkbox" id="adminHideImg" name="hideImageFromPublic"
                                       ${item.hideImageFromPublic ? 'checked' : ''}>
                                <label class="form-check-label small" for="adminHideImg">
                                    Hide uploaded image from public visitors
                                </label>
                            </div>
                            <button type="submit" class="btn btn-sm btn-sc-primary">Save Privacy Settings</button>
                        </form>
                    </div>
                </c:if>
            </div>

            <!-- Status Audit History -->
            <c:if test="${not empty history}">
                <div class="sc-card p-4 mt-4">
                    <h6 class="fw-bold mb-3"><i class="bi bi-clock-history me-2"></i>Item Status History</h6>
                    <ul class="list-group list-group-flush small">
                        <c:forEach var="h" items="${history}">
                            <li class="list-group-item px-0">
                                <div class="d-flex justify-content-between">
                                    <span>
                                        <strong><c:out value="${h.newStatus}"/></strong>
                                        <c:if test="${not empty h.previousStatus}">
                                            (from <c:out value="${h.previousStatus}"/>)
                                        </c:if>
                                    </span>
                                    <span class="text-muted">${h.changedAt}</span>
                                </div>
                                <div class="text-muted"><c:out value="${h.remarks}"/></div>
                            </li>
                        </c:forEach>
                    </ul>
                </div>
            </c:if>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
