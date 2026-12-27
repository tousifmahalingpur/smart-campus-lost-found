<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<form method="get" action="${pageContext.request.contextPath}${param.formAction}" class="row g-2 mb-4">
    <div class="col-md-4">
        <input type="text" name="keyword" class="form-control form-control-sm"
               value="<c:out value='${keyword}'/>" placeholder="Search item name or code">
    </div>
    <div class="col-md-3">
        <select name="category" class="form-select form-select-sm">
            <option value="">All Categories</option>
            <c:forEach var="cat" items="${categories}">
                <option value="${cat}" ${category == cat ? 'selected' : ''}><c:out value="${cat}"/></option>
            </c:forEach>
        </select>
    </div>
    <div class="col-md-3">
        <select name="status" class="form-select form-select-sm">
            <option value="">All Statuses</option>
            <option value="OPEN" ${status == 'OPEN' ? 'selected' : ''}>OPEN</option>
            <option value="CLAIM_APPROVED" ${status == 'CLAIM_APPROVED' ? 'selected' : ''}>CLAIM_APPROVED</option>
            <option value="RECOVERED" ${status == 'RECOVERED' ? 'selected' : ''}>RECOVERED</option>
            <option value="REJECTED" ${status == 'REJECTED' ? 'selected' : ''}>REJECTED</option>
            <option value="CLOSED" ${status == 'CLOSED' ? 'selected' : ''}>CLOSED</option>
        </select>
    </div>
    <div class="col-md-2 d-flex gap-1">
        <button type="submit" class="btn btn-sm btn-sc-primary w-100">Filter</button>
    </div>
</form>

<c:choose>
    <c:when test="${empty items}">
        <p class="text-muted text-center py-4 mb-0">No item reports match the current filter.</p>
    </c:when>
    <c:otherwise>
        <div class="table-responsive">
            <table class="table table-hover align-middle">
                <thead class="table-light">
                <tr>
                    <th>Item &amp; Reporter</th>
                    <th>Type &amp; Category</th>
                    <th>Location &amp; Date</th>
                    <th>Status</th>
                    <th>Admin Moderation</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="item" items="${items}">
                    <tr>
                        <td>
                            <div class="fw-semibold">
                                <a href="${pageContext.request.contextPath}/item-details?id=${item.itemId}"
                                   class="text-decoration-none">
                                    <c:out value="${item.itemName}"/>
                                </a>
                            </div>
                            <small class="text-muted">
                                <c:out value="${item.itemCode}"/> &bull; <c:out value="${item.reporterName}"/>
                            </small>
                        </td>
                        <td class="small">
                            <span class="badge ${item.itemType == 'LOST' ? 'badge-lost' : 'badge-found'}">${item.itemType}</span>
                            <div class="text-muted mt-1"><c:out value="${item.category}"/></div>
                        </td>
                        <td class="small">
                            <c:out value="${item.location}"/><br>
                            <span class="text-muted">${item.itemDate}</span>
                        </td>
                        <td>
                            <span class="badge badge-status-${item.status.name().toLowerCase()}">${item.status}</span>
                        </td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/admin/items" class="d-flex flex-column gap-1">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="itemId" value="${item.itemId}">
                                <input type="hidden" name="returnTo" value="${param.formAction}">
                                <div class="d-flex gap-1">
                                    <select name="newStatus" class="form-select form-select-sm" style="width: 145px;">
                                        <c:if test="${item.status == 'CLAIM_APPROVED' or item.status == 'RECOVERED'}">
                                            <option value="" selected disabled>${item.status} (use workflow)</option>
                                        </c:if>
                                        <option value="OPEN" ${item.status == 'OPEN' ? 'selected' : ''}>OPEN</option>
                                        <option value="REJECTED" ${item.status == 'REJECTED' ? 'selected' : ''}>REJECTED</option>
                                        <option value="CLOSED" ${item.status == 'CLOSED' ? 'selected' : ''}>CLOSED</option>
                                    </select>
                                    <c:if test="${item.status == 'CLAIM_APPROVED' or item.status == 'RECOVERED'}">
                                        <small class="text-muted">Use the claim or handover workflow to advance this item.</small>
                                    </c:if>
                                    <button type="submit" class="btn btn-sm btn-outline-primary">Update</button>
                                </div>
                                <input type="text" name="remarks" class="form-control form-control-sm"
                                       placeholder="Optional reason / remarks">
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>
