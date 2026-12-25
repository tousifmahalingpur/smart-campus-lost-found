package com.smartcampus.dao;

import com.smartcampus.exception.AppException;
import com.smartcampus.model.ItemStatusHistory;
import com.smartcampus.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the item_status_history audit trail table.
 */
public class ItemStatusHistoryDAO {

    public void recordStatusChange(Connection conn, int itemId, String previousStatus,
                                   String newStatus, int changedBy, String remarks) throws SQLException {
        String sql = "INSERT INTO item_status_history (item_id, previous_status, new_status, changed_by, remarks) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setString(2, previousStatus);
            ps.setString(3, newStatus);
            ps.setInt(4, changedBy);
            ps.setString(5, remarks);
            ps.executeUpdate();
        }
    }

    public List<ItemStatusHistory> findByItemId(int itemId) {
        String sql = "SELECT h.*, i.item_code, i.item_name, u.name AS changed_by_name "
                + "FROM item_status_history h "
                + "JOIN items i ON h.item_id = i.item_id "
                + "JOIN users u ON h.changed_by = u.user_id "
                + "WHERE h.item_id = ? ORDER BY h.changed_at DESC";
        return queryList(sql, itemId);
    }

    public List<ItemStatusHistory> findRecent(int limit) {
        String sql = "SELECT h.*, i.item_code, i.item_name, u.name AS changed_by_name "
                + "FROM item_status_history h "
                + "JOIN items i ON h.item_id = i.item_id "
                + "JOIN users u ON h.changed_by = u.user_id "
                + "ORDER BY h.changed_at DESC LIMIT ?";
        return queryList(sql, limit);
    }

    private List<ItemStatusHistory> queryList(String sql, int intParam) {
        List<ItemStatusHistory> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, intParam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemStatusHistory h = new ItemStatusHistory();
                    h.setHistoryId(rs.getInt("history_id"));
                    h.setItemId(rs.getInt("item_id"));
                    h.setPreviousStatus(rs.getString("previous_status"));
                    h.setNewStatus(rs.getString("new_status"));
                    h.setChangedBy(rs.getInt("changed_by"));
                    h.setRemarks(rs.getString("remarks"));
                    h.setChangedAt(rs.getTimestamp("changed_at"));
                    h.setItemCode(rs.getString("item_code"));
                    h.setItemName(rs.getString("item_name"));
                    h.setChangedByName(rs.getString("changed_by_name"));
                    list.add(h);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AppException("Error loading status history.", e);
        }
    }
}
