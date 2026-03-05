package doancuoiki.db_cnpm.QuanLyNhaSach.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "chat_messages")
@Getter
@Setter
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "chat_room_id", nullable = false)
    private ChatRoom chatRoom;

    @Column(name = "sender_type", columnDefinition = "NVARCHAR(50)")
    private String senderType; // CUSTOMER, EMPLOYEE, ADMIN

    @Column(name = "sender_id")
    private Long senderId;

    @Column(name = "sender_name", columnDefinition = "NVARCHAR(255)")
    private String senderName;

    @Column(name = "message", columnDefinition = "NVARCHAR(2000)")
    private String message;

    @Column(name = "message_type", columnDefinition = "NVARCHAR(50)")
    private String messageType; // TEXT, IMAGE, FILE

    @Column(name = "file_url")
    private String fileUrl;

    @Column(name = "is_read")
    private Boolean isRead = false;

    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
        if (this.messageType == null) {
            this.messageType = "TEXT";
        }
    }
}
