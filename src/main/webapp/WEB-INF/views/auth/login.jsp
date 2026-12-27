<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Login | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-6 col-lg-5">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4 p-lg-5">
                <div class="text-center mb-4">
                    <div class="sc-stat-icon bg-purple-soft mx-auto mb-3" style="width:56px;height:56px;">
                        <i class="bi bi-shield-lock-fill fs-3"></i>
                    </div>
                    <h3 class="fw-bold mb-1">Sign In to Smart Campus</h3>
                    <p class="text-muted small mb-0">Sign in to your campus lost &amp; found account</p>
                </div>

                <form method="post" action="${pageContext.request.contextPath}/login" data-loading>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                    <fieldset class="mb-3">
                        <legend class="form-label fw-semibold fs-6">Sign in as</legend>
                        <div class="d-flex gap-4">
                            <div class="form-check">
                                <input class="form-check-input" type="radio" name="accountType" id="accountTypeUser"
                                       value="USER" ${empty accountType || accountType == 'USER' ? 'checked' : ''}>
                                <label class="form-check-label" for="accountTypeUser">User</label>
                            </div>
                            <div class="form-check">
                                <input class="form-check-input" type="radio" name="accountType" id="accountTypeAdmin"
                                       value="ADMIN" ${accountType == 'ADMIN' ? 'checked' : ''}>
                                <label class="form-check-label" for="accountTypeAdmin">Administrator</label>
                            </div>
                        </div>
                    </fieldset>

                    <div class="mb-3">
                        <label for="email" class="form-label fw-semibold">Email Address</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-envelope"></i></span>
                            <input type="email" class="form-control" id="email" name="email" required
                                   value="<c:out value='${requestScope.email}'/>"
                                   placeholder="student@bit-bangalore.edu.in">
                        </div>
                    </div>

                    <div class="mb-4">
                        <label for="loginPassword" class="form-label fw-semibold">Password</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-key"></i></span>
                            <input type="password" class="form-control" id="loginPassword" name="password" required
                                   placeholder="Enter your password">
                            <button class="btn btn-outline-secondary" type="button"
                                    data-toggle-password="loginPassword" aria-label="Toggle password visibility">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                    </div>

                    <button type="submit" class="btn btn-sc-primary w-100 py-2">
                        <i class="bi bi-box-arrow-in-right me-2"></i>Sign In
                    </button>
                </form>

                <hr class="my-4">
                <p class="text-center small text-muted mb-0">
                    New to Smart Campus?
                    <a href="${pageContext.request.contextPath}/register" class="fw-semibold text-decoration-none">
                        Create a Student / Staff Account
                    </a>
                </p>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
