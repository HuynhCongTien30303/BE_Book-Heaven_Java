package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResChatMessage {
    private Long id;
    private Long chatRoomId;
    private String senderType;
    private Long senderId;
    private String senderName;
    private String message;
    private String messageType;
    private String fileUrl;
    private Boolean isRead;
    private Instant createdAt;
}

