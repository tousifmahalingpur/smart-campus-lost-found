# System Architecture — Smart Campus

## 1. Layered MVC Architecture

```mermaid
flowchart TD
    Browser["Browser (HTML5 / CSS3 / Bootstrap 5 / JS)"] --> Filters["Servlet Filters (EncodingFilter, AuthFilter)"]
    Filters --> Controllers["Presentation / Controller Layer (Jakarta Servlets + JSP/JSTL)"]
    Controllers --> Services["Business Logic Layer (AuthService, ItemService, MatchingService, ClaimService, AdminService, NotificationService)"]
    Services --> DAOs["Data Access Layer (JDBC DAOs with PreparedStatement & Transactions)"]
    DAOs --> Pool["HikariCP Connection Pool (DBConnection)"]
    Pool --> MySQL[("MySQL 8.0 - smart_campus_db")]
```

## 2. Security Architecture

- **Password Storage:** BCrypt (`org.mindrot:jbcrypt`, work factor 12).
- **Authentication & Role Authorization:** HTTP session stores `loggedInUser`. `AuthFilter` blocks unauthenticated access to `/user/*` and non-`ADMIN` access to `/admin/*`, while re-checking `account_status` from MySQL on every request.
- **Session Fixation Protection:** Login invalidates any pre-existing session and issues a fresh session ID.
- **CSRF Protection:** Synchronizer token (`_csrf`) validated on state-changing `POST` requests.
- **SQL Injection Prevention:** 100% parameterized `PreparedStatement` queries across all DAOs.
- **XSS Prevention:** All dynamic values in JSPs are escaped with `<c:out value="..."/>`.
- **Upload Security:** `FileUploadUtil` enforces a 5 MB limit, whitelisted extensions (`.jpg`, `.jpeg`, `.png`, `.webp`), magic-byte header verification, and randomized UUID filenames served via `ImageServlet`.
- **Privacy Controls:** Found items support `private_notes` and `hide_image_from_public` so identifying details remain restricted to the reporter and administrators until ownership is verified.

## 3. Claim & Recovery State Machine

```mermaid
stateDiagram-v2
    [*] --> OPEN: Item Reported
    OPEN --> CLAIM_APPROVED: Admin Approves Claim
    CLAIM_APPROVED --> RECOVERED: Physical Handover Verified
    OPEN --> REJECTED: Admin Rejects Invalid Report
    OPEN --> CLOSED: Admin Closes Report
```
