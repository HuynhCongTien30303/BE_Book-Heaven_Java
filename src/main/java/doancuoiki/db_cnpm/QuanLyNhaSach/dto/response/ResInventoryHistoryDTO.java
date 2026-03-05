package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResInventoryHistoryDTO {
    private long id;
    private String code;
    private String actionType;
    private long productId;
    private String productName;
    private long orderId;
    private long importReceiptId;
    private String type;
    private Long qtyStockBefore;
    private Long qtyChange;
    private Long qtyStockAfter;
    private Double price;
    private Double totalPrice;
    private String transactionDate;
}
