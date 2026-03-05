package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResOrderReportItem {
    private String key;
    private Double total;
    private Double totalDiscount;
    private Double totalAmount;
    private Double totalReturn;
    private Double totalCapitalPrice;
    private Double totalProfit;
    private Double netRevenue;
    private Integer totalOrder;
}
