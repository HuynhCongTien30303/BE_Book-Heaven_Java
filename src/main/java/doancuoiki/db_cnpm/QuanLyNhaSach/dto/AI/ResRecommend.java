package doancuoiki.db_cnpm.QuanLyNhaSach.dto.AI;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResRecommend {
    private List<Long> recommended;
    @JsonProperty("confidence_scores")
    private List<Double> confidenceScores;
}
