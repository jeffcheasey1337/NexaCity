// ════════════════════════════════════════════════════════
// Android: TicketValidationResult.java
// ════════════════════════════════════════════════════════
package com.nexacity.app.model;

public class TicketValidationResult {
    public long   ticketId;
    public String ticketCode;
    public String status;        // VALID | ALREADY_USED | NOT_FOUND | EXPIRED
    public String eventTitle;
    public String eventDate;
    public String venue;
    public String seat;
    public String section;
    public String holderName;
    public double price;
}

// ════════════════════════════════════════════════════════
// Android: добавить в NexaCityApi.java
// ════════════════════════════════════════════════════════
/*
// Валидация QR-кода билета
@POST("tickets/validate")
Call<ApiResponse<TicketValidationResult>> validateTicket(@Body TicketValidateRequest body);

// Или через GET параметр:
@GET("tickets/validate")
Call<ApiResponse<TicketValidationResult>> validateTicket(@Query("code") String code);
*/

// ════════════════════════════════════════════════════════
// Spring Boot: TicketController.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.controller;

import com.nexacity.server.dto.response.*;
import com.nexacity.server.entity.*;
import com.nexacity.server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketRepository  ticketRepo;
    private final UserRepository    userRepo;

    // ── GET /tickets — мои билеты ──────────────────────
    @GetMapping
    public ResponseEntity<ApiResponse<java.util.List<TicketDto>>> getMyTickets(
            Authentication auth) {
        long userId = Long.parseLong(auth.getName());
        var tickets = ticketRepo.findByUserIdOrderByPurchasedAtDesc(userId);
        var dtos = tickets.stream().map(TicketDto::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(dtos));
    }

    // ── GET /tickets/validate?code=xxx ─────────────────
    @GetMapping("/validate")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TicketValidationResultDto>> validate(
            @RequestParam String code) {

        var ticket = ticketRepo.findByTicketCode(code);
        if (ticket == null) {
            return ResponseEntity.ok(ApiResponse.error("Билет не найден"));
        }

        TicketValidationResultDto result = new TicketValidationResultDto();
        result.ticketId   = ticket.getId();
        result.ticketCode = ticket.getTicketCode();
        result.seat       = ticket.getSeat();
        result.section    = ticket.getSection();
        result.price      = ticket.getPrice().doubleValue();

        if (ticket.getUser() != null) {
            result.holderName = ticket.getUser().getName();
        }
        if (ticket.getEvent() != null) {
            result.eventTitle = ticket.getEvent().getTitle();
            result.venue      = ticket.getEvent().getVenue();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMMM, HH:mm",
                new java.util.Locale("ru"));
            result.eventDate  = ticket.getEvent().getEventDate().format(fmt);
        }

        switch (ticket.getStatus()) {
            case BOOKED -> {
                // Помечаем как использованный
                ticket.setStatus(Ticket.TicketStatus.USED);
                ticket.setUsedAt(LocalDateTime.now());
                ticketRepo.save(ticket);
                result.status = "VALID";
                return ResponseEntity.ok(ApiResponse.ok(result));
            }
            case USED -> {
                result.status = "ALREADY_USED";
                return ResponseEntity.ok(ApiResponse.error("Билет уже использован"));
            }
            case CANCELLED, REFUNDED -> {
                result.status = "CANCELLED";
                return ResponseEntity.ok(ApiResponse.error("Билет отменён"));
            }
        }

        return ResponseEntity.ok(ApiResponse.error("Неизвестный статус билета"));
    }

    // ── POST /events/{id}/tickets — покупка ────────────
    @PostMapping("/events/{eventId}/buy")
    public ResponseEntity<ApiResponse<TicketDto>> buyTicket(
            @PathVariable long eventId,
            @RequestBody BuyTicketRequest req,
            Authentication auth) {
        long userId = Long.parseLong(auth.getName());
        // Логика в EventService
        return ResponseEntity.ok(ApiResponse.error("Not implemented here"));
    }
}

// ════════════════════════════════════════════════════════
// TicketRepository.java — дополнение
// ════════════════════════════════════════════════════════
package com.nexacity.server.repository;

import com.nexacity.server.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByUserIdOrderByPurchasedAtDesc(Long userId);
    Ticket findByTicketCode(String code);
    int countByEventIdAndStatus(Long eventId, Ticket.TicketStatus status);
}

// ════════════════════════════════════════════════════════
// TicketValidationResultDto.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.dto.response;

import lombok.Data;

@Data
public class TicketValidationResultDto {
    public long   ticketId;
    public String ticketCode;
    public String status;
    public String eventTitle;
    public String eventDate;
    public String venue;
    public String seat;
    public String section;
    public String holderName;
    public double price;
}

// ════════════════════════════════════════════════════════
// Ticket.java — JPA Entity (если не было)
// ════════════════════════════════════════════════════════
package com.nexacity.server.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Ticket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")  private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id") private Event event;

    @Column(unique = true) private String ticketCode;
    private String seat, section;

    @Enumerated(EnumType.STRING)
    @Builder.Default private TicketStatus status = TicketStatus.BOOKED;

    private BigDecimal price;
    @Builder.Default private LocalDateTime purchasedAt = LocalDateTime.now();
    private LocalDateTime usedAt;

    public enum TicketStatus { BOOKED, USED, CANCELLED, REFUNDED }
}

// ════════════════════════════════════════════════════════
// TicketDto.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.dto.response;

import com.nexacity.server.entity.Ticket;
import lombok.Data;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Data
public class TicketDto {
    public long   id, userId, eventId;
    public String ticketCode, seat, section, status;
    public double price;
    public String eventTitle, eventDate, venue;
    public String purchasedAt;

    public static TicketDto from(Ticket t) {
        TicketDto d = new TicketDto();
        d.id         = t.getId();
        d.ticketCode = t.getTicketCode();
        d.seat       = t.getSeat();
        d.section    = t.getSection();
        d.status     = t.getStatus().name();
        d.price      = t.getPrice() != null ? t.getPrice().doubleValue() : 0;
        if (t.getUser()  != null) d.userId    = t.getUser().getId();
        if (t.getEvent() != null) {
            d.eventId    = t.getEvent().getId();
            d.eventTitle = t.getEvent().getTitle();
            d.venue      = t.getEvent().getVenue();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMMM, HH:mm",
                new Locale("ru"));
            d.eventDate  = t.getEvent().getEventDate().format(fmt);
        }
        if (t.getPurchasedAt() != null) {
            d.purchasedAt = t.getPurchasedAt().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        }
        return d;
    }
}
