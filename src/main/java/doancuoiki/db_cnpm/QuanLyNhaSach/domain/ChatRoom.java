package doancuoiki.db_cnpm.QuanLyNhaSach.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "chat_rooms")
@Getter
@Setter
public class ChatRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "assigned_employee_id")
    private Employee assignedEmployee;

    @Column(name = "status", columnDefinition = "NVARCHAR(50)")
    private String status; // OPEN, ACTIVE, CLOSED

    @Column(name = "last_message", columnDefinition = "NVARCHAR(500)")
    private String lastMessage;

    @Column(name = "last_message_time")
    private Instant lastMessageTime;

    @Column(name = "unread_count_customer")
    private Integer unreadCountCustomer = 0;

    @Column(name = "unread_count_employee")
    private Integer unreadCountEmployee = 0;

    private Instant createdAt;
    private Instant updatedAt;

    @OneToMany(mappedBy = "chatRoom", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ChatMessage> messages;

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        if (this.status == null) {
            this.status = "OPEN";
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }
}

