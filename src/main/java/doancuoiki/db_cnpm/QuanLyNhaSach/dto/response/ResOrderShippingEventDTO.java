package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
public class ResOrderShippingEventDTO {
    private Long id;
    private ResShippingStatusDTO shippingStatus;
}
