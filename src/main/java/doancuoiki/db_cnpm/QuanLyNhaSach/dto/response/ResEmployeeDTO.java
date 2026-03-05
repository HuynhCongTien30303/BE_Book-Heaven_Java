package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Account;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ImportReceipt;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
public class ResEmployeeDTO {


    private long id;


    private String fullName;


    private String email;


    private String address;

    private String phone;
    private LocalDate hireDate;

    private double salary;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;


    private ResAccountDTO account;

    private List<ResImportReceiptDTO> importReceipts;
}
