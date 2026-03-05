package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReqSendMessage {

    @NotNull(message = "Room ID không được để trống")
    private Long roomId;

    @NotBlank(message = "Message không được để trống")
    private String message;

    @NotBlank(message = "Sender type không được để trống")
    private String senderType; // CUSTOMER, EMPLOYEE, ADMIN

    @NotNull(message = "Sender ID không được để trống")
    private Long senderId;

    private String senderName;

    private String messageType; // TEXT, IMAGE, FILE

    private String fileUrl;
}

