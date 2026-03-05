package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReqReturnImportReceiptItem {
    private Long productId;
    private Long supplierId;
    private Integer quantity;
    private Long importReceiptDetailId;
}
