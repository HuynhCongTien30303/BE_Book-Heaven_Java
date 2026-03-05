package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Data;

@Data
public class ResShippingStatusDTO {
    private Long id;
    private String status;
    private String label;
    private String note;
    private String createdAt;
}
