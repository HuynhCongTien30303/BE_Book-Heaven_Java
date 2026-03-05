package doancuoiki.db_cnpm.QuanLyNhaSach.dto.response;


import lombok.Data;

import java.util.List;

@Data
public class ResCategoryDTO {

    private long id;
    private String name;

    private List<ResProductSimpleDTO> products;
}
