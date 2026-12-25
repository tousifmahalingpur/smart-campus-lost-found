package com.smartcampus.controller.admin;

import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.User;
import com.smartcampus.service.AdminService;
import com.smartcampus.util.Constants;
import com.smartcampus.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Allows administrators to view, search, and moderate user accounts.
 */
@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = ValidationUtil.trimToNull(req.getParameter("q"));
        String role = ValidationUtil.trimToNull(req.getParameter("role"));
        List<User> users = adminService.getUsers(q, role);

        req.setAttribute("users", users);
        req.setAttribute("q", q);
        req.setAttribute("roleFilter", role);
        req.getRequestDispatcher("/WEB-INF/views/admin/manage-users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User admin = (User) session.getAttribute(Constants.SESSION_USER);
        Integer userId = ValidationUtil.parsePositiveInt(req.getParameter("userId"));
        String statusStr = ValidationUtil.trimToNull(req.getParameter("accountStatus"));

        try {
            if (userId == null || statusStr == null) {
                throw new ValidationException("Invalid user status update request.");
            }
            User.AccountStatus newStatus = User.AccountStatus.valueOf(statusStr.toUpperCase());
            adminService.updateUserStatus(admin, userId, newStatus);
            session.setAttribute(Constants.FLASH_SUCCESS, "User account status updated to " + newStatus.name() + ".");
        } catch (IllegalArgumentException | ValidationException e) {
            session.setAttribute(Constants.FLASH_ERROR, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/users");
    }
}
