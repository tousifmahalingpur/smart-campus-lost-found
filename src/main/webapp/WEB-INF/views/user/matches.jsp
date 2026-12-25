<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Potential Matches | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="user"/>
                <jsp:param name="active" value="matches"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4 mb-4">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div>
                        <h3 class="fw-bold mb-1"><i class="bi bi-stars text-primary me-2"></i>Intelligent Potential Matches</h3>
                        <p class="text-muted small mb-0">
                            Comparing your <code>OPEN</code> LOST reports against <code>OPEN</code> FOUND reports
                            (Minimum threshold: <strong>${threshold}%</strong>).
                        </p>
                    </div>
                    <span class="badge bg-purple-soft p-2">Rule-Based Score: 100 pts max</span>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty matches}">
                    <div class="sc-card p-5 text-center text-muted">
                        <i class="bi bi-search-heart fs-1 d-block mb-2"></i>
                        <h5>No potential matches found right now</h5>
                        <p class="small mb-3">
                            Make sure your lost item report has a clear description and accurate campus location.
                            You can also browse all found items manually.
                        </p>
                        <a href="${pageContext.request.contextPath}/items?itemType=FOUND" class="btn btn-sc-primary btn-sm">
                            Browse Found Items
                        </a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="d-flex flex-column gap-3">
                        <c:forEach var="m" items="${matches}">
                            <div class="sc-card p-4">
                                <div class="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-3">
                                    <div>
                                        <span class="badge bg-light text-dark border mb-1">
                                            Your Lost Item: <c:out value="${m.lostItem.itemName}"/> (<c:out value="${m.lostItem.itemCode}"/>)
                                        </span>
                                        <h4 class="fw-bold mb-0">
                                            Found Match: <c:out value="${m.foundItem.itemName}"/>
                                        </h4>
                                    </div>
                                    <span class="badge ${m.totalScore >= 80 ? 'bg-success' : 'bg-primary'} fs-6 px-3 py-2 rounded-pill">
                                        ${m.totalScore}% Match
                                    </span>
                                </div>

                                <div class="row g-3 small mb-3">
                                    <div class="col-md-4">
                                        <strong>Category:</strong> <c:out value="${m.foundItem.category}"/>
                                    </div>
                                    <div class="col-md-4">
                                        <strong>Found Location:</strong> <c:out value="${m.foundItem.location}"/>
                                    </div>
                                    <div class="col-md-4">
                                        <strong>Found Date:</strong> ${m.foundItem.itemDate}
                                    </div>
                                </div>

                                <p class="small text-secondary mb-3"><c:out value="${m.foundItem.description}"/></p>

                                <div class="p-3 rounded-3 bg-light border mb-3">
                                    <div class="small fw-semibold text-primary mb-1">
                                        <i class="bi bi-cpu me-1"></i>Matching Explanation
                                    </div>
                                    <div class="small text-dark mb-2"><c:out value="${m.explanation}"/></div>
                                    <div class="progress" style="height: 8px;">
                                        <div class="progress-bar bg-primary" style="width: ${m.categoryScore}%"
                                             title="Category: ${m.categoryScore}/40"></div>
                                        <div class="progress-bar bg-info" style="width: ${m.descriptionScore}%"
                                             title="Keywords: ${m.descriptionScore}/30"></div>
                                        <div class="progress-bar bg-success" style="width: ${m.locationScore}%"
                                             title="Location: ${m.locationScore}/20"></div>
                                        <div class="progress-bar bg-warning" style="width: ${m.dateScore}%"
                                             title="Date: ${m.dateScore}/10"></div>
                                    </div>
                                </div>

                                <div class="d-flex flex-wrap gap-2">
                                    <a href="${pageContext.request.contextPath}/item-details?id=${m.foundItem.itemId}"
                                       class="btn btn-sm btn-outline-primary">
                                        <i class="bi bi-eye me-1"></i>View Item Details
                                    </a>
                                    <c:if test="${m.foundItem.userId != sessionScope.loggedInUser.userId}">
                                        <a href="${pageContext.request.contextPath}/user/claim?itemId=${m.foundItem.itemId}"
                                           class="btn btn-sm btn-sc-teal">
                                            <i class="bi bi-hand-index-thumb me-1"></i>Submit Ownership Claim
                                        </a>
                                    </c:if>
                                    <form method="post" action="${pageContext.request.contextPath}/user/matches/dismiss" class="ms-auto">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="lostItemId" value="${m.lostItem.itemId}">
                                        <input type="hidden" name="foundItemId" value="${m.foundItem.itemId}">
                                        <button type="submit" class="btn btn-sm btn-outline-secondary">
                                            <i class="bi bi-x-circle me-1"></i>Not My Item
                                        </button>
                                    </form>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
