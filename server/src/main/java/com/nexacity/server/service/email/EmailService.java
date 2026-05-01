package com.nexacity.server.service.email;

import com.nexacity.server.model.OrderModel;
import com.nexacity.server.entity.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${nexacity.mail.from}")
    private String from;

    @Value("${nexacity.mail.base-url}")
    private String baseUrl;

    // ──────────────────────────────────────────────
    // 1. Подтверждение регистрации
    // ──────────────────────────────────────────────
    @Async
    public void sendWelcome(User user, String confirmToken) {
        Context ctx = new Context(new Locale("ru"));
        ctx.setVariable("name",         user.getName());
        ctx.setVariable("confirmUrl",   baseUrl + "/auth/confirm?token=" + confirmToken);
        ctx.setVariable("year",         java.time.Year.now().getValue());

        send(user.getEmail(), "Добро пожаловать в NexaCity!", "welcome", ctx);
    }

    // ──────────────────────────────────────────────
    // 2. Сброс пароля
    // ──────────────────────────────────────────────
    @Async
    public void sendPasswordReset(User user, String resetToken) {
        Context ctx = new Context(new Locale("ru"));
        ctx.setVariable("name",      user.getName());
        ctx.setVariable("resetUrl",  baseUrl + "/auth/reset-password?token=" + resetToken);
        ctx.setVariable("expiresIn", "30 минут");
        ctx.setVariable("year",      java.time.Year.now().getValue());

        send(user.getEmail(), "Сброс пароля NexaCity", "password-reset", ctx);
    }

    // ──────────────────────────────────────────────
    // 3. Заказ подтверждён
    // ──────────────────────────────────────────────
    @Async
    public void sendOrderConfirmed(User user, OrderConfirmedData order) {
        Context ctx = new Context(new Locale("ru"));
        ctx.setVariable("name",         user.getName());
        ctx.setVariable("orderNumber",  order.orderNumber());
        ctx.setVariable("orderType",    order.typeLabel());
        ctx.setVariable("items",        order.items());
        ctx.setVariable("itemsTotal",   order.itemsTotal());
        ctx.setVariable("deliveryFee",  order.deliveryFee());
        ctx.setVariable("discount",     order.discount());
        ctx.setVariable("total",        order.total());
        ctx.setVariable("address",      order.address());
        ctx.setVariable("paymentMethod",order.paymentMethod());
        ctx.setVariable("trackUrl",     baseUrl + "/orders/" + order.orderId());
        ctx.setVariable("year",         java.time.Year.now().getValue());

        send(user.getEmail(),
             "Заказ #" + order.orderNumber() + " подтверждён ✅",
             "order-confirmed", ctx);
    }

    // ──────────────────────────────────────────────
    // 4. Заказ доставлен
    // ──────────────────────────────────────────────
    @Async
    public void sendOrderDelivered(User user, String orderNumber, long orderId, int coinsEarned) {
        Context ctx = new Context(new Locale("ru"));
        ctx.setVariable("name",        user.getName());
        ctx.setVariable("orderNumber", orderNumber);
        ctx.setVariable("coinsEarned", coinsEarned);
        ctx.setVariable("reviewUrl",   baseUrl + "/orders/" + orderId + "/review");
        ctx.setVariable("year",        java.time.Year.now().getValue());

        send(user.getEmail(),
             "Заказ #" + orderNumber + " доставлен 📦",
             "order-delivered", ctx);
    }

    // ──────────────────────────────────────────────
    // 5. Заказ отменён
    // ──────────────────────────────────────────────
    @Async
    public void sendOrderCancelled(User user, String orderNumber, String reason) {
        Context ctx = new Context(new Locale("ru"));
        ctx.setVariable("name",        user.getName());
        ctx.setVariable("orderNumber", orderNumber);
        ctx.setVariable("reason",      reason);
        ctx.setVariable("supportUrl",  baseUrl + "/support");
        ctx.setVariable("year",        java.time.Year.now().getValue());

        send(user.getEmail(),
             "Заказ #" + orderNumber + " отменён",
             "order-cancelled", ctx);
    }

    // ──────────────────────────────────────────────
    // 6. Уведомление о такси
    // ──────────────────────────────────────────────
    @Async
    public void sendRideReceipt(User user, RideReceiptData ride) {
        Context ctx = new Context(new Locale("ru"));
        ctx.setVariable("name",        user.getName());
        ctx.setVariable("from",        ride.fromAddress());
        ctx.setVariable("to",          ride.toAddress());
        ctx.setVariable("carClass",    ride.carClass());
        ctx.setVariable("driverName",  ride.driverName());
        ctx.setVariable("distance",    ride.distanceKm());
        ctx.setVariable("duration",    ride.durationMin());
        ctx.setVariable("price",       ride.price());
        ctx.setVariable("year",        java.time.Year.now().getValue());

        send(user.getEmail(), "Чек поездки NexaCity", "ride-receipt", ctx);
    }

    // ──────────────────────────────────────────────
    // 7. Купленный билет
    // ──────────────────────────────────────────────
    @Async
    public void sendTicketConfirmation(User user, TicketData ticket) {
        Context ctx = new Context(new Locale("ru"));
        ctx.setVariable("name",        user.getName());
        ctx.setVariable("eventTitle",  ticket.eventTitle());
        ctx.setVariable("eventDate",   ticket.eventDate());
        ctx.setVariable("venue",       ticket.venue());
        ctx.setVariable("seat",        ticket.seat());
        ctx.setVariable("ticketCode",  ticket.ticketCode());
        ctx.setVariable("qrImageUrl",  baseUrl + "/tickets/" + ticket.ticketId() + "/qr.png");
        ctx.setVariable("year",        java.time.Year.now().getValue());

        send(user.getEmail(),
             "Ваш билет на " + ticket.eventTitle(),
             "ticket-confirmed", ctx);
    }

    // ──────────────────────────────────────────────
    // 8. Промо-акция / специальное предложение
    // ──────────────────────────────────────────────
    @Async
    public void sendPromo(User user, PromoData promo) {
        Context ctx = new Context(new Locale("ru"));
        ctx.setVariable("name",        user.getName());
        ctx.setVariable("promoTitle",  promo.title());
        ctx.setVariable("promoCode",   promo.code());
        ctx.setVariable("discount",    promo.discountLabel());
        ctx.setVariable("validUntil",  promo.validUntil());
        ctx.setVariable("ctaUrl",      baseUrl + promo.ctaPath());
        ctx.setVariable("year",        java.time.Year.now().getValue());

        send(user.getEmail(), promo.emailSubject(), "promo", ctx);
    }

    // ──────────────────────────────────────────────
    // 9. Завершение курса + сертификат
    // ──────────────────────────────────────────────
    @Async
    public void sendCourseCertificate(User user, CourseCompletionData course) {
        Context ctx = new Context(new Locale("ru"));
        ctx.setVariable("name",          user.getName());
        ctx.setVariable("courseTitle",   course.title());
        ctx.setVariable("completedDate", course.completedDate());
        ctx.setVariable("xpEarned",      course.xpEarned());
        ctx.setVariable("certUrl",       baseUrl + "/certificates/" + course.certId());
        ctx.setVariable("year",          java.time.Year.now().getValue());

        send(user.getEmail(),
             "Сертификат: " + course.title() + " 🎓",
             "course-certificate", ctx);
    }

    // ──────────────────────────────────────────────
    // Внутренний метод отправки
    // ──────────────────────────────────────────────
    private void send(String to, String subject, String template, Context ctx) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from, "NexaCity");
            helper.setTo(to);
            helper.setSubject(subject);
            String html = templateEngine.process("email/" + template, ctx);
            helper.setText(html, true);
            mailSender.send(message);
            log.info("Email sent: template={} to={}", template, to);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            log.error("Failed to send email template={} to={}: {}", template, to, e.getMessage());
        }
    }

    // ──────────────────────────────────────────────
    // Data records (вместо отдельных DTO классов)
    // ──────────────────────────────────────────────
    public record OrderConfirmedData(
        long orderId, String orderNumber, String typeLabel,
        java.util.List<OrderItemLine> items,
        double itemsTotal, double deliveryFee, double discount, double total,
        String address, String paymentMethod
    ) {}

    public record OrderItemLine(String title, int quantity, double price) {}

    public record RideReceiptData(
        String fromAddress, String toAddress, String carClass,
        String driverName, double distanceKm, int durationMin, double price
    ) {}

    public record TicketData(
        long ticketId, String eventTitle, String eventDate,
        String venue, String seat, String ticketCode
    ) {}

    public record PromoData(
        String title, String code, String discountLabel,
        String validUntil, String ctaPath, String emailSubject
    ) {}

    public record CourseCompletionData(
        String title, String completedDate, int xpEarned, String certId
    ) {}
}
