<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Report Lost Item | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="user"/>
                <jsp:param name="active" value="report-lost"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4 p-lg-5">
                <div class="d-flex align-items-center gap-3 mb-4">
                    <div class="sc-stat-icon bg-rose-soft"><i class="bi bi-exclamation-circle-fill"></i></div>
                    <div>
                        <h3 class="fw-bold mb-1">Report a Lost Item</h3>
                        <p class="text-muted small mb-0">
                            Provide accurate details so our intelligent matching engine can locate potential found matches.
                        </p>
                    </div>
                </div>

                <form method="post" action="${pageContext.request.contextPath}/user/report-lost"
                      enctype="multipart/form-data" data-loading>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label for="itemName" class="form-label fw-semibold">Item Name <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="itemName" name="itemName" required maxlength="150"
                                   value="<c:out value='${requestScope.itemName}'/>"
                                   placeholder="e.g., Black Leather Wallet, Dell Laptop Charger">
                        </div>
                        <div class="col-md-6">
                            <label for="category" class="form-label fw-semibold">Item Category <span class="text-danger">*</span></label>
                            <select class="form-select" id="category" name="category" required>
                                <option value="">-- Select Category --</option>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat}" ${requestScope.category == cat ? 'selected' : ''}>
                                        <c:out value="${cat}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label for="itemDate" class="form-label fw-semibold">Last Seen Date <span class="text-danger">*</span></label>
                            <input type="date" class="form-control" id="itemDate" name="itemDate" required
                                   value="<c:out value='${requestScope.itemDate}'/>">
                        </div>
                        <div class="col-md-6">
                            <label for="location" class="form-label fw-semibold">Last Seen Location <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="location" name="location" list="campusLocations"
                                   required maxlength="150" value="<c:out value='${requestScope.location}'/>"
                                   placeholder="e.g., Near Central Library, MCA Block">
                            <datalist id="campusLocations">
                                <c:forEach var="loc" items="${locations}">
                                    <option value="${loc}"/>
                                </c:forEach>
                            </datalist>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="description" class="form-label fw-semibold">Description <span class="text-danger">*</span></label>
                        <textarea class="form-control" id="description" name="description" rows="4" required minlength="10"
                                  placeholder="Describe color, brand, size, stickers, or distinctive features..."><c:out value="${requestScope.description}"/></textarea>
                    </div>

                    <div class="mb-3">
                        <label for="additionalInfo" class="form-label fw-semibold">Additional Information (Optional)</label>
                        <textarea class="form-control" id="additionalInfo" name="additionalInfo" rows="2"
                                  placeholder="Any extra context such as approximate time or nearby landmarks"><c:out value="${requestScope.additionalInfo}"/></textarea>
                    </div>

                    <div class="mb-4">
                        <label for="image" class="form-label fw-semibold">Optional Item Image (JPG, PNG, WEBP, max 5 MB)</label>
                        <input type="file" class="form-control" id="image" name="image"
                               accept=".jpg,.jpeg,.png,.webp" data-preview="lostImgPreview">
                        <img id="lostImgPreview" src="#" alt="Preview" class="img-thumbnail mt-2 d-none" style="max-height: 180px;">
                    </div>

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-sc-primary px-4">
                            <i class="bi bi-send me-1"></i>Submit Lost Report
                        </button>
                        <a href="${pageContext.request.contextPath}/user/dashboard" class="btn btn-outline-secondary px-4">
                            Cancel
                        </a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
