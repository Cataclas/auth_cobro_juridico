package com.cobrojuridico.auth.infrastructure.config;

import com.cobrojuridico.auth.application.ports.PasswordService;
import com.cobrojuridico.auth.domain.repositories.ParametroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.regex.Pattern;

/**
 * Implementación del servicio de contraseñas usando BCrypt.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Service
public class BCryptPasswordService implements PasswordService {

    private final BCryptPasswordEncoder passwordEncoder;
    private final ParametroRepository parametroRepository;
    private final SecureRandom secureRandom;

    @Autowired
    public BCryptPasswordService(ParametroRepository parametroRepository) {
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.parametroRepository = parametroRepository;
        this.secureRandom = new SecureRandom();
    }

    @Override
    public String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    @Override
    public boolean verifyPassword(String password, String hashedPassword) {
        return passwordEncoder.matches(password, hashedPassword);
    }

    @Override
    public String generateTemporaryPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        StringBuilder password = new StringBuilder();
        
        int length = parametroRepository.findValueByKey("AUTH", "TEMP_PASSWORD_LENGTH")
                .map(Integer::parseInt)
                .orElse(12);

        for (int i = 0; i < length; i++) {
            password.append(chars.charAt(secureRandom.nextInt(chars.length())));
        }
        
        return password.toString();
    }

    @Override
    public boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }

        int minLength = parametroRepository.findValueByKey("AUTH", "PASSWORD_MIN_LENGTH")
                .map(Integer::parseInt)
                .orElse(8);

        if (password.length() < minLength) {
            return false;
        }

        // Validar mayúsculas
        boolean requireUppercase = parametroRepository.findValueByKey("AUTH", "PASSWORD_REQUIRE_UPPERCASE")
                .map("S"::equals)
                .orElse(true);
        
        if (requireUppercase && !Pattern.compile("[A-Z]").matcher(password).find()) {
            return false;
        }

        // Validar minúsculas
        boolean requireLowercase = parametroRepository.findValueByKey("AUTH", "PASSWORD_REQUIRE_LOWERCASE")
                .map("S"::equals)
                .orElse(true);
        
        if (requireLowercase && !Pattern.compile("[a-z]").matcher(password).find()) {
            return false;
        }

        // Validar números
        boolean requireNumbers = parametroRepository.findValueByKey("AUTH", "PASSWORD_REQUIRE_NUMBERS")
                .map("S"::equals)
                .orElse(true);
        
        if (requireNumbers && !Pattern.compile("[0-9]").matcher(password).find()) {
            return false;
        }

        // Validar caracteres especiales
        boolean requireSpecialChars = parametroRepository.findValueByKey("AUTH", "PASSWORD_REQUIRE_SPECIAL")
                .map("S"::equals)
                .orElse(true);
        
        if (requireSpecialChars && !Pattern.compile("[!@#$%^&*(),.?\":{}|<>]").matcher(password).find()) {
            return false;
        }

        return true;
    }
}