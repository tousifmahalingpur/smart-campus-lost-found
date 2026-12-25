<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Review Claim #${claim.claimId} | Smart Campus Admin</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-4">
    <div class="row g-4">
        <div class="col-lg-3">
            <jsp:include page="/WEB-INF/views/common/sidebar.jspf">
                <jsp:param name="mode" value="admin"/>
                <jsp:param name="active" value="claims"/>
            </jsp:include>
        </div>

        <div class="col-lg-9">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="mb-3">
                <a href="${pageContext.request.contextPath}/admin/claims" class="btn btn-sm btn-outline-secondary">
                    <i class="bi bi-arrow-left me-1"></i>Back to Claims
                </a>
            </div>

            <div class="sc-card p-4 mb-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <div>
                        <h3 class="fw-bold mb-1">Ownership Claim #${claim.claimId}</h3>
                        <small class="text-muted">Submitted on ${claim.createdAt}</small>
                    </div>
                    <span class="badge fs-6 ${claim.claimStatus == 'APPROVED' ? 'bg-success' : (claim.claimStatus == 'REJECTED' ? 'bg-danger' : 'bg-warning text-dark')}">
                        ${claim.claimStatus}
                    </span>
                </div>

                <div class="row g-4">
                    <!-- Found Item Reference & Private Notes -->
                    <div class="col-md-6">
                        <div class="p-3 rounded-3 border bg-light h-100">
                            <h6 class="fw-bold text-primary mb-2"><i class="bi bi-box-seam me-1"></i>Found Item Record</h6>
                            <p class="small mb-1"><strong>Name:</strong> <c:out value="${claim.itemName}"/> (<c:out value="${claim.itemCode}"/>)</p>
                            <p class="small mb-1"><strong>Category:</strong> <c:out value="${claim.itemCategory}"/></p>
                            <p class="small mb-1"><strong>Found Location:</strong> <c:out value="${claim.itemLocation}"/></p>
                            <p class="small mb-2"><strong>Found Date:</strong> ${claim.itemFoundDate}</p>
                            <p class="small mb-2"><strong>Public Description:</strong><br><c:out value="${claim.itemDescription}"/></p>
                            <c:if test="${not empty claim.itemPrivateNotes}">
                                <div class="alert alert-warning py-2 mb-0 small">
                                    <strong><i class="bi bi-shield-lock me-1"></i>Private Reporter/Admin Notes:</strong><br>
                                    <c:out value="${claim.itemPrivateNotes}"/>
                                </div>
                            </c:if>
                        </div>
                    </div>

                    <!-- Claimant Details & Private Evidence -->
                    <div class="col-md-6">
                        <div class="p-3 rounded-3 border h-100">
                            <h6 class="fw-bold text-teal mb-2"><i class="bi bi-person-check me-1"></i>Claimant Evidence</h6>
                            <p class="small mb-1"><strong>Claimant:</strong> <c:out value="${claim.claimantName}"/></p>
                            <p class="small mb-1"><strong>Email:</strong> <c:out value="${claim.claimantEmail}"/></p>
                            <p class="small mb-2"><strong>Phone:</strong> <c:out value="${claim.claimantPhone}"/></p>
                            <p class="small mb-1"><strong>Lost Location Claimed:</strong> <c:out value="${claim.lostLocation}"/></p>
                            <p class="small mb-2"><strong>Lost Date Claimed:</strong> ${claim.lostDate}</p>
                            <p class="small mb-2"><strong>Claim Details:</strong><br><c:out value="${claim.claimDetails}"/></p>
                            <p class="small mb-2"><strong>Identifying Characteristics:</strong><br><c:out value="${claim.identifyingCharacteristics}"/></p>
                            <c:if test="${not empty claim.ownershipEvidence}">
                                <p class="small mb-0"><strong>Additional Evidence:</strong><br><c:out value="${claim.ownershipEvidence}"/></p>
                            </c:if>
                        </div>
                    </div>
                </div>

                <c:if test="${claim.claimStatus == 'PENDING'}">
                    <hr class="my-4">
                    <h5 class="fw-bold mb-3">Administrator Verification Decision</h5>
                    <form method="post" action="${pageContext.request.contextPath}/admin/claim-review" data-loading>
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="claimId" value="${claim.claimId}">

                        <div class="mb-3">
                            <label for="adminRemarks" class="form-label fw-semibold">
                                Verification Remarks (Required for rejection; optional for approval)
                            </label>
                            <textarea class="form-control" id="adminRemarks" name="adminRemarks" rows="3"
                                      placeholder="Document verification notes or instructions for physical handover..."></textarea>
                        </div>

                        <div class="d-flex flex-wrap gap-2">
                            <button type="submit" name="decision" value="APPROVE" class="btn btn-sc-teal px-4">
                                <i class="bi bi-check-circle me-1"></i>Approve Claim (Move Item to CLAIM_APPROVED)
                            </button>
                            <button type="submit" name="decision" value="REJECT" class="btn btn-danger px-4">
                                <i class="bi bi-x-circle me-1"></i>Reject Claim
                            </button>
                        </div>
                    </form>
                </c:if>

                <c:if test="${claim.claimStatus != 'PENDING'}">
                    <hr class="my-4">
                    <div class="alert alert-light border mb-0 small">
                        <strong>Reviewed By:</strong> <c:out value="${claim.reviewerName}"/> on ${claim.reviewedAt}<br>
                        <strong>Remarks:</strong> <c:out value="${claim.adminRemarks}"/>
                    </div>
                </c:if>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
