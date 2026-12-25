package com.smartcampus.filter;

import com.smartcampus.dao.UserDAO;
import com.smartcampus.model.User;
import com.smartcampus.service.NotificationService;
import com.smartcampus.util.Constants;
import com.smartcampus.util.ValidationUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Enforces session authentication, role-based access control, CSRF validation,
 * and injects live unread notification count for authenticated users.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    private final NotificationService notificationService = new NotificationService();
    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String contextPath = req.getContextPath();
        String path = req.getRequestURI().substring(contextPath.length());

        // Skip static assets
        if (path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(true);
        ValidationUtil.ensureCsrfToken(session);

        User loggedInUser = (User) session.getAttribute(Constants.SESSION_USER);
        if (loggedInUser != null) {
            // Re-verify account status from DB so suspended users are immediately logged out
            User fresh = userDAO.findById(loggedInUser.getUserId());
            if (fresh == null || !fresh.isActive()) {
                session.invalidate();
                resp.sendRedirect(contextPath + "/login?error=account_inactive");
                return;
            }
            session.setAttribute(Constants.SESSION_USER, fresh);
            loggedInUser = fresh;
            req.setAttribute("unreadCount", notificationService.getUnreadCount(fresh.getUserId()));
        }

        // Prevent direct access to private JSP views under /WEB-INF (already blocked by container)
        boolean requiresUser = path.startsWith("/user/");
        boolean requiresAdmin = path.startsWith("/admin/");

        if (requiresUser || requiresAdmin) {
            if (loggedInUser == null) {
                session.setAttribute(Constants.FLASH_ERROR, "Please sign in to access that page.");
                resp.sendRedirect(contextPath + "/login");
                return;
            }
            if (requiresAdmin && !loggedInUser.isAdmin()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Access denied. Administrator privileges are required.");
                return;
            }
        }

        // Validate CSRF token on standard POST forms (multipart POST forms validate inside servlet)
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String contentType = req.getContentType();
            boolean isMultipart = contentType != null && contentType.toLowerCase().startsWith("multipart/");
            if (!isMultipart && !ValidationUtil.isValidCsrfToken(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or expired security token. Please refresh and try again.");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
