package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;


import com.fasterxml.jackson.annotation.JsonIgnore;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.*;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
public class ResOrderDTO {

    private Long id;

    private String code;

    private String type;

    private Double totalPrice;

    private String receiverEmail;


    private String receiverName;

    private Double totalPromotionValue;

    private Double returnFee;
    private String returnFeeType;
    private Double totalRefundAmount;


    private String receiverAddress;
    private String receiverPhone;

    private String paymentMethod;

    private String paymentStatus;

    private String status;



    private String vnpTxnRef;

    private String createdBy;
    private String updatedBy;
    private Instant createdAt;
    private Instant updatedAt;

    private ResCustomerSimpleDTO customer;


    private List<ResOrderItemDTO> orderItems = new ArrayList<>();


    private List<ResOrderShippingEventDTO> orderShippingEvents = new ArrayList<>();


    private Promotion promotion;

    private List<ResOrderDTO> returnOrders = new ArrayList<>();


    private Long parentOrderId;

    private String checkoutUrl;

    private String qrCode;
}


