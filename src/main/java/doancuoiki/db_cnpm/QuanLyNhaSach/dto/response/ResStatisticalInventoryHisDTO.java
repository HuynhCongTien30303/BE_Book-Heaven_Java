package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResStatisticalInventoryHisDTO {
    private Double openingValue;
    private Long openingQty;
    private Double importValue;
    private Long importQty;
    private Double exportValue;
    private Long exportQty;
    private Double closingValue;
    private Long closingQty;
}
