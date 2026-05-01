// ════════════════════════════════════════════════════════
// server/build.gradle
// ════════════════════════════════════════════════════════
/*
plugins {
    id 'org.springframework.boot' version '3.2.2'
    id 'io.spring.dependency-management' version '1.1.4'
    id 'java'
}
group = 'com.nexacity'
version = '1.0.0'
sourceCompatibility = '17'

repositories { mavenCentral() }

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-security'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    runtimeOnly    'org.postgresql:postgresql'
    implementation 'io.jsonwebtoken:jjwt-api:0.12.3'
    runtimeOnly    'io.jsonwebtoken:jjwt-impl:0.12.3'
    runtimeOnly    'io.jsonwebtoken:jjwt-jackson:0.12.3'
    implementation 'com.google.firebase:firebase-admin:9.2.0'
    compileOnly    'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
*/

// ════════════════════════════════════════════════════════
// JwtAuthFilter.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component @RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwt;

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }
        String token = header.substring(7);
        if (!jwt.isValid(token)) {
            chain.doFilter(req, res);
            return;
        }
        String userId = jwt.extractUserId(token);
        String role   = jwt.extractRole(token);

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
            new UserPrincipal(Long.parseLong(userId), role),
            null,
            List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        chain.doFilter(req, res);
    }
}

// ════════════════════════════════════════════════════════
// UserPrincipal.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.security;

import lombok.*;

@Data @AllArgsConstructor
public class UserPrincipal {
    private long   id;
    private String role;
}

// ════════════════════════════════════════════════════════
// OrderItem.java (JPA Entity)
// ════════════════════════════════════════════════════════
package com.nexacity.server.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="order_items") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="order_id") private Order order;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="product_id") private Product product;
    private String productTitle, productImageUrl, extras;
    private double unitPrice, itemTotal;
    private int    quantity;
}

// ════════════════════════════════════════════════════════
// Category.java (JPA Entity)
// ════════════════════════════════════════════════════════
package com.nexacity.server.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="categories") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Category {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    private String iconUrl, colorHex, module;
    private Long   parentId;
    @Builder.Default private int sortOrder = 0;
}

// ════════════════════════════════════════════════════════
// Request DTOs
// ════════════════════════════════════════════════════════
package com.nexacity.server.dto.request;

import lombok.Data;
import java.util.List;

@Data public class LoginRequest           { private String email, password; }
@Data public class RegisterRequest        { private String name, email, phone, password, role; }
@Data public class FirebaseAuthRequest    { private String firebaseToken; }
@Data public class RefreshRequest         { private String refreshToken; }
@Data public class ForgotPasswordRequest  { private String email; }
@Data public class ProductRequest         {
    private Long categoryId; private String title, description;
    private double price, oldPrice; private int stockCount;
    private List<String> imageUrls, tags;
    private double deliveryFee;
}
@Data public class CreateOrderRequest     {
    private String type, paymentMethod, promoCode;
    private Double deliveryFee;
    private List<OrderItemRequest> items;
}
@Data public class OrderItemRequest       { private long productId; private int quantity; private String extras; }
@Data public class StatusUpdateRequest    { private String status; }
@Data public class PaymentRequest         { private String method, cardToken; }
@Data public class UpdateProfileRequest   { private String name, phone, avatarUrl; }
@Data public class RideEstimateRequest    { private double fromLat, fromLng, toLat, toLng; }
@Data public class BookRideRequest        { private double fromLat, fromLng, toLat, toLng; private String fromAddress, toAddress, carClass; }
@Data public class RentalRequest          { private String title, description, type, rentalPeriod, city, address; private double pricePerNight, pricePerMonth, lat, lng, areaSqm; private int rooms, floor, totalFloors; private List<String> amenities, imageUrls; }
@Data public class RentalBookingRequest   { private long checkIn, checkOut; private String paymentMethod; private int guests; }
@Data public class BuyTicketRequest       { private String seat, section, paymentMethod; private int quantity; }
@Data public class ProgressRequest        { private int lessonNumber, progressPercent; }
@Data public class CommentRequest         { private String text; private long parentCommentId; }
@Data public class ReviewRequest          { private String targetType, text; private long targetId, orderId; private float rating; private List<String> images; }
@Data public class CreatePostRequest      { private String text, type; private List<String> mediaUrls; private boolean isPublic; }
@Data public class SendMessageRequest     { private String text, mediaUrl, type; }
@Data public class PromoRequest           { private String code, applicableTo; private double orderAmount; }
@Data public class RestaurantRequest      { private String name, description, cuisineType, logoUrl, bannerUrl, address, city; private double minOrderAmount, deliveryFee, lat, lng; private int deliveryTimeMin, deliveryTimeMax; }
