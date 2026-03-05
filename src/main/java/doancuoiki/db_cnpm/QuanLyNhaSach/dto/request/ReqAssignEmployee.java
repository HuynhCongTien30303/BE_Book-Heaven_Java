package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReqAssignEmployee {

    @NotNull(message = "Room ID không được để trống")
    private Long roomId;

    @NotNull(message = "Employee Account ID không được để trống")
    private Long employeeAccountId;
}
