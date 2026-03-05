package doancuoiki.db_cnpm.QuanLyNhaSach.dto.ViewDB;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SoldProductDTO {
    private Long productId;
    private String productName;
    private Long totalQuantity;
    private Double totalPrice;
    private String thumbnail;
    private Long sold;
}
