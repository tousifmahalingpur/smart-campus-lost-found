<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Report Found Item | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="user"/>
                <jsp:param name="active" value="report-found"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4 p-lg-5">
                <div class="d-flex align-items-center gap-3 mb-4">
                    <div class="sc-stat-icon bg-teal-soft"><i class="bi bi-box2-heart-fill"></i></div>
                    <div>
                        <h3 class="fw-bold mb-1">Report a Found Item</h3>
                        <p class="text-muted small mb-0">
                            Keep unique identifying details private so administrators can verify genuine ownership claims.
                        </p>
                    </div>
                </div>

                <form method="post" action="${pageContext.request.contextPath}/user/report-found"
                      enctype="multipart/form-data" data-loading>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label for="itemName" class="form-label fw-semibold">Item Name <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="itemName" name="itemName" required maxlength="150"
                                   value="<c:out value='${requestScope.itemName}'/>"
                                   placeholder="e.g., Leather Wallet, Student ID Card, Silver Watch">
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
                            <label for="itemDate" class="form-label fw-semibold">Found Date <span class="text-danger">*</span></label>
                            <input type="date" class="form-control" id="itemDate" name="itemDate" required
                                   value="<c:out value='${requestScope.itemDate}'/>">
                        </div>
                        <div class="col-md-6">
                            <label for="location" class="form-label fw-semibold">Found Location <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="location" name="location" list="campusLocations"
                                   required maxlength="150" value="<c:out value='${requestScope.location}'/>"
                                   placeholder="e.g., Near Central Library, Canteen">
                            <datalist id="campusLocations">
                                <c:forEach var="loc" items="${locations}">
                                    <option value="${loc}"/>
                                </c:forEach>
                            </datalist>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="description" class="form-label fw-semibold">Public Description <span class="text-danger">*</span></label>
                        <textarea class="form-control" id="description" name="description" rows="3" required minlength="10"
                                  placeholder="General description visible on search (avoid listing secret ID numbers or contents)..."><c:out value="${requestScope.description}"/></textarea>
                    </div>

                    <div class="mb-3 p-3 rounded-3 bg-light border">
                        <label for="privateNotes" class="form-label fw-semibold text-primary">
                            <i class="bi bi-shield-lock me-1"></i>Private Verification Notes (Visible only to You &amp; Admin)
                        </label>
                        <textarea class="form-control" id="privateNotes" name="privateNotes" rows="2"
                                  placeholder="Enter sensitive details (e.g., serial number, card holder name, inside contents, lockscreen image) for claim verification"><c:out value="${requestScope.privateNotes}"/></textarea>
                        <div class="form-text">These details are hidden from the public so only the real owner can prove ownership.</div>
                    </div>

                    <div class="mb-3">
                        <label for="additionalInfo" class="form-label fw-semibold">Handover / Custody Notes (Optional)</label>
                        <textarea class="form-control" id="additionalInfo" name="additionalInfo" rows="2"
                                  placeholder="e.g., Submitted to Main Gate Security Desk or Department Office"><c:out value="${requestScope.additionalInfo}"/></textarea>
                    </div>

                    <div class="mb-3">
                        <label for="image" class="form-label fw-semibold">Optional Item Image (JPG, PNG, WEBP, max 5 MB)</label>
                        <input type="file" class="form-control" id="image" name="image"
                               accept=".jpg,.jpeg,.png,.webp" data-preview="foundImgPreview">
                        <img id="foundImgPreview" src="#" alt="Preview" class="img-thumbnail mt-2 d-none" style="max-height: 180px;">
                    </div>

                    <div class="form-check mb-4">
                        <input class="form-check-input" type="checkbox" id="hideImageFromPublic" name="hideImageFromPublic"
                               ${requestScope.hideImageFromPublic ? 'checked' : ''}>
                        <label class="form-check-label small" for="hideImageFromPublic">
                            Keep uploaded image private (recommended for ID cards, wallets, or valuable electronics)
                        </label>
                    </div>

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-sc-teal px-4">
                            <i class="bi bi-check2-circle me-1"></i>Submit Found Report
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
