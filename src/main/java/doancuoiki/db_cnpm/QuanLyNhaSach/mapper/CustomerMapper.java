package doancuoiki.db_cnpm.QuanLyNhaSach.mapper;


import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Customer;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResCustomerDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CustomerMapper {
    ResCustomerDTO toDto(Customer customer);

    List<ResCustomerDTO> toDtoList(List<Customer> customers);
}
