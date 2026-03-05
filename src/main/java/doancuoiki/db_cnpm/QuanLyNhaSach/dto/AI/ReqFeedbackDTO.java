package doancuoiki.db_cnpm.QuanLyNhaSach.dto.AI;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ReqFeedbackDTO {
    private UserStateDTO state;
    private Long action;

    @JsonProperty("event_type")
    private String eventType;

    @JsonProperty("next_state")
    private UserStateDTO nextState;


    private Boolean done = true;
}
