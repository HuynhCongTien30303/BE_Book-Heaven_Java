package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Order;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.BussinessValue;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.ShippingStatusType;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.StatusType;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqOrderUpdate;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqPlaceOrder;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResOrderDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;
import vn.payos.model.webhooks.Webhook;
import vn.payos.model.webhooks.WebhookData;

@Service
@RequiredArgsConstructor
@Slf4j
public class PayOSService {

    @Value("${payos.clientid}")
    private String clientId;

    @Value("${payos.apikey}")
    private String apiKey;

    @Value("${payos.checksumkey}")
    private String checksumKey;

    private PayOS payOS;

    private final OrderService orderService;

    public PayOS getPayOS() {
        if (payOS == null) {
            payOS = new PayOS(clientId, apiKey, checksumKey);
        }
        return payOS;
    }

    public CreatePaymentLinkResponse createPaymentLink(ReqPlaceOrder reqPlaceOrder) throws Exception {
        String description = "Thanh toan don hang";
        String returnUrl = "https://thebookheaven.io.vn/history";
        String cancelUrl = "https://thebookheaven.io.vn";
        long orderCode = System.currentTimeMillis();
        PaymentLinkItem item = PaymentLinkItem.builder()
                .name("Don hang " + reqPlaceOrder.getName())
                .quantity(1)
                .price((long) reqPlaceOrder.getTotalPrice())
                .build();

        CreatePaymentLinkRequest request = CreatePaymentLinkRequest.builder()
                .orderCode(orderCode)
                .amount((long) reqPlaceOrder.getTotalPrice())
                .description(description)
                .returnUrl(returnUrl)
                .cancelUrl(cancelUrl)
                .item(item)
                .build();

        return getPayOS().paymentRequests().create(request);
    }

    public ResOrderDTO handlePaymentWebhook(Webhook webhookBody) {
        try {
            WebhookData data = getPayOS().webhooks().verify(webhookBody);
            log.info("Webhook verified: {}", data);

            if ("success".equalsIgnoreCase(data.getDesc()) || "00".equals(data.getCode())) {

                String orderCode = String.valueOf(data.getOrderCode());
                Order order = orderService.findByTransactionRef(orderCode);

                if (order == null) {
                    log.error("Order not found: " + orderCode);
                    return null;
                }

                ReqOrderUpdate reqOrderUpdate = new ReqOrderUpdate();
                reqOrderUpdate.setId(order.getId());
                reqOrderUpdate.setStatusShipping(ShippingStatusType.PAYMENTED.value());
                reqOrderUpdate.setPaymentStatus(BussinessValue.YES.value());
                reqOrderUpdate.setStatus(StatusType.PROCESSING.value());
                reqOrderUpdate.setNote("PayOS Payment success");

                return orderService.updateOrder(reqOrderUpdate);
            }

        } catch (Exception e) {
            log.error("Webhook handling error: {}", e.getMessage());
        }

        return null;
    }
}
