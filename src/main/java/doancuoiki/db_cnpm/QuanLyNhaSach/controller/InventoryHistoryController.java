package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import com.turkraft.springfilter.boot.Filter;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Account;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.InventoryHistory;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Order;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqChangePassword;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqCreateOrder;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqUpdateAccountDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResAccountDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResStatisticalInventoryHisDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.AccountRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.AccountService;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.InventoryHistoryService;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.RoleService;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor
public class InventoryHistoryController {
    private final InventoryHistoryService inventoryHistoryService;

    @GetMapping("/inventory-histories")
    public ResponseEntity<ApiResponse<ResultPaginationDTO>> fetchListInventoryHistory(@Filter Specification<InventoryHistory> spec, Pageable pageable) {
        ResultPaginationDTO resultPaginationDTO = inventoryHistoryService.fetchListInventoryHistory(spec, pageable);
        ApiResponse<ResultPaginationDTO> apiResponse = new ApiResponse<ResultPaginationDTO>();
        apiResponse.setData(resultPaginationDTO);
        apiResponse.setMessage("Fetch list inventory history successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/inventory-histories/stats")
    public ResponseEntity<ApiResponse<ResStatisticalInventoryHisDTO>> getInventoryHistoryStats(@RequestParam(required = false) String startDate,
                                                                                             @RequestParam(required = false) String endDate) {
        ResStatisticalInventoryHisDTO stats = inventoryHistoryService.getInventoryHistoryStats(startDate, endDate);
        ApiResponse<ResStatisticalInventoryHisDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(stats);
        apiResponse.setMessage("Fetch inventory history stats successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }
}
