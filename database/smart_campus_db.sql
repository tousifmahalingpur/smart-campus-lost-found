-- ============================================================================
-- Smart Campus - Intelligent Lost & Found Management System
-- MySQL 8.0 Database Initialization Script
-- Author: Touseef Isak Mahalingapur (MCA, Bangalore Institute of Technology)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS smart_campus_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_campus_db;

-- ----------------------------------------------------------------------------
-- Table 1: users
-- Stores students, staff (role = 'USER'), and administrators (role = 'ADMIN').
-- Passwords are stored exclusively as BCrypt hashes.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    department VARCHAR(100) NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    account_status ENUM('ACTIVE', 'SUSPENDED', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_email UNIQUE (email),
    INDEX idx_users_role (role),
    INDEX idx_users_status (account_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 2: items
-- Stores both LOST and FOUND campus item reports.
-- private_notes stores sensitive identifying details visible only to admins
-- and the original reporter, preventing fraudulent ownership claims.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    item_code VARCHAR(32) NOT NULL,
    user_id INT NOT NULL,
    item_name VARCHAR(150) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description TEXT NOT NULL,
    private_notes TEXT NULL,
    location VARCHAR(150) NOT NULL,
    item_date DATE NOT NULL,
    item_type ENUM('LOST', 'FOUND') NOT NULL,
    status ENUM('OPEN', 'CLAIM_APPROVED', 'RECOVERED', 'REJECTED', 'CLOSED') NOT NULL DEFAULT 'OPEN',
    image_path VARCHAR(255) NULL,
    hide_image_from_public TINYINT(1) NOT NULL DEFAULT 0,
    additional_info TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_items_code UNIQUE (item_code),
    CONSTRAINT fk_items_user FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_items_name (item_name),
    INDEX idx_items_category (category),
    INDEX idx_items_type (item_type),
    INDEX idx_items_status (status),
    INDEX idx_items_date (item_date),
    INDEX idx_items_location (location),
    INDEX idx_items_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 3: claims
-- Stores ownership claims submitted by users for FOUND items.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS claims (
    claim_id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    claimant_id INT NOT NULL,
    claim_details TEXT NOT NULL,
    lost_date DATE NULL,
    lost_location VARCHAR(150) NULL,
    identifying_characteristics TEXT NOT NULL,
    ownership_evidence TEXT NULL,
    claim_status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    admin_remarks TEXT NULL,
    reviewed_by INT NULL,
    reviewed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_claims_item FOREIGN KEY (item_id) REFERENCES items(item_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_claims_claimant FOREIGN KEY (claimant_id) REFERENCES users(user_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_claims_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(user_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_claims_item (item_id),
    INDEX idx_claims_claimant (claimant_id),
    INDEX idx_claims_status (claim_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 4: notifications
-- Stores in-application notifications for users and administrators.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(120) NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    related_item_id INT NULL,
    read_status TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_notifications_item FOREIGN KEY (related_item_id) REFERENCES items(item_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_notifications_user_read (user_id, read_status),
    INDEX idx_notifications_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 5: item_status_history
-- Audit trail for every item status transition and administrative action.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS item_status_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    previous_status VARCHAR(40) NULL,
    new_status VARCHAR(40) NOT NULL,
    changed_by INT NOT NULL,
    remarks TEXT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_item FOREIGN KEY (item_id) REFERENCES items(item_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_history_user FOREIGN KEY (changed_by) REFERENCES users(user_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_history_item (item_id),
    INDEX idx_history_changed_at (changed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 6: match_logs
-- Tracks evaluated LOST-FOUND pairs so potential matches are not notified
-- repeatedly and users can dismiss non-matching suggestions.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS match_logs (
    match_id INT AUTO_INCREMENT PRIMARY KEY,
    lost_item_id INT NOT NULL,
    found_item_id INT NOT NULL,
    match_score INT NOT NULL,
    match_explanation TEXT NOT NULL,
    notified TINYINT(1) NOT NULL DEFAULT 0,
    dismissed TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_match_pair UNIQUE (lost_item_id, found_item_id),
    CONSTRAINT fk_match_lost FOREIGN KEY (lost_item_id) REFERENCES items(item_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_match_found FOREIGN KEY (found_item_id) REFERENCES items(item_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_match_score (match_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Security Note on Initial Administrator Account:
-- No default administrator password is hardcoded in this SQL file.
-- After creating the database, create the initial administrator account using:
--   1. The included Java setup utility (AdminSetupTool), OR
--   2. Environment variables SMART_CAMPUS_ADMIN_EMAIL / SMART_CAMPUS_ADMIN_PASSWORD
--      (see README.md and docs/DATABASE_DESIGN.md for exact instructions).
-- ----------------------------------------------------------------------------
