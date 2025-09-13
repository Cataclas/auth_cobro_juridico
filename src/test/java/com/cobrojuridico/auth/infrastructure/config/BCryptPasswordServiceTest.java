package com.cobrojuridico.auth.infrastructure.config;

import com.cobrojuridico.auth.domain.repositories.ParametroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BCryptPasswordServiceTest {

    @Mock
    private ParametroRepository parametroRepository;

    private BCryptPasswordService passwordService;

    @BeforeEach
    void setUp() {
        passwordService = new BCryptPasswordService(parametroRepository);
        
        // Mock default parameters
        when(parametroRepository.findValueByKey("AUTH", "TEMP_PASSWORD_LENGTH"))
                .thenReturn(Optional.of("12"));
        when(parametroRepository.findValueByKey("AUTH", "PASSWORD_MIN_LENGTH"))
                .thenReturn(Optional.of("8"));
        when(parametroRepository.findValueByKey("AUTH", "PASSWORD_REQUIRE_UPPERCASE"))
                .thenReturn(Optional.of("S"));
        when(parametroRepository.findValueByKey("AUTH", "PASSWORD_REQUIRE_LOWERCASE"))
                .thenReturn(Optional.of("S"));
        when(parametroRepository.findValueByKey("AUTH", "PASSWORD_REQUIRE_NUMBERS"))
                .thenReturn(Optional.of("S"));
        when(parametroRepository.findValueByKey("AUTH", "PASSWORD_REQUIRE_SPECIAL"))
                .thenReturn(Optional.of("S"));
    }

    @Test
    void hashPassword_CreatesValidHash() {
        String password = "testPassword123";
        String hash = passwordService.hashPassword(password);

        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$"));
        assertNotEquals(password, hash);
    }

    @Test
    void verifyPassword_ReturnsTrueForCorrectPassword() {
        String password = "testPassword123";
        String hash = passwordService.hashPassword(password);

        assertTrue(passwordService.verifyPassword(password, hash));
    }

    @Test
    void verifyPassword_ReturnsFalseForIncorrectPassword() {
        String password = "testPassword123";
        String wrongPassword = "wrongPassword";
        String hash = passwordService.hashPassword(password);

        assertFalse(passwordService.verifyPassword(wrongPassword, hash));
    }

    @Test
    void generateTemporaryPassword_CreatesPasswordWithCorrectLength() {
        String tempPassword = passwordService.generateTemporaryPassword();

        assertNotNull(tempPassword);
        assertEquals(12, tempPassword.length());
    }

    @Test
    void isValidPassword_ReturnsTrueForValidPassword() {
        String validPassword = "ValidPass123!";
        assertTrue(passwordService.isValidPassword(validPassword));
    }

    @Test
    void isValidPassword_ReturnsFalseForShortPassword() {
        String shortPassword = "Short1!";
        assertFalse(passwordService.isValidPassword(shortPassword));
    }

    @Test
    void isValidPassword_ReturnsFalseForPasswordWithoutUppercase() {
        String password = "validpass123!";
        assertFalse(passwordService.isValidPassword(password));
    }

    @Test
    void isValidPassword_ReturnsFalseForPasswordWithoutLowercase() {
        String password = "VALIDPASS123!";
        assertFalse(passwordService.isValidPassword(password));
    }

    @Test
    void isValidPassword_ReturnsFalseForPasswordWithoutNumbers() {
        String password = "ValidPass!";
        assertFalse(passwordService.isValidPassword(password));
    }

    @Test
    void isValidPassword_ReturnsFalseForPasswordWithoutSpecialChars() {
        String password = "ValidPass123";
        assertFalse(passwordService.isValidPassword(password));
    }

    @Test
    void isValidPassword_ReturnsFalseForNullPassword() {
        assertFalse(passwordService.isValidPassword(null));
    }

    @Test
    void isValidPassword_ReturnsFalseForEmptyPassword() {
        assertFalse(passwordService.isValidPassword(""));
        assertFalse(passwordService.isValidPassword("   "));
    }
}