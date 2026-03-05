package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import com.turkraft.springfilter.boot.Filter;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ExportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqCreateExportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqUpdateExportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResExportReceiptDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.ExportReceiptMapper;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.ExportReceiptService;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ExportReceiptController {
    private final ExportReceiptService exportReceiptService;
    private final ExportReceiptMapper exportReceiptMapper;

    public ExportReceiptController(ExportReceiptService exportReceiptService, ExportReceiptMapper exportReceiptMapper) {
        this.exportReceiptService = exportReceiptService;
        this.exportReceiptMapper = exportReceiptMapper;
    }

    @PostMapping("/export-receipt")
    public ResponseEntity<ApiResponse<ResExportReceiptDTO>> createExportReceipt(
            @RequestBody ReqCreateExportReceipt reqCreateExportReceipt) throws AppException {
        ResExportReceiptDTO exportReceipt = exportReceiptMapper
                .toDto(exportReceiptService.createExportReceipt(reqCreateExportReceipt));
        ApiResponse<ResExportReceiptDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(exportReceipt);
        apiResponse.setMessage("Tạo phiếu xuất kho thành công");
        apiResponse.setStatus(HttpStatus.CREATED.value());
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/export-receipts")
    public ResponseEntity<ApiResponse<ResultPaginationDTO>> getAllExportReceipts(
            @Filter Specification<ExportReceipt> spec,
            Pageable pageable) {
        ResultPaginationDTO res = exportReceiptService.getExportReceiptAllWithPagination(spec, pageable);
        ApiResponse<ResultPaginationDTO> response = new ApiResponse<>();
        response.setData(res);
        response.setMessage("Lấy danh sách phiếu xuất kho thành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export-receipt/{id}")
    public ResponseEntity<ApiResponse<ResExportReceiptDTO>> getExportReceiptById(@PathVariable("id") Long id)
            throws AppException {
        ResExportReceiptDTO exportReceipt = exportReceiptMapper.toDto(exportReceiptService.getExportReceiptById(id));
        ApiResponse<ResExportReceiptDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(exportReceipt);
        apiResponse.setMessage("Lấy thông tin phiếu xuất kho thành công");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/export-receipt")
    public ResponseEntity<ApiResponse<ResExportReceiptDTO>> updateExportReceipt(
            @RequestBody ReqUpdateExportReceipt reqUpdateExportReceipt) throws AppException {
        ResExportReceiptDTO exportReceipt = exportReceiptMapper
                .toDto(exportReceiptService.updateExportReceipt(reqUpdateExportReceipt));
        ApiResponse<ResExportReceiptDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(exportReceipt);
        apiResponse.setMessage("Cập nhật phiếu xuất kho thành công");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/export-receipt/complete/{id}")
    public ResponseEntity<ApiResponse<ResExportReceiptDTO>> completeExportReceipt(@PathVariable("id") Long id)
            throws AppException {
        ResExportReceiptDTO exportReceipt = exportReceiptMapper
                .toDto(exportReceiptService.completeExportReceipt(id));
        ApiResponse<ResExportReceiptDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(exportReceipt);
        apiResponse.setMessage("Hoàn thành phiếu xuất kho thành công");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/export-receipt/cancel/{id}")
    public ResponseEntity<ApiResponse<ResExportReceiptDTO>> cancelExportReceipt(@PathVariable("id") Long id)
            throws AppException {
        ResExportReceiptDTO exportReceipt = exportReceiptMapper.toDto(exportReceiptService.cancelExportReceipt(id));
        ApiResponse<ResExportReceiptDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(exportReceipt);
        apiResponse.setMessage("Hủy phiếu xuất kho thành công");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }
}

