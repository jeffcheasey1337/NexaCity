package com.nexacity.server.security;

import com.nexacity.server.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.*;

@DisplayName("JwtService")
class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() throws Exception {
        jwtService = new JwtService();

        // Inject @Value fields вручную (без Spring контекста)
        setField(jwtService, "secret",
            "nexacity-test-secret-key-minimum-32-characters-long!!");
        setField(jwtService, "accessExp",  86_400_000L);  // 1 день
        setField(jwtService, "refreshExp", 2_592_000_000L); // 30 дней
    }

    private User testUser() {
        return User.builder()
            .id(42L).email("alex@test.ru")
            .role(User.Role.USER).build();
    }

    // ── generateAccess ───────────────────────────────────

    @Test
    @DisplayName("generateAccess — токен содержит userId и role")
    void generateAccess_containsUserIdAndRole() {
        String token = jwtService.generateAccess(testUser());

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUserId(token)).isEqualTo("42");
        assertThat(jwtService.extractRole(token)).isEqualTo("USER");
    }

    @Test
    @DisplayName("generateAccess — разные пользователи дают разные токены")
    void generateAccess_differentUsers_differentTokens() {
        var user1 = User.builder().id(1L).email("a@test.ru").role(User.Role.USER).build();
        var user2 = User.builder().id(2L).email("b@test.ru").role(User.Role.ADMIN).build();

        assertThat(jwtService.generateAccess(user1))
            .isNotEqualTo(jwtService.generateAccess(user2));
    }

    // ── generateRefresh ──────────────────────────────────

    @Test
    @DisplayName("generateRefresh — type = refresh в claims")
    void generateRefresh_hasRefreshType() {
        String token = jwtService.generateRefresh(testUser());
        Claims claims = jwtService.parse(token);

        assertThat(claims.get("type")).isEqualTo("refresh");
    }

    // ── isValid ──────────────────────────────────────────

    @Test
    @DisplayName("isValid — свежий токен валидный")
    void isValid_freshToken_returnsTrue() {
        String token = jwtService.generateAccess(testUser());
        assertThat(jwtService.isValid(token)).isTrue();
    }

    @Test
    @DisplayName("isValid — подделанный токен невалидный")
    void isValid_tamperedToken_returnsFalse() {
        String token = jwtService.generateAccess(testUser());
        String tampered = token + "HACKED";
        assertThat(jwtService.isValid(tampered)).isFalse();
    }

    @Test
    @DisplayName("isValid — пустая строка невалидная")
    void isValid_emptyString_returnsFalse() {
        assertThat(jwtService.isValid("")).isFalse();
    }

    @Test
    @DisplayName("isValid — null невалидный")
    void isValid_null_returnsFalse() {
        assertThat(jwtService.isValid(null)).isFalse();
    }

    // ── ADMIN role ───────────────────────────────────────

    @Test
    @DisplayName("generateAccess ADMIN — role = ADMIN в токене")
    void generateAccess_adminRole_encodedCorrectly() {
        var admin = User.builder().id(1L).email("admin@test.ru")
            .role(User.Role.ADMIN).build();

        String token = jwtService.generateAccess(admin);

        assertThat(jwtService.extractRole(token)).isEqualTo("ADMIN");
    }

    // ── helper ───────────────────────────────────────────

    private void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }
}
