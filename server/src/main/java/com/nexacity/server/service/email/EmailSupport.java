// ════════════════════════════════════════════════════════
// EmailConfig.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.config.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.templatemode.TemplateMode;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Configuration
public class EmailConfig {

    @Value("${spring.mail.host}")        private String host;
    @Value("${spring.mail.port}")        private int port;
    @Value("${spring.mail.username}")    private String username;
    @Value("${spring.mail.password}")    private String password;

    @Bean
    public JavaMailSender mailSender() {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(host);
        sender.setPort(port);
        sender.setUsername(username);
        sender.setPassword(password);

        Properties props = sender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth",           "true");
        props.put("mail.smtp.starttls.enable","true");
        props.put("mail.smtp.ssl.trust",      host);
        props.put("mail.debug",               "false");
        return sender;
    }

    @Bean
    public SpringResourceTemplateResolver emailTemplateResolver() {
        SpringResourceTemplateResolver resolver = new SpringResourceTemplateResolver();
        resolver.setPrefix("classpath:/templates/email/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resolver.setOrder(1);
        resolver.setCheckExistence(true);
        return resolver;
    }

    @Bean
    public SpringTemplateEngine templateEngine(
            SpringResourceTemplateResolver emailTemplateResolver) {
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.addTemplateResolver(emailTemplateResolver);
        engine.setEnableSpringELCompiler(true);
        return engine;
    }
}

// ════════════════════════════════════════════════════════
// PasswordResetService.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.service.email;

import com.nexacity.server.entity.User;
import com.nexacity.server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final UserRepository   userRepo;
    private final EmailService     emailService;
    private final PasswordEncoder  encoder;
    private final RedisTemplate<String, String> redis;

    private static final String PREFIX = "pwd_reset:";
    private static final Duration TTL  = Duration.ofMinutes(30);

    /** Шаг 1: создать токен и отправить письмо */
    @Transactional
    public void requestReset(String email) {
        User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        String token = UUID.randomUUID().toString();
        redis.opsForValue().set(PREFIX + token, String.valueOf(user.getId()), TTL);

        emailService.sendPasswordReset(user, token);
        log.info("Password reset requested for {}", email);
    }

    /** Шаг 2: применить новый пароль */
    @Transactional
    public void resetPassword(String token, String newPassword) {
        String raw = redis.opsForValue().get(PREFIX + token);
        if (raw == null) throw new RuntimeException("Токен истёк или недействителен");

        long userId = Long.parseLong(raw);
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        user.setPasswordHash(encoder.encode(newPassword));
        userRepo.save(user);
        redis.delete(PREFIX + token);
        log.info("Password reset completed for userId={}", userId);
    }
}

// ════════════════════════════════════════════════════════
// EmailConfirmationService.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.service.email;

import com.nexacity.server.entity.User;
import com.nexacity.server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailConfirmationService {

    private final UserRepository   userRepo;
    private final EmailService     emailService;
    private final RedisTemplate<String, String> redis;

    private static final String PREFIX = "email_confirm:";
    private static final Duration TTL  = Duration.ofDays(3);

    /** Отправить письмо подтверждения */
    public void sendConfirmation(User user) {
        String token = UUID.randomUUID().toString();
        redis.opsForValue().set(PREFIX + token, String.valueOf(user.getId()), TTL);
        emailService.sendWelcome(user, token);
    }

    /** Подтвердить email по токену */
    @Transactional
    public void confirm(String token) {
        String raw = redis.opsForValue().get(PREFIX + token);
        if (raw == null) throw new RuntimeException("Ссылка недействительна или истекла");

        long userId = Long.parseLong(raw);
        userRepo.findById(userId).ifPresent(user -> {
            user.setVerified(true);
            userRepo.save(user);
            redis.delete(PREFIX + token);
            log.info("Email confirmed for userId={}", userId);
        });
    }
}

// ════════════════════════════════════════════════════════
// OrderEmailListener.java  — слушатель Spring Events
// ════════════════════════════════════════════════════════
package com.nexacity.server.service.email;

import com.nexacity.server.entity.Order;
import com.nexacity.server.entity.User;
import com.nexacity.server.event.OrderStatusChangedEvent;
import com.nexacity.server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEmailListener {

    private final EmailService emailService;

    @Async
    @EventListener
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        Order order = event.order();
        User  user  = order.getUser();

        switch (order.getStatus()) {
            case CONFIRMED -> emailService.sendOrderConfirmed(user, toData(order));
            case DONE      -> emailService.sendOrderDelivered(
                                user, order.getOrderNumber(), order.getId(),
                                (int)(order.getTotalAmount() * 0.01));
            case CANCELLED -> emailService.sendOrderCancelled(
                                user, order.getOrderNumber(), "Отменён по запросу");
            default        -> {} // остальные статусы — без письма
        }
    }

    private EmailService.OrderConfirmedData toData(Order o) {
        List<EmailService.OrderItemLine> lines = o.getItems() == null
            ? List.of()
            : o.getItems().stream()
                .map(i -> new EmailService.OrderItemLine(
                    i.getProductTitle(), i.getQuantity(), i.getUnitPrice()))
                .toList();

        String address = o.getAddress() != null
            ? o.getAddress().getCity() + ", " + o.getAddress().getStreet()
                + " " + o.getAddress().getBuilding()
            : "—";

        String payment = o.getPaymentMethod() != null
            ? switch (o.getPaymentMethod()) {
                case CARD       -> "Банковская карта";
                case CASH       -> "Наличные";
                case NEXACOINS  -> "NexaCoins";
                case SBERPAY    -> "SberPay";
            }
            : "—";

        String typeLabel = switch (o.getType()) {
            case FOOD   -> "Доставка еды";
            case MARKET -> "Маркетплейс";
            case TAXI   -> "Такси";
            case EVENT  -> "Билеты";
        };

        return new EmailService.OrderConfirmedData(
            o.getId(), o.getOrderNumber(), typeLabel,
            lines, o.getItemsTotal(), o.getDeliveryFee(),
            o.getDiscount(), o.getTotalAmount(),
            address, payment
        );
    }
}

// ════════════════════════════════════════════════════════
// OrderStatusChangedEvent.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.event;

import com.nexacity.server.entity.Order;

public record OrderStatusChangedEvent(Order order) {}
