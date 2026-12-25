package com.smartcampus.service;

import com.smartcampus.dao.ItemDAO;
import com.smartcampus.dao.ItemStatusHistoryDAO;
import com.smartcampus.dao.MatchLogDAO;
import com.smartcampus.exception.AppException;
import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.Item;
import com.smartcampus.model.MatchResult;
import com.smartcampus.model.User;
import com.smartcampus.util.Constants;
import com.smartcampus.util.DBConnection;
import com.smartcampus.util.FileUploadUtil;
import com.smartcampus.util.ValidationUtil;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Business logic for reporting LOST/FOUND items, browsing, searching,
 * and triggering intelligent match notifications.
 */
public class ItemService {

    private final ItemDAO itemDAO = new ItemDAO();
    private final ItemStatusHistoryDAO historyDAO = new ItemStatusHistoryDAO();
    private final NotificationService notificationService = new NotificationService();
    private final MatchingService matchingService = new MatchingService();
    private final MatchLogDAO matchLogDAO = new MatchLogDAO();

    public Item reportItem(User reporter, Item.ItemType itemType, String itemName, String category,
                           String description, String privateNotes, String location, String dateStr,
                           String additionalInfo, boolean hideImageFromPublic, Part imagePart) {

        String cleanName = ValidationUtil.trimToNull(itemName);
        String cleanCategory = ValidationUtil.trimToNull(category);
        String cleanDesc = ValidationUtil.trimToNull(description);
        String cleanPrivateNotes = ValidationUtil.trimToNull(privateNotes);
        String cleanLocation = ValidationUtil.trimToNull(location);
        String cleanAdditional = ValidationUtil.trimToNull(additionalInfo);
        Date itemDate = ValidationUtil.parseSqlDate(dateStr);

        if (cleanName == null || cleanName.length() < 2 || cleanName.length() > 150) {
            throw new ValidationException("Item name must be between 2 and 150 characters.");
        }
        if (cleanCategory == null || !Constants.ITEM_CATEGORIES.contains(cleanCategory)) {
            throw new ValidationException("Please select a valid item category.");
        }
        if (cleanDesc == null || cleanDesc.length() < 10) {
            throw new ValidationException("Please provide a clear description (at least 10 characters).");
        }
        if (cleanLocation == null || cleanLocation.length() < 2 || cleanLocation.length() > 150) {
            throw new ValidationException("Please specify the campus location.");
        }
        if (itemDate == null) {
            throw new ValidationException("Please enter a valid date.");
        }
        if (itemDate.toLocalDate().isAfter(LocalDate.now().plusDays(1))) {
            throw new ValidationException("Item date cannot be in the future.");
        }

        String savedImagePath;
        try {
            savedImagePath = FileUploadUtil.saveItemImage(imagePart);
        } catch (IOException e) {
            throw new AppException("Failed to save uploaded image.", e);
        }

        Item item = new Item();
        item.setItemCode(generateUniqueItemCode(itemType));
        item.setUserId(reporter.getUserId());
        item.setItemName(cleanName);
        item.setCategory(cleanCategory);
        item.setDescription(cleanDesc);
        item.setPrivateNotes(cleanPrivateNotes);
        item.setLocation(cleanLocation);
        item.setItemDate(itemDate);
        item.setItemType(itemType);
        item.setStatus(Item.ItemStatus.OPEN);
        item.setImagePath(savedImagePath);
        item.setHideImageFromPublic(itemType == Item.ItemType.FOUND && hideImageFromPublic);
        item.setAdditionalInfo(cleanAdditional);

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int itemId = itemDAO.createItem(conn, item);
            item.setItemId(itemId);

            historyDAO.recordStatusChange(
                    conn,
                    itemId,
                    null,
                    Item.ItemStatus.OPEN.name(),
                    reporter.getUserId(),
                    itemType == Item.ItemType.LOST ? "Lost item reported" : "Found item reported"
            );

            String notifType = itemType == Item.ItemType.LOST ? "LOST_REPORTED" : "FOUND_REPORTED";
            String notifTitle = itemType == Item.ItemType.LOST ? "Lost Item Report Submitted" : "Found Item Report Submitted";
            String notifMsg = "Your " + itemType.name() + " report for '" + cleanName + "' (" + item.getItemCode()
                    + ") has been recorded and is now searchable.";
            notificationService.notifyUser(conn, reporter.getUserId(), notifTitle, notifMsg, notifType, itemId);

            notificationService.notifyAllAdmins(
                    conn,
                    "New " + itemType.name() + " Report",
                    reporter.getName() + " reported " + itemType.name().toLowerCase() + " item: " + cleanName
                            + " (" + item.getItemCode() + ").",
                    notifType,
                    itemId
            );

            conn.commit();
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            throw new AppException("Failed to save item report to the database.", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }

        // Run rule-based matching after commit and notify users for new high-score matches
        notifyNewPotentialMatches(item);
        return item;
    }

    private void notifyNewPotentialMatches(Item newItem) {
        List<MatchResult> matches = matchingService.findMatchesForNewItem(newItem);
        for (MatchResult match : matches) {
            Item lost = match.getLostItem();
            Item found = match.getFoundItem();
            if (!matchLogDAO.isAlreadyNotified(lost.getItemId(), found.getItemId())) {
                matchLogDAO.upsertMatchLog(
                        lost.getItemId(),
                        found.getItemId(),
                        match.getTotalScore(),
                        match.getExplanation(),
                        true
                );

                notificationService.notifyUser(
                        lost.getUserId(),
                        "Potential Match Found (" + match.getTotalScore() + "%)",
                        "A found item '" + found.getItemName() + "' (" + found.getItemCode()
                                + ") matches your lost report '" + lost.getItemName()
                                + "' with a " + match.getTotalScore() + "% score.",
                        "POTENTIAL_MATCH",
                        found.getItemId()
                );
            }
        }
    }

    public Item getItemById(int itemId) {
        return itemDAO.findById(itemId);
    }

    public List<Item> getUserReports(int userId, Item.ItemType typeFilter) {
        return itemDAO.findByUserId(userId, typeFilter);
    }

    public List<Item> searchItems(String keyword, String category, String itemType,
                                  String location, Date fromDate, Date toDate,
                                  String status, boolean isAdmin) {
        return itemDAO.searchItems(keyword, category, itemType, location, fromDate, toDate, status, !isAdmin);
    }

    public int countUserItems(int userId, Item.ItemType type) {
        return itemDAO.countByUserAndType(userId, type);
    }

    private String generateUniqueItemCode(Item.ItemType type) {
        String prefix = type == Item.ItemType.LOST ? "SC-L-" : "SC-F-";
        String year = String.valueOf(LocalDate.now().getYear());
        String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return prefix + year + "-" + suffix;
    }
}
