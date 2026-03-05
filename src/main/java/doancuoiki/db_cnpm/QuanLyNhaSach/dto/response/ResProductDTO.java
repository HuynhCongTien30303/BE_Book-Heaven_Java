package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class ResProductDTO {

    private long id;

    private String thumbnail;


    private String name;

    private String barcode;

    private String author;

    private double price;

    private double capitalPrice;

    private long sold;

    private long quantity;

    private int isDeleted;



    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;


    private ResCategoryDTO category;

    private ResProductTypeDTO productType;


    private List<ResProductImageDTO> productImages;

}
