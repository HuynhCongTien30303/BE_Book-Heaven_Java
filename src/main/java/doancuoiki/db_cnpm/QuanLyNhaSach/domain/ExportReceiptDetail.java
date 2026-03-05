package doancuoiki.db_cnpm.QuanLyNhaSach.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "export_receipt_details")
@Getter
@Setter
public class ExportReceiptDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn(name = "export_receipt_id")
    @JsonIgnore
    private ExportReceipt exportReceipt;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private int quantity;

    private Double price;

    private double totalPrice;
    
    // Ghi chú về sản phẩm xuất kho
    private String note;
}

