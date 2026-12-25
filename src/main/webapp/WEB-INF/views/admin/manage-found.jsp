<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Manage Found Reports | Smart Campus Admin</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="admin"/>
                <jsp:param name="active" value="found"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>
            <div class="sc-card p-4">
                <h3 class="fw-bold mb-1">Manage Found Item Reports</h3>
                <p class="text-muted small mb-4">Verify found reports, protect sensitive details, and track custody</p>
                <jsp:include page="/WEB-INF/views/admin/item-table.jspf">
                    <jsp:param name="formAction" value="/admin/found-reports"/>
                </jsp:include>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
