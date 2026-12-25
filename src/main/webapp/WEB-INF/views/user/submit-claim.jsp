<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Submit Ownership Claim | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="user"/>
                <jsp:param name="active" value="my-claims"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sc-card p-4 mb-4 bg-light">
                <span class="badge badge-found mb-2">Found Item Selected</span>
                <h4 class="fw-bold mb-1"><c:out value="${item.itemName}"/></h4>
                <p class="small text-muted mb-2">
                    Ref: <c:out value="${item.itemCode}"/> &bull;
                    Category: <c:out value="${item.category}"/> &bull;
                    Location: <c:out value="${item.location}"/> &bull;
                    Found Date: ${item.itemDate}
                </p>
                <p class="small mb-0"><c:out value="${item.description}"/></p>
            </div>

            <div class="sc-card p-4 p-lg-5">
                <h3 class="fw-bold mb-1">Submit Ownership Claim</h3>
                <p class="text-muted small mb-4">
                    Your claim evidence is kept private and reviewed only by authorized campus administrators.
                </p>

                <form method="post" action="${pageContext.request.contextPath}/user/claim" data-loading>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="itemId" value="${item.itemId}">

                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label for="lostDate" class="form-label fw-semibold">Approximate Date Lost</label>
                            <input type="date" class="form-control" id="lostDate" name="lostDate"
                                   value="<c:out value='${requestScope.lostDate}'/>">
                        </div>
                        <div class="col-md-6">
                            <label for="lostLocation" class="form-label fw-semibold">Place Where You Lost It</label>
                            <input type="text" class="form-control" id="lostLocation" name="lostLocation"
                                   list="claimLocations" value="<c:out value='${requestScope.lostLocation}'/>"
                                   placeholder="e.g., Near Library 2nd Floor">
                            <datalist id="claimLocations">
                                <c:forEach var="loc" items="${locations}">
                                    <option value="${loc}"/>
                                </c:forEach>
                            </datalist>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="claimDetails" class="form-label fw-semibold">
                            Claim Description <span class="text-danger">*</span>
                        </label>
                        <textarea class="form-control" id="claimDetails" name="claimDetails" rows="3" required minlength="10"
                                  placeholder="Explain when and how you lost the item and why it belongs to you..."><c:out value="${requestScope.claimDetails}"/></textarea>
                    </div>

                    <div class="mb-3">
                        <label for="identifyingCharacteristics" class="form-label fw-semibold">
                            Private Identifying Characteristics <span class="text-danger">*</span>
                        </label>
                        <textarea class="form-control" id="identifyingCharacteristics" name="identifyingCharacteristics"
                                  rows="3" required minlength="5"
                                  placeholder="Mention unique marks, contents inside a wallet/bag, serial number, engravings, or stickers..."><c:out value="${requestScope.identifyingCharacteristics}"/></textarea>
                    </div>

                    <div class="mb-4">
                        <label for="ownershipEvidence" class="form-label fw-semibold">
                            Additional Ownership Evidence (Optional)
                        </label>
                        <textarea class="form-control" id="ownershipEvidence" name="ownershipEvidence" rows="2"
                                  placeholder="e.g., Invoice number, college USN printed inside, or witnesses"><c:out value="${requestScope.ownershipEvidence}"/></textarea>
                    </div>

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-sc-teal px-4">
                            <i class="bi bi-check2-circle me-1"></i>Submit Ownership Claim
                        </button>
                        <a href="${pageContext.request.contextPath}/item-details?id=${item.itemId}"
                           class="btn btn-outline-secondary px-4">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
