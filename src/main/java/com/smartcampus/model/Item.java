package com.smartcampus.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Represents a LOST or FOUND item report submitted on Smart Campus.
 */
public class Item {

    public enum ItemType {
        LOST, FOUND
    }

    public enum ItemStatus {
        OPEN, CLAIM_APPROVED, RECOVERED, REJECTED, CLOSED
    }

    private int itemId;
    private String itemCode;
    private int userId;
    private String itemName;
    private String category;
    private String description;
    private String privateNotes;
    private String location;
    private Date itemDate;
    private ItemType itemType;
    private ItemStatus status;
    private String imagePath;
    private boolean hideImageFromPublic;
    private String additionalInfo;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Joined fields for display
    private String reporterName;
    private String reporterEmail;
    private String reporterPhone;
    private int pendingClaimsCount;

    public Item() {
        this.status = ItemStatus.OPEN;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPrivateNotes() {
        return privateNotes;
    }

    public void setPrivateNotes(String privateNotes) {
        this.privateNotes = privateNotes;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Date getItemDate() {
        return itemDate;
    }

    public void setItemDate(Date itemDate) {
        this.itemDate = itemDate;
    }

    public ItemType getItemType() {
        return itemType;
    }

    public void setItemType(ItemType itemType) {
        this.itemType = itemType;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isHideImageFromPublic() {
        return hideImageFromPublic;
    }

    public void setHideImageFromPublic(boolean hideImageFromPublic) {
        this.hideImageFromPublic = hideImageFromPublic;
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getReporterEmail() {
        return reporterEmail;
    }

    public void setReporterEmail(String reporterEmail) {
        this.reporterEmail = reporterEmail;
    }

    public String getReporterPhone() {
        return reporterPhone;
    }

    public void setReporterPhone(String reporterPhone) {
        this.reporterPhone = reporterPhone;
    }

    public int getPendingClaimsCount() {
        return pendingClaimsCount;
    }

    public void setPendingClaimsCount(int pendingClaimsCount) {
        this.pendingClaimsCount = pendingClaimsCount;
    }

    public boolean isEligibleForMatching() {
        return this.status == ItemStatus.OPEN;
    }
}
