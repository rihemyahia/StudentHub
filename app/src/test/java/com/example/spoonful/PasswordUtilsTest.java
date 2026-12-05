package com.example.spoonful;

import org.junit.Test;

import static org.junit.Assert.*;

public class PasswordUtilsTest {

    @Test
    public void testHashPassword_ReturnsValidPbkdf2Format() {
        String password = "SecureStudentPass123!";
        String hash = PasswordUtils.hashPassword(password);

        assertNotNull(hash);
        assertTrue(hash.startsWith("pbkdf2$"));
        String[] parts = hash.split("\\$");
        assertEquals(4, parts.length);
    }

    @Test
    public void testVerifyPassword_CorrectPassword_ReturnsTrue() {
        String password = "MySecretPassword2025";
        String hash = PasswordUtils.hashPassword(password);

        boolean isCorrect = PasswordUtils.verifyPassword(password, hash);
        assertTrue(isCorrect);
    }

    @Test
    public void testVerifyPassword_IncorrectPassword_ReturnsFalse() {
        String password = "MySecretPassword2025";
        String wrongPassword = "WrongPassword123";
        String hash = PasswordUtils.hashPassword(password);

        boolean isCorrect = PasswordUtils.verifyPassword(wrongPassword, hash);
        assertFalse(isCorrect);
    }

    @Test
    public void testVerifyPassword_MalformedHash_ReturnsFalse() {
        boolean isCorrect = PasswordUtils.verifyPassword("password", "invalid_hash_format");
        assertFalse(isCorrect);
    }
}
