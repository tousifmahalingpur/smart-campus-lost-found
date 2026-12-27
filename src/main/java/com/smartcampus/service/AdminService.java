package com.smartcampus.service;

import com.smartcampus.dao.ClaimDAO;
import com.smartcampus.dao.ItemDAO;
import com.smartcampus.dao.ItemStatusHistoryDAO;
import com.smartcampus.dao.UserDAO;
import com.smartcampus.exception.AppException;
import com.smartcampus.exception.UnauthorizedException;
import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.Claim;
import com.smartcampus.model.DashboardStats;
import com.smartcampus.model.Item;
import com.smartcampus.model.ItemStatusHistory;
import com.smartcampus.model.User;
import com.smartcampus.util.DBConnection;
import com.smartcampus.util.FileUploadUtil;
import com.smartcampus.util.ValidationUtil;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for Administrator operations: statistics, user moderation,
 * item verification/moderation, and status history auditing.
 */
public class AdminService {

    private final UserDAO userDAO = new UserDAO();
    private final ItemDAO itemDAO = new ItemDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();
    private final ItemStatusHistoryDAO historyDAO = new ItemStatusHistoryDAO();
    private final NotificationService notificationService = new NotificationService();

    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        stats.setTotalUsers(userDAO.countAllUsers());
        stats.setActiveUsers(userDAO.countActiveUsers());
        stats.setTotalLostReports(itemDAO.countByType(Item.ItemType.LOST));
        stats.setTotalFoundReports(itemDAO.countByType(Item.ItemType.FOUND));
        stats.setOpenReports(itemDAO.countByStatus(Item.ItemStatus.OPEN));
        stats.setPendingClaims(claimDAO.countByStatus(Claim.ClaimStatus.PENDING));
        stats.setApprovedClaims(claimDAO.countByStatus(Claim.ClaimStatus.APPROVED));
        stats.setRejectedClaims(claimDAO.countByStatus(Claim.ClaimStatus.REJECTED));
        stats.setClaimApprovedItems(itemDAO.countByStatus(Item.ItemStatus.CLAIM_APPROVED));
        stats.setRecoveredItems(itemDAO.countByStatus(Item.ItemStatus.RECOVERED));
        return stats;
    }

    public List<User> getUsers(String query, String roleFilter) {
        return userDAO.findAll(query, roleFilter);
    }

    public void updateUserStatus(User admin, int targetUserId, User.AccountStatus newStatus) {
        requireAdmin(admin);
        if (admin.getUserId() == targetUserId && newStatus != User.AccountStatus.ACTIVE) {
            throw new ValidationException("You cannot suspend or deactivate your own administrator account.");
        }
        User target = userDAO.findById(targetUserId);
        if (target == null) {
            throw new ValidationException("Target user not found.");
        }
        userDAO.updateAccountStatus(targetUserId, newStatus);
    }

    public void updateItemStatus(User admin, int itemId, Item.ItemStatus newStatus, String remarks) {
        requireAdmin(admin);
        validateManualItemStatus(newStatus);
        String cleanRemarks = ValidationUtil.trimToNull(remarks);
        if (cleanRemarks == null) {
            cleanRemarks = "Status updated by administrator.";
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            Item item = itemDAO.findById(conn, itemId);
            if (item == null) {
                throw new ValidationException("Item not found.");
            }
            String prevStatus = item.getStatus().name();
            if (prevStatus.equals(newStatus.name())) {
                conn.rollback();
                return;
            }

            itemDAO.updateStatus(conn, itemId, newStatus);
            historyDAO.recordStatusChange(conn, itemId, prevStatus, newStatus.name(), admin.getUserId(), cleanRemarks);
            notificationService.notifyUser(
                    conn,
                    item.getUserId(),
                    "Report Status Updated",
                    "Your report '" + item.getItemName() + "' (" + item.getItemCode() + ") status changed from "
                            + prevStatus + " to " + newStatus.name() + ". Remarks: " + cleanRemarks,
                    "SYSTEM",
                    itemId
            );

            conn.commit();
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            throw new AppException("Error updating item status.", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    static void validateManualItemStatus(Item.ItemStatus status) {
        if (status == Item.ItemStatus.CLAIM_APPROVED) {
            throw new ValidationException("Approve a pending ownership claim from the Ownership Claims page.");
        }
        if (status == Item.ItemStatus.RECOVERED) {
            throw new ValidationException("Mark an item recovered from the Item Recovery page after handover.");
        }
    }

    public void deleteRecoveredItem(User admin, int itemId) {
        requireAdmin(admin);

        String imagePath = null;
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Item item = itemDAO.findById(conn, itemId);
                if (item == null) {
                    throw new ValidationException("Item not found.");
                }
                if (item.getStatus() != Item.ItemStatus.RECOVERED) {
                    throw new ValidationException("Only recovered items can be deleted.");
                }
                if (!itemDAO.deleteRecoveredItem(conn, itemId)) {
                    throw new ValidationException("This item is no longer recovered and cannot be deleted.");
                }

                imagePath = item.getImagePath();
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                DBConnection.rollbackQuietly(conn);
                throw e;
            }
        } catch (SQLException e) {
            throw new AppException("Error deleting recovered item.", e);
        }

        try {
            FileUploadUtil.deleteItemImage(imagePath);
        } catch (IOException e) {
            throw new AppException("Recovered item was deleted, but its image could not be removed.", e);
        }
    }

    public void updateItemPrivacy(User admin, int itemId, String privateNotes, boolean hideImageFromPublic) {
        requireAdmin(admin);
        Item item = itemDAO.findById(itemId);
        if (item == null) {
            throw new ValidationException("Item not found.");
        }
        itemDAO.updatePrivacyAndNotes(itemId, ValidationUtil.trimToNull(privateNotes), hideImageFromPublic);
    }

    public List<ItemStatusHistory> getRecentActivity(int limit) {
        return historyDAO.findRecent(limit);
    }

    public List<ItemStatusHistory> getItemHistory(int itemId) {
        return historyDAO.findByItemId(itemId);
    }

    private void requireAdmin(User admin) {
        if (admin == null || !admin.isAdmin()) {
            throw new UnauthorizedException("Administrator access required.");
        }
    }
}
