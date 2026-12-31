# Smart Campus – Intelligent Lost & Found Management System

**Student:** Touseef Isak Mahalingapur  
**College:** Bangalore Institute of Technology  
**Department:** Master of Computer Applications (MCA)  
**Project Guide:** Ms. Seema Nagaraj  

---

## 1. Project Overview

Smart Campus is a centralized, secure Java web application built with **Java 17, Jakarta Servlets, JSP/JSTL, JDBC, MySQL 8.0, and Bootstrap 5**, packaged as a Maven WAR for **Apache Tomcat 10.1**.

### Key Features
- **Secure Authentication & RBAC:** BCrypt password hashing, HTTP session management, CSRF protection, and an Admin/User sign-in choice verified against each account's stored role. Public registration creates only `USER` accounts; a maximum of two `ADMIN` accounts can be provisioned through the local setup tool.
- **Lost & Found Reporting:** Validated item reporting with unique reference codes (`SC-L-*` / `SC-F-*`), optional magic-byte-verified image uploads, and privacy controls (`private_notes` and `hide_image_from_public`) for found items.
- **Search & Filtering:** Parameterized JDBC search by keyword, category, type (`LOST`/`FOUND`), campus location, date range, and status.
- **Intelligent Rule-Based Matching (100 Points):**
  - Category Match: **40 pts**
  - Description Keyword Similarity: **30 pts**
  - Location Similarity (exact & nearby campus zones): **20 pts**
  - Date Proximity: **10 pts**
- **Ownership Claims & Verified Handover:** Claim submission with private evidence, duplicate-claim prevention, administrator verification (`CLAIM_APPROVED`), and post-handover completion (`RECOVERED`) with an `item_status_history` audit log. Administrators can permanently delete recovered reports and their related records after handover.
- **In-App Notifications:** Automated notifications for reports, potential matches, claim decisions, and recoveries with read/unread tracking.

---

## 2. Project Structure

```text
LOST-FOUND/
├── database/
│   └── smart_campus_db.sql          # MySQL schema, foreign keys, indexes
├── docs/
│   ├── ARCHITECTURE.md              # Layered MVC & security documentation
│   ├── DATABASE_DESIGN.md           # ER diagram & table documentation
│   └── TEST_CASES.md                # Unit & manual verification matrix
├── src/
│   ├── main/
│   │   ├── java/com/smartcampus/
│   │   │   ├── controller/          # Jakarta Servlets (public, user, admin)
│   │   │   ├── dao/                 # JDBC Data Access Objects
│   │   │   ├── exception/           # Custom application/validation exceptions
│   │   │   ├── filter/              # EncodingFilter, AuthFilter, AppStartupListener
│   │   │   ├── model/               # Domain POJOs
│   │   │   ├── service/             # Business logic & MatchingService
│   │   │   └── util/                # DBConnection, PasswordUtil, ValidationUtil, FileUploadUtil, AdminSetupTool
│   │   ├── resources/
│   │   │   └── db.properties.example
│   │   └── webapp/
│   │       ├── assets/              # Custom CSS & JavaScript
│   │       ├── WEB-INF/
│   │       │   ├── views/           # auth/, user/, admin/, common/ JSPs & fragments
│   │       │   └── web.xml
│   │       ├── index.jsp
│   │       └── error.jsp
│   └── test/java/com/smartcampus/   # JUnit 5 unit tests
├── pom.xml
└── README.md
```

---

## 3. Prerequisites & Windows Setup Instructions

### Step 1: Install JDK 17
1. Download **Eclipse Temurin JDK 17 (LTS)** for Windows x64 from [adoptium.net](https://adoptium.net/).
2. Run the installer and enable **Set `JAVA_HOME` variable** and **Add to PATH**.
3. Verify in PowerShell:
   ```powershell
   java -version
   ```

### Step 2: Install Apache Maven
1. Download the Binary zip archive of **Apache Maven 3.9.x** from [maven.apache.org](https://maven.apache.org/download.cgi).
2. Extract to `C:\tools\apache-maven-3.9.9` and add `C:\tools\apache-maven-3.9.9\bin` to your Windows **Path** environment variable.
3. Verify in PowerShell:
   ```powershell
   mvn -version
   ```

### Step 3: Install Apache Tomcat 10.1
> **Important:** XAMPP bundles Tomcat 8.5 (`javax.servlet`). This project uses Jakarta Servlet 6.0 and requires **Apache Tomcat 10.1.x**.
1. Download **Apache Tomcat 10.1.x** (64-bit Windows zip) from [tomcat.apache.org](https://tomcat.apache.org/download-10.cgi).
2. Extract to `C:\apache-tomcat-10.1`.

### Step 4: Install Visual Studio Code Extensions
Open VS Code and install:
- **Extension Pack for Java** (`vscjava.vscode-java-pack`)
- **Community Server Connectors** (`redhat.vscode-community-server-connectors`) — optional, to start/deploy Tomcat 10.1 inside VS Code.

### Step 5: Configure MySQL 8.0 Database
MySQL Server 8.0 is used as the database.
1. Ensure the MySQL 8.0 Windows service (`MySQL80`) is running.
2. Run the database initialization script from PowerShell:
   ```powershell
   mysql -u root -p < database\smart_campus_db.sql
   ```
   *(Or open `database/smart_campus_db.sql` in MySQL Workbench and execute the entire script.)*

### Step 6: Configure Database Credentials
Never hardcode real passwords in committed files. Choose **one** of these options:

**Option A — `db.properties` file (easiest for local VS Code development):**
1. Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` (this file is gitignored).
2. Edit `src/main/resources/db.properties` and set your local MySQL username and password:
   ```properties
   db.url=jdbc:mysql://localhost:3306/smart_campus_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata&characterEncoding=UTF-8
   db.username=root
   db.password=YOUR_LOCAL_MYSQL_PASSWORD
   matching.threshold=60
   ```

**Option B — Environment Variables:**
Set `SMART_CAMPUS_DB_URL`, `SMART_CAMPUS_DB_USER`, and `SMART_CAMPUS_DB_PASSWORD` in your terminal or Windows Environment Variables.

### Step 7: Create Secure Administrator Accounts
No administrator password is hardcoded in the SQL script or Java code. A maximum of two administrator accounts can exist. After setting up MySQL and `db.properties`, run the interactive setup tool from the project root to create the first account; run it again later to use the reserved second slot:
```powershell
mvn compile exec:java "-Dexec.mainClass=com.smartcampus.util.AdminSetupTool"
```
Follow the prompts to enter the administrator's name, email, phone, and a strong password. The sign-in page's **Administrator** choice is only for existing `ADMIN` accounts and does not create or grant admin access.

*(Alternatively, set `SMART_CAMPUS_ADMIN_EMAIL` and `SMART_CAMPUS_ADMIN_PASSWORD` environment variables before starting Tomcat; `AppStartupListener` can provision the first admin account if none exists.)*

---

## 4. Building, Testing, and Running in VS Code

Run all Maven commands in the **VS Code Integrated Terminal** (`Ctrl + ~`) at the project root (`LOST-FOUND`):

1. **Run automated JUnit tests:**
   ```powershell
   mvn test
   ```
2. **Build the WAR file:**
   ```powershell
   mvn clean package
   ```
   This produces `target/smart-campus.war`.
3. **Deploy to Apache Tomcat 10.1:**
   Copy `target\smart-campus.war` to `C:\apache-tomcat-10.1\webapps\smart-campus.war`:
   ```powershell
   Copy-Item target\smart-campus.war C:\apache-tomcat-10.1\webapps\smart-campus.war -Force
   ```
4. **Start Tomcat 10.1:**
   ```powershell
   $env:CATALINA_HOME="C:\apache-tomcat-10.1"
   C:\apache-tomcat-10.1\bin\startup.bat
   ```
5. **Open in Google Chrome:**
   Navigate to:
   ```text
   http://localhost:8080/smart-campus/
   ```
6. **Stop Tomcat when finished:**
   ```powershell
   C:\apache-tomcat-10.1\bin\shutdown.bat
   ```

---

## 5. Free Persistent Database for Render

Render's free web-service filesystem is ephemeral. The Render Blueprint therefore
keeps the web service free but requires an external database; it will fail to
start rather than silently create a fresh embedded database if the DB URL is
missing.

One free MySQL-compatible option is [TiDB Cloud Starter](https://docs.pingcap.com/tidbcloud/select-cluster-tier/#starter).
Its documented free quota includes 5 GiB of row-based storage and 50 million
Request Units per month for each of the first five MySQL-compatible instances,
with no credit card required. The provider may restrict new connections if an
instance exceeds its free quota. Review the [current plan details](https://docs.pingcap.com/tidbcloud/select-cluster-tier/#mysql-compatible-starter)
before creating an instance.

Setup:
1. Create a **MySQL-compatible TiDB Cloud Starter** instance and enable its
   public endpoint. Configure its firewall to allow the Render service to
   connect; Render free services do not provide a fixed outbound IP.
2. In the TiDB console, create the `smart_campus_db` database and run
   `database/smart_campus_db.sql` against it. Use the instance's **Connect**
   dialog to obtain its host, port, username, and password. Use the JDBC URL
   format `jdbc:mysql://<host>:<port>/smart_campus_db?sslMode=VERIFY_IDENTITY&serverTimezone=Asia/Kolkata&characterEncoding=UTF-8`.
3. In Render, set `SMART_CAMPUS_DB_URL`, `SMART_CAMPUS_DB_USER`, and
   `SMART_CAMPUS_DB_PASSWORD` to those values, then deploy. Keep the password
   in Render's environment settings, not in this repository.

The previous embedded database was stored in Render's replaceable container;
it is not copied automatically to TiDB. If the old database is still available,
export and import it before switching. Uploaded images are still stored on the
Render filesystem and may not survive a redeploy; this free setup makes the
database records persistent, not image files.

## 6. Troubleshooting Common Errors

| Issue | Cause | Solution |
| :--- | :--- | :--- |
| `404` or `ClassNotFoundException: jakarta.servlet...` | Deployed to Tomcat 8.5/9 instead of Tomcat 10.1 | Deploy to **Apache Tomcat 10.1** (XAMPP's bundled Tomcat 8.5 uses legacy `javax.servlet`). |
| `Database password is not configured` | Missing `db.properties` or env vars | Copy `db.properties.example` to `db.properties` and set `db.password`, then rebuild WAR with `mvn clean package`. |
| `Communications link failure` | MySQL Server is stopped or wrong port | Start MySQL 8.0 service (`MySQL80`) and verify port `3306`. |
| Port `8080` already in use | Another server or Tomcat instance is running | Stop the conflicting service or edit `Connector port` in `C:\apache-tomcat-10.1\conf\server.xml`. |
| Images not showing after restart | Default upload dir changed or permissions | Set `upload.dir` in `db.properties` to a fixed folder such as `C:/smart-campus-uploads`. |
