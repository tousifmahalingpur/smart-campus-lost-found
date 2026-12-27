package com.smartcampus.dao;

import com.smartcampus.exception.AppException;
import com.smartcampus.model.Item;
import com.smartcampus.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the items table (LOST and FOUND reports).
 */
public class ItemDAO {

    private static final String BASE_SELECT =
            "SELECT i.*, u.name AS reporter_name, u.email AS reporter_email, u.phone AS reporter_phone, "
            + "(SELECT COUNT(*) FROM claims c WHERE c.item_id = i.item_id AND c.claim_status = 'PENDING') AS pending_claims_count "
            + "FROM items i JOIN users u ON i.user_id = u.user_id ";

    public int createItem(Connection conn, Item item) throws SQLException {
        String sql = "INSERT INTO items (item_code, user_id, item_name, category, description, private_notes, "
                + "location, item_date, item_type, status, image_path, hide_image_from_public, additional_info) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getItemCode());
            ps.setInt(2, item.getUserId());
            ps.setString(3, item.getItemName());
            ps.setString(4, item.getCategory());
            ps.setString(5, item.getDescription());
            ps.setString(6, item.getPrivateNotes());
            ps.setString(7, item.getLocation());
            ps.setDate(8, item.getItemDate());
            ps.setString(9, item.getItemType().name());
            ps.setString(10, item.getStatus().name());
            ps.setString(11, item.getImagePath());
            ps.setBoolean(12, item.isHideImageFromPublic());
            ps.setString(13, item.getAdditionalInfo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    item.setItemId(id);
                    return id;
                }
            }
            throw new SQLException("Failed to retrieve generated item ID.");
        }
    }

    public Item findById(int itemId) {
        String sql = BASE_SELECT + "WHERE i.item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Error fetching item details.", e);
        }
    }

    public Item findById(Connection conn, int itemId) throws SQLException {
        String sql = BASE_SELECT + "WHERE i.item_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Item findByImagePath(String imagePath) {
        String sql = BASE_SELECT + "WHERE i.image_path = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, imagePath);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Error fetching item by image path.", e);
        }
    }

    public List<Item> findByUserId(int userId, Item.ItemType typeFilter) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE i.user_id = ?");
        if (typeFilter != null) {
            sql.append(" AND i.item_type = ?");
        }
        sql.append(" ORDER BY i.created_at DESC");

        List<Item> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, userId);
            if (typeFilter != null) {
                ps.setString(2, typeFilter.name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AppException("Error fetching user item reports.", e);
        }
    }

    /**
     * Searches items using safe PreparedStatement parameters for all filters.
     */
    public List<Item> searchItems(String keyword, String category, String itemType,
                                  String location, Date fromDate, Date toDate,
                                  String status, boolean excludeRejectedForPublic) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (excludeRejectedForPublic) {
            sql.append(" AND i.status <> 'REJECTED'");
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(i.item_name) LIKE ? OR LOWER(i.description) LIKE ? OR LOWER(i.item_code) LIKE ?)");
            String like = "%" + keyword.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (category != null && !category.isBlank()) {
            sql.append(" AND i.category = ?");
            params.add(category.trim());
        }
        if (itemType != null && !itemType.isBlank()) {
            sql.append(" AND i.item_type = ?");
            params.add(itemType.trim().toUpperCase());
        }
        if (location != null && !location.isBlank()) {
            sql.append(" AND LOWER(i.location) LIKE ?");
            params.add("%" + location.trim().toLowerCase() + "%");
        }
        if (fromDate != null) {
            sql.append(" AND i.item_date >= ?");
            params.add(fromDate);
        }
        if (toDate != null) {
            sql.append(" AND i.item_date <= ?");
            params.add(toDate);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND i.status = ?");
            params.add(status.trim().toUpperCase());
        }

        sql.append(" ORDER BY i.created_at DESC");

        List<Item> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AppException("Error searching items.", e);
        }
    }

    public List<Item> findOpenItemsByType(Item.ItemType itemType) {
        String sql = BASE_SELECT + "WHERE i.item_type = ? AND i.status = 'OPEN' ORDER BY i.created_at DESC";
        List<Item> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemType.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AppException("Error fetching open items for matching.", e);
        }
    }

    public List<Item> findRecentPublicItems(int limit) {
        String sql = BASE_SELECT + "WHERE i.status IN ('OPEN', 'CLAIM_APPROVED') ORDER BY i.created_at DESC LIMIT ?";
        List<Item> list = new ArrayList<>();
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
            throw new AppException("Error fetching recent items.", e);
        }
    }

    public void updateStatus(Connection conn, int itemId, Item.ItemStatus status) throws SQLException {
        String sql = "UPDATE items SET status = ? WHERE item_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, itemId);
            ps.executeUpdate();
        }
    }

    public boolean deleteRecoveredItem(Connection conn, int itemId) throws SQLException {
        String sql = "DELETE FROM items WHERE item_id = ? AND status = 'RECOVERED'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            return ps.executeUpdate() == 1;
        }
    }

    public void updatePrivacyAndNotes(int itemId, String privateNotes, boolean hideImageFromPublic) {
        String sql = "UPDATE items SET private_notes = ?, hide_image_from_public = ? WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, privateNotes);
            ps.setBoolean(2, hideImageFromPublic);
            ps.setInt(3, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Error updating item privacy settings.", e);
        }
    }

    public int countByType(Item.ItemType type) {
        return countWithParam("SELECT COUNT(*) FROM items WHERE item_type = ?", type.name());
    }

    public int countByStatus(Item.ItemStatus status) {
        return countWithParam("SELECT COUNT(*) FROM items WHERE status = ?", status.name());
    }

    public int countByUserAndType(int userId, Item.ItemType type) {
        String sql = "SELECT COUNT(*) FROM items WHERE user_id = ? AND item_type = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, type.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new AppException("Error counting user items.", e);
        }
    }

    private int countWithParam(String sql, String value) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new AppException("Error counting items.", e);
        }
    }

    private Item mapRow(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setItemId(rs.getInt("item_id"));
        item.setItemCode(rs.getString("item_code"));
        item.setUserId(rs.getInt("user_id"));
        item.setItemName(rs.getString("item_name"));
        item.setCategory(rs.getString("category"));
        item.setDescription(rs.getString("description"));
        item.setPrivateNotes(rs.getString("private_notes"));
        item.setLocation(rs.getString("location"));
        item.setItemDate(rs.getDate("item_date"));
        item.setItemType(Item.ItemType.valueOf(rs.getString("item_type")));
        item.setStatus(Item.ItemStatus.valueOf(rs.getString("status")));
        item.setImagePath(rs.getString("image_path"));
        item.setHideImageFromPublic(rs.getBoolean("hide_image_from_public"));
        item.setAdditionalInfo(rs.getString("additional_info"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        item.setUpdatedAt(rs.getTimestamp("updated_at"));
        item.setReporterName(rs.getString("reporter_name"));
        item.setReporterEmail(rs.getString("reporter_email"));
        item.setReporterPhone(rs.getString("reporter_phone"));
        item.setPendingClaimsCount(rs.getInt("pending_claims_count"));
        return item;
    }
}
