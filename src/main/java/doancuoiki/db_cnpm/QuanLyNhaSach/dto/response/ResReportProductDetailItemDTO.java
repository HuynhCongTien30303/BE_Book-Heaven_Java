package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Data;

import java.time.Instant;

@Data
public class ResReportProductDetailItemDTO {
    private Long orderId;
    private String orderCode;
    private Instant orderDate;
    private String orderStatus;
    private Double qty;
    private Double totalRevenue;
    private Double totalCapitalPrice;
    private Double totalProfit;
}

