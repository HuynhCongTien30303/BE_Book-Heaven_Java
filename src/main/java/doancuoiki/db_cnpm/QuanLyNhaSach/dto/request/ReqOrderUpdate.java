package doancuoiki.db_cnpm.QuanLyNhaSach.dto.request;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReqOrderUpdate {
    private long id;
    private String statusShipping;
    private Long statusId;
    private String status;
    private String paymentStatus;
    private String note;
}
