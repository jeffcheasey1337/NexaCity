package com.nexacity.server.service;

import com.nexacity.server.entity.User;
import com.nexacity.server.repository.UserRepository;
import com.nexacity.server.service.email.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// ════════════════════════════════════════════════════════
// PasswordResetServiceTest
// ════════════════════════════════════════════════════════
@ExtendWith(MockitoExtension.class)
@DisplayName("PasswordResetService")
class PasswordResetServiceTest {

    @Mock UserRepository  userRepo;
    @Mock EmailService    emailService;
    @Mock PasswordEncoder encoder;
    @Mock RedisTemplate<String, String> redis;
    @Mock ValueOperations<String, String> valueOps;

    @InjectMocks PasswordResetService service;

    @BeforeEach
    void setUp() {
        when(redis.opsForValue()).thenReturn(valueOps);
    }

    @Test
    @DisplayName("requestReset — сохраняет токен в Redis и отправляет письмо")
    void requestReset_savesTokenAndSendsEmail() {
        var user = User.builder().id(1L).email("user@test.ru").name("Test").build();
        when(userRepo.findByEmail("user@test.ru")).thenReturn(Optional.of(user));

        service.requestReset("user@test.ru");

        verify(valueOps).set(startsWith("pwd_reset:"), eq("1"), any());
        verify(emailService).sendPasswordReset(eq(user), anyString());
    }

    @Test
    @DisplayName("requestReset — неизвестный email бросает исключение")
    void requestReset_unknownEmail_throws() {
        when(userRepo.findByEmail(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.requestReset("nobody@test.ru"))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("resetPassword — обновляет пароль и удаляет токен из Redis")
    void resetPassword_updatesPasswordAndDeletesToken() {
        var user = User.builder().id(1L).email("user@test.ru")
            .passwordHash("old_hash").build();

        when(valueOps.get("pwd_reset:valid-token")).thenReturn("1");
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(encoder.encode("newPass123")).thenReturn("new_hash");
        when(userRepo.save(any())).thenReturn(user);

        service.resetPassword("valid-token", "newPass123");

        var captor = ArgumentCaptor.forClass(User.class);
        verify(userRepo).save(captor.capture());
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("new_hash");
        verify(redis).delete("pwd_reset:valid-token");
    }

    @Test
    @DisplayName("resetPassword — истёкший токен бросает исключение")
    void resetPassword_expiredToken_throws() {
        when(valueOps.get(anyString())).thenReturn(null);

        assertThatThrownBy(() -> service.resetPassword("expired-token", "newPass"))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Токен");
    }
}

// ════════════════════════════════════════════════════════
// EmailConfirmationServiceTest
// ════════════════════════════════════════════════════════
@ExtendWith(MockitoExtension.class)
@DisplayName("EmailConfirmationService")
class EmailConfirmationServiceTest {

    @Mock UserRepository  userRepo;
    @Mock EmailService    emailService;
    @Mock RedisTemplate<String, String> redis;
    @Mock ValueOperations<String, String> valueOps;

    @InjectMocks EmailConfirmationService service;

    @BeforeEach void setUp() {
        when(redis.opsForValue()).thenReturn(valueOps);
    }

    @Test
    @DisplayName("sendConfirmation — сохраняет токен в Redis и отправляет welcome")
    void sendConfirmation_savesTokenAndSendsWelcome() {
        var user = User.builder().id(5L).email("new@test.ru").name("New").build();

        service.sendConfirmation(user);

        verify(valueOps).set(startsWith("email_confirm:"), eq("5"), any());
        verify(emailService).sendWelcome(eq(user), anyString());
    }

    @Test
    @DisplayName("confirm — ставит isVerified = true и удаляет токен")
    void confirm_setsVerifiedAndDeletesToken() {
        var user = User.builder().id(5L).isVerified(false).build();
        when(valueOps.get("email_confirm:good-token")).thenReturn("5");
        when(userRepo.findById(5L)).thenReturn(Optional.of(user));
        when(userRepo.save(any())).thenReturn(user);

        service.confirm("good-token");

        var captor = ArgumentCaptor.forClass(User.class);
        verify(userRepo).save(captor.capture());
        assertThat(captor.getValue().isVerified()).isTrue();
        verify(redis).delete("email_confirm:good-token");
    }

    @Test
    @DisplayName("confirm — недействительный токен бросает исключение")
    void confirm_invalidToken_throws() {
        when(valueOps.get(anyString())).thenReturn(null);

        assertThatThrownBy(() -> service.confirm("bad-token"))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("недействительна");
    }
}
