package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Data;

@Data
public class ResReportInventoryItemDTO {
    private Long productId;
    private String productName;
    private Double openingStockQty;
    private Double openingStockValue;
    private Double importQty;
    private Double importValue;
    private Double exportQty;
    private Double exportValue;
    private Double closingStockQty;
    private Double closingStockValue;
}

