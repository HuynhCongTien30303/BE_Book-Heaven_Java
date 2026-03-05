package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import com.turkraft.springfilter.boot.Filter;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ImportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqCreateImportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqReturnImportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqUpdateImportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResImportReceiptDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.ImportReceiptMapper;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.ImportReceiptService;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ImportReceiptController {
    private final ImportReceiptService importReceiptService;
    private final ImportReceiptMapper importReceiptMapper;

    public ImportReceiptController(ImportReceiptService importReceiptService, ImportReceiptMapper importReceiptMapper) {
        this.importReceiptService = importReceiptService;
        this.importReceiptMapper = importReceiptMapper;
    }

    @PostMapping("/receipt")
    public ResponseEntity<ApiResponse<ResImportReceiptDTO>> createImportReceipt(
            @RequestBody ReqCreateImportReceipt reqCreateImportReceipt) throws AppException {
        ResImportReceiptDTO importReceipt = importReceiptMapper
                .toDto(importReceiptService.createImportReceipt(reqCreateImportReceipt));
        ApiResponse<ResImportReceiptDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(importReceipt);
        apiResponse.setMessage("Create import receipt successfully");
        apiResponse.setStatus(HttpStatus.CREATED.value());
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/receipts")
    public ResponseEntity<ApiResponse<ResultPaginationDTO>> getAllReceipt(@Filter Specification<ImportReceipt> spec,
            Pageable pageable) {
        ResultPaginationDTO res = importReceiptService.getReceiptAllWithPagination(spec, pageable);
        ApiResponse<ResultPaginationDTO> response = new ApiResponse<>();
        response.setData(res);
        response.setMessage("Lấy danh sách phiếu nhập hàng thành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/receipt")
    public ResponseEntity<ApiResponse<ResImportReceiptDTO>> updateImportReceipt(
            @RequestBody ReqUpdateImportReceipt reqUpdateImportReceipt) throws AppException {
        ResImportReceiptDTO importReceipt = importReceiptMapper
                .toDto(importReceiptService.updateImportReceipt(reqUpdateImportReceipt));
        ApiResponse<ResImportReceiptDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(importReceipt);
        apiResponse.setMessage("Update import receipt successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/receipt/complete/{id}")
    public ResponseEntity<ApiResponse<ResImportReceiptDTO>> completeImportReceipt(@PathVariable("id") Long id)
            throws AppException {
        ResImportReceiptDTO importReceipt = importReceiptMapper.toDto(importReceiptService.completeImportReceipt(id));
        ApiResponse<ResImportReceiptDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(importReceipt);
        apiResponse.setMessage("Hoàn thành phiếu nhập hàng thành công");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/receipt/return/{id}")
    public ResponseEntity<ApiResponse<ResImportReceiptDTO>> returnImportReceipt(
            @PathVariable("id") Long id,
            @RequestBody ReqReturnImportReceipt reqReturnImportReceipt) throws AppException {
        ResImportReceiptDTO importReceipt = importReceiptMapper.toDto(
                importReceiptService.returnImportReceipt(id, reqReturnImportReceipt));
        ApiResponse<ResImportReceiptDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(importReceipt);
        apiResponse.setMessage("Tạo phiếu trả hàng nhập thành công");
        apiResponse.setStatus(HttpStatus.CREATED.value());
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @PostMapping("/receipt/cancel/{id}")
    public ResponseEntity<ApiResponse<ResImportReceiptDTO>> cancelImportReceipt(@PathVariable("id") Long id) throws AppException {
        ResImportReceiptDTO importReceipt = importReceiptMapper.toDto(importReceiptService.cancleImportReceipt(id));
        ApiResponse<ResImportReceiptDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(importReceipt);
        apiResponse.setMessage("Huỷ phiếu nhập hàng thành công");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

}
