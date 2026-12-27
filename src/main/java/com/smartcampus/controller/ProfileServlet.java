package com.smartcampus.controller;

import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.User;
import com.smartcampus.service.AuthService;
import com.smartcampus.util.Constants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Handles user profile viewing, profile editing, and password changes.
 */
@WebServlet(urlPatterns = {"/user/profile", "/user/change-password"})
public class ProfileServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/user/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        String path = req.getServletPath();

        if ("/user/change-password".equals(path)) {
            String currentPassword = req.getParameter("currentPassword");
            String newPassword = req.getParameter("newPassword");
            String confirmPassword = req.getParameter("confirmPassword");
            try {
                authService.changePassword(currentUser.getUserId(), currentPassword, newPassword, confirmPassword);
                session.setAttribute(Constants.FLASH_SUCCESS, "Password changed successfully.");
                resp.sendRedirect(req.getContextPath() + "/user/profile");
            } catch (ValidationException e) {
                req.setAttribute("passwordError", e.getMessage());
                req.getRequestDispatcher("/WEB-INF/views/user/profile.jsp").forward(req, resp);
            }
            return;
        }

        // Update profile
        String name = req.getParameter("name");
        String phone = req.getParameter("phone");
        String department = req.getParameter("department");
        try {
            User updated = authService.updateProfile(currentUser.getUserId(), name, phone, department);
            session.setAttribute(Constants.SESSION_USER, updated);
            session.setAttribute(Constants.FLASH_SUCCESS, "Your profile has been updated.");
            resp.sendRedirect(req.getContextPath() + "/user/profile");
        } catch (ValidationException e) {
            req.setAttribute("profileError", e.getMessage());
            req.setAttribute("name", name);
            req.setAttribute("phone", phone);
            req.setAttribute("department", department);
            req.getRequestDispatcher("/WEB-INF/views/user/profile.jsp").forward(req, resp);
        }
    }
}
