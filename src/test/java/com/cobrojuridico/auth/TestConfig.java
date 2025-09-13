package com.cobrojuridico.auth;

import com.cobrojuridico.auth.application.ports.NotificationService;
import com.cobrojuridico.auth.application.ports.PasswordService;
import com.cobrojuridico.auth.application.ports.TokenService;
import com.cobrojuridico.auth.domain.repositories.ParametroRepository;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@TestConfiguration
public class TestConfig {

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private PasswordService passwordService;

    @MockBean
    private TokenService tokenService;

    @Bean
    @Primary
    public ParametroRepository parametroRepository() {
        ParametroRepository mock = mock(ParametroRepository.class);
        
        when(mock.findValueByKey("AUTH", "MAX_LOGIN_ATTEMPTS")).thenReturn(Optional.of("3"));
        when(mock.findValueByKey("AUTH", "PASSWORD_MIN_LENGTH")).thenReturn(Optional.of("8"));
        when(mock.findValueByKey("AUTH", "TEMP_PASSWORD_LENGTH")).thenReturn(Optional.of("12"));
        when(mock.findValueByKey("AUTH", "PASSWORD_REQUIRE_UPPERCASE")).thenReturn(Optional.of("S"));
        when(mock.findValueByKey("AUTH", "PASSWORD_REQUIRE_LOWERCASE")).thenReturn(Optional.of("S"));
        when(mock.findValueByKey("AUTH", "PASSWORD_REQUIRE_NUMBERS")).thenReturn(Optional.of("S"));
        when(mock.findValueByKey("AUTH", "PASSWORD_REQUIRE_SPECIAL")).thenReturn(Optional.of("S"));
        
        return mock;
    }
}