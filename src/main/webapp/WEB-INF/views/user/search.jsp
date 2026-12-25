<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Search &amp; Filter Items | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="sc-card p-4 mb-4">
        <h3 class="fw-bold mb-3"><i class="bi bi-search text-primary me-2"></i>Search &amp; Filter Campus Items</h3>
        <form method="get" action="${pageContext.request.contextPath}/search">
            <div class="row g-3">
                <div class="col-md-4">
                    <label for="keyword" class="form-label small fw-semibold">Item Name / Keyword / Code</label>
                    <input type="text" class="form-control" id="keyword" name="keyword"
                           value="<c:out value='${keyword}'/>" placeholder="e.g., Wallet, ID Card, Charger">
                </div>
                <div class="col-md-4">
                    <label for="category" class="form-label small fw-semibold">Category</label>
                    <select class="form-select" id="category" name="category">
                        <option value="">All Categories</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat}" ${category == cat ? 'selected' : ''}><c:out value="${cat}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-4">
                    <label for="itemType" class="form-label small fw-semibold">Report Type</label>
                    <select class="form-select" id="itemType" name="itemType">
                        <option value="">Both LOST &amp; FOUND</option>
                        <option value="LOST" ${itemType == 'LOST' ? 'selected' : ''}>LOST</option>
                        <option value="FOUND" ${itemType == 'FOUND' ? 'selected' : ''}>FOUND</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label for="location" class="form-label small fw-semibold">Location</label>
                    <input type="text" class="form-control" id="location" name="location" list="searchLocations"
                           value="<c:out value='${location}'/>" placeholder="e.g., Library, Canteen">
                    <datalist id="searchLocations">
                        <c:forEach var="loc" items="${locations}">
                            <option value="${loc}"/>
                        </c:forEach>
                    </datalist>
                </div>
                <div class="col-md-3">
                    <label for="fromDate" class="form-label small fw-semibold">From Date</label>
                    <input type="date" class="form-control" id="fromDate" name="fromDate" value="<c:out value='${fromDate}'/>">
                </div>
                <div class="col-md-3">
                    <label for="toDate" class="form-label small fw-semibold">To Date</label>
                    <input type="date" class="form-control" id="toDate" name="toDate" value="<c:out value='${toDate}'/>">
                </div>
                <div class="col-md-3">
                    <label for="status" class="form-label small fw-semibold">Status</label>
                    <select class="form-select" id="status" name="status">
                        <option value="">All Active / Closed</option>
                        <option value="OPEN" ${status == 'OPEN' ? 'selected' : ''}>OPEN</option>
                        <option value="CLAIM_APPROVED" ${status == 'CLAIM_APPROVED' ? 'selected' : ''}>CLAIM_APPROVED</option>
                        <option value="RECOVERED" ${status == 'RECOVERED' ? 'selected' : ''}>RECOVERED</option>
                        <option value="CLOSED" ${status == 'CLOSED' ? 'selected' : ''}>CLOSED</option>
                    </select>
                </div>
            </div>
            <div class="d-flex gap-2 mt-3">
                <button type="submit" class="btn btn-sc-primary px-4">
                    <i class="bi bi-search me-1"></i>Apply Filters
                </button>
                <a href="${pageContext.request.contextPath}/search" class="btn btn-outline-secondary">Reset</a>
            </div>
        </form>
    </div>

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h5 class="fw-bold mb-0">Search Results (${items.size()})</h5>
    </div>

    <c:choose>
        <c:when test="${empty items}">
            <div class="sc-card p-5 text-center text-muted">
                <i class="bi bi-search fs-1 d-block mb-2"></i>
                <h5>No matching records found</h5>
                <p class="small mb-0">Try broadening your keywords, clearing date constraints, or checking another category.</p>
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
                                            <c:out value="${item.hideImageFromPublic ? 'Protected Image' : item.category}"/>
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
                                    <small class="text-muted">${item.itemDate} &bull; <c:out value="${item.itemCode}"/></small>
                                    <a href="${pageContext.request.contextPath}/item-details?id=${item.itemId}"
                                       class="btn btn-sm btn-outline-primary">Details</a>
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
