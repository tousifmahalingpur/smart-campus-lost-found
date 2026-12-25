package com.smartcampus.service;

import com.smartcampus.dao.ItemDAO;
import com.smartcampus.dao.MatchLogDAO;
import com.smartcampus.model.Item;
import com.smartcampus.model.MatchResult;
import com.smartcampus.util.AppConfig;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Rule-based Intelligent Matching Engine comparing eligible LOST and FOUND items.
 *
 * Scoring breakdown (100 points total):
 *  - Category matching:             40 points
 *  - Description keyword similarity: 30 points
 *  - Location similarity:           20 points
 *  - Date proximity:                10 points
 */
public class MatchingService {

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "the", "and", "or", "but", "in", "on", "at", "to", "for", "of",
            "with", "by", "from", "near", "is", "was", "were", "are", "be", "been",
            "it", "its", "my", "this", "that", "these", "those", "has", "have", "had",
            "lost", "found", "item", "belonging", "campus", "college", "please", "help",
            "inside", "outside", "around", "beside", "opposite", "some", "very"
    );

    private static final List<Set<String>> LOCATION_ZONES = List.of(
            Set.of("library", "reading room", "central library", "book bank"),
            Set.of("canteen", "cafeteria", "food court", "mess", "snack"),
            Set.of("mca", "computer lab", "cs lab", "it lab", "lab"),
            Set.of("auditorium", "seminar hall", "conference hall"),
            Set.of("main gate", "gate", "security desk", "security", "entrance"),
            Set.of("sports", "ground", "quadrangle", "court", "playground"),
            Set.of("parking", "parking lot", "parking area", "basement"),
            Set.of("admin", "administrative block", "office", "reception")
    );

    private final ItemDAO itemDAO;
    private final MatchLogDAO matchLogDAO;

    public MatchingService() {
        this.itemDAO = new ItemDAO();
        this.matchLogDAO = new MatchLogDAO();
    }

    /**
     * Evaluates a single LOST item against a single FOUND item using the 100-point rubric.
     * Returns null if either item is invalid, of the same type, or not in OPEN status.
     */
    public MatchResult evaluatePair(Item first, Item second) {
        if (first == null || second == null) {
            return null;
        }
        if (first.getItemType() == second.getItemType()) {
            return null;
        }
        if (!first.isEligibleForMatching() || !second.isEligibleForMatching()) {
            return null;
        }

        Item lostItem = first.getItemType() == Item.ItemType.LOST ? first : second;
        Item foundItem = first.getItemType() == Item.ItemType.FOUND ? first : second;

        int categoryScore = scoreCategory(lostItem.getCategory(), foundItem.getCategory());
        DescriptionScore descScoreResult = scoreDescription(lostItem, foundItem);
        int locationScore = scoreLocation(lostItem.getLocation(), foundItem.getLocation());
        int dateScore = scoreDateProximity(lostItem.getItemDate(), foundItem.getItemDate());

        int total = Math.max(0, Math.min(100,
                categoryScore + descScoreResult.score + locationScore + dateScore));

        StringBuilder explanation = new StringBuilder();
        explanation.append("Category: ").append(categoryScore).append("/40");
        explanation.append(" | Keywords: ").append(descScoreResult.score).append("/30");
        if (!descScoreResult.sharedKeywords.isEmpty()) {
            explanation.append(" (matched: ")
                    .append(descScoreResult.sharedKeywords.stream().limit(5).collect(Collectors.joining(", ")))
                    .append(")");
        }
        explanation.append(" | Location: ").append(locationScore).append("/20");
        explanation.append(" | Date: ").append(dateScore).append("/10");

        MatchResult result = new MatchResult();
        result.setLostItem(lostItem);
        result.setFoundItem(foundItem);
        result.setCategoryScore(categoryScore);
        result.setDescriptionScore(descScoreResult.score);
        result.setLocationScore(locationScore);
        result.setDateScore(dateScore);
        result.setTotalScore(total);
        result.setExplanation(explanation.toString());
        return result;
    }

    /**
     * Finds potential matches for all OPEN LOST reports belonging to a specific user.
     */
    public List<MatchResult> findPotentialMatchesForUser(int userId) {
        int threshold = AppConfig.getMatchingThreshold();
        List<Item> userLostItems = itemDAO.findByUserId(userId, Item.ItemType.LOST)
                .stream()
                .filter(Item::isEligibleForMatching)
                .toList();

        if (userLostItems.isEmpty()) {
            return List.of();
        }

        List<Item> openFoundItems = itemDAO.findOpenItemsByType(Item.ItemType.FOUND);
        Set<String> dismissedPairs = matchLogDAO.findDismissedPairsForUser(userId);
        List<MatchResult> matches = new ArrayList<>();

        for (Item lost : userLostItems) {
            for (Item found : openFoundItems) {
                if (lost.getItemId() == found.getItemId()) {
                    continue;
                }
                String key = lost.getItemId() + ":" + found.getItemId();
                if (dismissedPairs.contains(key)) {
                    continue;
                }
                MatchResult result = evaluatePair(lost, found);
                if (result != null && result.getTotalScore() >= threshold) {
                    matches.add(result);
                }
            }
        }

        matches.sort(Comparator.comparingInt(MatchResult::getTotalScore).reversed());
        return matches;
    }

    /**
     * Finds potential matches for a newly submitted item and returns only pairs above threshold.
     */
    public List<MatchResult> findMatchesForNewItem(Item newItem) {
        if (newItem == null || !newItem.isEligibleForMatching()) {
            return List.of();
        }
        int threshold = AppConfig.getMatchingThreshold();
        Item.ItemType oppositeType = newItem.getItemType() == Item.ItemType.LOST
                ? Item.ItemType.FOUND : Item.ItemType.LOST;

        List<Item> candidates = itemDAO.findOpenItemsByType(oppositeType);
        List<MatchResult> matches = new ArrayList<>();
        for (Item candidate : candidates) {
            if (candidate.getItemId() == newItem.getItemId()) {
                continue;
            }
            MatchResult result = evaluatePair(newItem, candidate);
            if (result != null && result.getTotalScore() >= threshold) {
                matches.add(result);
            }
        }
        matches.sort(Comparator.comparingInt(MatchResult::getTotalScore).reversed());
        return matches;
    }

    public void dismissMatch(int lostItemId, int foundItemId) {
        matchLogDAO.dismissMatch(lostItemId, foundItemId);
    }

    // ---- Rule-based scoring helpers (package/public visible for unit tests) ----

    public int scoreCategory(String catA, String catB) {
        if (catA == null || catB == null) {
            return 0;
        }
        return catA.trim().equalsIgnoreCase(catB.trim()) ? 40 : 0;
    }

    public int scoreDescriptionKeywords(Item lost, Item found) {
        return scoreDescription(lost, found).score;
    }

    private DescriptionScore scoreDescription(Item lost, Item found) {
        Set<String> tokensA = extractKeywords(
                joinNonNull(lost.getItemName(), lost.getDescription(), lost.getAdditionalInfo()));
        Set<String> tokensB = extractKeywords(
                joinNonNull(found.getItemName(), found.getDescription(), found.getAdditionalInfo()));

        if (tokensA.isEmpty() || tokensB.isEmpty()) {
            return new DescriptionScore(0, List.of());
        }

        Set<String> shared = new HashSet<>(tokensA);
        shared.retainAll(tokensB);

        if (shared.isEmpty()) {
            return new DescriptionScore(0, List.of());
        }

        double diceSimilarity = (2.0 * shared.size()) / (tokensA.size() + tokensB.size());
        int score = (int) Math.min(30, Math.round(30.0 * diceSimilarity));
        List<String> sortedShared = shared.stream().sorted().toList();
        return new DescriptionScore(score, sortedShared);
    }

    public int scoreLocation(String locA, String locB) {
        if (locA == null || locB == null || locA.isBlank() || locB.isBlank()) {
            return 0;
        }
        String normA = normalizeLocationText(locA);
        String normB = normalizeLocationText(locB);

        if (normA.isEmpty() || normB.isEmpty()) {
            return 0;
        }
        if (normA.equals(normB)) {
            return 20;
        }

        // Check if both belong to the same campus zone
        for (Set<String> zone : LOCATION_ZONES) {
            boolean inA = zone.stream().anyMatch(normA::contains);
            boolean inB = zone.stream().anyMatch(normB::contains);
            if (inA && inB) {
                return 15;
            }
        }

        // Fallback to token overlap (capped at 18 for non-identical locations)
        Set<String> tokensA = extractLocationTokens(normA);
        Set<String> tokensB = extractLocationTokens(normB);
        if (tokensA.isEmpty() || tokensB.isEmpty()) {
            return 0;
        }
        Set<String> intersection = new HashSet<>(tokensA);
        intersection.retainAll(tokensB);
        if (intersection.isEmpty()) {
            return 0;
        }
        double dice = (2.0 * intersection.size()) / (tokensA.size() + tokensB.size());
        return (int) Math.min(18, Math.round(20.0 * dice));
    }

    public int scoreDateProximity(java.sql.Date lostDate, java.sql.Date foundDate) {
        if (lostDate == null || foundDate == null) {
            return 0;
        }
        LocalDate lost = lostDate.toLocalDate();
        LocalDate found = foundDate.toLocalDate();
        long daysApart = Math.abs(ChronoUnit.DAYS.between(lost, found));

        if (daysApart == 0) {
            return 10;
        } else if (daysApart == 1) {
            return 9;
        } else if (daysApart == 2) {
            return 8;
        } else if (daysApart <= 3) {
            return 7;
        } else if (daysApart <= 5) {
            return 5;
        } else if (daysApart <= 7) {
            return 4;
        } else if (daysApart <= 14) {
            return 2;
        } else if (daysApart <= 30) {
            return 1;
        }
        return 0;
    }

    Set<String> extractKeywords(String text) {
        Set<String> keywords = new HashSet<>();
        if (text == null || text.isBlank()) {
            return keywords;
        }
        String cleaned = text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9\\s]", " ");
        for (String token : cleaned.split("\\s+")) {
            if (token.length() >= 2 && !STOP_WORDS.contains(token)) {
                keywords.add(token);
            }
        }
        return keywords;
    }

    private Set<String> extractLocationTokens(String normalizedLocation) {
        Set<String> tokens = new HashSet<>();
        for (String token : normalizedLocation.split("\\s+")) {
            if (!token.isEmpty() && !STOP_WORDS.contains(token)) {
                tokens.add(token);
            }
        }
        return tokens;
    }

    private String normalizeLocationText(String location) {
        String cleaned = location.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\b(near|at|in|on|opposite|beside|behind|outside|inside|the|area)\\b", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return cleaned;
    }

    private String joinNonNull(String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part != null && !part.isBlank()) {
                sb.append(part).append(' ');
            }
        }
        return sb.toString();
    }

    private record DescriptionScore(int score, List<String> sharedKeywords) {
    }
}
