package doancuoiki.db_cnpm.QuanLyNhaSach.mapper;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Supply;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResSupplyDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SupplyMapper {
    ResSupplyDTO toDTO(Supply supply);

    List<ResSupplyDTO> toDTOList(List<Supply> supplies);
}
