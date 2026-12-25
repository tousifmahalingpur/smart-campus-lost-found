<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>About Project | Smart Campus</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/common/navbar.jspf" %>

<main class="container py-5">
    <div class="row g-4">
        <div class="col-lg-8">
            <div class="sc-card p-4 p-lg-5 mb-4">
                <span class="badge bg-purple-soft text-dark fw-semibold mb-2">MCA Academic Project</span>
                <h1 class="fw-bold mb-3">Smart Campus – Intelligent Lost &amp; Found Management System</h1>
                <p class="text-secondary">
                    Smart Campus is a centralized, secure Java web application designed for colleges to replace
                    fragmented notice boards and manual lost-and-found registers with a structured, searchable,
                    and auditable digital workflow.
                </p>

                <h4 class="fw-bold mt-4 mb-3">Rule-Based Intelligent Matching Engine (100 Points)</h4>
                <p class="text-secondary">
                    Instead of relying on opaque external AI services, Smart Campus implements a transparent,
                    deterministic matching engine in Java that compares eligible <code>OPEN</code> LOST and FOUND reports:
                </p>
                <div class="row g-3 mb-3">
                    <div class="col-sm-6">
                        <div class="border rounded-3 p-3 h-100">
                            <h6 class="fw-bold text-primary">1. Category Matching (40 pts)</h6>
                            <p class="small text-muted mb-0">Awards 40 points when lost and found categories match.</p>
                        </div>
                    </div>
                    <div class="col-sm-6">
                        <div class="border rounded-3 p-3 h-100">
                            <h6 class="fw-bold text-primary">2. Keyword Similarity (30 pts)</h6>
                            <p class="small text-muted mb-0">Extracts meaningful tokens and computes normalized keyword similarity.</p>
                        </div>
                    </div>
                    <div class="col-sm-6">
                        <div class="border rounded-3 p-3 h-100">
                            <h6 class="fw-bold text-primary">3. Location Similarity (20 pts)</h6>
                            <p class="small text-muted mb-0">Matches identical or nearby campus zones with proportionate scoring.</p>
                        </div>
                    </div>
                    <div class="col-sm-6">
                        <div class="border rounded-3 p-3 h-100">
                            <h6 class="fw-bold text-primary">4. Date Proximity (10 pts)</h6>
                            <p class="small text-muted mb-0">Awards higher points for closer lost/found dates without negative scores.</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-lg-4">
            <div class="sc-card p-4 mb-4">
                <h5 class="fw-bold mb-3"><i class="bi bi-person-badge me-2 text-primary"></i>Project Details</h5>
                <ul class="list-unstyled small mb-0">
                    <li class="mb-2"><strong>Student:</strong> Touseef Isak Mahalingapur</li>
                    <li class="mb-2"><strong>Department:</strong> Master of Computer Applications (MCA)</li>
                    <li class="mb-2"><strong>College:</strong> Bangalore Institute of Technology</li>
                    <li class="mb-2"><strong>Project Guide:</strong> Ms. Seema Nagaraj</li>
                    <li><strong>Server:</strong> Apache Tomcat 10.1 (JDK 17)</li>
                </ul>
            </div>

            <div class="sc-card p-4">
                <h5 class="fw-bold mb-3"><i class="bi bi-layers me-2 text-teal"></i>Technology Stack</h5>
                <div class="d-flex flex-wrap gap-2">
                    <span class="badge bg-purple-soft">Java 17</span>
                    <span class="badge bg-blue-soft">Jakarta Servlets 6.0</span>
                    <span class="badge bg-teal-soft">JSP &amp; JSTL 3.0</span>
                    <span class="badge bg-amber-soft">JDBC &amp; HikariCP</span>
                    <span class="badge bg-purple-soft">MySQL 8.0</span>
                    <span class="badge bg-blue-soft">BCrypt Security</span>
                    <span class="badge bg-teal-soft">Bootstrap 5</span>
                </div>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
