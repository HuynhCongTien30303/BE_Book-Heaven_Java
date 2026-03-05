package doancuoiki.db_cnpm.QuanLyNhaSach.dto.AI;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ReqRecommendDTO {
    @JsonProperty("user_state")
    private UserStateDTO userState;
    @JsonProperty("top_k")
    private int topK = 10;
}
