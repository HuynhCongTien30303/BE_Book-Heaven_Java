package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResOrderStatistic {
    private Long totalOrder;                    // Tổng số đơn hàng
    private Double totalAmount;                 // Tổng doanh thu (complete - return)
    private Double totalAmountReturn;           // Tổng tiền hoàn trả
    private Double totalAmountCancel;           // Tổng tiền đơn hủy
    private Double totalAmountProcessing;       // Tổng tiền đơn đang xử lý
    private Double totalAmountWaitConfirm;      // Tổng tiền đơn chờ xác nhận
    private Double totalAmountCompleted;        // Tổng tiền đơn hoàn thành
    private Double totalCapitalPrice;           // Tổng giá vốn (complete - return)
    private Double totalProfit;                 // Tổng lợi nhuận
    private Long totalCustomer;                 // Tổng số khách hàng
}

