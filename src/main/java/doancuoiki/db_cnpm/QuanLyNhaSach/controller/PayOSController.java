package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import com.fasterxml.jackson.core.JsonProcessingException;

import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqPlaceOrder;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResOrderDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.PayOSService;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.webhooks.Webhook;

@RestController
@RequestMapping("/api/v1/pay-os")
@RequiredArgsConstructor
public class PayOSController {
    private final PayOSService payOSService;

    @PostMapping("/create-payment-link")
    public ResponseEntity<ApiResponse<CreatePaymentLinkResponse>> createPaymentLink(
            @RequestBody ReqPlaceOrder reqPlaceOrder) throws Exception {
        CreatePaymentLinkResponse response = payOSService.createPaymentLink(reqPlaceOrder);
        ApiResponse<CreatePaymentLinkResponse> apiResponse = new ApiResponse<>();
        apiResponse.setData(response);
        apiResponse.setMessage("Create PayOS payment link successfully");
        apiResponse.setStatus(200);
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/payos_transfer_handler")
    public ResponseEntity<String> payosTransferHandler(@RequestBody Webhook body) {
        try {
            payOSService.handlePaymentWebhook(body);
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            return ResponseEntity.ok("OK");
        }
    }
}
