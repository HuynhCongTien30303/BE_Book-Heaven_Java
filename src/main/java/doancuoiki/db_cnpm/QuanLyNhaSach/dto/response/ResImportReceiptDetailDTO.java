package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ImportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Supply;
import jakarta.persistence.*;
import lombok.Data;

@Data
public class ResImportReceiptDetailDTO {

    private long id;
    private int quantity;
    private double price;
    private double totalPrice;
    private Double returnQty;
    private ResSupplyDTO supply;




}
