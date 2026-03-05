package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Supplier;
import lombok.Data;

import java.time.Instant;

@Data
public class ResSupplyDTO {


    private long id;

    private double supplyPrice;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
    private ResProductSimpleDTO product;
    private Supplier supplier;
}
