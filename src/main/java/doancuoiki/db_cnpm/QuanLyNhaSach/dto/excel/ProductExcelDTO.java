package doancuoiki.db_cnpm.QuanLyNhaSach.dto.excel;


import lombok.Data;

@Data
public class ProductExcelDTO {
    private Long id;
    private String thumbnail;
    private String name;
    private String barcode;
    private Double capitalPrice;
    private String author;
    private String category;
    private String productType;
    private Double price;
    private Long sold;
    private Long quantity;

    private String imageUrls;
}
