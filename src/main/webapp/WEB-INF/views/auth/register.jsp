<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Register | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-8 col-lg-6">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4 p-lg-5">
                <div class="text-center mb-4">
                    <div class="sc-stat-icon bg-teal-soft mx-auto mb-3" style="width:56px;height:56px;">
                        <i class="bi bi-person-plus-fill fs-3"></i>
                    </div>
                    <h3 class="fw-bold mb-1">Create Campus Account</h3>
                    <p class="text-muted small mb-0">For students and authorized college staff</p>
                </div>

                <form method="post" action="${pageContext.request.contextPath}/register" data-loading>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                    <div class="mb-3">
                        <label for="name" class="form-label fw-semibold">Full Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="name" name="name" required minlength="2" maxlength="100"
                               value="<c:out value='${requestScope.name}'/>" placeholder="e.g., Touseef Isak Mahalingapur">
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label for="email" class="form-label fw-semibold">Email Address <span class="text-danger">*</span></label>
                            <input type="email" class="form-control" id="email" name="email" required maxlength="150"
                                   value="<c:out value='${requestScope.email}'/>" placeholder="name@college.edu">
                        </div>
                        <div class="col-md-6">
                            <label for="phone" class="form-label fw-semibold">Phone Number <span class="text-danger">*</span></label>
                            <input type="tel" class="form-control" id="phone" name="phone" required maxlength="20"
                                   value="<c:out value='${requestScope.phone}'/>" placeholder="10-digit mobile number">
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="department" class="form-label fw-semibold">Department / Role (Optional)</label>
                        <input type="text" class="form-control" id="department" name="department" maxlength="100"
                               value="<c:out value='${requestScope.department}'/>" placeholder="e.g., MCA, CSE, Administration">
                    </div>

                    <div class="mb-3">
                        <label for="passwordStrengthInput" class="form-label fw-semibold">Password <span class="text-danger">*</span></label>
                        <div class="input-group">
                            <input type="password" class="form-control" id="passwordStrengthInput" name="password"
                                   required minlength="8" maxlength="72" placeholder="Create a strong password">
                            <button class="btn btn-outline-secondary" type="button"
                                    data-toggle-password="passwordStrengthInput" aria-label="Toggle password">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                        <div id="passwordStrengthText" class="form-text text-muted">
                            Minimum 8 characters with uppercase, lowercase, and a number.
                        </div>
                    </div>

                    <div class="mb-4">
                        <label for="confirmPassword" class="form-label fw-semibold">Confirm Password <span class="text-danger">*</span></label>
                        <div class="input-group">
                            <input type="password" class="form-control" id="confirmPassword" name="confirmPassword"
                                   required minlength="8" maxlength="72" placeholder="Re-enter password">
                            <button class="btn btn-outline-secondary" type="button"
                                    data-toggle-password="confirmPassword" aria-label="Toggle password">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                    </div>

                    <button type="submit" class="btn btn-sc-primary w-100 py-2">
                        <i class="bi bi-check2-circle me-2"></i>Register Account
                    </button>
                </form>

                <hr class="my-4">
                <p class="text-center small text-muted mb-0">
                    Already registered?
                    <a href="${pageContext.request.contextPath}/login" class="fw-semibold text-decoration-none">
                        Sign In Here
                    </a>
                </p>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
