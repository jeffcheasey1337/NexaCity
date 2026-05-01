package com.nexacity.server.service;

import com.nexacity.server.dto.request.*;
import com.nexacity.server.dto.response.*;
import com.nexacity.server.entity.User;
import com.nexacity.server.repository.UserRepository;
import com.nexacity.server.security.JwtService;
import com.nexacity.server.service.email.EmailConfirmationService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService")
class AuthServiceTest {

    @Mock UserRepository          userRepo;
    @Mock JwtService              jwt;
    @Mock PasswordEncoder         encoder;
    @Mock EmailConfirmationService confirmationService;

    @InjectMocks AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
            .id(1L).name("Алексей Иванов")
            .email("alex@test.ru").phone("+79991234567")
            .passwordHash("$2a$hashed")
            .role(User.Role.USER)
            .isVerified(false).isBanned(false)
            .nexaCoins(0).level(1).xpPoints(0)
            .build();

        when(jwt.generateAccess(any())).thenReturn("access.token.here");
        when(jwt.generateRefresh(any())).thenReturn("refresh.token.here");
    }

    // ── login ────────────────────────────────────────────

    @Test
    @DisplayName("login — успешный вход возвращает токены")
    void login_success_returnsTokens() {
        when(userRepo.findByEmail("alex@test.ru")).thenReturn(Optional.of(testUser));
        when(encoder.matches("password123", "$2a$hashed")).thenReturn(true);

        var result = authService.login(new LoginRequest("alex@test.ru", "password123"));

        assertThat(result.success).isTrue();
        assertThat(result.data.accessToken).isEqualTo("access.token.here");
        assertThat(result.data.refreshToken).isEqualTo("refresh.token.here");
        assertThat(result.data.user.email).isEqualTo("alex@test.ru");
    }

    @Test
    @DisplayName("login — несуществующий email бросает исключение")
    void login_unknownEmail_throws() {
        when(userRepo.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
            authService.login(new LoginRequest("unknown@test.ru", "pass"))
        ).isInstanceOf(RuntimeException.class)
         .hasMessageContaining("не найден");
    }

    @Test
    @DisplayName("login — неверный пароль бросает исключение")
    void login_wrongPassword_throws() {
        when(userRepo.findByEmail("alex@test.ru")).thenReturn(Optional.of(testUser));
        when(encoder.matches(anyString(), anyString())).thenReturn(false);

        assertThatThrownBy(() ->
            authService.login(new LoginRequest("alex@test.ru", "wrongpass"))
        ).isInstanceOf(RuntimeException.class)
         .hasMessageContaining("пароль");
    }

    @Test
    @DisplayName("login — забаненный пользователь получает ошибку")
    void login_bannedUser_throws() {
        testUser.setBanned(true);
        when(userRepo.findByEmail("alex@test.ru")).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() ->
            authService.login(new LoginRequest("alex@test.ru", "pass"))
        ).isInstanceOf(RuntimeException.class)
         .hasMessageContaining("заблокирован");
    }

    // ── register ─────────────────────────────────────────

    @Test
    @DisplayName("register — создаёт пользователя и отправляет email")
    void register_success_savesUserAndSendsEmail() {
        when(userRepo.existsByEmail(anyString())).thenReturn(false);
        when(encoder.encode("pass123")).thenReturn("$2a$hashed_new");
        when(userRepo.save(any())).thenReturn(testUser);

        var req = new RegisterRequest();
        req.setName("Новый Пользователь"); req.setEmail("new@test.ru");
        req.setPhone("+79990001122"); req.setPassword("pass123"); req.setRole("USER");

        var result = authService.register(req);

        assertThat(result.success).isTrue();
        verify(userRepo).save(any(User.class));
        verify(confirmationService).sendConfirmation(any(User.class));
    }

    @Test
    @DisplayName("register — дублирующий email бросает исключение")
    void register_duplicateEmail_throws() {
        when(userRepo.existsByEmail("alex@test.ru")).thenReturn(true);

        var req = new RegisterRequest();
        req.setEmail("alex@test.ru"); req.setPassword("pass");

        assertThatThrownBy(() -> authService.register(req))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("занят");
    }

    @Test
    @DisplayName("register — роль SELLER сохраняется корректно")
    void register_sellerRole_savedCorrectly() {
        when(userRepo.existsByEmail(anyString())).thenReturn(false);
        when(encoder.encode(any())).thenReturn("hash");

        var savedCaptor = ArgumentCaptor.forClass(User.class);
        var sellerUser = User.builder().id(2L).role(User.Role.SELLER)
            .email("seller@test.ru").name("Продавец").build();
        when(userRepo.save(savedCaptor.capture())).thenReturn(sellerUser);

        var req = new RegisterRequest();
        req.setName("Продавец"); req.setEmail("seller@test.ru");
        req.setPhone("+7000"); req.setPassword("pass"); req.setRole("SELLER");

        authService.register(req);

        assertThat(savedCaptor.getValue().getRole()).isEqualTo(User.Role.SELLER);
    }

    // ── refresh ──────────────────────────────────────────

    @Test
    @DisplayName("refresh — валидный токен возвращает новые токены")
    void refresh_validToken_returnsNewTokens() {
        when(jwt.extractUserId("valid.refresh")).thenReturn("1");
        when(userRepo.findById(1L)).thenReturn(Optional.of(testUser));

        var result = authService.refresh(new RefreshRequest("valid.refresh"));

        assertThat(result.success).isTrue();
        assertThat(result.data.accessToken).isNotBlank();
        verify(jwt).generateAccess(testUser);
    }

    @Test
    @DisplayName("refresh — неверный userId бросает исключение")
    void refresh_unknownUser_throws() {
        when(jwt.extractUserId(any())).thenReturn("999");
        when(userRepo.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
            authService.refresh(new RefreshRequest("bad.token"))
        ).isInstanceOf(RuntimeException.class);
    }
}
