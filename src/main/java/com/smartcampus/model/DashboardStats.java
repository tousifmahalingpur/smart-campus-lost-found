package com.smartcampus.model;

/**
 * Aggregated statistics displayed on User and Administrator dashboards.
 */
public class DashboardStats {

    private int totalUsers;
    private int activeUsers;
    private int totalLostReports;
    private int totalFoundReports;
    private int openReports;
    private int pendingClaims;
    private int approvedClaims;
    private int rejectedClaims;
    private int claimApprovedItems;
    private int recoveredItems;
    private int unreadNotifications;

    public int getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(int totalUsers) {
        this.totalUsers = totalUsers;
    }

    public int getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(int activeUsers) {
        this.activeUsers = activeUsers;
    }

    public int getTotalLostReports() {
        return totalLostReports;
    }

    public void setTotalLostReports(int totalLostReports) {
        this.totalLostReports = totalLostReports;
    }

    public int getTotalFoundReports() {
        return totalFoundReports;
    }

    public void setTotalFoundReports(int totalFoundReports) {
        this.totalFoundReports = totalFoundReports;
    }

    public int getOpenReports() {
        return openReports;
    }

    public void setOpenReports(int openReports) {
        this.openReports = openReports;
    }

    public int getPendingClaims() {
        return pendingClaims;
    }

    public void setPendingClaims(int pendingClaims) {
        this.pendingClaims = pendingClaims;
    }

    public int getApprovedClaims() {
        return approvedClaims;
    }

    public void setApprovedClaims(int approvedClaims) {
        this.approvedClaims = approvedClaims;
    }

    public int getRejectedClaims() {
        return rejectedClaims;
    }

    public void setRejectedClaims(int rejectedClaims) {
        this.rejectedClaims = rejectedClaims;
    }

    public int getClaimApprovedItems() {
        return claimApprovedItems;
    }

    public void setClaimApprovedItems(int claimApprovedItems) {
        this.claimApprovedItems = claimApprovedItems;
    }

    public int getRecoveredItems() {
        return recoveredItems;
    }

    public void setRecoveredItems(int recoveredItems) {
        this.recoveredItems = recoveredItems;
    }

    public int getUnreadNotifications() {
        return unreadNotifications;
    }

    public void setUnreadNotifications(int unreadNotifications) {
        this.unreadNotifications = unreadNotifications;
    }
}
