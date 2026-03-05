package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;


import com.fasterxml.jackson.annotation.JsonIgnore;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Employee;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ImportReceiptDetail;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.InventoryHistory;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
public class ResImportReceiptDTO {

    private long id;

    private double totalAmount;
    private String code;
    private String type;
    private String status;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
    private List<ResImportReceiptDetailDTO> importReceiptDetails = new ArrayList<>();
    private ResEmployeeSimpleDTO employee;


}
