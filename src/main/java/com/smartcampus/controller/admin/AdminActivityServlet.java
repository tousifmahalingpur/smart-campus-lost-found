package com.smartcampus.controller.admin;

import com.smartcampus.model.ItemStatusHistory;
import com.smartcampus.model.Notification;
import com.smartcampus.model.User;
import com.smartcampus.service.AdminService;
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
 * Displays system-wide status change audit history and administrator notifications.
 */
@WebServlet(urlPatterns = {"/admin/activity", "/admin/notifications"})
public class AdminActivityServlet extends HttpServlet {

    private final AdminService adminService = new AdminService();
    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        User admin = (User) req.getSession(false).getAttribute(Constants.SESSION_USER);

        if ("/admin/notifications".equals(path)) {
            List<Notification> myNotifications = notificationService.getUserNotifications(admin.getUserId());
            List<Notification> systemNotifications = notificationService.getRecentSystemNotifications();
            req.setAttribute("myNotifications", myNotifications);
            req.setAttribute("systemNotifications", systemNotifications);
            req.getRequestDispatcher("/WEB-INF/views/admin/notifications.jsp").forward(req, resp);
            return;
        }

        List<ItemStatusHistory> activity = adminService.getRecentActivity(100);
        req.setAttribute("activity", activity);
        req.getRequestDispatcher("/WEB-INF/views/admin/activity.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User admin = (User) session.getAttribute(Constants.SESSION_USER);
        String action = req.getParameter("action");

        if ("all".equalsIgnoreCase(action)) {
            notificationService.markAllAsRead(admin.getUserId());
            session.setAttribute(Constants.FLASH_SUCCESS, "All administrator notifications marked as read.");
        } else {
            Integer notifId = ValidationUtil.parsePositiveInt(req.getParameter("notificationId"));
            if (notifId != null) {
                notificationService.markAsRead(notifId, admin.getUserId());
            }
        }
        resp.sendRedirect(req.getContextPath() + "/admin/notifications");
    }
}
