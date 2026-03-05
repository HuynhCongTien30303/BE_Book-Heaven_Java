package doancuoiki.db_cnpm.QuanLyNhaSach.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.SecurityUtil;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "orders")
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String code;

    private String type;

    private Double totalPrice;

    private String receiverEmail;

    @Column(name = "receiver_name", columnDefinition = "nvarchar(255)")
    private String receiverName;

    @Column(name = "receiver_address", columnDefinition = "nvarchar(255)")
    private String receiverAddress;
    private String receiverPhone;

    private String paymentMethod;

    private Double totalPromotionValue = 0.0;

    private Double returnFee = 0.0;
    private String returnFeeType;
    private Double totalRefundAmount = 0.0;

    @Column(name = "vnp_txn_ref")
    private String vnpTxnRef;

    private String paymentStatus;

    private String status;

    private String note;

    private int isDeleted;
    private String deletedBy;
    private Instant deletedAt;



    private String createdBy;
    private String updatedBy;
    private Instant createdAt;
    private Instant updatedAt;


    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @OneToMany(mappedBy = "order")
    private List<OrderItem> orderItems = new ArrayList<OrderItem>();

    @OneToMany(mappedBy = "order")
    private List<Notification> notifications = new ArrayList<Notification>();

    @OneToMany(mappedBy = "order")
    private List<OrderShippingEvent> orderShippingEvents = new ArrayList<OrderShippingEvent>();

    @ManyToOne
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;

    @OneToMany(mappedBy = "order")
    @JsonIgnore
    private List<InventoryHistory> inventoryHistories = new ArrayList<InventoryHistory>();

    @OneToMany(mappedBy = "parentOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Order> returnOrders = new ArrayList<>();


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonIgnore
    private Order parentOrder;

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
