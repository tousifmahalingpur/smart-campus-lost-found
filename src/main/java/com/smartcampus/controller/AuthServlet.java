package com.smartcampus.controller;

import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.User;
import com.smartcampus.service.AuthService;
import com.smartcampus.util.Constants;
import com.smartcampus.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Handles user login, registration, and logout workflows.
 */
@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        HttpSession session = req.getSession(false);
        User currentUser = session != null ? (User) session.getAttribute(Constants.SESSION_USER) : null;

        if ("/logout".equals(path)) {
            performLogout(req, resp);
            return;
        }

        if (currentUser != null) {
            resp.sendRedirect(req.getContextPath()
                    + (currentUser.isAdmin() ? "/admin/dashboard" : "/user/dashboard"));
            return;
        }

        if ("/register".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
        } else {
            if ("account_inactive".equals(req.getParameter("error"))) {
                req.setAttribute("error", "Your account is suspended or inactive. Please contact the administrator.");
            }
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/login" -> handleLogin(req, resp);
            case "/register" -> handleRegister(req, resp);
            case "/logout" -> performLogout(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String accountType = req.getParameter("accountType");

        try {
            User user = authService.authenticate(email, password, accountType);

            // Prevent session fixation by creating a fresh HTTP session upon login
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = req.getSession(true);
            newSession.setAttribute(Constants.SESSION_USER, user);
            ValidationUtil.ensureCsrfToken(newSession);
            newSession.setAttribute(Constants.FLASH_SUCCESS, "Welcome back, " + user.getName() + "!");

            if (user.isAdmin()) {
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            } else {
                resp.sendRedirect(req.getContextPath() + "/user/dashboard");
            }
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("email", email);
            req.setAttribute("accountType", accountType);
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");
        String department = req.getParameter("department");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        try {
            authService.registerUser(name, email, phone, department, password, confirmPassword);
            HttpSession session = req.getSession(true);
            session.setAttribute(Constants.FLASH_SUCCESS,
                    "Registration successful! Please sign in with your new account.");
            resp.sendRedirect(req.getContextPath() + "/login");
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("name", name);
            req.setAttribute("email", email);
            req.setAttribute("phone", phone);
            req.setAttribute("department", department);
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
        }
    }

    private void performLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        HttpSession fresh = req.getSession(true);
        ValidationUtil.ensureCsrfToken(fresh);
        fresh.setAttribute(Constants.FLASH_SUCCESS, "You have been logged out securely.");
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
