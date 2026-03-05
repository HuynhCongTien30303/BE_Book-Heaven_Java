package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReqStatisticalDTO {
    private String startDate;
    private String endDate;
}
