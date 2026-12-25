<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Error | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-6">
            <div class="sc-card p-5 text-center">
                <div class="sc-stat-icon bg-rose-soft mx-auto mb-3" style="width:64px;height:64px;font-size:1.8rem;">
                    <i class="bi bi-shield-exclamation"></i>
                </div>
                <c:set var="statusCode" value="${requestScope['jakarta.servlet.error.status_code']}"/>
                <h2 class="fw-bold mb-2">
                    <c:choose>
                        <c:when test="${statusCode == 403}">Access Denied (403)</c:when>
                        <c:when test="${statusCode == 404}">Page Not Found (404)</c:when>
                        <c:otherwise>Something Went Wrong</c:otherwise>
                    </c:choose>
                </h2>
                <p class="text-muted mb-4">
                    <c:choose>
                        <c:when test="${statusCode == 403}">
                            You do not have permission to access this resource or your security token expired.
                        </c:when>
                        <c:when test="${statusCode == 404}">
                            The page you requested could not be found on Smart Campus.
                        </c:when>
                        <c:otherwise>
                            An unexpected error occurred while processing your request. Please try again or contact the administrator.
                        </c:otherwise>
                    </c:choose>
                </p>
                <div class="d-flex justify-content-center gap-2">
                    <a href="${pageContext.request.contextPath}/home" class="btn btn-sc-primary px-4">
                        <i class="bi bi-house-door me-1"></i>Return Home
                    </a>
                    <a href="javascript:history.back()" class="btn btn-outline-secondary px-4">Go Back</a>
                </div>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
