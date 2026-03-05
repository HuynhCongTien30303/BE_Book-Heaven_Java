package doancuoiki.db_cnpm.QuanLyNhaSach.dto.AI;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserStateDTO {

    private String gender;
    @JsonProperty("age_group")
    private String ageGroup;
    private String position;
    @JsonProperty("day_of_week")
    private Integer dayOfWeek;
    @JsonProperty("num_products")
    private Double numProducts;
    @JsonProperty("total_value")
    private Double totalValue;
    @JsonProperty("avg_value")
    private Double avgValue;
    @JsonProperty("cart_item_ids")
    private String cartItemIds = "";
    @JsonProperty("order_ids")
    private String orderIds = "";
    @JsonProperty("total_recent_purchases")
    private Double totalRecentPurchases = 0.0;
    private String category = "";
}
