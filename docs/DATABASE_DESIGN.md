# Database Design & ER Documentation — Smart Campus

**Database Name:** `smart_campus_db` (MySQL 8.0, `utf8mb4_unicode_ci`, InnoDB)

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ ITEMS : "reports"
    USERS ||--o{ CLAIMS : "submits (claimant_id)"
    USERS ||--o{ CLAIMS : "reviews (reviewed_by)"
    USERS ||--o{ NOTIFICATIONS : "receives"
    USERS ||--o{ ITEM_STATUS_HISTORY : "changes"
    ITEMS ||--o{ CLAIMS : "claimed in"
    ITEMS ||--o{ NOTIFICATIONS : "referenced by"
    ITEMS ||--o{ ITEM_STATUS_HISTORY : "tracks"
    ITEMS ||--o{ MATCH_LOGS : "lost_item_id"
    ITEMS ||--o{ MATCH_LOGS : "found_item_id"

    USERS {
        int user_id PK
        varchar name
        varchar email UK
        varchar phone
        varchar department
        varchar password_hash
        enum role "USER | ADMIN"
        enum account_status "ACTIVE | SUSPENDED | INACTIVE"
        timestamp created_at
        timestamp updated_at
    }

    ITEMS {
        int item_id PK
        varchar item_code UK
        int user_id FK
        varchar item_name
        varchar category
        text description
        text private_notes
        varchar location
        date item_date
        enum item_type "LOST | FOUND"
        enum status "OPEN | CLAIM_APPROVED | RECOVERED | REJECTED | CLOSED"
        varchar image_path
        tinyint hide_image_from_public
        text additional_info
        timestamp created_at
        timestamp updated_at
    }

    CLAIMS {
        int claim_id PK
        int item_id FK
        int claimant_id FK
        text claim_details
        date lost_date
        varchar lost_location
        text identifying_characteristics
        text ownership_evidence
        enum claim_status "PENDING | APPROVED | REJECTED"
        text admin_remarks
        int reviewed_by FK
        timestamp reviewed_at
        timestamp created_at
        timestamp updated_at
    }

    NOTIFICATIONS {
        int notification_id PK
        int user_id FK
        varchar title
        text message
        varchar notification_type
        int related_item_id FK
        tinyint read_status
        timestamp created_at
    }

    ITEM_STATUS_HISTORY {
        int history_id PK
        int item_id FK
        varchar previous_status
        varchar new_status
        int changed_by FK
        text remarks
        timestamp changed_at
    }

    MATCH_LOGS {
        int match_id PK
        int lost_item_id FK
        int found_item_id FK
        int match_score
        text match_explanation
        tinyint notified
        tinyint dismissed
        timestamp created_at
        timestamp updated_at
    }
```

## 2. Table Details & Referential Integrity

| Table | Primary Key | Foreign Keys & Cascade Rules | Purpose |
| :--- | :--- | :--- | :--- |
| `users` | `user_id` | — | Stores student/staff (`USER`) and `ADMIN` accounts with BCrypt password hashes. |
| `items` | `item_id` | `user_id` → `users(user_id)` (`ON DELETE RESTRICT`) | Stores `LOST` and `FOUND` item reports, searchable attributes, and private verification notes. |
| `claims` | `claim_id` | `item_id` → `items(item_id)` (`ON DELETE CASCADE`), `claimant_id` → `users(user_id)` (`ON DELETE RESTRICT`), `reviewed_by` → `users(user_id)` (`ON DELETE SET NULL`) | Tracks ownership claims, private evidence, and admin approval/rejection decisions. |
| `notifications` | `notification_id` | `user_id` → `users(user_id)` (`ON DELETE CASCADE`), `related_item_id` → `items(item_id)` (`ON DELETE SET NULL`) | Delivers in-app notifications with unread/read state. |
| `item_status_history` | `history_id` | `item_id` → `items(item_id)` (`ON DELETE CASCADE`), `changed_by` → `users(user_id)` (`ON DELETE RESTRICT`) | Audit trail of item status transitions (`OPEN` → `CLAIM_APPROVED` → `RECOVERED`, etc.); history is removed if an administrator permanently deletes a recovered item. |
| `match_logs` | `match_id` | `lost_item_id` → `items(item_id)` (`ON DELETE CASCADE`), `found_item_id` → `items(item_id)` (`ON DELETE CASCADE`) | Prevents duplicate match notifications and stores user dismissal preferences. |

## 3. Initial Administrator Setup

No default password is stored in source code or SQL scripts. After running `database/smart_campus_db.sql`, initialize the administrator account using either:

1. **Environment Variables (Auto-bootstrap on Tomcat startup if no ADMIN exists):**
   - `SMART_CAMPUS_ADMIN_NAME` (optional, defaults to `Campus Administrator`)
   - `SMART_CAMPUS_ADMIN_EMAIL`
   - `SMART_CAMPUS_ADMIN_PHONE` (optional, defaults to `9999999999`)
   - `SMART_CAMPUS_ADMIN_PASSWORD` (minimum 8 characters, mixed case + digit)
2. **CLI Setup Tool (`AdminSetupTool`):**
   Run `mvn exec:java -Dexec.mainClass="com.smartcampus.util.AdminSetupTool"` to create or reset an administrator account interactively.
