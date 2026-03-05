package doancuoiki.db_cnpm.QuanLyNhaSach.dto.AI;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class FeedbackRequestDTO {
    private long customerId;
    private long action;
    @JsonProperty("even_type")
    private String evenType; // view, add, purchase

    private String position;
}
