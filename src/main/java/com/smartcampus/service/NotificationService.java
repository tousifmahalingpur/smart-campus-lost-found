package com.smartcampus.service;

import com.smartcampus.dao.NotificationDAO;
import com.smartcampus.dao.UserDAO;
import com.smartcampus.model.Notification;
import com.smartcampus.model.User;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for managing in-application notifications for users and administrators.
 */
public class NotificationService {

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final UserDAO userDAO = new UserDAO();

    public void notifyUser(int userId, String title, String message, String type, Integer relatedItemId) {
        notificationDAO.createNotification(userId, title, message, type, relatedItemId);
    }

    public void notifyUser(Connection conn, int userId, String title, String message,
                           String type, Integer relatedItemId) throws SQLException {
        notificationDAO.createNotification(conn, userId, title, message, type, relatedItemId);
    }

    public void notifyAllAdmins(String title, String message, String type, Integer relatedItemId) {
        List<User> admins = userDAO.findAllActiveAdmins();
        for (User admin : admins) {
            notificationDAO.createNotification(admin.getUserId(), title, message, type, relatedItemId);
        }
    }

    public void notifyAllAdmins(Connection conn, String title, String message,
                                String type, Integer relatedItemId) throws SQLException {
        List<User> admins = userDAO.findAllActiveAdmins();
        for (User admin : admins) {
            notificationDAO.createNotification(conn, admin.getUserId(), title, message, type, relatedItemId);
        }
    }

    public List<Notification> getUserNotifications(int userId) {
        return notificationDAO.findByUserId(userId, 50);
    }

    public List<Notification> getRecentSystemNotifications() {
        return notificationDAO.findRecentAll(100);
    }

    public int getUnreadCount(int userId) {
        return notificationDAO.countUnreadByUserId(userId);
    }

    public void markAsRead(int notificationId, int userId) {
        notificationDAO.markAsRead(notificationId, userId);
    }

    public void markAllAsRead(int userId) {
        notificationDAO.markAllAsRead(userId);
    }
}
