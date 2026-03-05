package doancuoiki.db_cnpm.QuanLyNhaSach.mapper;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Category;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ProductType;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResCategoryDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResProductTypeDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductTypeMapper {
    ResProductTypeDTO toDto(ProductType productType);

    List<ResProductTypeDTO> toDtoList(List<ProductType> productTypes);
}
