package com.smartcampus.dao;

import com.smartcampus.exception.AppException;
import com.smartcampus.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Access Object for match_logs to prevent duplicate match notifications
 * and remember user-dismissed match suggestions.
 */
public class MatchLogDAO {

    public boolean isAlreadyNotified(int lostItemId, int foundItemId) {
        String sql = "SELECT notified FROM match_logs WHERE lost_item_id = ? AND found_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lostItemId);
            ps.setInt(2, foundItemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean("notified");
            }
        } catch (SQLException e) {
            throw new AppException("Error checking match log.", e);
        }
    }

    public Set<String> findDismissedPairsForUser(int userId) {
        String sql = "SELECT m.lost_item_id, m.found_item_id "
                + "FROM match_logs m "
                + "JOIN items l ON m.lost_item_id = l.item_id "
                + "JOIN items f ON m.found_item_id = f.item_id "
                + "WHERE m.dismissed = 1 AND (l.user_id = ? OR f.user_id = ?)";
        Set<String> pairs = new HashSet<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pairs.add(rs.getInt("lost_item_id") + ":" + rs.getInt("found_item_id"));
                }
            }
            return pairs;
        } catch (SQLException e) {
            throw new AppException("Error loading dismissed match pairs.", e);
        }
    }

    public void upsertMatchLog(int lostItemId, int foundItemId, int score, String explanation, boolean notified) {
        String sql = "INSERT INTO match_logs (lost_item_id, found_item_id, match_score, match_explanation, notified) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE match_score = VALUES(match_score), "
                + "match_explanation = VALUES(match_explanation), "
                + "notified = GREATEST(notified, VALUES(notified))";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lostItemId);
            ps.setInt(2, foundItemId);
            ps.setInt(3, score);
            ps.setString(4, explanation);
            ps.setBoolean(5, notified);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Error saving match log.", e);
        }
    }

    public void dismissMatch(int lostItemId, int foundItemId) {
        String sql = "INSERT INTO match_logs (lost_item_id, found_item_id, match_score, match_explanation, notified, dismissed) "
                + "VALUES (?, ?, 0, 'Dismissed by user', 1, 1) "
                + "ON DUPLICATE KEY UPDATE dismissed = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lostItemId);
            ps.setInt(2, foundItemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Error dismissing match.", e);
        }
    }
}
