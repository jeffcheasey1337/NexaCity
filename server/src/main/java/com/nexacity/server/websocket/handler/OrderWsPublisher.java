package com.nexacity.server.websocket.handler;

import com.nexacity.server.entity.Order;
import com.nexacity.server.event.OrderStatusChangedEvent;
import com.nexacity.server.websocket.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

// ════════════════════════════════════════════════════════
// OrderWsPublisher — публикует в WS при смене статуса
// ════════════════════════════════════════════════════════
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderWsPublisher {

    private final ChatWsController wsController;

    @Async
    @EventListener
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        Order order = event.order();
        String userId = String.valueOf(order.getUser().getId());

        OrderStatusPayload payload = OrderStatusPayload.builder()
            .orderId(order.getId())
            .orderNumber(order.getOrderNumber())
            .status(order.getStatus().name())
            .statusLabel(statusLabel(order.getStatus()))
            .build();

        wsController.sendOrderStatus(userId, payload);

        // Если заказ подтверждён — слать уведомление
        if (order.getStatus() == Order.OrderStatus.CONFIRMED
         || order.getStatus() == Order.OrderStatus.DELIVERING
         || order.getStatus() == Order.OrderStatus.DONE) {

            NotificationPayload notif = NotificationPayload.builder()
                .type("ORDER")
                .title("Заказ #" + order.getOrderNumber())
                .body(statusLabel(order.getStatus()))
                .deepLink("nexacity://app/orders/" + order.getId())
                .createdAt(java.time.LocalDateTime.now())
                .build();

            wsController.sendNotification(userId, notif);
        }

        log.info("WS order status pushed: orderId={} status={} userId={}",
            order.getId(), order.getStatus(), userId);
    }

    private String statusLabel(Order.OrderStatus s) {
        return switch (s) {
            case PENDING    -> "Ожидает подтверждения";
            case CONFIRMED  -> "Заказ подтверждён ✅";
            case PREPARING  -> "Готовится 🍳";
            case DELIVERING -> "Курьер в пути 🚴";
            case DONE       -> "Доставлено 📦";
            case CANCELLED  -> "Отменён ❌";
        };
    }
}

// ════════════════════════════════════════════════════════
// ChatRoomService — REST-уровень управления чатами
// ════════════════════════════════════════════════════════
@Slf4j
@Service
@RequiredArgsConstructor
class ChatRoomService {

    private final com.nexacity.server.repository.MessageRepository messageRepo;

    /**
     * История сообщений чата (для REST /api/v1/chats/{id}/messages).
     * WebSocket доставляет новые сообщения в реальном времени.
     */
    public java.util.List<com.nexacity.server.entity.MessageEntity> getHistory(Long chatId) {
        return messageRepo.findByChatIdOrderByCreatedAtAsc(chatId);
    }

    /** Кол-во непрочитанных в чате */
    public int unreadCount(Long chatId, Long myId) {
        return messageRepo.countUnread(chatId, myId);
    }

    /** Отправить системное сообщение (заказ, статус поездки) */
    public com.nexacity.server.entity.MessageEntity sendSystemMessage(
            Long chatId, Long senderId, String text, String type) {
        var msg = com.nexacity.server.entity.MessageEntity.builder()
            .chatId(chatId).senderId(senderId)
            .text(text).type(type)
            .createdAt(java.time.LocalDateTime.now())
            .build();
        return messageRepo.save(msg);
    }
}
