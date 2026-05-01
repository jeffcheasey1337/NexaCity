package com.nexacity.server.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexacity.server.dto.request.*;
import com.nexacity.server.dto.response.*;
import com.nexacity.server.service.AuthService;
import com.nexacity.server.service.email.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// ════════════════════════════════════════════════════════
// AuthControllerTest — MockMvc слайс-тесты
// ════════════════════════════════════════════════════════
@ExtendWith(SpringExtension.class)
@WebMvcTest(controllers = {AuthController.class, EmailController.class})
@DisplayName("AuthController (MockMvc)")
class AuthControllerTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @MockBean AuthService              authService;
    @MockBean PasswordResetService     passwordResetService;
    @MockBean EmailConfirmationService confirmationService;
    @MockBean com.nexacity.server.security.JwtService jwtService;

    private UserDto userDto;
    private AuthResult authResult;

    @BeforeEach
    void setUp() {
        userDto = new UserDto();
        userDto.id = 1L; userDto.name = "Алексей";
        userDto.email = "alex@test.ru"; userDto.role = "USER";

        authResult = new AuthResult("access.token", "refresh.token", userDto);
    }

    @Test
    @DisplayName("POST /auth/login — 200 при валидных credentials")
    void login_validCredentials_returns200() throws Exception {
        when(authService.login(any())).thenReturn(ApiResponse.ok(authResult));

        mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(
                    new LoginRequest("alex@test.ru", "pass123"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.accessToken").value("access.token"))
            .andExpect(jsonPath("$.data.user.email").value("alex@test.ru"));
    }

    @Test
    @DisplayName("POST /auth/login — 400 при неверном пароле")
    void login_wrongPassword_returns400() throws Exception {
        when(authService.login(any()))
            .thenThrow(new RuntimeException("Неверный пароль"));

        mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(
                    new LoginRequest("alex@test.ru", "wrong"))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /auth/register — 200 и возвращает токены")
    void register_validRequest_returns200() throws Exception {
        when(authService.register(any())).thenReturn(ApiResponse.ok(authResult));

        var req = new RegisterRequest();
        req.setName("Новый"); req.setEmail("new@test.ru");
        req.setPhone("+79990001122"); req.setPassword("pass123"); req.setRole("USER");

        mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.refreshToken").value("refresh.token"));
    }

    @Test
    @DisplayName("POST /auth/forgot-password — 200 без тела ответа")
    void forgotPassword_returns200() throws Exception {
        doNothing().when(passwordResetService).requestReset(any());

        mvc.perform(post("/api/v1/auth/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(
                    new ForgotPasswordRequest("alex@test.ru"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("POST /auth/reset-password — 200 при валидном токене")
    void resetPassword_validToken_returns200() throws Exception {
        doNothing().when(passwordResetService).resetPassword(any(), any());

        var req = new ResetPasswordRequest();
        req.setToken("valid-token"); req.setNewPassword("newPass123");

        mvc.perform(post("/api/v1/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req)))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /auth/confirm?token=... — 200 при валидном токене")
    void confirmEmail_validToken_returns200() throws Exception {
        doNothing().when(confirmationService).confirm(any());

        mvc.perform(get("/api/v1/auth/confirm").param("token", "good-token"))
            .andExpect(status().isOk());
    }
}

// ════════════════════════════════════════════════════════
// OrderControllerTest
// ════════════════════════════════════════════════════════
@ExtendWith(SpringExtension.class)
@WebMvcTest(controllers = com.nexacity.server.controller.OrderController.class)
@DisplayName("OrderController (MockMvc)")
class OrderControllerTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @MockBean com.nexacity.server.service.OrderService orderService;
    @MockBean com.nexacity.server.security.JwtService  jwtService;

    @Test
    @WithMockUser(username = "1", roles = "USER")
    @DisplayName("GET /orders/{id} — 200 для своего заказа")
    void getOrder_own_returns200() throws Exception {
        var dto = new com.nexacity.server.dto.response.OrderDto();
        dto.id = 42L; dto.orderNumber = "NC-00042";
        dto.status = "PENDING"; dto.totalAmount = 9990.0;
        when(orderService.getById(42L, 1L))
            .thenReturn(ApiResponse.ok(dto));

        mvc.perform(get("/api/v1/orders/42"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.orderNumber").value("NC-00042"))
            .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    @Test
    @DisplayName("GET /orders/{id} — 401 без авторизации")
    void getOrder_unauthenticated_returns401() throws Exception {
        mvc.perform(get("/api/v1/orders/42"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "1", roles = "USER")
    @DisplayName("POST /orders/{id}/cancel — 200 для своего заказа")
    void cancelOrder_own_returns200() throws Exception {
        var dto = new com.nexacity.server.dto.response.OrderDto();
        dto.id = 42L; dto.status = "CANCELLED";
        when(orderService.cancel(42L, 1L)).thenReturn(ApiResponse.ok(dto));

        mvc.perform(post("/api/v1/orders/42/cancel")
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("CANCELLED"));
    }

    @Test
    @WithMockUser(username = "1", roles = "USER")
    @DisplayName("POST /orders — создаёт заказ и возвращает 200")
    void createOrder_validRequest_returns200() throws Exception {
        var dto = new com.nexacity.server.dto.response.OrderDto();
        dto.id = 1L; dto.orderNumber = "NC-00001"; dto.status = "PENDING";
        when(orderService.create(any(), eq(1L))).thenReturn(ApiResponse.ok(dto));

        var req = new CreateOrderRequest();
        req.setType("MARKET"); req.setPaymentMethod("CARD");
        req.setItems(java.util.List.of());

        mvc.perform(post("/api/v1/orders")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.orderNumber").value("NC-00001"));
    }

    @Test
    @WithMockUser(username = "2", roles = "USER")
    @DisplayName("GET /orders/{id} — 400 для чужого заказа")
    void getOrder_otherUser_returns400() throws Exception {
        when(orderService.getById(42L, 2L))
            .thenThrow(new RuntimeException("Нет доступа к заказу"));

        mvc.perform(get("/api/v1/orders/42"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
    }
}
