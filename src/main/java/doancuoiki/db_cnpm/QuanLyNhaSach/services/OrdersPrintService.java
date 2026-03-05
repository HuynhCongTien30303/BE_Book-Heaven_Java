package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Order;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.OrderItem;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.OrderRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@AllArgsConstructor
public class OrdersPrintService {
    private final OrderRepository orderRepository;
    private final PdfService pdfService;
    private final VietQrService vietQrService;

    private Context getPrintContext(Long orderId) {
        Context context = new Context();
        var orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return context;
        }

        Order order = orderOpt.get();
        NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        // Thông tin cửa hàng
        context.setVariable("shopName", "The Book Heaven");
        context.setVariable("shopPhone", "0123456789");
        context.setVariable("shopAddress", "49 Nguyễn Đỗ Cung, Tây Thạnh, TP.HCM");
        context.setVariable("shopRemark", "");
        context.setVariable("shopNote", "");
        context.setVariable("branchName", "The Book Heaven");

        // Thông tin đơn hàng
        context.setVariable("orderCode", order.getCode() != null ? order.getCode() : "");
        context.setVariable("orderCreateTime",
                order.getCreatedAt() != null ? dateFormat.format(Date.from(order.getCreatedAt())) : "");
        context.setVariable("orderStatus", order.getType() != null ? order.getType() : "");
        context.setVariable("orderNote", "");

        // Thông tin khách hàng
        if (order.getCustomer() != null) {
            context.setVariable("customerName",
                    order.getCustomer().getName() != null ? order.getCustomer().getName() : "");
            context.setVariable("customerPhone",
                    order.getCustomer().getPhone() != null ? order.getCustomer().getPhone() : "");
        } else {
            context.setVariable("customerName", order.getReceiverName() != null ? order.getReceiverName() : "");
            context.setVariable("customerPhone", order.getReceiverPhone() != null ? order.getReceiverPhone() : "");
        }

        context.setVariable("userName", order.getCreatedBy() != null ? order.getCreatedBy() : "");

        // Chi tiết sản phẩm
        List<Map<String, Object>> details = new ArrayList<>();
        double subTotal = 0.0;

        if (order.getOrderItems() != null) {
            for (OrderItem item : order.getOrderItems()) {
                Map<String, Object> detail = new HashMap<>();
                detail.put("productName", item.getProduct() != null ? item.getProduct().getName() : "");
                detail.put("price",
                        currencyFormat.format(item.getProduct() != null ? item.getProduct().getPrice() : 0));
                detail.put("qty", String.valueOf(item.getQuantity()));
                detail.put("totalPrice", currencyFormat.format(item.getTotalPrice()));

                details.add(detail);
                subTotal += item.getTotalPrice();
            }
        }

        context.setVariable("details", details);
        context.setVariable("subTotal", currencyFormat.format(subTotal));

        // Khuyến mãi
        String promotionTotal = "";
        if (order.getTotalPromotionValue() != null && order.getTotalPromotionValue() > 0) {
            promotionTotal = currencyFormat.format(order.getTotalPromotionValue());
        }
        context.setVariable("promotionTotal", promotionTotal);

        // Tổng tiền
        context.setVariable("orderTotal", currencyFormat.format(order.getTotalPrice()));
        String qrImg = vietQrService.generateVietQrCode(
                "1031418856",
                "DANG NGOC TAI",
                "970436",
                Math.round(order.getTotalPrice()), "Thanh toán đơn hang " + order.getCode());
        context.setVariable("qrImg", qrImg);
        return context;
    }

    @SneakyThrows
    public ResponseEntity<byte[]> printOrder(
            HttpServletRequest request,
            HttpServletResponse response,
            Long orderId,
            Integer pageNum,
            String pageType,
            String version) {
        Context context = getPrintContext(orderId);
        context.setVariable("pageType", pageType != null ? pageType : "80mm");
        String template = "pdf/order_print";

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (template != null) {
            if (pageNum == null || pageNum == 1) {
                pdfService.generatePdfFromHtml(template, context, outputStream);
            } else {
                List<Context> contexts = new ArrayList<>();
                contexts.add(context);
                contexts.add(context);
                pdfService.generatePdfFromHtml(template, contexts, outputStream);
            }
        }

        byte[] pdfData = outputStream.toByteArray();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.builder("inline").filename("hoa_don.pdf").build());
        return new ResponseEntity<>(pdfData, headers, HttpStatus.OK);
    }
}
