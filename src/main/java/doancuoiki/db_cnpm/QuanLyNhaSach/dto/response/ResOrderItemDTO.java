package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
public class ResOrderItemDTO {
    private long id;
    private long quantity;
    private double price;
    private double totalPrice;
    private Double capitalPrice;
    private Double totalCapitalPrice;
    private Double returnQty;
    private ResProductSimpleDTO product;
}
