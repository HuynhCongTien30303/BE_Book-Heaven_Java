package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Data;

import java.time.Instant;

@Data
public class ResReportInventoryDetailItemDTO {
    private Long id;
    private Instant transactionDate;
    private String type;
    private String referenceType;
    private String referenceCode;
    private Long qtyBefore;
    private Long qtyChange;
    private Long qtyAfter;
    private Double price;
    private Double totalPrice;
    private String description;
}

