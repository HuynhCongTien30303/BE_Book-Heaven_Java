package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReqCreateExportReceiptItem {
    private Long productId;
    private int quantity;
    private double totalPrice;
    private String note;
}

