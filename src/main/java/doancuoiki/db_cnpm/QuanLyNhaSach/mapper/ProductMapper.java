package doancuoiki.db_cnpm.QuanLyNhaSach.mapper;


import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Product;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResProductDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    ResProductDTO toDto(Product product);

    List<ResProductDTO> toDtoList(List<Product> products);
}
