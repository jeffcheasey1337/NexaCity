package com.nexacity.server.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexacity.server.dto.request.*;
import com.nexacity.server.entity.User;
import com.nexacity.server.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
@DisplayName("Integration tests")
class NexaCityIntegrationTest {

    // PostgreSQL в Docker (Testcontainers)
    @Container
    static PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("nexacity_test")
            .withUsername("test")
            .withPassword("test");

    // Redis в Docker
    @Container
    static GenericContainer<?> redis =
        new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",      postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.data.redis.host",     redis::getHost);
        registry.add("spring.data.redis.port",
            () -> redis.getMappedPort(6379).toString());
    }

    @Autowired MockMvc      mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository userRepo;

    // Мокаем mail чтобы не ходить в реальный SMTP
    @MockBean JavaMailSender mailSender;

    // ── Полный сценарий: регистрация → логин → получение профиля ──

    @Test
    @DisplayName("E2E: регистрация + логин + профиль")
    @Order(1)
    void e2e_registerLoginProfile() throws Exception {
        // 1. Регистрация
        var regReq = new RegisterRequest();
        regReq.setName("Интеграция Тест"); regReq.setEmail("integration@test.ru");
        regReq.setPhone("+70000000001"); regReq.setPassword("pass123456"); regReq.setRole("USER");

        var regResult = mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(regReq)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
            .andReturn();

        // Извлечь токен
        var regBody = json.readTree(
            regResult.getResponse().getContentAsString());
        String accessToken = regBody.at("/data/accessToken").asText();
        assertThat(accessToken).isNotBlank();

        // 2. Проверить что пользователь в БД
        assertThat(userRepo.existsByEmail("integration@test.ru")).isTrue();

        // 3. Запрос профиля с токеном
        mvc.perform(get("/api/v1/users/me")
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.email").value("integration@test.ru"))
            .andExpect(jsonPath("$.data.role").value("USER"));
    }

    @Test
    @DisplayName("E2E: логин c неверным паролем → 400")
    @Order(2)
    void e2e_loginWrongPassword_returns400() throws Exception {
        // Сначала создаём пользователя напрямую через регистрацию
        var regReq = new RegisterRequest();
        regReq.setName("Юзер2"); regReq.setEmail("user2@test.ru");
        regReq.setPhone("+70000000002"); regReq.setPassword("correctPass"); regReq.setRole("USER");

        mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(regReq)))
            .andExpect(status().isOk());

        // Попытка войти с неверным паролем
        mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(
                    new LoginRequest("user2@test.ru", "wrongPassword"))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("E2E: защищённый эндпоинт без токена → 401")
    @Order(3)
    void e2e_protectedEndpoint_noToken_returns401() throws Exception {
        mvc.perform(get("/api/v1/users/me"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("E2E: дублирующая регистрация → 400")
    @Order(4)
    void e2e_duplicateEmail_returns400() throws Exception {
        var req = new RegisterRequest();
        req.setName("Дубль"); req.setEmail("duplicate@test.ru");
        req.setPhone("+70000000003"); req.setPassword("pass"); req.setRole("USER");

        // Первая регистрация — ОК
        mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req)))
            .andExpect(status().isOk());

        // Вторая — ошибка
        mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("E2E: admin endpoint без ADMIN роли → 403")
    @Order(5)
    void e2e_adminEndpoint_userRole_returns403() throws Exception {
        // Зарегистрировать обычного юзера
        var req = new RegisterRequest();
        req.setName("Простой"); req.setEmail("simple@test.ru");
        req.setPhone("+70000000004"); req.setPassword("pass"); req.setRole("USER");

        var regResult = mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req)))
            .andReturn();

        String token = json.readTree(regResult.getResponse().getContentAsString())
            .at("/data/accessToken").asText();

        // Попытка попасть в admin panel
        mvc.perform(get("/api/v1/admin/stats")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }
}
