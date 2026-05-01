package com.nexacity.server.websocket.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import java.time.LocalDateTime;

// ════════════════════════════════════════════════════════
// ChatMessage — входящее сообщение от клиента
// ════════════════════════════════════════════════════════
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ChatMessage {
    private Long   chatId;
    private String text;
    private String type;        // TEXT | IMAGE | FILE | LOCATION | ORDER_CARD
    private String mediaUrl;
    private Long   replyToId;   // для ответов на сообщения
}

// ════════════════════════════════════════════════════════
// ChatMessageResponse — исходящее сообщение подписчикам
// ════════════════════════════════════════════════════════
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ChatMessageResponse {
    private Long   id;
    private Long   chatId;
    private Long   senderId;
    private String senderName;
    private String senderAvatarUrl;
    private String text;
    private String type;
    private String mediaUrl;
    private Long   replyToId;
    private boolean isRead;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
}

// ════════════════════════════════════════════════════════
// TypingEvent — печатает / перестал печатать
// ════════════════════════════════════════════════════════
@Data @NoArgsConstructor @AllArgsConstructor
public class TypingEvent {
    private Long    chatId;
    private Long    userId;
    private String  userName;
    private boolean isTyping;
}

// ════════════════════════════════════════════════════════
// ReadEvent — отметить сообщения прочитанными
// ════════════════════════════════════════════════════════
@Data @NoArgsConstructor @AllArgsConstructor
public class ReadEvent {
    private Long chatId;
    private Long lastReadMessageId;
}

// ════════════════════════════════════════════════════════
// PresenceEvent — пользователь онлайн / оффлайн
// ════════════════════════════════════════════════════════
@Data @NoArgsConstructor @AllArgsConstructor
public class PresenceEvent {
    private Long    userId;
    private boolean online;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastSeen;
}

// ════════════════════════════════════════════════════════
// NotificationPayload — личные уведомления
// ════════════════════════════════════════════════════════
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationPayload {
    private String type;      // ORDER | TAXI | CHAT | PROMO | SOCIAL
    private String title;
    private String body;
    private String deepLink;
    private Object data;      // доп. данные специфичные для типа
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
}

// ════════════════════════════════════════════════════════
// OrderStatusPayload — обновление статуса заказа
// ════════════════════════════════════════════════════════
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderStatusPayload {
    private Long   orderId;
    private String orderNumber;
    private String status;
    private String statusLabel;
    private String courierName;
    private Double courierLat;
    private Double courierLng;
    private Integer etaMinutes;
}

// ════════════════════════════════════════════════════════
// RideStatusPayload — обновление статуса такси
// ════════════════════════════════════════════════════════
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RideStatusPayload {
    private Long   rideId;
    private String status;
    private String driverName;
    private Double driverLat;
    private Double driverLng;
    private String carModel;
    private String carPlate;
    private Integer etaMinutes;
}
