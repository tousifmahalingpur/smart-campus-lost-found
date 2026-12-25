package com.smartcampus.dao;

import com.smartcampus.exception.AppException;
import com.smartcampus.model.Claim;
import com.smartcampus.model.Item;
import com.smartcampus.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the claims table.
 */
public class ClaimDAO {

    private static final String BASE_SELECT =
            "SELECT c.*, i.item_code, i.item_name, i.category AS item_category, i.location AS item_location, "
            + "i.item_date AS item_found_date, i.status AS item_status, i.description AS item_description, "
            + "i.private_notes AS item_private_notes, "
            + "u.name AS claimant_name, u.email AS claimant_email, u.phone AS claimant_phone, "
            + "r.name AS reviewer_name "
            + "FROM claims c "
            + "JOIN items i ON c.item_id = i.item_id "
            + "JOIN users u ON c.claimant_id = u.user_id "
            + "LEFT JOIN users r ON c.reviewed_by = r.user_id ";

    public int createClaim(Connection conn, Claim claim) throws SQLException {
        String sql = "INSERT INTO claims (item_id, claimant_id, claim_details, lost_date, lost_location, "
                + "identifying_characteristics, ownership_evidence, claim_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, claim.getItemId());
            ps.setInt(2, claim.getClaimantId());
            ps.setString(3, claim.getClaimDetails());
            ps.setDate(4, claim.getLostDate());
            ps.setString(5, claim.getLostLocation());
            ps.setString(6, claim.getIdentifyingCharacteristics());
            ps.setString(7, claim.getOwnershipEvidence());
            ps.setString(8, claim.getClaimStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    claim.setClaimId(id);
                    return id;
                }
            }
            throw new SQLException("Failed to retrieve generated claim ID.");
        }
    }

    public boolean hasActiveClaim(int itemId, int claimantId) {
        String sql = "SELECT COUNT(*) FROM claims WHERE item_id = ? AND claimant_id = ? AND claim_status IN ('PENDING', 'APPROVED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, claimantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new AppException("Error checking existing claim.", e);
        }
    }

    public Claim findById(int claimId) {
        String sql = BASE_SELECT + "WHERE c.claim_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Error fetching claim details.", e);
        }
    }

    public Claim findById(Connection conn, int claimId) throws SQLException {
        String sql = BASE_SELECT + "WHERE c.claim_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Claim> findByClaimant(int claimantId) {
        String sql = BASE_SELECT + "WHERE c.claimant_id = ? ORDER BY c.created_at DESC";
        List<Claim> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AppException("Error fetching user claims.", e);
        }
    }

    public List<Claim> findAll(String statusFilter) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1");
        if (statusFilter != null && !statusFilter.isBlank()) {
            sql.append(" AND c.claim_status = ?");
        }
        sql.append(" ORDER BY FIELD(c.claim_status, 'PENDING', 'APPROVED', 'REJECTED'), c.created_at DESC");

        List<Claim> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (statusFilter != null && !statusFilter.isBlank()) {
                ps.setString(1, statusFilter.trim().toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AppException("Error fetching claims.", e);
        }
    }

    public List<Claim> findOtherPendingClaimsForItem(Connection conn, int itemId, int approvedClaimId) throws SQLException {
        String sql = BASE_SELECT + "WHERE c.item_id = ? AND c.claim_id <> ? AND c.claim_status = 'PENDING'";
        List<Claim> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, approvedClaimId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Claim findApprovedClaimByItem(Connection conn, int itemId) throws SQLException {
        String sql = BASE_SELECT + "WHERE c.item_id = ? AND c.claim_status = 'APPROVED' LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public void updateReviewDecision(Connection conn, int claimId, Claim.ClaimStatus status,
                                     int reviewerId, String adminRemarks) throws SQLException {
        String sql = "UPDATE claims SET claim_status = ?, reviewed_by = ?, reviewed_at = CURRENT_TIMESTAMP, "
                + "admin_remarks = ? WHERE claim_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, reviewerId);
            ps.setString(3, adminRemarks);
            ps.setInt(4, claimId);
            ps.executeUpdate();
        }
    }

    public int countByStatus(Claim.ClaimStatus status) {
        String sql = "SELECT COUNT(*) FROM claims WHERE claim_status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new AppException("Error counting claims.", e);
        }
    }

    public int countByClaimant(int claimantId) {
        String sql = "SELECT COUNT(*) FROM claims WHERE claimant_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new AppException("Error counting user claims.", e);
        }
    }

    private Claim mapRow(ResultSet rs) throws SQLException {
        Claim c = new Claim();
        c.setClaimId(rs.getInt("claim_id"));
        c.setItemId(rs.getInt("item_id"));
        c.setClaimantId(rs.getInt("claimant_id"));
        c.setClaimDetails(rs.getString("claim_details"));
        c.setLostDate(rs.getDate("lost_date"));
        c.setLostLocation(rs.getString("lost_location"));
        c.setIdentifyingCharacteristics(rs.getString("identifying_characteristics"));
        c.setOwnershipEvidence(rs.getString("ownership_evidence"));
        c.setClaimStatus(Claim.ClaimStatus.valueOf(rs.getString("claim_status")));
        c.setAdminRemarks(rs.getString("admin_remarks"));
        int reviewer = rs.getInt("reviewed_by");
        c.setReviewedBy(rs.wasNull() ? null : reviewer);
        c.setReviewedAt(rs.getTimestamp("reviewed_at"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setUpdatedAt(rs.getTimestamp("updated_at"));
        c.setItemCode(rs.getString("item_code"));
        c.setItemName(rs.getString("item_name"));
        c.setItemCategory(rs.getString("item_category"));
        c.setItemLocation(rs.getString("item_location"));
        c.setItemFoundDate(rs.getDate("item_found_date"));
        c.setItemStatus(Item.ItemStatus.valueOf(rs.getString("item_status")));
        c.setItemDescription(rs.getString("item_description"));
        c.setItemPrivateNotes(rs.getString("item_private_notes"));
        c.setClaimantName(rs.getString("claimant_name"));
        c.setClaimantEmail(rs.getString("claimant_email"));
        c.setClaimantPhone(rs.getString("claimant_phone"));
        c.setReviewerName(rs.getString("reviewer_name"));
        return c;
    }
}
