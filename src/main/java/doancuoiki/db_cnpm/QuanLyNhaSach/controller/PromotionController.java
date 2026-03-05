package doancuoiki.db_cnpm.QuanLyNhaSach.controller;


import com.turkraft.springfilter.boot.Filter;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Account;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Promotion;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqCreatePromotionDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResPromotionDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.PromotionRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.EmailService;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.PromotionService;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/promotions")
@AllArgsConstructor
public class PromotionController {
    private final PromotionService promotionService;
    private final EmailService emailService;


    @PostMapping
    public ResponseEntity<ApiResponse<ResPromotionDTO>> createPromotions(@RequestBody ReqCreatePromotionDTO req) {
        ResPromotionDTO resPromotionDTO = promotionService.createPromotion(req);
        ApiResponse<ResPromotionDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(resPromotionDTO);
        apiResponse.setMessage("Create promotion successfully");
        apiResponse.setStatus(HttpStatus.CREATED.value());
        return ResponseEntity.status(HttpStatus.CREATED.value()).body(apiResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ResPromotionDTO>> updatePromotions(@PathVariable("id") Long id  ,@RequestBody Promotion req) {
        ResPromotionDTO resPromotionDTO = promotionService.updatePromotions(id,req);
        ApiResponse<ResPromotionDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(resPromotionDTO);
        apiResponse.setMessage("Create promotion successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.status(HttpStatus.OK.value()).body(apiResponse);
    }

    @PostMapping("/sendTop5NewPromotionsEmail")
    public ResponseEntity<ApiResponse<Void>> sendTop5NewProductsEmail() {
        emailService.sendEmailListPromotionsEmail();
        ApiResponse<Void> response = new ApiResponse<>();
        response.setData(null);
        response.setMessage("Gửi email top 5 khuyến mãi mới thành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("{id}")
    public ResponseEntity<ApiResponse<ResPromotionDTO>> getPromotionById(@PathVariable("id") Long id){
        ResPromotionDTO resPromotionDTO = promotionService.fetchPromotionById(id);
        ApiResponse<ResPromotionDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(resPromotionDTO);
        apiResponse.setMessage("Fetch promotion successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.status(HttpStatus.OK.value()).body(apiResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<ResPromotionDTO>> deletePromotionById(@PathVariable("id") Long id) throws AppException {
        promotionService.deletePromotion(id);
        ApiResponse<ResPromotionDTO> apiResponse = new ApiResponse<>();
        apiResponse.setMessage("Delete promotion successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.status(HttpStatus.OK.value()).body(apiResponse);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ResultPaginationDTO>> getAllPromotions(@Filter Specification<Promotion> spec, Pageable pageable){
        ResultPaginationDTO resultPaginationDTO = promotionService.getAllPromotions(spec, pageable);
        ApiResponse<ResultPaginationDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(resultPaginationDTO);
        apiResponse.setMessage("Fetch all promotions successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.status(HttpStatus.OK.value()).body(apiResponse);
    }






}
