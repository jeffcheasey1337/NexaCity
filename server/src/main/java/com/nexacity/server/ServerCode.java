// ════════════════════════════════════════════════════════════
// build.gradle (server)
// ════════════════════════════════════════════════════════════
/*
plugins {
    id 'org.springframework.boot' version '3.2.2'
    id 'io.spring.dependency-management' version '1.1.4'
    id 'java'
}
group = 'com.nexacity'; version = '1.0.0'; sourceCompatibility = '17'

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-security'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    implementation 'org.springframework.boot:spring-boot-starter-data-redis'
    implementation 'org.springframework.boot:spring-boot-starter-mail'
    runtimeOnly 'org.postgresql:postgresql'
    implementation 'org.flywaydb:flyway-core'
    implementation 'io.jsonwebtoken:jjwt-api:0.12.3'
    runtimeOnly  'io.jsonwebtoken:jjwt-impl:0.12.3'
    runtimeOnly  'io.jsonwebtoken:jjwt-jackson:0.12.3'
    implementation 'com.google.firebase:firebase-admin:9.2.0'
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    implementation 'org.mapstruct:mapstruct:1.5.5.Final'
    annotationProcessor 'org.mapstruct:mapstruct-processor:1.5.5.Final'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
*/

// ════════════════════════════════════════════════════════════
// NexaCityApplication.java
// ════════════════════════════════════════════════════════════
package com.nexacity.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication @EnableAsync @EnableScheduling
public class NexaCityApplication {
    public static void main(String[] args) {
        SpringApplication.run(NexaCityApplication.class, args);
    }
}

// ════════════════════════════════════════════════════════════
// User.java (JPA Entity)
// ════════════════════════════════════════════════════════════
package com.nexacity.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity @Table(name="users") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(unique=true) private String firebaseUid;
    @Column(nullable=false) private String name;
    @Column(unique=true,nullable=false) private String email;
    private String phone, avatarUrl, passwordHash;
    @Enumerated(EnumType.STRING) @Builder.Default
    private Role role = Role.USER;
    @Builder.Default private boolean isVerified = false;
    @Builder.Default private boolean isBanned = false;
    @Builder.Default private int nexaCoins = 0;
    @Builder.Default private int level = 1;
    @Builder.Default private int xpPoints = 0;
    @Builder.Default private float rating = 0f;
    @CreationTimestamp private LocalDateTime createdAt;
    @UpdateTimestamp   private LocalDateTime updatedAt;

    public enum Role { USER, SELLER, DRIVER, COURIER, ADMIN }
}

// ════════════════════════════════════════════════════════════
// Product.java
// ════════════════════════════════════════════════════════════
package com.nexacity.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.List;

@Entity @Table(name="products") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="seller_id") private User seller;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="category_id") private Category category;
    @Column(nullable=false) private String title;
    @Column(columnDefinition="TEXT") private String description;
    @Column(nullable=false) private double price;
    @Builder.Default private double oldPrice = 0;
    @Builder.Default private int stockCount = 0;
    @Builder.Default private float rating = 0f;
    @Builder.Default private int reviewCount = 0;
    @ElementCollection private List<String> imageUrls;
    @ElementCollection private List<String> tags;
    @Builder.Default private boolean isActive = true;
    @Builder.Default private boolean isFeatured = false;
    @CreationTimestamp private LocalDateTime createdAt;
}

// ════════════════════════════════════════════════════════════
// Order.java
// ════════════════════════════════════════════════════════════
package com.nexacity.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.util.List;

@Entity @Table(name="orders") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="courier_id") private User courier;
    @Column(unique=true) private String orderNumber;
    @Enumerated(EnumType.STRING) private OrderType type;
    @Enumerated(EnumType.STRING) @Builder.Default private OrderStatus status = OrderStatus.PENDING;
    private double itemsTotal, deliveryFee, discount, totalAmount;
    @Enumerated(EnumType.STRING) private PaymentMethod paymentMethod;
    @Builder.Default private boolean isPaid = false;
    private String promoCode;
    @Embedded private AddressEmbed address;
    @OneToMany(mappedBy="order", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<OrderItem> items;
    private LocalDateTime estimatedDelivery;
    @CreationTimestamp private LocalDateTime createdAt;
    @UpdateTimestamp   private LocalDateTime updatedAt;

    public enum OrderType   { MARKET, FOOD, TAXI, EVENT }
    public enum OrderStatus { PENDING, CONFIRMED, PREPARING, DELIVERING, DONE, CANCELLED }
    public enum PaymentMethod { CARD, CASH, NEXACOINS, SBERPAY }
}

@Embeddable @Data @NoArgsConstructor @AllArgsConstructor
class AddressEmbed {
    private String city, street, building, apartment, comment;
    private double lat, lng;
}

// ════════════════════════════════════════════════════════════
// UserRepository.java
// ════════════════════════════════════════════════════════════
package com.nexacity.server.repository;

import com.nexacity.server.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByFirebaseUid(String uid);
    List<User> findByRole(User.Role role);
    boolean existsByEmail(String email);

    @Modifying @Query("UPDATE User u SET u.nexaCoins = u.nexaCoins + :n WHERE u.id = :id")
    void addCoins(Long id, int n);

    @Modifying @Query("UPDATE User u SET u.isBanned = :b WHERE u.id = :id")
    void setBanned(Long id, boolean b);

    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt > :since")
    long countNewUsers(java.time.LocalDateTime since);
}

// ════════════════════════════════════════════════════════════
// ProductRepository.java
// ════════════════════════════════════════════════════════════
package com.nexacity.server.repository;

import com.nexacity.server.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByIsActiveTrueOrderByRatingDesc(Pageable p);
    Page<Product> findByCategoryIdAndIsActiveTrue(Long catId, Pageable p);
    Page<Product> findByTitleContainingIgnoreCaseAndIsActiveTrue(String q, Pageable p);
    List<Product> findTop10ByIsFeaturedTrueAndIsActiveTrueOrderByRatingDesc();
    List<Product> findBySellerId(Long sellerId);

    @Query("SELECT p FROM Product p WHERE p.isActive=true AND p.price BETWEEN :min AND :max")
    Page<Product> findByPriceRange(double min, double max, Pageable p);
}

// ════════════════════════════════════════════════════════════
// OrderRepository.java
// ════════════════════════════════════════════════════════════
package com.nexacity.server.repository;

import com.nexacity.server.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Order> findByUserIdAndStatusNotIn(Long userId, List<Order.OrderStatus> statuses);
    List<Order> findByStatusIn(List<Order.OrderStatus> statuses);
    long countByType(Order.OrderType type);
    long countByStatus(Order.OrderStatus status);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.isPaid=true AND o.createdAt > :since")
    Double sumRevenueSince(java.time.LocalDateTime since);
}

// ════════════════════════════════════════════════════════════
// AuthService.java
// ════════════════════════════════════════════════════════════
package com.nexacity.server.service;

import com.nexacity.server.dto.request.*;
import com.nexacity.server.dto.response.*;
import com.nexacity.server.entity.User;
import com.nexacity.server.repository.UserRepository;
import com.nexacity.server.security.JwtService;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class AuthService {

    private final UserRepository   userRepo;
    private final JwtService       jwt;
    private final PasswordEncoder  encoder;

    @Transactional
    public ApiResponse<AuthResult> login(LoginRequest req) {
        User user = userRepo.findByEmail(req.getEmail())
            .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        if (user.isBanned()) throw new RuntimeException("Аккаунт заблокирован");
        if (!encoder.matches(req.getPassword(), user.getPasswordHash()))
            throw new RuntimeException("Неверный пароль");
        return ApiResponse.ok(buildAuthResult(user));
    }

    @Transactional
    public ApiResponse<AuthResult> register(RegisterRequest req) {
        if (userRepo.existsByEmail(req.getEmail()))
            throw new RuntimeException("Email уже занят");
        User user = User.builder()
            .name(req.getName()).email(req.getEmail())
            .phone(req.getPhone())
            .passwordHash(encoder.encode(req.getPassword()))
            .role(User.Role.valueOf(req.getRole()))
            .build();
        userRepo.save(user);
        return ApiResponse.ok(buildAuthResult(user));
    }

    @Transactional
    public ApiResponse<AuthResult> loginWithFirebase(FirebaseAuthRequest req) {
        try {
            FirebaseToken decoded = FirebaseAuth.getInstance().verifyIdToken(req.getFirebaseToken());
            User user = userRepo.findByFirebaseUid(decoded.getUid()).orElseGet(() -> {
                User u = User.builder()
                    .firebaseUid(decoded.getUid())
                    .name(decoded.getName())
                    .email(decoded.getEmail())
                    .avatarUrl(decoded.getPicture())
                    .isVerified(decoded.isEmailVerified())
                    .build();
                return userRepo.save(u);
            });
            return ApiResponse.ok(buildAuthResult(user));
        } catch (Exception e) {
            throw new RuntimeException("Firebase auth failed: " + e.getMessage());
        }
    }

    public ApiResponse<AuthResult> refresh(RefreshRequest req) {
        String userId = jwt.extractUserId(req.getRefreshToken());
        User user = userRepo.findById(Long.parseLong(userId))
            .orElseThrow(() -> new RuntimeException("User not found"));
        return ApiResponse.ok(buildAuthResult(user));
    }

    private AuthResult buildAuthResult(User user) {
        String access  = jwt.generateAccess(user);
        String refresh = jwt.generateRefresh(user);
        return new AuthResult(access, refresh, UserDto.from(user));
    }
}

// ════════════════════════════════════════════════════════════
// JwtService.java
// ════════════════════════════════════════════════════════════
package com.nexacity.server.security;

import com.nexacity.server.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    @Value("${nexacity.jwt.secret}")
    private String secret;

    @Value("${nexacity.jwt.access-expiration}")
    private long accessExp;

    @Value("${nexacity.jwt.refresh-expiration}")
    private long refreshExp;

    private Key key() { return Keys.hmacShaKeyFor(secret.getBytes()); }

    public String generateAccess(User user) {
        return Jwts.builder()
            .subject(String.valueOf(user.getId()))
            .claim("role", user.getRole())
            .claim("email", user.getEmail())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + accessExp))
            .signWith(key())
            .compact();
    }

    public String generateRefresh(User user) {
        return Jwts.builder()
            .subject(String.valueOf(user.getId()))
            .claim("type", "refresh")
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + refreshExp))
            .signWith(key())
            .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(
            (javax.crypto.SecretKey) key()).build()
            .parseSignedClaims(token).getPayload();
    }

    public String extractUserId(String token) { return parse(token).getSubject(); }
    public String extractRole(String token)   { return parse(token).get("role", String.class); }
    public boolean isValid(String token) {
        try { parse(token); return true; } catch (Exception e) { return false; }
    }
}

// ════════════════════════════════════════════════════════════
// SecurityConfig.java
// ════════════════════════════════════════════════════════════
package com.nexacity.server.config;

import com.nexacity.server.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration @EnableWebSecurity @EnableMethodSecurity @RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtFilter;

    @Bean
    public SecurityFilterChain chain(HttpSecurity http) throws Exception {
        return http
            .csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("GET", "/api/v1/products/**").permitAll()
                .requestMatchers("GET", "/api/v1/restaurants/**").permitAll()
                .requestMatchers("GET", "/api/v1/events/**").permitAll()
                .requestMatchers("GET", "/api/v1/courses").permitAll()
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/products", "/api/v1/products/**")
                    .hasAnyRole("SELLER","ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}

// ════════════════════════════════════════════════════════════
// GlobalExceptionHandler.java
// ════════════════════════════════════════════════════════════
package com.nexacity.server.exception;

import com.nexacity.server.dto.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleRuntime(RuntimeException e) {
        return ApiResponse.error(e.getMessage());
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResponse<Void> handleForbidden(Exception e) {
        return ApiResponse.error("Нет доступа");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleGeneral(Exception e) {
        return ApiResponse.error("Внутренняя ошибка сервера");
    }
}
