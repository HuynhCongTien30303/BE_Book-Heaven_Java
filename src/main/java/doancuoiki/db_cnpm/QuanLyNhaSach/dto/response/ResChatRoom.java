package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResChatRoom {
    private Long id;
    private Long customerId;
    private String customerName;
    private String customerAvatar;
    private Long assignedEmployeeId;
    private String assignedEmployeeName;
    private String status;
    private String lastMessage;
    private Instant lastMessageTime;
    private Integer unreadCountCustomer;
    private Integer unreadCountEmployee;
    private Instant createdAt;
    private Instant updatedAt;
    private List<ResChatMessage> messages;
}

