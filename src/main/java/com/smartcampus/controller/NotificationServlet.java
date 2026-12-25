package com.smartcampus.controller;

import com.smartcampus.model.Notification;
import com.smartcampus.model.User;
import com.smartcampus.service.NotificationService;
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
 * Displays in-application notifications and allows marking individual or all notifications as read.
 */
@WebServlet(urlPatterns = {"/user/notifications", "/user/notifications/read"})
public class NotificationServlet extends HttpServlet {

    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getSession(false).getAttribute(Constants.SESSION_USER);
        List<Notification> notifications = notificationService.getUserNotifications(currentUser.getUserId());
        req.setAttribute("notifications", notifications);
        req.getRequestDispatcher("/WEB-INF/views/user/notifications.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        String action = req.getParameter("action");

        if ("all".equalsIgnoreCase(action)) {
            notificationService.markAllAsRead(currentUser.getUserId());
            session.setAttribute(Constants.FLASH_SUCCESS, "All notifications marked as read.");
        } else {
            Integer notifId = ValidationUtil.parsePositiveInt(req.getParameter("notificationId"));
            if (notifId != null) {
                notificationService.markAsRead(notifId, currentUser.getUserId());
            }
        }
        resp.sendRedirect(req.getContextPath() + "/user/notifications");
    }
}
