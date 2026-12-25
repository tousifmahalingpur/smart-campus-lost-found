package com.smartcampus.model;

/**
 * Holds the score breakdown and explanation of a rule-based match between a LOST item and a FOUND item.
 */
public class MatchResult {

    private Item lostItem;
    private Item foundItem;
    private int totalScore;
    private int categoryScore;
    private int descriptionScore;
    private int locationScore;
    private int dateScore;
    private String explanation;
    private boolean dismissed;

    public Item getLostItem() {
        return lostItem;
    }

    public void setLostItem(Item lostItem) {
        this.lostItem = lostItem;
    }

    public Item getFoundItem() {
        return foundItem;
    }

    public void setFoundItem(Item foundItem) {
        this.foundItem = foundItem;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public int getCategoryScore() {
        return categoryScore;
    }

    public void setCategoryScore(int categoryScore) {
        this.categoryScore = categoryScore;
    }

    public int getDescriptionScore() {
        return descriptionScore;
    }

    public void setDescriptionScore(int descriptionScore) {
        this.descriptionScore = descriptionScore;
    }

    public int getLocationScore() {
        return locationScore;
    }

    public void setLocationScore(int locationScore) {
        this.locationScore = locationScore;
    }

    public int getDateScore() {
        return dateScore;
    }

    public void setDateScore(int dateScore) {
        this.dateScore = dateScore;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public boolean isDismissed() {
        return dismissed;
    }

    public void setDismissed(boolean dismissed) {
        this.dismissed = dismissed;
    }
}
