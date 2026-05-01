package com.nexacity.server.websocket.config;

import com.nexacity.server.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.socket.config.annotation.*;

import java.util.List;

// ════════════════════════════════════════════════════════
// WebSocketConfig.java — регистрация брокера и эндпоинтов
// ════════════════════════════════════════════════════════
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Встроенный брокер для топиков и очередей
        registry.enableSimpleBroker(
            "/topic",   // публичные — /topic/chat/{chatId}
            "/queue"    // личные   — /queue/notifications
        );
        // Префикс для обращений к @MessageMapping
        registry.setApplicationDestinationPrefixes("/app");
        // Префикс для личных сообщений через @SendToUser
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
            .setAllowedOriginPatterns("*")
            .withSockJS()                    // SockJS fallback для Android
                .setHeartbeatTime(25_000)    // 25 сек heartbeat
                .setDisconnectDelay(5_000);
    }
}

// ════════════════════════════════════════════════════════
// WebSocketAuthChannelInterceptor.java — JWT в CONNECT
// ════════════════════════════════════════════════════════
@Slf4j
@Configuration
@RequiredArgsConstructor
class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwt;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
            MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null) return message;

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (jwt.isValid(token)) {
                    String userId = jwt.extractUserId(token);
                    String role   = jwt.extractRole(token);
                    UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(
                            userId, null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))
                        );
                    accessor.setUser(auth);
                    log.debug("WS CONNECT authenticated: userId={}", userId);
                } else {
                    log.warn("WS CONNECT rejected: invalid JWT");
                    throw new org.springframework.security.access.AccessDeniedException("Invalid token");
                }
            }
        }
        return message;
    }
}

// ════════════════════════════════════════════════════════
// WebSocketChannelConfig.java — регистрация interceptor
// ════════════════════════════════════════════════════════
@Configuration
@RequiredArgsConstructor
class WebSocketChannelConfig implements WebSocketMessageBrokerConfigurer {

    private final WebSocketAuthChannelInterceptor interceptor;

    @Override
    public void configureClientInboundChannel(ChannelRegistration reg) {
        reg.interceptors(interceptor);
    }
}
