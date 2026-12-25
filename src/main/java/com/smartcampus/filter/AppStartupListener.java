package com.smartcampus.filter;

import com.smartcampus.dao.UserDAO;
import com.smartcampus.model.User;
import com.smartcampus.util.DBConnection;
import com.smartcampus.util.PasswordUtil;
import com.smartcampus.util.ValidationUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Lifecycle listener that optionally provisions an initial ADMIN account from environment
 * variables (never hardcoded passwords) if no admin exists, and shuts down HikariCP cleanly.
 */
@WebListener
public class AppStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String adminEmail = System.getenv("SMART_CAMPUS_ADMIN_EMAIL");
        String adminPassword = System.getenv("SMART_CAMPUS_ADMIN_PASSWORD");
        String adminName = System.getenv("SMART_CAMPUS_ADMIN_NAME");
        String adminPhone = System.getenv("SMART_CAMPUS_ADMIN_PHONE");

        if (!ValidationUtil.isBlank(adminEmail) && !ValidationUtil.isBlank(adminPassword)) {
            try {
                UserDAO userDAO = new UserDAO();
                if (!userDAO.hasAnyAdmin() && ValidationUtil.isValidEmail(adminEmail)
                        && ValidationUtil.isStrongPassword(adminPassword)) {
                    User admin = new User();
                    admin.setName(ValidationUtil.isBlank(adminName) ? "Campus Administrator" : adminName.trim());
                    admin.setEmail(adminEmail.trim().toLowerCase());
                    admin.setPhone(ValidationUtil.isValidPhone(adminPhone)
                            ? ValidationUtil.normalizePhone(adminPhone) : "9999999999");
                    admin.setDepartment("Administration");
                    admin.setPasswordHash(PasswordUtil.hashPassword(adminPassword));
                    admin.setRole(User.Role.ADMIN);
                    admin.setAccountStatus(User.AccountStatus.ACTIVE);
                    userDAO.createUser(admin);
                }
            } catch (Exception ignored) {
                // Admin can still be created via AdminSetupTool once DB is ready
            }
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DBConnection.shutdown();
    }
}
