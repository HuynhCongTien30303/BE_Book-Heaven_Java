package doancuoiki.db_cnpm.QuanLyNhaSach.mapper;


import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Employee;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResEmployeeDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    ResEmployeeDTO toDto(Employee employee);

    List<ResEmployeeDTO> toDtoList(List<Employee> employees);
}
