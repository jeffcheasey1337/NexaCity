package com.nexacity.server.websocket.handler;

import com.nexacity.server.entity.MessageEntity;
import com.nexacity.server.repository.MessageRepository;
import com.nexacity.server.repository.UserRepository;
import com.nexacity.server.websocket.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.*;

import java.security.Principal;
import java.time.LocalDateTime;

// ════════════════════════════════════════════════════════
// ChatWsController — обработка чат-событий
// ════════════════════════════════════════════════════════
@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatWsController {

    private final SimpMessagingTemplate broker;
    private final MessageRepository     messageRepo;
    private final UserRepository        userRepo;

    // ── Отправить сообщение ─────────────────────────────
    // Клиент: stompClient.send("/app/chat.send", {}, JSON)
    // Все подписчики /topic/chat/{chatId} получают ответ
    @MessageMapping("/chat.send")
    public void sendMessage(
            @Payload ChatMessage msg,
            SimpMessageHeaderAccessor headerAccessor) {

        Principal principal = headerAccessor.getUser();
        if (principal == null) return;
        long senderId = Long.parseLong(principal.getName());

        // Сохранить в БД
        var entity = MessageEntity.builder()
            .chatId(msg.getChatId())
            .senderId(senderId)
            .text(msg.getText())
            .type(msg.getType() != null ? msg.getType() : "TEXT")
            .mediaUrl(msg.getMediaUrl())
            .isRead(false)
            .createdAt(LocalDateTime.now())
            .build();
        entity = messageRepo.save(entity);

        // Подготовить ответ
        var user = userRepo.findById(senderId).orElse(null);
        ChatMessageResponse response = ChatMessageResponse.builder()
            .id(entity.getId())
            .chatId(msg.getChatId())
            .senderId(senderId)
            .senderName(user != null ? user.getName() : "Unknown")
            .senderAvatarUrl(user != null ? user.getAvatarUrl() : null)
            .text(msg.getText())
            .type(entity.getType())
            .mediaUrl(entity.getMediaUrl())
            .replyToId(msg.getReplyToId())
            .isRead(false)
            .createdAt(entity.getCreatedAt())
            .build();

        // Broadcast всем участникам чата
        broker.convertAndSend("/topic/chat/" + msg.getChatId(), response);
        log.debug("Message sent: chatId={} senderId={}", msg.getChatId(), senderId);
    }

    // ── Typing indicator ────────────────────────────────
    // Клиент: stompClient.send("/app/chat.typing", {}, JSON)
    @MessageMapping("/chat.typing")
    public void typing(
            @Payload TypingEvent event,
            SimpMessageHeaderAccessor headerAccessor) {

        Principal principal = headerAccessor.getUser();
        if (principal == null) return;
        event.setUserId(Long.parseLong(principal.getName()));

        // Отправить всем КРОМЕ отправителя
        broker.convertAndSend(
            "/topic/chat/" + event.getChatId() + "/typing",
            event
        );
    }

    // ── Прочитано ───────────────────────────────────────
    // Клиент: stompClient.send("/app/chat.read", {}, JSON)
    @MessageMapping("/chat.read")
    public void markRead(
            @Payload ReadEvent event,
            SimpMessageHeaderAccessor headerAccessor) {

        Principal principal = headerAccessor.getUser();
        if (principal == null) return;
        long userId = Long.parseLong(principal.getName());

        messageRepo.markReadUpTo(event.getChatId(), userId, event.getLastReadMessageId());

        // Уведомить собеседника что его сообщения прочитаны
        broker.convertAndSend(
            "/topic/chat/" + event.getChatId() + "/read",
            new ReadEvent(event.getChatId(), event.getLastReadMessageId())
        );
    }

    // ── Личное уведомление (только этому пользователю) ──
    // broker.convertAndSendToUser(userId, "/queue/notifications", payload)
    public void sendNotification(String userId, NotificationPayload payload) {
        broker.convertAndSendToUser(userId, "/queue/notifications", payload);
    }

    // ── Обновление статуса заказа ───────────────────────
    public void sendOrderStatus(String userId, OrderStatusPayload payload) {
        broker.convertAndSendToUser(userId, "/queue/order-status", payload);
        // + публичный топик (для курьерской панели)
        broker.convertAndSend("/topic/orders/" + payload.getOrderId(), payload);
    }

    // ── Обновление такси ────────────────────────────────
    public void sendRideStatus(String userId, RideStatusPayload payload) {
        broker.convertAndSendToUser(userId, "/queue/ride-status", payload);
        broker.convertAndSend("/topic/rides/" + payload.getRideId(), payload);
    }
}

// ════════════════════════════════════════════════════════
// PresenceController — онлайн/оффлайн статус
// ════════════════════════════════════════════════════════
@Slf4j
@Controller
@RequiredArgsConstructor
class PresenceController {

    private final SimpMessagingTemplate broker;
    private final UserRepository        userRepo;

    @EventListener
    public void onConnected(SessionConnectedEvent event) {
        Principal user = event.getUser();
        if (user == null) return;
        long userId = Long.parseLong(user.getName());
        log.info("WS connected: userId={}", userId);

        var presence = new PresenceEvent(userId, true, LocalDateTime.now());
        // Публикуем в личную очередь каждого из друзей/участников чатов
        // Упрощённо — broadcast в общий топик присутствия
        broker.convertAndSend("/topic/presence", presence);
    }

    @EventListener
    public void onDisconnected(SessionDisconnectEvent event) {
        Principal user = event.getUser();
        if (user == null) return;
        long userId = Long.parseLong(user.getName());
        log.info("WS disconnected: userId={}", userId);

        var presence = new PresenceEvent(userId, false, LocalDateTime.now());
        broker.convertAndSend("/topic/presence", presence);
    }
}
