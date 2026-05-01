package com.nexacity.server.websocket;

import com.nexacity.server.entity.MessageEntity;
import com.nexacity.server.repository.MessageRepository;
import com.nexacity.server.repository.UserRepository;
import com.nexacity.server.websocket.handler.ChatWsController;
import com.nexacity.server.websocket.model.ChatMessage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatWsControllerTest {

    @Mock SimpMessagingTemplate    broker;
    @Mock MessageRepository        messageRepo;
    @Mock UserRepository           userRepo;
    @Mock SimpMessageHeaderAccessor headerAccessor;

    @InjectMocks ChatWsController controller;

    private Principal principal;

    @BeforeEach
    void setUp() {
        principal = () -> "42"; // userId = 42
        when(headerAccessor.getUser()).thenReturn(principal);
    }

    @Test
    @DisplayName("sendMessage — сохраняет в БД и рассылает в топик")
    void sendMessage_shouldPersistAndBroadcast() {
        // Arrange
        ChatMessage msg = ChatMessage.builder()
            .chatId(1L).text("Привет!").type("TEXT").build();

        MessageEntity saved = MessageEntity.builder()
            .id(100L).chatId(1L).senderId(42L)
            .text("Привет!").type("TEXT")
            .createdAt(LocalDateTime.now()).build();

        when(messageRepo.save(any(MessageEntity.class))).thenReturn(saved);
        when(userRepo.findById(42L)).thenReturn(Optional.empty());

        // Act
        controller.sendMessage(msg, headerAccessor);

        // Assert
        verify(messageRepo, times(1)).save(any(MessageEntity.class));
        verify(broker, times(1)).convertAndSend(
            eq("/topic/chat/1"),
            any()
        );
    }

    @Test
    @DisplayName("sendMessage — не отправляет если нет Principal")
    void sendMessage_withoutPrincipal_shouldSkip() {
        when(headerAccessor.getUser()).thenReturn(null);

        controller.sendMessage(
            ChatMessage.builder().chatId(1L).text("test").build(),
            headerAccessor
        );

        verify(messageRepo, never()).save(any());
        verify(broker, never()).convertAndSend(anyString(), any());
    }

    @Test
    @DisplayName("typing — рассылает typing event в топик")
    void typing_shouldBroadcastToTopic() {
        var event = new com.nexacity.server.websocket.model.TypingEvent();
        event.setChatId(1L); event.setTyping(true);

        controller.typing(event, headerAccessor);

        verify(broker).convertAndSend(eq("/topic/chat/1/typing"), any());
    }

    @Test
    @DisplayName("markRead — обновляет БД и уведомляет топик")
    void markRead_shouldUpdateDbAndNotify() {
        var event = new com.nexacity.server.websocket.model.ReadEvent(1L, 50L);

        controller.markRead(event, headerAccessor);

        verify(messageRepo).markReadUpTo(1L, 42L, 50L);
        verify(broker).convertAndSend(eq("/topic/chat/1/read"), any());
    }

    @Test
    @DisplayName("sendNotification — отправляет в личную очередь")
    void sendNotification_shouldSendToUser() {
        var payload = com.nexacity.server.websocket.model.NotificationPayload.builder()
            .type("ORDER").title("Заказ готов").body("Курьер в пути").build();

        controller.sendNotification("42", payload);

        verify(broker).convertAndSendToUser(eq("42"), eq("/queue/notifications"), any());
    }

    @Test
    @DisplayName("sendOrderStatus — пушит в личную очередь и публичный топик")
    void sendOrderStatus_shouldPushToBoth() {
        var payload = com.nexacity.server.websocket.model.OrderStatusPayload.builder()
            .orderId(10L).orderNumber("NC-00010").status("DELIVERING").build();

        controller.sendOrderStatus("42", payload);

        verify(broker).convertAndSendToUser(eq("42"), eq("/queue/order-status"), any());
        verify(broker).convertAndSend(eq("/topic/orders/10"), any());
    }
}
