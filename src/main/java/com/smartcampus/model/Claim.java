package com.smartcampus.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Represents an ownership claim submitted by a user for a FOUND item.
 */
public class Claim {

    public enum ClaimStatus {
        PENDING, APPROVED, REJECTED
    }

    private int claimId;
    private int itemId;
    private int claimantId;
    private String claimDetails;
    private Date lostDate;
    private String lostLocation;
    private String identifyingCharacteristics;
    private String ownershipEvidence;
    private ClaimStatus claimStatus;
    private String adminRemarks;
    private Integer reviewedBy;
    private Timestamp reviewedAt;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Joined fields for display
    private String itemCode;
    private String itemName;
    private String itemCategory;
    private String itemLocation;
    private Date itemFoundDate;
    private Item.ItemStatus itemStatus;
    private String itemDescription;
    private String itemPrivateNotes;
    private String claimantName;
    private String claimantEmail;
    private String claimantPhone;
    private String reviewerName;

    public Claim() {
        this.claimStatus = ClaimStatus.PENDING;
    }

    public int getClaimId() {
        return claimId;
    }

    public void setClaimId(int claimId) {
        this.claimId = claimId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getClaimantId() {
        return claimantId;
    }

    public void setClaimantId(int claimantId) {
        this.claimantId = claimantId;
    }

    public String getClaimDetails() {
        return claimDetails;
    }

    public void setClaimDetails(String claimDetails) {
        this.claimDetails = claimDetails;
    }

    public Date getLostDate() {
        return lostDate;
    }

    public void setLostDate(Date lostDate) {
        this.lostDate = lostDate;
    }

    public String getLostLocation() {
        return lostLocation;
    }

    public void setLostLocation(String lostLocation) {
        this.lostLocation = lostLocation;
    }

    public String getIdentifyingCharacteristics() {
        return identifyingCharacteristics;
    }

    public void setIdentifyingCharacteristics(String identifyingCharacteristics) {
        this.identifyingCharacteristics = identifyingCharacteristics;
    }

    public String getOwnershipEvidence() {
        return ownershipEvidence;
    }

    public void setOwnershipEvidence(String ownershipEvidence) {
        this.ownershipEvidence = ownershipEvidence;
    }

    public ClaimStatus getClaimStatus() {
        return claimStatus;
    }

    public void setClaimStatus(ClaimStatus claimStatus) {
        this.claimStatus = claimStatus;
    }

    public String getAdminRemarks() {
        return adminRemarks;
    }

    public void setAdminRemarks(String adminRemarks) {
        this.adminRemarks = adminRemarks;
    }

    public Integer getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(Integer reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public Timestamp getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Timestamp reviewedAt) {
        this.reviewedAt = reviewedAt;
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

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemCategory() {
        return itemCategory;
    }

    public void setItemCategory(String itemCategory) {
        this.itemCategory = itemCategory;
    }

    public String getItemLocation() {
        return itemLocation;
    }

    public void setItemLocation(String itemLocation) {
        this.itemLocation = itemLocation;
    }

    public Date getItemFoundDate() {
        return itemFoundDate;
    }

    public void setItemFoundDate(Date itemFoundDate) {
        this.itemFoundDate = itemFoundDate;
    }

    public Item.ItemStatus getItemStatus() {
        return itemStatus;
    }

    public void setItemStatus(Item.ItemStatus itemStatus) {
        this.itemStatus = itemStatus;
    }

    public String getItemDescription() {
        return itemDescription;
    }

    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
    }

    public String getItemPrivateNotes() {
        return itemPrivateNotes;
    }

    public void setItemPrivateNotes(String itemPrivateNotes) {
        this.itemPrivateNotes = itemPrivateNotes;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public void setClaimantName(String claimantName) {
        this.claimantName = claimantName;
    }

    public String getClaimantEmail() {
        return claimantEmail;
    }

    public void setClaimantEmail(String claimantEmail) {
        this.claimantEmail = claimantEmail;
    }

    public String getClaimantPhone() {
        return claimantPhone;
    }

    public void setClaimantPhone(String claimantPhone) {
        this.claimantPhone = claimantPhone;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }
}
