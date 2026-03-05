package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import lombok.Data;

@Data
public class ReqReportDTO {
    private String startDate;
    private String endDate;
    private Long categoryId;
    private String type;
}
