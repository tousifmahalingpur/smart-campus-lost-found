package com.smartcampus.dao;

import com.smartcampus.exception.AppException;
import com.smartcampus.model.Notification;
import com.smartcampus.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the notifications table.
 */
public class NotificationDAO {

    public void createNotification(Connection conn, int userId, String title, String message,
                                   String type, Integer relatedItemId) throws SQLException {
        String sql = "INSERT INTO notifications (user_id, title, message, notification_type, related_item_id, read_status) "
                + "VALUES (?, ?, ?, ?, ?, 0)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, title);
            ps.setString(3, message);
            ps.setString(4, type);
            if (relatedItemId != null) {
                ps.setInt(5, relatedItemId);
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.executeUpdate();
        }
    }

    public void createNotification(int userId, String title, String message,
                                   String type, Integer relatedItemId) {
        try (Connection conn = DBConnection.getConnection()) {
            createNotification(conn, userId, title, message, type, relatedItemId);
        } catch (SQLException e) {
            throw new AppException("Error creating notification.", e);
        }
    }

    public List<Notification> findByUserId(int userId, int limit) {
        String sql = "SELECT n.*, u.name AS recipient_name FROM notifications n "
                + "JOIN users u ON n.user_id = u.user_id "
                + "WHERE n.user_id = ? ORDER BY n.read_status ASC, n.created_at DESC LIMIT ?";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AppException("Error loading notifications.", e);
        }
    }

    public List<Notification> findRecentAll(int limit) {
        String sql = "SELECT n.*, u.name AS recipient_name FROM notifications n "
                + "JOIN users u ON n.user_id = u.user_id "
                + "ORDER BY n.created_at DESC LIMIT ?";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AppException("Error loading recent notifications.", e);
        }
    }

    public int countUnreadByUserId(int userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND read_status = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new AppException("Error counting unread notifications.", e);
        }
    }

    public void markAsRead(int notificationId, int userId) {
        String sql = "UPDATE notifications SET read_status = 1 WHERE notification_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, notificationId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Error marking notification as read.", e);
        }
    }

    public void markAllAsRead(int userId) {
        String sql = "UPDATE notifications SET read_status = 1 WHERE user_id = ? AND read_status = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Error marking all notifications as read.", e);
        }
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setNotificationId(rs.getInt("notification_id"));
        n.setUserId(rs.getInt("user_id"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));
        n.setNotificationType(rs.getString("notification_type"));
        int rel = rs.getInt("related_item_id");
        n.setRelatedItemId(rs.wasNull() ? null : rel);
        n.setReadStatus(rs.getBoolean("read_status"));
        n.setCreatedAt(rs.getTimestamp("created_at"));
        n.setRecipientName(rs.getString("recipient_name"));
        return n;
    }
}
