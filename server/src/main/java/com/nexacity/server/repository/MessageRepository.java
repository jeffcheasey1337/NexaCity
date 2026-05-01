package com.nexacity.server.repository;

import com.nexacity.server.entity.MessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<MessageEntity, Long> {

    List<MessageEntity> findByChatIdOrderByCreatedAtAsc(Long chatId);

    @Modifying
    @Query("""
        UPDATE MessageEntity m SET m.isRead = true
        WHERE m.chatId = :chatId
          AND m.senderId != :myId
          AND m.id <= :upToId
        """)
    void markReadUpTo(Long chatId, Long myId, Long upToId);

    @Query("SELECT COUNT(m) FROM MessageEntity m WHERE m.chatId = :chatId AND m.senderId != :myId AND m.isRead = false")
    int countUnread(Long chatId, Long myId);
}

// ════════════════════════════════════════════════════════
// MessageEntity.java (JPA) — если не был описан ранее
// ════════════════════════════════════════════════════════
package com.nexacity.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages", indexes = {
    @Index(name = "idx_messages_chat",   columnList = "chatId"),
    @Index(name = "idx_messages_sender", columnList = "senderId")
})
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class MessageEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private Long chatId;
    @Column(nullable = false) private Long senderId;

    @Column(columnDefinition = "TEXT")
    private String text;

    private String mediaUrl;

    @Builder.Default private String type = "TEXT";
    @Builder.Default private boolean isRead      = false;
    @Builder.Default private boolean isDelivered = false;

    private Long replyToId;
    private Long editedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
