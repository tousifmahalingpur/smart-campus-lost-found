package com.smartcampus.service;

import com.smartcampus.dao.UserDAO;
import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.User;
import com.smartcampus.util.PasswordUtil;
import com.smartcampus.util.ValidationUtil;

/**
 * Handles user registration, authentication, profile updates, and password changes.
 */
public class AuthService {

    private final UserDAO userDAO;
    private final NotificationService notificationService = new NotificationService();

    public AuthService() {
        this(new UserDAO());
    }

    AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Registers a new student or staff account. Always assigns Role.USER.
     */
    public User registerUser(String name, String email, String phone, String department,
                             String password, String confirmPassword) {
        String cleanName = ValidationUtil.trimToNull(name);
        String cleanEmail = ValidationUtil.trimToNull(email);
        String cleanPhone = ValidationUtil.normalizePhone(phone);
        String cleanDept = ValidationUtil.trimToNull(department);

        if (cleanName == null || cleanName.length() < 2 || cleanName.length() > 100) {
            throw new ValidationException("Full name must be between 2 and 100 characters.");
        }
        if (!ValidationUtil.isValidEmail(cleanEmail)) {
            throw new ValidationException("Please provide a valid email address.");
        }
        if (!ValidationUtil.isValidPhone(cleanPhone)) {
            throw new ValidationException("Please provide a valid 10 to 15 digit phone number.");
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            throw new ValidationException(
                    "Password must be at least 8 characters and include uppercase, lowercase, and a number.");
        }
        if (!password.equals(confirmPassword)) {
            throw new ValidationException("Password and Confirm Password do not match.");
        }

        if (userDAO.findByEmail(cleanEmail) != null) {
            throw new ValidationException("An account with this email address is already registered.");
        }

        User user = new User();
        user.setName(cleanName);
        user.setEmail(cleanEmail.toLowerCase());
        user.setPhone(cleanPhone);
        user.setDepartment(cleanDept);
        user.setPasswordHash(PasswordUtil.hashPassword(password));
        // Public registration can never create an ADMIN account
        user.setRole(User.Role.USER);
        user.setAccountStatus(User.AccountStatus.ACTIVE);

        int id = userDAO.createUser(user);
        user.setUserId(id);

        notificationService.notifyUser(
                id,
                "Welcome to Smart Campus",
                "Your Smart Campus Lost & Found account is ready. You can report lost or found items anytime.",
                "SYSTEM",
                null
        );

        return user;
    }

    /**
     * Authenticates an existing user or administrator using BCrypt password verification.
     */
    public User authenticate(String email, String password, String accountType) {
        String cleanEmail = ValidationUtil.trimToNull(email);
        String cleanAccountType = ValidationUtil.trimToNull(accountType);
        if (cleanEmail == null || password == null || password.isEmpty() || cleanAccountType == null) {
            throw new ValidationException("Account type, email, and password are required.");
        }
        if (!"USER".equalsIgnoreCase(cleanAccountType) && !"ADMIN".equalsIgnoreCase(cleanAccountType)) {
            throw new ValidationException("Please select a valid account type.");
        }

        User user = userDAO.findByEmail(cleanEmail);
        User.Role expectedRole = "ADMIN".equalsIgnoreCase(cleanAccountType) ? User.Role.ADMIN : User.Role.USER;
        if (user == null || user.getRole() != expectedRole
                || !PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new ValidationException("Invalid email address or password.");
        }

        if (user.getAccountStatus() != User.AccountStatus.ACTIVE) {
            throw new ValidationException(
                    "Your account is currently " + user.getAccountStatus().name().toLowerCase()
                            + ". Please contact the campus administrator.");
        }
        return user;
    }

    public User refreshUser(int userId) {
        return userDAO.findById(userId);
    }

    public User updateProfile(int userId, String name, String phone, String department) {
        String cleanName = ValidationUtil.trimToNull(name);
        String cleanPhone = ValidationUtil.normalizePhone(phone);
        String cleanDept = ValidationUtil.trimToNull(department);

        if (cleanName == null || cleanName.length() < 2 || cleanName.length() > 100) {
            throw new ValidationException("Full name must be between 2 and 100 characters.");
        }
        if (!ValidationUtil.isValidPhone(cleanPhone)) {
            throw new ValidationException("Please provide a valid 10 to 15 digit phone number.");
        }

        userDAO.updateProfile(userId, cleanName, cleanPhone, cleanDept);
        return userDAO.findById(userId);
    }

    public void changePassword(int userId, String currentPassword, String newPassword, String confirmPassword) {
        if (ValidationUtil.isBlank(currentPassword)) {
            throw new ValidationException("Current password is required.");
        }
        if (!ValidationUtil.isStrongPassword(newPassword)) {
            throw new ValidationException(
                    "New password must be at least 8 characters with uppercase, lowercase, and a number.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new ValidationException("New password and confirmation do not match.");
        }

        User user = userDAO.findById(userId);
        if (user == null || !PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
            throw new ValidationException("Current password is incorrect.");
        }

        userDAO.updatePassword(userId, PasswordUtil.hashPassword(newPassword));
    }
}
