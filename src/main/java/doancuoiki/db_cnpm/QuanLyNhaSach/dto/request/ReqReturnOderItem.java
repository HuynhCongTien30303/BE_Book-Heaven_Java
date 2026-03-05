package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReqReturnOderItem {
    private long productId;
    private int quantity;
    private long orderItemId;
}
