package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Account;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Cart;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Order;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
public class ResCustomerDTO {

    private long id;


    private String name;


    private String address;
    private String phone;
    private String email;

    private LocalDate birthday;


    private String gender;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;

    private Boolean isOauthUser = false;


    private ResAccountDTO account;


    private Cart cart;

    private List<ResOrderDTO> orders;
}
