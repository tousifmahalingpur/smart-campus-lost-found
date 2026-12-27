package com.smartcampus.service;

import com.smartcampus.dao.UserDAO;
import com.smartcampus.exception.ValidationException;
import com.smartcampus.model.User;
import com.smartcampus.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest {

    private static final String PASSWORD = "SecurePass123";

    @Test
    void loginRoleMustMatchUserAccountRole() {
        User user = createAccount(User.Role.USER);
        AuthService authService = serviceFor(user);

        assertThrows(ValidationException.class,
                () -> authService.authenticate(user.getEmail(), PASSWORD, "ADMIN"));
        assertEquals(user, authService.authenticate(user.getEmail(), PASSWORD, "USER"));
    }

    @Test
    void administratorMustSelectAdministratorAccountType() {
        User admin = createAccount(User.Role.ADMIN);
        AuthService authService = serviceFor(admin);

        assertThrows(ValidationException.class,
                () -> authService.authenticate(admin.getEmail(), PASSWORD, "USER"));
        assertEquals(admin, authService.authenticate(admin.getEmail(), PASSWORD, "ADMIN"));
    }

    private AuthService serviceFor(User account) {
        UserDAO userDAO = new UserDAO() {
            @Override
            public User findByEmail(String email) {
                return account;
            }
        };
        return new AuthService(userDAO);
    }

    private User createAccount(User.Role role) {
        User user = new User();
        user.setEmail("account@example.edu");
        user.setPasswordHash(PasswordUtil.hashPassword(PASSWORD));
        user.setRole(role);
        user.setAccountStatus(User.AccountStatus.ACTIVE);
        return user;
    }
}
