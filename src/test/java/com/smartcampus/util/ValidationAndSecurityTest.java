package com.smartcampus.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationAndSecurityTest {

    @Test
    void shouldHashAndVerifyPasswordWithBCrypt() {
        String raw = "Campus@2026";
        String hash = PasswordUtil.hashPassword(raw);

        assertNotNull(hash);
        assertNotEquals(raw, hash);
        assertTrue(hash.startsWith("$2"));
        assertTrue(PasswordUtil.verifyPassword(raw, hash));
        assertFalse(PasswordUtil.verifyPassword("WrongPass1", hash));
    }

    @Test
    void shouldValidateEmailsPhonesAndStrongPasswords() {
        assertTrue(ValidationUtil.isValidEmail("touseef.mca@bit-bangalore.edu.in"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));

        assertTrue(ValidationUtil.isValidPhone("+91 98765-43210"));
        assertFalse(ValidationUtil.isValidPhone("12345"));

        assertTrue(ValidationUtil.isStrongPassword("Secure123"));
        assertFalse(ValidationUtil.isStrongPassword("weakpass"));
        assertFalse(ValidationUtil.isStrongPassword("nouppercase1"));
        assertFalse(ValidationUtil.isStrongPassword("NOLOWERCASE1"));
    }

    @Test
    void shouldEscapeHtmlForXssPrevention() {
        String payload = "<script>alert('xss')</script>";
        String escaped = ValidationUtil.escapeHtml(payload);
        assertFalse(escaped.contains("<script>"));
        assertTrue(escaped.contains("&lt;script&gt;"));
    }
}
