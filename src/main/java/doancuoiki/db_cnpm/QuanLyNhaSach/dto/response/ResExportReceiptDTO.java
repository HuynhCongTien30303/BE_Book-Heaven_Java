package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
public class ResExportReceiptDTO {

    private long id;
    private String code;
    private String status;
    private double totalAmount;
    private String reason;
    private String recipient;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
    
    private List<ResExportReceiptDetailDTO> exportReceiptDetails = new ArrayList<>();
    private ResEmployeeSimpleDTO employee;
}

