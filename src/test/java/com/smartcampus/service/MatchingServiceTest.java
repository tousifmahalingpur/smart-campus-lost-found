package com.smartcampus.service;

import com.smartcampus.model.Item;
import com.smartcampus.model.MatchResult;
import org.junit.jupiter.api.Test;

import java.sql.Date;

import static org.junit.jupiter.api.Assertions.*;

class MatchingServiceTest {

    private final MatchingService matchingService = new MatchingService();

    private Item buildItem(int id, Item.ItemType type, Item.ItemStatus status,
                           String name, String category, String description,
                           String location, String dateStr) {
        Item item = new Item();
        item.setItemId(id);
        item.setItemType(type);
        item.setStatus(status);
        item.setItemName(name);
        item.setCategory(category);
        item.setDescription(description);
        item.setLocation(location);
        item.setItemDate(Date.valueOf(dateStr));
        return item;
    }

    @Test
    void shouldScoreHighForStrongMatchExample() {
        Item lost = buildItem(
                1, Item.ItemType.LOST, Item.ItemStatus.OPEN,
                "Black Wallet", "Wallets and Purses",
                "Black leather wallet with a small logo.",
                "Near Library", "2026-11-20"
        );
        Item found = buildItem(
                2, Item.ItemType.FOUND, Item.ItemStatus.OPEN,
                "Wallet", "Wallets and Purses",
                "Black leather wallet found near the library.",
                "Near Library", "2026-11-21"
        );

        MatchResult result = matchingService.evaluatePair(lost, found);
        assertNotNull(result);
        assertEquals(40, result.getCategoryScore());
        assertEquals(20, result.getLocationScore());
        assertEquals(9, result.getDateScore());
        assertTrue(result.getDescriptionScore() >= 20, "Description keyword score should be high");
        assertTrue(result.getTotalScore() >= 85, "Overall score should exceed threshold comfortably");
        assertTrue(result.getExplanation().contains("Category: 40/40"));
    }

    @Test
    void shouldReturnZeroForCategoryMismatchAndDifferentItems() {
        Item lost = buildItem(
                3, Item.ItemType.LOST, Item.ItemStatus.OPEN,
                "Silver Watch", "Watches",
                "Analog silver wristwatch with brown strap.",
                "Sports Ground", "2026-11-01"
        );
        Item found = buildItem(
                4, Item.ItemType.FOUND, Item.ItemStatus.OPEN,
                "Chemistry Notebook", "Books and Notebooks",
                "Spiral blue lab record notebook.",
                "MCA Block", "2026-11-25"
        );

        MatchResult result = matchingService.evaluatePair(lost, found);
        assertNotNull(result);
        assertEquals(0, result.getCategoryScore());
        assertEquals(0, result.getLocationScore());
        assertTrue(result.getTotalScore() < 60, "Unrelated items must stay below 60% threshold");
    }

    @Test
    void shouldAwardProportionateScoreForNearbyCampusLocations() {
        int score = matchingService.scoreLocation("Central Library", "Near Reading Room");
        assertTrue(score >= 12 && score < 20, "Nearby campus zone locations should get partial credit");
    }

    @Test
    void shouldNeverAwardNegativeDateScore() {
        int farScore = matchingService.scoreDateProximity(
                Date.valueOf("2026-01-01"),
                Date.valueOf("2026-12-01")
        );
        assertEquals(0, farScore);
        assertEquals(10, matchingService.scoreDateProximity(
                Date.valueOf("2026-11-10"), Date.valueOf("2026-11-10")
        ));
    }

    @Test
    void shouldRejectSameTypeComparisons() {
        Item lost1 = buildItem(1, Item.ItemType.LOST, Item.ItemStatus.OPEN,
                "Keys", "Keys", "Hostel key bunch", "Main Gate", "2026-11-10");
        Item lost2 = buildItem(2, Item.ItemType.LOST, Item.ItemStatus.OPEN,
                "Keys", "Keys", "Hostel key bunch", "Main Gate", "2026-11-10");

        assertNull(matchingService.evaluatePair(lost1, lost2), "LOST vs LOST must not be compared");

        Item found1 = buildItem(3, Item.ItemType.FOUND, Item.ItemStatus.OPEN,
                "Keys", "Keys", "Hostel key bunch", "Main Gate", "2026-11-10");
        Item found2 = buildItem(4, Item.ItemType.FOUND, Item.ItemStatus.OPEN,
                "Keys", "Keys", "Hostel key bunch", "Main Gate", "2026-11-10");

        assertNull(matchingService.evaluatePair(found1, found2), "FOUND vs FOUND must not be compared");
    }

    @Test
    void shouldExcludeClosedRejectedAndRecoveredItems() {
        Item lost = buildItem(1, Item.ItemType.LOST, Item.ItemStatus.OPEN,
                "Phone", "Mobile Phones", "Blue smartphone", "Canteen", "2026-11-10");

        for (Item.ItemStatus blockedStatus : new Item.ItemStatus[]{
                Item.ItemStatus.CLOSED, Item.ItemStatus.REJECTED,
                Item.ItemStatus.CLAIM_APPROVED, Item.ItemStatus.RECOVERED}) {
            Item found = buildItem(2, Item.ItemType.FOUND, blockedStatus,
                    "Phone", "Mobile Phones", "Blue smartphone", "Canteen", "2026-11-10");
            assertNull(matchingService.evaluatePair(lost, found),
                    "Items in status " + blockedStatus + " must be excluded from matching");
        }
    }
}
