package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;


import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReqReturnOrder {
    private String receiverName;
    private String email;
    private String receiverAddress;
    private String receiverPhone;
    private String paymentMethod;
    private Long customerId;
    private Long promotionId;
    private double totalPrice;
    private String orderType;
    private Double totalPromotionValue;
    private long statusId;
    private Double returnFee;
    private String returnFeeType;
    private List<ReqReturnOderItem> orderItems;
}
