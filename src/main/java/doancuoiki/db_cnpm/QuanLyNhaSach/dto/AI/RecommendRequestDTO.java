package doancuoiki.db_cnpm.QuanLyNhaSach.dto.AI;

import lombok.Data;

@Data
public class RecommendRequestDTO {

    private long customerId;
    private String position = "home";
    private int topK = 10;
}
