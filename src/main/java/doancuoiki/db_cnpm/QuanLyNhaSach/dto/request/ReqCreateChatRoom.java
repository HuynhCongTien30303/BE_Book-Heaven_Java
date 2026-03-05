package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReqCreateChatRoom {

    @NotNull(message = "Account ID không được để trống")
    private Long accountId;

    private Long assignedEmployeeId;
}
