<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Smart Campus | Intelligent Lost &amp; Found Management System</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<section class="sc-hero py-5">
    <div class="container sc-hero-content py-lg-4">
        <div class="row align-items-center gy-4">
            <div class="col-lg-7">
                <span class="badge bg-white text-dark fw-semibold px-3 py-2 rounded-pill mb-3">
                    <i class="bi bi-mortarboard-fill text-primary me-1"></i>
                    Bangalore Institute of Technology — Campus Portal
                </span>
                <h1 class="display-5 fw-extrabold mb-3">
                    Intelligent Lost &amp; Found Management for Your Campus
                </h1>
                <p class="lead opacity-90 mb-4">
                    Report misplaced belongings, register found items securely, discover potential matches
                    using our weighted rule-based matching engine, and recover items through verified handover.
                </p>

                <form action="${pageContext.request.contextPath}/search" method="get" class="mb-4">
                    <div class="input-group input-group-lg shadow">
                        <span class="input-group-text bg-white border-0 text-muted">
                            <i class="bi bi-search"></i>
                        </span>
                        <input type="text" name="keyword" class="form-control border-0"
                               placeholder="Search lost ID cards, wallets, laptops, keys, books...">
                        <button class="btn btn-sc-teal px-4" type="submit">Search</button>
                    </div>
                </form>

                <div class="d-flex flex-wrap gap-2">
                    <c:choose>
                        <c:when test="${not empty sessionScope.loggedInUser}">
                            <a href="${pageContext.request.contextPath}/user/report-lost" class="btn btn-light fw-semibold px-4">
                                <i class="bi bi-plus-circle me-1"></i>Report Lost Item
                            </a>
                            <a href="${pageContext.request.contextPath}/user/report-found" class="btn btn-outline-light fw-semibold px-4">
                                <i class="bi bi-box-seam me-1"></i>Report Found Item
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/register" class="btn btn-light fw-semibold px-4">
                                <i class="bi bi-person-plus me-1"></i>Get Started
                            </a>
                            <a href="${pageContext.request.contextPath}/items" class="btn btn-outline-light fw-semibold px-4">
                                <i class="bi bi-grid me-1"></i>Browse Reported Items
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <div class="col-lg-5">
                <div class="row g-3">
                    <div class="col-6">
                        <div class="sc-card p-3 text-dark">
                            <div class="sc-stat-icon bg-rose-soft mb-2"><i class="bi bi-exclamation-circle"></i></div>
                            <h3 class="fw-bold mb-0">${stats.totalLostReports}</h3>
                            <small class="text-muted">Lost Reports</small>
                        </div>
                    </div>
                    <div class="col-6">
                        <div class="sc-card p-3 text-dark">
                            <div class="sc-stat-icon bg-teal-soft mb-2"><i class="bi bi-box2-heart"></i></div>
                            <h3 class="fw-bold mb-0">${stats.totalFoundReports}</h3>
                            <small class="text-muted">Found Reports</small>
                        </div>
                    </div>
                    <div class="col-6">
                        <div class="sc-card p-3 text-dark">
                            <div class="sc-stat-icon bg-blue-soft mb-2"><i class="bi bi-hourglass-split"></i></div>
                            <h3 class="fw-bold mb-0">${stats.openReports}</h3>
                            <small class="text-muted">Active Open Cases</small>
                        </div>
                    </div>
                    <div class="col-6">
                        <div class="sc-card p-3 text-dark">
                            <div class="sc-stat-icon bg-purple-soft mb-2"><i class="bi bi-check2-circle"></i></div>
                            <h3 class="fw-bold mb-0">${stats.recoveredItems}</h3>
                            <small class="text-muted">Items Recovered</small>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<main class="container py-5">
    <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

    <!-- How It Works -->
    <section class="mb-5">
        <div class="text-center mb-4">
            <h2 class="fw-bold">How Smart Campus Works</h2>
            <p class="text-muted">A structured, secure, and transparent 4-step campus recovery workflow</p>
        </div>
        <div class="row g-4">
            <div class="col-md-6 col-lg-3">
                <div class="sc-card sc-card-hover p-4 h-100">
                    <div class="sc-stat-icon bg-purple-soft mb-3"><i class="bi bi-journal-plus"></i></div>
                    <h5 class="fw-bold">1. Report Item</h5>
                    <p class="text-muted small mb-0">
                        Submit a lost or found item report with category, campus location, date, and optional photo.
                    </p>
                </div>
            </div>
            <div class="col-md-6 col-lg-3">
                <div class="sc-card sc-card-hover p-4 h-100">
                    <div class="sc-stat-icon bg-blue-soft mb-3"><i class="bi bi-cpu"></i></div>
                    <h5 class="fw-bold">2. Smart Matching</h5>
                    <p class="text-muted small mb-0">
                        Our 100-point weighted algorithm scores Category (40), Keywords (30), Location (20), and Date (10).
                    </p>
                </div>
            </div>
            <div class="col-md-6 col-lg-3">
                <div class="sc-card sc-card-hover p-4 h-100">
                    <div class="sc-stat-icon bg-teal-soft mb-3"><i class="bi bi-shield-check"></i></div>
                    <h5 class="fw-bold">3. Submit Claim</h5>
                    <p class="text-muted small mb-0">
                        Provide private identifying characteristics and ownership evidence for administrator verification.
                    </p>
                </div>
            </div>
            <div class="col-md-6 col-lg-3">
                <div class="sc-card sc-card-hover p-4 h-100">
                    <div class="sc-stat-icon bg-amber-soft mb-3"><i class="bi bi-hand-thumbs-up"></i></div>
                    <h5 class="fw-bold">4. Verified Handover</h5>
                    <p class="text-muted small mb-0">
                        Once approved, collect your belonging in person and the admin marks it securely as Recovered.
                    </p>
                </div>
            </div>
        </div>
    </section>

    <!-- Recent Reported Items -->
    <section>
        <div class="d-flex justify-content-between align-items-center mb-4">
            <div>
                <h2 class="fw-bold mb-1">Recent Campus Reports</h2>
                <p class="text-muted mb-0">Latest open lost and found items reported across campus</p>
            </div>
            <a href="${pageContext.request.contextPath}/items" class="btn btn-outline-primary">
                View All <i class="bi bi-arrow-right ms-1"></i>
            </a>
        </div>

        <c:choose>
            <c:when test="${empty recentItems}">
                <div class="sc-card p-5 text-center text-muted">
                    <i class="bi bi-inbox fs-1 d-block mb-2"></i>
                    <p class="mb-3">No active reports have been posted yet.</p>
                    <a href="${pageContext.request.contextPath}/register" class="btn btn-sc-primary">
                        Create Account &amp; Report an Item
                    </a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="row g-4">
                    <c:forEach var="item" items="${recentItems}">
                        <div class="col-md-6 col-lg-4">
                            <div class="sc-card sc-card-hover h-100 d-flex flex-column">
                                <c:choose>
                                    <c:when test="${not empty item.imagePath and not item.hideImageFromPublic}">
                                        <img src="${pageContext.request.contextPath}/uploads/${item.imagePath}"
                                             alt="<c:out value='${item.itemName}'/>" class="sc-item-thumb">
                                    </c:when>
                                    <c:otherwise>
                                        <div class="sc-item-placeholder">
                                            <i class="bi bi-box-seam fs-1 mb-1"></i>
                                            <small class="fw-semibold">
                                                <c:out value="${item.hideImageFromPublic ? 'Protected Image' : item.category}"/>
                                            </small>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                                <div class="p-3 d-flex flex-column flex-grow-1">
                                    <div class="d-flex justify-content-between align-items-center mb-2">
                                        <span class="badge ${item.itemType == 'LOST' ? 'badge-lost' : 'badge-found'}">
                                            <c:out value="${item.itemType}"/>
                                        </span>
                                        <small class="text-muted"><c:out value="${item.itemCode}"/></small>
                                    </div>
                                    <h5 class="fw-bold mb-1"><c:out value="${item.itemName}"/></h5>
                                    <p class="small text-muted mb-2">
                                        <i class="bi bi-tag me-1"></i><c:out value="${item.category}"/>
                                        &bull;
                                        <i class="bi bi-geo-alt me-1"></i><c:out value="${item.location}"/>
                                    </p>
                                    <p class="small text-secondary flex-grow-1">
                                        <c:out value="${item.description.length() > 90 ? item.description.substring(0, 90).concat('...') : item.description}"/>
                                    </p>
                                    <div class="d-flex justify-content-between align-items-center pt-2 border-top">
                                        <small class="text-muted"><i class="bi bi-calendar3 me-1"></i>${item.itemDate}</small>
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
    </section>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
