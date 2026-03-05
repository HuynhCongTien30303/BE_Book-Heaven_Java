package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Data;

@Data
public class ResExportReceiptDetailDTO {

    private long id;
    private int quantity;
    private double price;
    private double totalPrice;
    private String note;
    private ResProductSimpleDTO product;
}

