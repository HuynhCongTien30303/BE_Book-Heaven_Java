package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ReqUpdateExportReceipt {
    private Long id;
    private String reason;
    private String recipient;
    private double totalPrice;
    private List<ReqCreateExportReceiptItem> exportReceiptItems = new ArrayList<>();
}

