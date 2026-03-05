package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
public class ReqNotificationDTO {
    private String title;
    private String content;
    private Long customerId;
    private String type;
    private Long orderId;

}
