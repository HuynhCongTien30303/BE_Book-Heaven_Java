package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReqReturnImportReceipt {
    private String employeeEmail;
    private String notes;
    private List<ReqReturnImportReceiptItem> importReceiptItems;
    private Double returnFee;
    private String returnFeeType;
}
