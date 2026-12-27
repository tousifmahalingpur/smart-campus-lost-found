package com.smartcampus.util;

import com.smartcampus.dao.UserDAO;
import com.smartcampus.model.User;

import java.io.Console;
import java.util.Scanner;

/**
 * Command-line setup utility for creating up to two secure Administrator accounts
 * without storing any hardcoded admin password in source code or SQL scripts.
 *
 * Usage:
 *   mvn exec:java -Dexec.mainClass="com.smartcampus.util.AdminSetupTool"
 */
public class AdminSetupTool {

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println(" Smart Campus - Secure Administrator Account Setup");
        System.out.println("============================================================");

        try (Scanner scanner = new Scanner(System.in)) {
            UserDAO userDAO = new UserDAO();
            int adminCount = userDAO.countAdmins();
            if (adminCount >= 2) {
                System.err.println("Error: The maximum of two administrator accounts has been reached.");
                return;
            }
            System.out.println("Creating administrator account " + (adminCount + 1) + " of 2.");

            System.out.print("Administrator Full Name [Campus Administrator]: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                name = "Campus Administrator";
            }

            System.out.print("Administrator Email: ");
            String email = scanner.nextLine().trim().toLowerCase();
            if (!ValidationUtil.isValidEmail(email)) {
                System.err.println("Error: Please enter a valid email address.");
                System.exit(1);
            }

            System.out.print("Administrator Phone (10-15 digits): ");
            String phone = ValidationUtil.normalizePhone(scanner.nextLine());
            if (!ValidationUtil.isValidPhone(phone)) {
                System.err.println("Error: Phone number must contain 10 to 15 digits.");
                System.exit(1);
            }

            String password;
            Console console = System.console();
            if (console != null) {
                char[] pwdChars = console.readPassword("Administrator Password (min 8 chars, upper+lower+digit): ");
                char[] confirmChars = console.readPassword("Confirm Password: ");
                password = new String(pwdChars);
                String confirm = new String(confirmChars);
                if (!password.equals(confirm)) {
                    System.err.println("Error: Passwords do not match.");
                    System.exit(1);
                }
            } else {
                System.out.print("Administrator Password (min 8 chars, upper+lower+digit): ");
                password = scanner.nextLine();
            }

            if (!ValidationUtil.isStrongPassword(password)) {
                System.err.println("Error: Password must be at least 8 characters and include uppercase, lowercase, and a digit.");
                System.exit(1);
            }

            User existing = userDAO.findByEmail(email);
            if (existing != null) {
                System.err.println("Error: An account with email '" + email + "' already exists.");
                System.exit(1);
            }

            User admin = new User();
            admin.setName(name);
            admin.setEmail(email);
            admin.setPhone(phone);
            admin.setDepartment("Administration");
            admin.setPasswordHash(PasswordUtil.hashPassword(password));
            admin.setRole(User.Role.ADMIN);
            admin.setAccountStatus(User.AccountStatus.ACTIVE);

            int userId = userDAO.createUser(admin);
            System.out.println("Success! Administrator account created with User ID: " + userId);
        } catch (Exception e) {
            System.err.println("Setup failed: " + e.getMessage());
            System.exit(1);
        } finally {
            DBConnection.shutdown();
        }
    }
}
