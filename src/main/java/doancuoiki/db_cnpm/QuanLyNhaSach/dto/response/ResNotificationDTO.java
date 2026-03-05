package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Data;

@Data
public class ResNotificationDTO {
    private Long id;
    private String title;
    private String content;
    private String seen;
    private String type;
    private ResCustomerSimpleDTO customer;
    private ResOrderDTO order;
}
