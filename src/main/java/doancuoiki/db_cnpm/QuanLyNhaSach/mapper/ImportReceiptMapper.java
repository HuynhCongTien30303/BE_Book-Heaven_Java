package doancuoiki.db_cnpm.QuanLyNhaSach.mapper;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ImportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResImportReceiptDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ImportReceiptMapper {
    ResImportReceiptDTO toDto(ImportReceipt importReceipt);

    List<ResImportReceiptDTO> toDtoList(List<ImportReceipt> importReceipts);
}
