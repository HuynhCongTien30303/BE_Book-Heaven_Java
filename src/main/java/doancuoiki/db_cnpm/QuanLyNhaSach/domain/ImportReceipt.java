package doancuoiki.db_cnpm.QuanLyNhaSach.domain;


import com.fasterxml.jackson.annotation.JsonIgnore;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.SecurityUtil;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "import_receipts")
@Getter
@Setter
public class ImportReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String code;
    private String type;
    private String status;
    private double totalAmount;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;


    @OneToMany(mappedBy = "importReceipt", fetch = FetchType.LAZY)
    private List<ImportReceiptDetail> importReceiptDetails = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @OneToMany(mappedBy = "importReceipt", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<InventoryHistory> inventoryHistories = new ArrayList<InventoryHistory>();

    @OneToMany(mappedBy = "parentImportReceipt", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<ImportReceipt> returnImportReceipts = new ArrayList<>();


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonIgnore
    private ImportReceipt parentImportReceipt;

    @PrePersist
    public void handleBeforeCreate() {
        this.createdBy = SecurityUtil.getCurrentUserLogin().isPresent() == true
                ? SecurityUtil.getCurrentUserLogin().get()
                : "";

        this.createdAt = Instant.now();
    }

    @PreUpdate
    public void handleBeforeUpdate() {
        this.updatedBy = SecurityUtil.getCurrentUserLogin().isPresent() == true
                ? SecurityUtil.getCurrentUserLogin().get()
                : "";

        this.updatedAt = Instant.now();
    }
}
