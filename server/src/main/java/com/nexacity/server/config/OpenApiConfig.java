// ════════════════════════════════════════════════════════
// OpenApiConfig.java — глобальная конфигурация Swagger
// ════════════════════════════════════════════════════════
package com.nexacity.server.config;

import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.*;
import io.swagger.v3.oas.annotations.security.*;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.security.*;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title       = "NexaCity API",
        version     = "1.0",
        description = "REST API городской суперплатформы NexaCity. " +
                      "Маркетплейс, доставка еды, такси, аренда, курсы, события.",
        contact     = @Contact(name = "NexaCity Team", email = "api@nexacity.ru"),
        license     = @License(name = "MIT")
    ),
    servers = {
        @Server(url = "http://localhost:8080",  description = "Локальный сервер"),
        @Server(url = "https://api.nexacity.ru", description = "Production")
    },
    security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
    name         = "bearerAuth",
    type         = SecuritySchemeType.HTTP,
    scheme       = "bearer",
    bearerFormat = "JWT",
    description  = "JWT токен. Получить через POST /api/v1/auth/login"
)
public class OpenApiConfig {

    // Группы эндпоинтов — отображаются в выпадающем списке Swagger UI
    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
            .group("1. Авторизация")
            .pathsToMatch("/api/v1/auth/**")
            .build();
    }

    @Bean
    public GroupedOpenApi marketApi() {
        return GroupedOpenApi.builder()
            .group("2. Маркетплейс")
            .pathsToMatch("/api/v1/products/**", "/api/v1/categories/**",
                           "/api/v1/cart/**", "/api/v1/orders/**")
            .build();
    }

    @Bean
    public GroupedOpenApi foodApi() {
        return GroupedOpenApi.builder()
            .group("3. Еда")
            .pathsToMatch("/api/v1/restaurants/**")
            .build();
    }

    @Bean
    public GroupedOpenApi taxiApi() {
        return GroupedOpenApi.builder()
            .group("4. Такси")
            .pathsToMatch("/api/v1/taxi/**")
            .build();
    }

    @Bean
    public GroupedOpenApi rentalApi() {
        return GroupedOpenApi.builder()
            .group("5. Аренда")
            .pathsToMatch("/api/v1/rentals/**")
            .build();
    }

    @Bean
    public GroupedOpenApi eventsApi() {
        return GroupedOpenApi.builder()
            .group("6. Афиша и билеты")
            .pathsToMatch("/api/v1/events/**", "/api/v1/tickets/**")
            .build();
    }

    @Bean
    public GroupedOpenApi eduApi() {
        return GroupedOpenApi.builder()
            .group("7. Обучение")
            .pathsToMatch("/api/v1/courses/**")
            .build();
    }

    @Bean
    public GroupedOpenApi socialApi() {
        return GroupedOpenApi.builder()
            .group("8. Соцсеть")
            .pathsToMatch("/api/v1/posts/**", "/api/v1/users/**",
                           "/api/v1/reviews/**")
            .build();
    }

    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
            .group("9. Администратор")
            .pathsToMatch("/api/v1/admin/**")
            .build();
    }

    @Bean
    public GroupedOpenApi allApi() {
        return GroupedOpenApi.builder()
            .group("Все эндпоинты")
            .pathsToMatch("/api/v1/**")
            .build();
    }
}

// ════════════════════════════════════════════════════════
// SwaggerAnnotations.java — аннотации для всех контроллеров
// ════════════════════════════════════════════════════════
package com.nexacity.server.controller;

import com.nexacity.server.dto.request.*;
import com.nexacity.server.dto.response.*;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// ── AuthController аннотации ─────────────────────────────
@Tag(name = "Авторизация", description = "Регистрация, вход, JWT токены")
@RestController @RequestMapping("/api/v1/auth") @RequiredArgsConstructor
class AuthControllerDocs {

    @Operation(summary = "Войти в систему",
               description = "Возвращает access и refresh JWT токены")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Успешный вход",
            content = @Content(schema = @Schema(implementation = AuthResult.class))),
        @ApiResponse(responseCode = "400", description = "Неверный email или пароль"),
        @ApiResponse(responseCode = "403", description = "Пользователь заблокирован")
    })
    @PostMapping("/login") ResponseEntity<?> login(
        @RequestBody(description = "Учётные данные", required = true,
            content = @Content(schema = @Schema(implementation = LoginRequest.class)))
        @org.springframework.web.bind.annotation.RequestBody LoginRequest req) { return null; }

    @Operation(summary = "Зарегистрироваться",
               description = "Создаёт нового пользователя, отправляет письмо подтверждения")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Пользователь создан"),
        @ApiResponse(responseCode = "400", description = "Email уже занят")
    })
    @PostMapping("/register") ResponseEntity<?> register(
        @org.springframework.web.bind.annotation.RequestBody RegisterRequest req) { return null; }

    @Operation(summary = "Обновить access токен",
               description = "Принимает refresh токен, возвращает новый access токен")
    @PostMapping("/refresh") ResponseEntity<?> refresh(
        @org.springframework.web.bind.annotation.RequestBody RefreshRequest req) { return null; }

    @Operation(summary = "Запросить сброс пароля",
               description = "Отправляет письмо со ссылкой на сброс")
    @PostMapping("/forgot-password") ResponseEntity<?> forgotPassword(
        @Parameter(description = "Email пользователя")
        @org.springframework.web.bind.annotation.RequestBody ForgotPasswordRequest req) { return null; }

    @Operation(summary = "Сбросить пароль")
    @PostMapping("/reset-password") ResponseEntity<?> resetPassword(
        @org.springframework.web.bind.annotation.RequestBody ResetPasswordRequest req) { return null; }

    @Operation(summary = "Подтвердить email", security = {})
    @GetMapping("/confirm") ResponseEntity<?> confirm(
        @Parameter(description = "Токен из письма", required = true)
        @RequestParam String token) { return null; }
}

// ── ProductController аннотации ──────────────────────────
@Tag(name = "Продукты", description = "Управление товарами маркетплейса")
@SecurityRequirement(name = "bearerAuth")
@RestController @RequestMapping("/api/v1/products") @RequiredArgsConstructor
class ProductControllerDocs {

    @Operation(summary = "Список товаров с пагинацией",
               description = "Фильтрация по категории, цене, поисковому запросу. Сортировка по рейтингу или цене.")
    @Parameter(name = "categoryId", description = "ID категории")
    @Parameter(name = "q",          description = "Поисковый запрос")
    @Parameter(name = "minPrice",   description = "Минимальная цена")
    @Parameter(name = "maxPrice",   description = "Максимальная цена")
    @Parameter(name = "sortBy",     description = "Поле сортировки: rating, price, created_at",
               schema = @Schema(allowableValues = {"rating","price","created_at"}))
    @Parameter(name = "page",       description = "Номер страницы (с 1)")
    @Parameter(name = "size",       description = "Размер страницы (макс. 50)")
    @GetMapping ResponseEntity<?> getProducts() { return null; }

    @Operation(summary = "Карточка товара")
    @ApiResponse(responseCode = "404", description = "Товар не найден")
    @GetMapping("/{id}") ResponseEntity<?> getById(
        @Parameter(description = "ID товара") @PathVariable long id) { return null; }

    @Operation(summary = "Создать товар (SELLER/ADMIN)",
               description = "Только для продавцов и администраторов")
    @ApiResponse(responseCode = "403", description = "Недостаточно прав")
    @PostMapping ResponseEntity<?> create(
        @org.springframework.web.bind.annotation.RequestBody ProductRequest req) { return null; }

    @Operation(summary = "Поиск по штрих-коду (EAN/QR)")
    @GetMapping("/barcode") ResponseEntity<?> searchByBarcode(
        @Parameter(description = "Штрих-код товара", required = true)
        @RequestParam String code) { return null; }

    @Operation(summary = "Избранные/рекомендуемые товары")
    @GetMapping("/featured") ResponseEntity<?> getFeatured() { return null; }
}

// ── OrderController аннотации ────────────────────────────
@Tag(name = "Заказы", description = "Создание и управление заказами")
@SecurityRequirement(name = "bearerAuth")
@RestController @RequestMapping("/api/v1/orders") @RequiredArgsConstructor
class OrderControllerDocs {

    @Operation(summary = "Создать заказ",
               description = "Создаёт заказ из переданных позиций. Тип: MARKET, FOOD, TAXI, EVENT.")
    @PostMapping ResponseEntity<?> create(
        @org.springframework.web.bind.annotation.RequestBody CreateOrderRequest req) { return null; }

    @Operation(summary = "Мои заказы",
               description = "История заказов текущего пользователя с фильтрацией по статусу")
    @Parameter(name = "status", description = "Статус(ы) через запятую: PENDING,DONE,CANCELLED")
    @GetMapping ResponseEntity<?> getMyOrders() { return null; }

    @Operation(summary = "Детали заказа")
    @GetMapping("/{id}") ResponseEntity<?> getById(
        @Parameter(description = "ID заказа") @PathVariable long id) { return null; }

    @Operation(summary = "Отменить заказ")
    @ApiResponse(responseCode = "400", description = "Нельзя отменить доставляемый заказ")
    @PostMapping("/{id}/cancel") ResponseEntity<?> cancel(
        @PathVariable long id) { return null; }

    @Operation(summary = "Оплатить заказ")
    @PostMapping("/{id}/pay") ResponseEntity<?> pay(
        @PathVariable long id,
        @org.springframework.web.bind.annotation.RequestBody PaymentRequest req) { return null; }

    @Operation(summary = "Изменить статус заказа (COURIER/ADMIN)")
    @PutMapping("/{id}/status") ResponseEntity<?> updateStatus(
        @PathVariable long id,
        @Parameter(description = "Новый статус")
        @RequestParam String status) { return null; }
}

// ── TaxiController аннотации ─────────────────────────────
@Tag(name = "Такси", description = "Вызов такси и управление поездками")
@SecurityRequirement(name = "bearerAuth")
@RestController @RequestMapping("/api/v1/taxi") @RequiredArgsConstructor
class TaxiControllerDocs {

    @Operation(summary = "Оценить стоимость поездки")
    @PostMapping("/estimate") ResponseEntity<?> estimate(
        @org.springframework.web.bind.annotation.RequestBody TaxiEstimateRequest req) { return null; }

    @Operation(summary = "Создать поездку")
    @PostMapping ResponseEntity<?> create(
        @org.springframework.web.bind.annotation.RequestBody CreateRideRequest req) { return null; }

    @Operation(summary = "Текущая активная поездка водителя")
    @GetMapping("/driver/active") ResponseEntity<?> getDriverActiveRide() { return null; }

    @Operation(summary = "Изменить статус поездки (DRIVER)")
    @Parameter(name = "status", description = "ACCEPTED, ARRIVING, IN_RIDE, DONE, CANCELLED")
    @PutMapping("/{id}/status") ResponseEntity<?> updateStatus(
        @PathVariable long id,
        @RequestParam String status) { return null; }

    @Operation(summary = "Обновить местоположение водителя (WebSocket)")
    @PutMapping("/driver/location") ResponseEntity<?> updateLocation(
        @org.springframework.web.bind.annotation.RequestBody LocationUpdateRequest req) { return null; }
}

// ── TicketController аннотации ───────────────────────────
@Tag(name = "Билеты", description = "Покупка и валидация билетов на события")
@SecurityRequirement(name = "bearerAuth")
@RestController @RequestMapping("/api/v1/tickets") @RequiredArgsConstructor
class TicketControllerDocs {

    @Operation(summary = "Мои билеты")
    @GetMapping ResponseEntity<?> getMyTickets() { return null; }

    @Operation(summary = "Валидировать QR-код билета (SELLER/ADMIN)",
               description = "Проверяет билет и отмечает его использованным")
    @ApiResponse(responseCode = "200", description = "VALID / ALREADY_USED / NOT_FOUND")
    @GetMapping("/validate") ResponseEntity<?> validate(
        @Parameter(description = "Код из QR", required = true)
        @RequestParam String code) { return null; }
}

// ── AdminController аннотации ────────────────────────────
@Tag(name = "Администратор", description = "Управление пользователями и статистика")
@SecurityRequirement(name = "bearerAuth")
@RestController @RequestMapping("/api/v1/admin") @RequiredArgsConstructor
class AdminControllerDocs {

    @Operation(summary = "Общая статистика платформы")
    @GetMapping("/stats") ResponseEntity<?> getStats() { return null; }

    @Operation(summary = "Список пользователей")
    @Parameter(name = "role",   description = "Фильтр по роли")
    @Parameter(name = "banned", description = "Только забаненные")
    @GetMapping("/users") ResponseEntity<?> getUsers() { return null; }

    @Operation(summary = "Забанить / разбанить пользователя")
    @PutMapping("/users/{id}/ban") ResponseEntity<?> banUser(
        @PathVariable long id,
        @Parameter(description = "true — заблокировать, false — разблокировать")
        @RequestParam boolean banned) { return null; }
}
