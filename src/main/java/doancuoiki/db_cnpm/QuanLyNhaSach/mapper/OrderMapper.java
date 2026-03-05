package doancuoiki.db_cnpm.QuanLyNhaSach.mapper;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Order;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResOrderDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "parentOrderId", expression = "java(order.getParentOrder() != null ? order.getParentOrder().getId() : null)")
    ResOrderDTO toDto(Order order);

    @Mapping(target = "parentOrderId", expression = "java(order.getParentOrder() != null ? order.getParentOrder().getId() : null)")
    List<ResOrderDTO> toDtoList(List<Order> orders);
}
