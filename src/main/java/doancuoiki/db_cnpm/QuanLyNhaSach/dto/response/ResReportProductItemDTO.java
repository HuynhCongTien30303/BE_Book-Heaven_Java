package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Data;

@Data
public class ResReportProductItemDTO {
    private Long productId;
    private String productName;
    private Double qtySale;
    private Double totalRevenue;
    private Double qtyReturn;
    private Double totalReturn;
    private Double totalNetRevenue;
    private Double totalCapitalPrice;
    private Double totalProfit;
    private Double rate;
}
