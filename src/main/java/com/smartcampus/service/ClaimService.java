package com.smartcampus.service;

import com.smartcampus.dao.ClaimDAO;
import com.smartcampus.dao.ItemDAO;
import com.smartcampus.dao.ItemStatusHistoryDAO;
import com.smartcampus.exception.AppException;
import com.smartcampus.exception.UnauthorizedException;
import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.Claim;
import com.smartcampus.model.Item;
import com.smartcampus.model.User;
import com.smartcampus.util.DBConnection;
import com.smartcampus.util.ValidationUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/**
 * Business logic for ownership claim submission, verification, approval/rejection,
 * and post-handover recovery completion using JDBC transactions.
 */
public class ClaimService {

    private final ClaimDAO claimDAO = new ClaimDAO();
    private final ItemDAO itemDAO = new ItemDAO();
    private final ItemStatusHistoryDAO historyDAO = new ItemStatusHistoryDAO();
    private final NotificationService notificationService = new NotificationService();

    public Claim submitClaim(User claimant, int itemId, String claimDetails, String lostDateStr,
                             String lostLocation, String identifyingCharacteristics, String ownershipEvidence) {
        Item item = itemDAO.findById(itemId);
        if (item == null) {
            throw new ValidationException("Selected item was not found.");
        }
        if (item.getItemType() != Item.ItemType.FOUND) {
            throw new ValidationException("Ownership claims can only be submitted for FOUND items.");
        }
        if (item.getStatus() != Item.ItemStatus.OPEN) {
            throw new ValidationException("This item is no longer open for new ownership claims.");
        }
        if (item.getUserId() == claimant.getUserId()) {
            throw new ValidationException("You cannot submit an ownership claim on an item you reported as found.");
        }
        if (claimDAO.hasActiveClaim(itemId, claimant.getUserId())) {
            throw new ValidationException("You already have an active claim pending or approved for this item.");
        }

        String cleanDetails = ValidationUtil.trimToNull(claimDetails);
        String cleanIdent = ValidationUtil.trimToNull(identifyingCharacteristics);
        String cleanLoc = ValidationUtil.trimToNull(lostLocation);
        String cleanEvidence = ValidationUtil.trimToNull(ownershipEvidence);
        Date lostDate = ValidationUtil.parseSqlDate(lostDateStr);

        if (cleanDetails == null || cleanDetails.length() < 10) {
            throw new ValidationException("Please describe your ownership claim (at least 10 characters).");
        }
        if (cleanIdent == null || cleanIdent.length() < 5) {
            throw new ValidationException("Please provide identifying characteristics to help verify ownership.");
        }

        Claim claim = new Claim();
        claim.setItemId(itemId);
        claim.setClaimantId(claimant.getUserId());
        claim.setClaimDetails(cleanDetails);
        claim.setLostDate(lostDate);
        claim.setLostLocation(cleanLoc);
        claim.setIdentifyingCharacteristics(cleanIdent);
        claim.setOwnershipEvidence(cleanEvidence);
        claim.setClaimStatus(Claim.ClaimStatus.PENDING);

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int claimId = claimDAO.createClaim(conn, claim);
            claim.setClaimId(claimId);

            notificationService.notifyUser(
                    conn,
                    claimant.getUserId(),
                    "Ownership Claim Submitted",
                    "Your claim for '" + item.getItemName() + "' (" + item.getItemCode()
                            + ") is pending administrator verification.",
                    "CLAIM_SUBMITTED",
                    itemId
            );

            notificationService.notifyAllAdmins(
                    conn,
                    "New Ownership Claim Pending Review",
                    claimant.getName() + " submitted an ownership claim for '" + item.getItemName()
                            + "' (" + item.getItemCode() + ").",
                    "CLAIM_SUBMITTED",
                    itemId
            );

            conn.commit();
            return claim;
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            throw new AppException("Failed to submit ownership claim.", e);
        } finally {
            closeQuietly(conn);
        }
    }

    public void approveClaim(User admin, int claimId, String adminRemarks) {
        if (admin == null || !admin.isAdmin()) {
            throw new UnauthorizedException("Only administrators can approve claims.");
        }

        String remarks = ValidationUtil.trimToNull(adminRemarks);
        if (remarks == null) {
            remarks = "Ownership evidence verified by administrator. Ready for physical handover.";
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            Claim claim = claimDAO.findById(conn, claimId);
            if (claim == null) {
                throw new ValidationException("Claim not found.");
            }
            if (claim.getClaimStatus() != Claim.ClaimStatus.PENDING) {
                throw new ValidationException("Only PENDING claims can be approved.");
            }

            Item item = itemDAO.findById(conn, claim.getItemId());
            if (item == null || item.getStatus() != Item.ItemStatus.OPEN) {
                throw new ValidationException("Associated item is not in OPEN status.");
            }

            claimDAO.updateReviewDecision(conn, claimId, Claim.ClaimStatus.APPROVED, admin.getUserId(), remarks);
            itemDAO.updateStatus(conn, item.getItemId(), Item.ItemStatus.CLAIM_APPROVED);
            historyDAO.recordStatusChange(
                    conn,
                    item.getItemId(),
                    item.getStatus().name(),
                    Item.ItemStatus.CLAIM_APPROVED.name(),
                    admin.getUserId(),
                    "Claim #" + claimId + " approved for " + claim.getClaimantName() + ". " + remarks
            );

            // Auto-reject competing pending claims on the same found item
            List<Claim> otherPending = claimDAO.findOtherPendingClaimsForItem(conn, item.getItemId(), claimId);
            for (Claim other : otherPending) {
                claimDAO.updateReviewDecision(
                        conn,
                        other.getClaimId(),
                        Claim.ClaimStatus.REJECTED,
                        admin.getUserId(),
                        "Another ownership claim was verified and approved for this item."
                );
                notificationService.notifyUser(
                        conn,
                        other.getClaimantId(),
                        "Ownership Claim Update",
                        "Your claim for '" + item.getItemName() + "' (" + item.getItemCode()
                                + ") was not approved because another claim was verified.",
                        "CLAIM_REJECTED",
                        item.getItemId()
                );
            }

            notificationService.notifyUser(
                    conn,
                    claim.getClaimantId(),
                    "Ownership Claim Approved",
                    "Your claim for '" + item.getItemName() + "' (" + item.getItemCode()
                            + ") has been approved! Please visit the Campus Admin Desk with your college ID to collect it.",
                    "CLAIM_APPROVED",
                    item.getItemId()
            );

            conn.commit();
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            throw new AppException("Error approving claim.", e);
        } finally {
            closeQuietly(conn);
        }
    }

    public void rejectClaim(User admin, int claimId, String adminRemarks) {
        if (admin == null || !admin.isAdmin()) {
            throw new UnauthorizedException("Only administrators can reject claims.");
        }

        String remarks = ValidationUtil.trimToNull(adminRemarks);
        if (remarks == null) {
            throw new ValidationException("Please provide a reason or remarks when rejecting a claim.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            Claim claim = claimDAO.findById(conn, claimId);
            if (claim == null) {
                throw new ValidationException("Claim not found.");
            }
            if (claim.getClaimStatus() != Claim.ClaimStatus.PENDING) {
                throw new ValidationException("Only PENDING claims can be rejected.");
            }

            claimDAO.updateReviewDecision(conn, claimId, Claim.ClaimStatus.REJECTED, admin.getUserId(), remarks);
            notificationService.notifyUser(
                    conn,
                    claim.getClaimantId(),
                    "Ownership Claim Rejected",
                    "Your claim for '" + claim.getItemName() + "' (" + claim.getItemCode()
                            + ") was rejected. Remarks: " + remarks,
                    "CLAIM_REJECTED",
                    claim.getItemId()
            );

            conn.commit();
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            throw new AppException("Error rejecting claim.", e);
        } finally {
            closeQuietly(conn);
        }
    }

    public void markItemRecovered(User admin, int itemId, String remarks) {
        if (admin == null || !admin.isAdmin()) {
            throw new UnauthorizedException("Only administrators can mark items as recovered.");
        }

        String cleanRemarks = ValidationUtil.trimToNull(remarks);
        if (cleanRemarks == null) {
            cleanRemarks = "Physical handover verified and completed at Campus Admin Desk.";
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            Item item = itemDAO.findById(conn, itemId);
            if (item == null) {
                throw new ValidationException("Item not found.");
            }
            if (item.getStatus() == Item.ItemStatus.RECOVERED) {
                throw new ValidationException("This item is already marked as RECOVERED.");
            }
            if (item.getStatus() == Item.ItemStatus.REJECTED || item.getStatus() == Item.ItemStatus.CLOSED) {
                throw new ValidationException("Rejected or closed items cannot be marked as recovered directly.");
            }

            String previousStatus = item.getStatus().name();
            itemDAO.updateStatus(conn, itemId, Item.ItemStatus.RECOVERED);
            historyDAO.recordStatusChange(
                    conn,
                    itemId,
                    previousStatus,
                    Item.ItemStatus.RECOVERED.name(),
                    admin.getUserId(),
                    cleanRemarks
            );

            notificationService.notifyUser(
                    conn,
                    item.getUserId(),
                    "Item Marked as Recovered",
                    "Item '" + item.getItemName() + "' (" + item.getItemCode()
                            + ") has been marked as RECOVERED.",
                    "ITEM_RECOVERED",
                    itemId
            );

            Claim approvedClaim = claimDAO.findApprovedClaimByItem(conn, itemId);
            if (approvedClaim != null && approvedClaim.getClaimantId() != item.getUserId()) {
                notificationService.notifyUser(
                        conn,
                        approvedClaim.getClaimantId(),
                        "Item Recovery Completed",
                        "Handover completed for '" + item.getItemName() + "' (" + item.getItemCode()
                                + "). Status is now RECOVERED.",
                        "ITEM_RECOVERED",
                        itemId
                );
            }

            conn.commit();
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            throw new AppException("Error updating item recovery status.", e);
        } finally {
            closeQuietly(conn);
        }
    }

    public Claim getClaimById(int claimId) {
        return claimDAO.findById(claimId);
    }

    public List<Claim> getUserClaims(int claimantId) {
        return claimDAO.findByClaimant(claimantId);
    }

    public List<Claim> getAllClaims(String statusFilter) {
        return claimDAO.findAll(statusFilter);
    }

    public int countUserClaims(int claimantId) {
        return claimDAO.countByClaimant(claimantId);
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
