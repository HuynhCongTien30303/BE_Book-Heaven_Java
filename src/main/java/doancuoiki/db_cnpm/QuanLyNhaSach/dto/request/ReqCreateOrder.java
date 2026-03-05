package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;


import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReqCreateOrder {
    private String receiverName;
    private String email;
    private String receiverAddress;
    private String receiverPhone;
    private String paymentMethod;
    private Long customerId;
    private Long promotionId;
    private double totalPrice;
    private String orderType;
    private String statusShipping;
    private List<ReqCreateOderItem> orderItems;
    private String note;
    private String paymentStatus;




}
