package com.nexacity.server.service.email;

import com.nexacity.server.entity.User;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock JavaMailSender mailSender;
    @Mock TemplateEngine templateEngine;
    @Mock MimeMessage mimeMessage;

    @InjectMocks EmailService emailService;

    private User testUser;

    @BeforeEach
    void setUp() throws Exception {
        // Inject @Value fields вручную (в тестах Spring не запущен)
        var fromField = EmailService.class.getDeclaredField("from");
        fromField.setAccessible(true);
        fromField.set(emailService, "noreply@nexacity.ru");

        var baseUrlField = EmailService.class.getDeclaredField("baseUrl");
        baseUrlField.setAccessible(true);
        baseUrlField.set(emailService, "http://localhost:8080");

        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Алексей Иванов");
        testUser.setEmail("alexey@test.ru");

        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(templateEngine.process(anyString(), any(Context.class)))
            .thenReturn("<html><body>Test email</body></html>");
    }

    @Test
    @DisplayName("sendWelcome — отправляет письмо подтверждения")
    void sendWelcome_shouldSendEmail() {
        emailService.sendWelcome(testUser, "token-abc-123");

        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(any(MimeMessage.class));
        verify(templateEngine).process(eq("email/welcome"), any(Context.class));
    }

    @Test
    @DisplayName("sendPasswordReset — отправляет письмо со ссылкой сброса")
    void sendPasswordReset_shouldSendEmail() {
        emailService.sendPasswordReset(testUser, "reset-token-xyz");

        verify(mailSender).send(any(MimeMessage.class));
        verify(templateEngine).process(eq("email/password-reset"), any(Context.class));
    }

    @Test
    @DisplayName("sendOrderConfirmed — отправляет чек с позициями")
    void sendOrderConfirmed_shouldSendEmailWithItems() {
        var items = List.of(
            new EmailService.OrderItemLine("iPhone 15", 1, 89990.0),
            new EmailService.OrderItemLine("Чехол", 2, 990.0)
        );
        var data = new EmailService.OrderConfirmedData(
            42L, "NC-00042", "Маркетплейс",
            items, 91970.0, 149.0, 0.0, 92119.0,
            "Москва, ул. Ленина, 42", "Банковская карта"
        );

        emailService.sendOrderConfirmed(testUser, data);

        verify(mailSender).send(any(MimeMessage.class));

        // Проверяем что контекст содержал правильные данные
        ArgumentCaptor<Context> ctxCaptor = ArgumentCaptor.forClass(Context.class);
        verify(templateEngine).process(eq("email/order-confirmed"), ctxCaptor.capture());
        Context ctx = ctxCaptor.getValue();
        assert "NC-00042".equals(ctx.getVariable("orderNumber"));
        assert "Маркетплейс".equals(ctx.getVariable("orderType"));
    }

    @Test
    @DisplayName("sendOrderDelivered — отправляет письмо с NexaCoins")
    void sendOrderDelivered_shouldIncludeCoins() {
        emailService.sendOrderDelivered(testUser, "NC-00042", 42L, 92);

        ArgumentCaptor<Context> ctxCaptor = ArgumentCaptor.forClass(Context.class);
        verify(templateEngine).process(eq("email/order-delivered"), ctxCaptor.capture());
        assert (Integer) ctxCaptor.getValue().getVariable("coinsEarned") == 92;
    }

    @Test
    @DisplayName("sendOrderCancelled — отправляет письмо с причиной")
    void sendOrderCancelled_shouldIncludeReason() {
        emailService.sendOrderCancelled(testUser, "NC-00042", "Нет в наличии");

        ArgumentCaptor<Context> ctxCaptor = ArgumentCaptor.forClass(Context.class);
        verify(templateEngine).process(eq("email/order-cancelled"), ctxCaptor.capture());
        assert "Нет в наличии".equals(ctxCaptor.getValue().getVariable("reason"));
    }

    @Test
    @DisplayName("sendRideReceipt — отправляет чек поездки")
    void sendRideReceipt_shouldSendEmail() {
        var ride = new EmailService.RideReceiptData(
            "Ленина, 42", "Пушкина, 10",
            "Комфорт", "Дмитрий",
            5.2, 18, 349.0
        );
        emailService.sendRideReceipt(testUser, ride);

        verify(templateEngine).process(eq("email/ride-receipt"), any(Context.class));
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    @DisplayName("sendTicketConfirmation — отправляет билет с QR")
    void sendTicketConfirmation_shouldSendEmail() {
        var ticket = new EmailService.TicketData(
            100L, "Imagine Dragons", "22 июля, 20:00",
            "Лужники", "B-14", "NC-TKT-00100"
        );
        emailService.sendTicketConfirmation(testUser, ticket);

        verify(templateEngine).process(eq("email/ticket-confirmed"), any(Context.class));
    }

    @Test
    @DisplayName("sendPromo — отправляет промо-письмо")
    void sendPromo_shouldSendEmail() {
        var promo = new EmailService.PromoData(
            "Скидка на еду", "NEXA30", "30%",
            "31 июля 2025", "/food", "🎉 Скидка 30% на доставку еды!"
        );
        emailService.sendPromo(testUser, promo);

        verify(templateEngine).process(eq("email/promo"), any(Context.class));
    }

    @Test
    @DisplayName("sendCourseCertificate — отправляет сертификат")
    void sendCourseCertificate_shouldSendEmail() {
        var course = new EmailService.CourseCompletionData(
            "Android на Java", "15 июля 2025", 500, "cert-abc-123"
        );
        emailService.sendCourseCertificate(testUser, course);

        ArgumentCaptor<Context> ctxCaptor = ArgumentCaptor.forClass(Context.class);
        verify(templateEngine).process(eq("email/course-certificate"), ctxCaptor.capture());
        assert (Integer) ctxCaptor.getValue().getVariable("xpEarned") == 500;
    }

    @Test
    @DisplayName("Ошибка отправки — логируется, не падает")
    void sendEmail_whenMailFails_shouldNotThrow() {
        when(mailSender.createMimeMessage())
            .thenThrow(new RuntimeException("SMTP connection refused"));

        // Не должен бросать исключение — только логировать
        org.junit.jupiter.api.Assertions.assertDoesNotThrow(
            () -> emailService.sendWelcome(testUser, "token")
        );
    }
}
