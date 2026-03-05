package doancuoiki.db_cnpm.QuanLyNhaSach.mapper;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ExportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResExportReceiptDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ExportReceiptMapper {
    ResExportReceiptDTO toDto(ExportReceipt exportReceipt);

    List<ResExportReceiptDTO> toDtoList(List<ExportReceipt> exportReceipts);
}

