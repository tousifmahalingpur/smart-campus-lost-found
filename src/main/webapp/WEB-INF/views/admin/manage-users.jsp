<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Manage Users | Smart Campus Admin</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="admin"/>
                <jsp:param name="active" value="users"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                    <div>
                        <h3 class="fw-bold mb-1">Manage Users</h3>
                        <p class="text-muted small mb-0">View registered students, staff, and administrators</p>
                    </div>
                    <form method="get" action="${pageContext.request.contextPath}/admin/users" class="d-flex gap-2">
                        <input type="text" name="q" class="form-control form-control-sm"
                               value="<c:out value='${q}'/>" placeholder="Search name, email, phone">
                        <select name="role" class="form-select form-select-sm" style="width: auto;">
                            <option value="">All Roles</option>
                            <option value="USER" ${roleFilter == 'USER' ? 'selected' : ''}>USER</option>
                            <option value="ADMIN" ${roleFilter == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                        </select>
                        <button type="submit" class="btn btn-sm btn-sc-primary">Filter</button>
                    </form>
                </div>

                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                        <tr>
                            <th>ID</th>
                            <th>Name &amp; Dept</th>
                            <th>Contact</th>
                            <th>Role</th>
                            <th>Status</th>
                            <th>Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="u" items="${users}">
                            <tr>
                                <td class="small text-muted">#${u.userId}</td>
                                <td>
                                    <div class="fw-semibold"><c:out value="${u.name}"/></div>
                                    <small class="text-muted"><c:out value="${u.department}"/></small>
                                </td>
                                <td class="small">
                                    <c:out value="${u.email}"/><br>
                                    <span class="text-muted"><c:out value="${u.phone}"/></span>
                                </td>
                                <td>
                                    <span class="badge ${u.admin ? 'bg-dark' : 'bg-primary-subtle text-primary'}">${u.role}</span>
                                </td>
                                <td>
                                    <span class="badge ${u.accountStatus == 'ACTIVE' ? 'bg-success' : 'bg-danger'}">
                                        ${u.accountStatus}
                                    </span>
                                </td>
                                <td>
                                    <c:if test="${u.userId != sessionScope.loggedInUser.userId}">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/users" class="d-flex gap-1">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="userId" value="${u.userId}">
                                            <select name="accountStatus" class="form-select form-select-sm" style="width: 120px;">
                                                <option value="ACTIVE" ${u.accountStatus == 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                                                <option value="SUSPENDED" ${u.accountStatus == 'SUSPENDED' ? 'selected' : ''}>SUSPENDED</option>
                                                <option value="INACTIVE" ${u.accountStatus == 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                                            </select>
                                            <button type="submit" class="btn btn-sm btn-outline-primary">Save</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
