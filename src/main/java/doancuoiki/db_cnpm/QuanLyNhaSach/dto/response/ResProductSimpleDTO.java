package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;

import lombok.Data;

@Data
public class ResProductSimpleDTO {
    private long id;
    private String name;
    private String author;
    private double price;
    private String thumbnail;
}
