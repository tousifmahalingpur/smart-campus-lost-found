<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Profile &amp; Security | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jsp">
                <jsp:param name="mode" value="user"/>
                <jsp:param name="active" value="profile"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="row g-4">
                <div class="col-md-6">
                    <div class="sc-card p-4 h-100">
                        <h4 class="fw-bold mb-3"><i class="bi bi-person-lines-fill text-primary me-2"></i>Update Profile</h4>
                        <c:if test="${not empty requestScope.profileError}">
                            <div class="alert alert-danger small"><c:out value="${requestScope.profileError}"/></div>
                        </c:if>
                        <form method="post" action="${pageContext.request.contextPath}/user/profile" data-loading>
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <div class="mb-3">
                                <label class="form-label small fw-semibold">Email (Read-only)</label>
                                <input type="email" class="form-control bg-light" readonly
                                       value="<c:out value='${sessionScope.loggedInUser.email}'/>">
                            </div>
                            <div class="mb-3">
                                <label for="name" class="form-label small fw-semibold">Full Name</label>
                                <input type="text" class="form-control" id="name" name="name" required
                                       value="<c:out value='${requestScope.name != null ? requestScope.name : sessionScope.loggedInUser.name}'/>">
                            </div>
                            <div class="mb-3">
                                <label for="phone" class="form-label small fw-semibold">Phone Number</label>
                                <input type="tel" class="form-control" id="phone" name="phone" required
                                       value="<c:out value='${requestScope.phone != null ? requestScope.phone : sessionScope.loggedInUser.phone}'/>">
                            </div>
                            <div class="mb-4">
                                <label for="department" class="form-label small fw-semibold">Department</label>
                                <input type="text" class="form-control" id="department" name="department"
                                       value="<c:out value='${requestScope.department != null ? requestScope.department : sessionScope.loggedInUser.department}'/>">
                            </div>
                            <button type="submit" class="btn btn-sc-primary w-100">Save Profile Changes</button>
                        </form>
                    </div>
                </div>

                <div class="col-md-6">
                    <div class="sc-card p-4 h-100">
                        <h4 class="fw-bold mb-3"><i class="bi bi-shield-lock text-teal me-2"></i>Change Password</h4>
                        <c:if test="${not empty requestScope.passwordError}">
                            <div class="alert alert-danger small"><c:out value="${requestScope.passwordError}"/></div>
                        </c:if>
                        <form method="post" action="${pageContext.request.contextPath}/user/change-password" data-loading>
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <div class="mb-3">
                                <label for="currentPassword" class="form-label small fw-semibold">Current Password</label>
                                <input type="password" class="form-control" id="currentPassword" name="currentPassword" required>
                            </div>
                            <div class="mb-3">
                                <label for="passwordStrengthInput" class="form-label small fw-semibold">New Password</label>
                                <input type="password" class="form-control" id="passwordStrengthInput" name="newPassword"
                                       required minlength="8" maxlength="72">
                                <div id="passwordStrengthText" class="form-text text-muted">
                                    Minimum 8 characters with uppercase, lowercase, and a number.
                                </div>
                            </div>
                            <div class="mb-4">
                                <label for="confirmPassword" class="form-label small fw-semibold">Confirm New Password</label>
                                <input type="password" class="form-control" id="confirmPassword" name="confirmPassword"
                                       required minlength="8" maxlength="72">
                            </div>
                            <button type="submit" class="btn btn-sc-teal w-100">Update Password</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
