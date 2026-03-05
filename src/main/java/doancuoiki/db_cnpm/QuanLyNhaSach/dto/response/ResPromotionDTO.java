package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;


import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
public class ResPromotionDTO {
    private Long id;

    private String code;

    private String name;

    private String status;

    private String promotionType;

    private Double promotionValue;

    private Boolean isMaxPromotionValue;

    private Double maxPromotionValue;

    private Double orderMinValue;

    private Instant startDate;

    private Instant endDate;


    private Integer qtyLimit;

    private Boolean isOncePerCustomer;

    private String note;
}
