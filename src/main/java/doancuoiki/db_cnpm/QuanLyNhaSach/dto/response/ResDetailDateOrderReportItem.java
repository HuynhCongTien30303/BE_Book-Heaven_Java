package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class ResDetailDateOrderReportItem {
    private Long id;
    private String code;
    private String customerName;
    private Double total;
    private Double totalDiscount;
    private Double totalCapitalPrice;
    private Double totalAmount;
    private Double totalProfit;
}
