package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import doancuoiki.db_cnpm.QuanLyNhaSach.dto.AI.FeedbackRequestDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.AI.RecommendRequestDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResProductDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.DqnRecommendationService;

import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/AI")
@RequiredArgsConstructor
public class RecommendationController {

    private final DqnRecommendationService recommendationService;

    @PostMapping("/recommend")
    public ResponseEntity<ApiResponse<List<ResProductDTO>>> recommendProducts(
            @RequestBody RecommendRequestDTO request
    ) throws AppException {
        ApiResponse<List<ResProductDTO>> response = new ApiResponse<>();
        List<ResProductDTO> res = recommendationService
                    .getRecommendation(request.getCustomerId(), request.getPosition(), request.getTopK());
            response.setData(res);
            response.setMessage("Gợi ý sản phẩm thành công");
            response.setStatus(HttpStatus.OK.value());
            return ResponseEntity.ok(response);
    }

    @PostMapping("/feedback")
    public ResponseEntity<ApiResponse<String>> sendFeedback(
            @RequestBody FeedbackRequestDTO request
    ) throws AppException {

        ApiResponse<String> response = new ApiResponse<>();
        recommendationService.sendFeedback(request, request.getPosition());
        response.setData("OK");
        response.setMessage("Feedback đã được ghi nhận");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(response);
    }

}

