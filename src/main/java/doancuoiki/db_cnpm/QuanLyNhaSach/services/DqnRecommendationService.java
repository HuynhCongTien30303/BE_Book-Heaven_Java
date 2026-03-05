package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.CartItem;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Customer;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Order;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Product;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.AI.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResProductDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.ProductMapper;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.CustomerRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ProductRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;


import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DqnRecommendationService {

    private final WebClient fastApiClient;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    private final Map<Long, UserStateDTO> stateCache = new ConcurrentHashMap<>();


    public List<ResProductDTO> getRecommendation(long customerId, String position, int topK) throws AppException {
        Optional<Customer> customerOptional = customerRepository.findById(customerId);
        if(customerOptional.isEmpty()){
            throw new AppException("User not found");
        }
        Customer customer = customerOptional.get();
        String normalizedPosition = normalizePosition(position);
        ReqRecommendDTO request = buildReqRecommend(customer, normalizedPosition, topK);

        UserStateDTO currentState = request.getUserState();
        stateCache.put(customerId, currentState);

        ResRecommend response  = fastApiClient.post()
                .uri("/recommend")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ResRecommend.class)
                .block();

        if (response == null || response.getRecommended() == null) {
            return List.of();
        }

        List<Long> recommendedIds = response.getRecommended();
        List<Product> products = productRepository.findAllById(recommendedIds);

        List<Product> sortedProducts = recommendedIds.stream()
                .map(id -> products.stream()
                        .filter(p -> p.getId() == id)
                        .findFirst()
                        .orElse(null))
                .filter(Objects::nonNull)
                .toList();

        return productMapper.toDtoList(sortedProducts);
    }

    public ReqRecommendDTO buildReqRecommend(Customer customer, String position, int topK) {
        UserStateDTO userState = new UserStateDTO();

        userState.setGender(normalizeGender(customer.getGender()));

        if (customer.getBirthday() != null) {
            int age = Period.between(customer.getBirthday(), LocalDate.now()).getYears();
            if (age < 20) userState.setAgeGroup("U20");
            else if (age < 30) userState.setAgeGroup("U30");
            else if (age < 40) userState.setAgeGroup("U40");
            else if (age < 50) userState.setAgeGroup("U50");
            else userState.setAgeGroup("U60");
        } else {
            userState.setAgeGroup("U20");
        }
        userState.setPosition(position);
        userState.setDayOfWeek(LocalDate.now().getDayOfWeek().getValue());

        double totalValue = 0;
        int numProducts = 0;
        double avgValue = 0;

        if (customer.getCart() != null && customer.getCart().getCartItems() != null) {
            int n = customer.getCart().getCartItems().size();
            double sumUnitPrice = 0;

            for (CartItem item : customer.getCart().getCartItems()) {
                int qty = item.getQuantity();
                if (qty <= 0) continue;

                double unitPrice = item.getPrice() / qty;
                totalValue += item.getPrice();
                sumUnitPrice += unitPrice;
            }
            avgValue = n > 0 ? sumUnitPrice / n : 0.0;
            numProducts = n > 0 ? customer.getCart().getCartItems().size() : 0;
        }

        userState.setNumProducts((double) numProducts);
        userState.setTotalValue(totalValue);
        userState.setAvgValue(avgValue);

        // Cart items: truyền dạng "[id1, id2,...]" (chuỗi)
        if (customer.getCart() != null && customer.getCart().getCartItems() != null) {
            String cartIds = customer.getCart().getCartItems().stream()
                    .map(item -> String.valueOf(item.getProduct().getId()))
                    .collect(Collectors.joining(","));
            userState.setCartItemIds("[" + cartIds + "]");
        }

        // Order ids: lấy id các sản phẩm trong đơn hàng gần nhất
        if (customer.getOrders() != null && !customer.getOrders().isEmpty()) {
            // Sắp xếp theo createdAt giảm dần để lấy đơn gần nhất
            Order recentOrder = customer.getOrders().stream()
                    .max(Comparator.comparing(Order::getCreatedAt))
                    .orElse(null);

            if (recentOrder.getOrderItems() != null) {
                String orderItemIds = recentOrder.getOrderItems().stream()
                        .map(oi -> String.valueOf(oi.getProduct().getId()))
                        .collect(Collectors.joining(","));
                userState.setOrderIds("[" + orderItemIds + "]");

                // Tổng tiền mua gần đây
                userState.setTotalRecentPurchases(recentOrder.getTotalPrice() != null ? recentOrder.getTotalPrice() : 0.0);

                // Category: lấy từ category các sản phẩm trong đơn hàng
                String categories = recentOrder.getOrderItems().stream()
                        .map(oi -> oi.getProduct().getCategory() != null ? oi.getProduct().getCategory().getId() : 0)
                        .distinct()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                userState.setCategory("[" + categories + "]");
            }
        }

        ReqRecommendDTO req = new ReqRecommendDTO();
        req.setUserState(userState);
        req.setTopK(topK);
        return req;
    }

    private String normalizeGender(String gender) {
        if (gender == null) return "Other";

        switch (gender.trim().toLowerCase()) {
            case "nam": return "Male";
            case "nữ":
            case "nu": return "Female";
            default: return "Other";
        }
    }

    private String normalizePosition(String position) {
        if (position == null) return "home";

        String p = position.toLowerCase().trim();
        if (p.equals("cart") || p.equals("home") || p.equals("search")) {
            return p;
        }
        return "home"; // mặc định
    }

    public void sendFeedback(FeedbackRequestDTO dto, String position) throws AppException {

        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new AppException("User not found"));

        Product product = productRepository.findById(dto.getAction())
                .orElseThrow(() -> new AppException("Product not found"));

        long customerId = dto.getCustomerId();

        // ==== 1. LẤY STATE CŨ TỪ CACHE ====
        UserStateDTO state = stateCache.get(customerId);
        if (state == null) {
            state = buildReqRecommend(customer, position, 0).getUserState();
        }

        // ==== 2. TẠO NEXT STATE ====
        // Đây là trạng thái sau hành động user (add to cart, click...)
        UserStateDTO nextState = buildReqRecommend(customer, position, 0).getUserState();

        // ==== 3. Chuẩn bị Object gửi FastAPI ====
        ReqFeedbackDTO req = new ReqFeedbackDTO();
        req.setAction(dto.getAction());
        req.setEventType(dto.getEvenType());
        req.setState(state);
        req.setNextState(nextState);

        // done = true khi là transaction
        req.setDone(Objects.equals(dto.getEvenType(), "transaction"));

        // ==== 4. Gửi sang FastAPI ====
        String apiResponse = fastApiClient.post()
                .uri("/feedback")
                .bodyValue(req)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        System.out.println("Feedback sent: " + apiResponse);
        System.out.println(req.toString());

        // ==== 5. Cập nhật lại nextState làm state mới ====
        stateCache.put(customerId, nextState);
    }
}