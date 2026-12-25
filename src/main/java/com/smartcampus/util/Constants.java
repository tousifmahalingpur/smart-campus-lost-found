package com.smartcampus.util;

import java.util.List;

/**
 * Application-wide constants for item categories, campus locations, and matching defaults.
 */
public final class Constants {

    private Constants() {
    }

    public static final String SESSION_USER = "loggedInUser";
    public static final String SESSION_CSRF_TOKEN = "csrfToken";
    public static final String FLASH_SUCCESS = "flashSuccess";
    public static final String FLASH_ERROR = "flashError";

    public static final int DEFAULT_MATCH_THRESHOLD = 60;
    public static final long MAX_UPLOAD_SIZE_BYTES = 5L * 1024L * 1024L; // 5 MB

    public static final List<String> ITEM_CATEGORIES = List.of(
            "Identity Cards",
            "Books and Notebooks",
            "Wallets and Purses",
            "Mobile Phones",
            "Laptops and Electronics",
            "Keys",
            "Bags",
            "Watches",
            "Accessories",
            "Other"
    );

    public static final List<String> SUGGESTED_LOCATIONS = List.of(
            "Central Library",
            "Main Auditorium",
            "MCA Block / Computer Lab",
            "Academic Block A",
            "Academic Block B",
            "Administrative Block",
            "Campus Cafeteria / Canteen",
            "Student Activity Center",
            "Parking Area",
            "Sports Ground / Quadrangle",
            "Main Gate / Security Desk",
            "Seminar Hall"
    );
}
