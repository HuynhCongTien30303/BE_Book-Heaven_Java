package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import com.google.gson.Gson;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ViewDB.ReqMonthlyRevenue;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResOrderDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResOrderItemDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResOrderShippingEventDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.OrderMapper;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;

    private final AccountService accountService;

    private final CartRepository cartRepository;


    private final CustomerService customerService;

    private final OrderItemRepository orderItemRepository;

    private final CartItemRepository cartItemRepository;

    private final ShippingStatusService shippingStatusService;

    private final OrderShippingEventService orderShippingEventService;

    private final InventoryHistoryRepository inventoryHistoryRepository;
    private final PromotionRepository promotionRepository;
    private final OrderMapper orderMapper;

    private final ShippingStatusRepository shippingStatusRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final NotificationService notificationService;

    @Value("${payos.clientid}")
    private String clientId;

    @Value("${payos.apikey}")
    private String apiKey;

    @Value("${payos.checksumkey}")
    private String checksumKey;

    private PayOS payOS;

    public PayOS getPayOS() {
        if (payOS == null) {
            payOS = new PayOS(clientId, apiKey, checksumKey);
        }
        return payOS;
    }

    @Transactional(rollbackFor = {Exception.class})
    public ResOrderDTO createOrder(ReqCreateOrder reqCreateOrder) throws AppException {
        Double totalPrice = 0.0;

        Customer customer = this.customerService.getCustomerById(reqCreateOrder.getCustomerId());
        if (customer == null) {
            customer = new Customer();
            customer.setEmail(reqCreateOrder.getEmail());
            customer.setPhone(reqCreateOrder.getReceiverPhone());
            customer.setName(reqCreateOrder.getReceiverName());
            customer.setAddress(reqCreateOrder.getReceiverAddress());
            customer = this.customerService.createCustomer(customer);
        }


        Order order = new Order();
        order.setCustomer(customer);
        if(reqCreateOrder.getNote() != null) {
            order.setNote(reqCreateOrder.getNote());
        }
        order.setType(OrderType.SALE.value()); // mặc định
        if(StringUtils.isNotBlank(reqCreateOrder.getEmail())){
            order.setReceiverEmail(reqCreateOrder.getEmail());
        }else {
            order.setReceiverEmail(customer.getEmail());
        }

        if(StringUtils.isNotBlank(reqCreateOrder.getReceiverName())){
            order.setReceiverName(reqCreateOrder.getReceiverName());
        } else {
            order.setReceiverName(customer.getName());
        }
        if(StringUtils.isNotBlank(reqCreateOrder.getReceiverAddress())){
            order.setReceiverAddress(reqCreateOrder.getReceiverAddress());
        } else {
            order.setReceiverAddress(customer.getAddress());
        }

        if(StringUtils.isNotBlank(reqCreateOrder.getReceiverPhone())){
            order.setReceiverPhone(reqCreateOrder.getReceiverPhone());
        } else {
            order.setReceiverPhone(customer.getPhone());
        }
        order.setPaymentMethod(reqCreateOrder.getPaymentMethod());
        order.setTotalPrice(0.0);
        order = orderRepository.save(order);
        String orderCode = "DH" + StringUtils.right("000000" + order.getId(), 6);
        order.setCode(orderCode);

        for (ReqCreateOderItem item : reqCreateOrder.getOrderItems()) {

            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new AppException("Sản phẩm không tồn tại"));

            if (product.getQuantity() < item.getQuantity()) {
                throw new AppException("Số lượng sản phẩm không đủ");
            }

            // Tính tổng tiền
            totalPrice += item.getQuantity() * product.getPrice();

            // Lưu OrderItem
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setPrice(product.getPrice());
            orderItem.setTotalPrice(item.getQuantity() * product.getPrice());
            orderItem.setCapitalPrice(product.getCapitalPrice());
            orderItem.setTotalCapitalPrice(item.getQuantity() * product.getCapitalPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem = this.orderItemRepository.save(orderItem);
            order.getOrderItems().add(orderItem);

            // Lưu InventoryHistory (xuất kho)
            InventoryHistory inventoryHistory = new InventoryHistory();
            inventoryHistory.setProduct(product);
            inventoryHistory.setOrder(order);
            inventoryHistory.setType(InventoryHistoryType.OUT.value());
            inventoryHistory.setActionType(ActionType.SALE.value());
            inventoryHistory.setCode("#BH-" + orderCode);
            inventoryHistory.setQtyStockBefore(product.getQuantity());
            inventoryHistory.setQtyChange((long) item.getQuantity());
            inventoryHistory.setQtyStockAfter(product.getQuantity() - item.getQuantity());
            inventoryHistory.setPrice(product.getPrice());
            inventoryHistory.setTotalPrice(item.getQuantity() * product.getPrice());
            inventoryHistory.setTransactionDate(Instant.now());
            inventoryHistory.setDescription("Xuất kho do bán hàng");
            inventoryHistoryRepository.save(inventoryHistory);

            // Cập nhật tồn kho
            product.setQuantity(product.getQuantity() - item.getQuantity());
            product.setSold(product.getSold() + item.getQuantity());
            productService.update(product.getId(), product);
        }


        if (reqCreateOrder.getPromotionId() != null) {
            Promotion promotion = promotionRepository.findById(reqCreateOrder.getPromotionId())
                    .orElseThrow(() -> new AppException("Promotion not found"));

            // Kiểm tra điều kiện sử dụng
            if (promotion.getOrderMinValue() != null && totalPrice < promotion.getOrderMinValue()) {
                throw new AppException("Đơn hàng chưa đạt giá trị tối thiểu để sử dụng mã khuyến mãi");
            }
            if ("0".equals(promotion.getStatus())) {
                throw new AppException("Mã khuyến mãi không còn hiệu lực");
            }
            if (promotion.getIsOncePerCustomer()) {
                List<Order> orders = orderRepository.findByCustomerAndPromotion(customer, promotion);
                if (orders != null && !orders.isEmpty() && !"Khách lẻ".equals(customer.getName())) {
                    throw new AppException("Khách hàng đã sử dụng mã khuyến mãi này");
                }
            }
            if (Instant.now().isBefore(promotion.getStartDate()) || Instant.now().isAfter(promotion.getEndDate())) {
                throw new AppException("Mã khuyến mãi không còn hiệu lực");
            }
            if (promotion.getQtyLimit() <= 0) {
                throw new AppException("Mã khuyến mãi đã hết lượt sử dụng");
            }

            // Giảm lượt sử dụng
            promotion.setQtyLimit(promotion.getQtyLimit() - 1);
            promotionRepository.save(promotion);

            // Áp dụng khuyến mãi
            order.setPromotion(promotion);
            if (PromotionType.PERCENT.value().equals(promotion.getPromotionType())) {
                double discount = totalPrice * (promotion.getPromotionValue() / 100);
                order.setTotalPromotionValue(discount);
                totalPrice -= discount;
            } else {
                double discount = promotion.getPromotionValue();
                order.setTotalPromotionValue(discount);
                totalPrice -= discount;
            }
        }
        order.setTotalPrice(totalPrice);
        ShippingStatus shippingStatus;
        if(StringUtils.isNotBlank(reqCreateOrder.getStatusShipping())){
            shippingStatus = this.shippingStatusRepository.findByStatus(reqCreateOrder.getStatusShipping());
        }else {
            shippingStatus = this.shippingStatusRepository.findByStatus(ShippingStatusType.COMPLETE.value());
        }

        OrderShippingEvent orderShippingEvent = new OrderShippingEvent();
        orderShippingEvent.setOrder(order);
        orderShippingEvent.setShippingStatus(shippingStatus);
        orderShippingEvent.setCreatedAt(Instant.now());
        orderShippingEvent = this.orderShippingEventService.createOrderShippingEvent(orderShippingEvent);
        order.getOrderShippingEvents().add(orderShippingEvent);
        if(ShippingStatusType.COMPLETE.value().equals(shippingStatus.getStatus())){
            order.setStatus(StatusType.COMPLETE.value());
        } else if (ShippingStatusType.CANCEL.value().equals(shippingStatus.getStatus())) {
            order.setStatus(StatusType.CANCEL.value());
        } else if (ShippingStatusType.WAIT_CONFIRM.value().equals(shippingStatus.getStatus())) {
            order.setStatus(StatusType.WAIT_CONFIRM.value());
        }
        if(StringUtils.isNotBlank(reqCreateOrder.getPaymentStatus())){
            order.setPaymentStatus(reqCreateOrder.getPaymentStatus());
        } else {
            order.setPaymentStatus(BussinessValue.YES.value());
        }
        order = this.orderRepository.save(order);

        ReqNotificationDTO reqNotificationDTO = new ReqNotificationDTO();
        reqNotificationDTO.setCustomerId(customer.getId());
        reqNotificationDTO.setOrderId(order.getId());
        reqNotificationDTO.setTitle("Đơn hàng mới #" + order.getCode());
        reqNotificationDTO.setContent("Bạn có một đơn hàng mới với tổng giá trị " + order.getTotalPrice() + " VND.");
        reqNotificationDTO.setType(NotificationType.CREATE_ORDER.value());
        notificationService.createNotification(reqNotificationDTO);
        return orderMapper.toDto(order);
    }


    @Transactional(rollbackFor = {Exception.class})
    public ResOrderDTO placeOrder(ReqPlaceOrder reqPlaceOrder) throws AppException {
        log.info("===== [PLACE ORDER] Request input: {} =====",
                new Gson().toJson(reqPlaceOrder));
        Double totalPrice = 0.0;

        Account account = accountService.getAccountById(reqPlaceOrder.getAccountId());
        if (account == null) {
            throw new AppException("Account not found");
        }
        Customer customer = account.getCustomer();
        if (customer == null) {
            throw new AppException("Customer not found");
        }

        Cart cart = this.cartRepository.findByCustomer(customer);
        if (cart == null) {
            throw new AppException("Cart not found");
        }
        List<CartItem> cartItems = cart.getCartItems();
        if (cartItems == null || cartItems.isEmpty()) {
            throw new AppException("Cart is empty");
        }

        Order order = new Order();
        order.setCustomer(customer);
        if( reqPlaceOrder.getNote() != null) {
            order.setNote(reqPlaceOrder.getNote());
        }
        order.setStatus(StatusType.WAIT_CONFIRM.value());
        order.setPaymentStatus(BussinessValue.NO.value());

        if(reqPlaceOrder.getEmail() != null){
            order.setReceiverEmail(reqPlaceOrder.getEmail());
        }else {
            order.setReceiverEmail(customer.getEmail());
        }

        if(reqPlaceOrder.getName() != null){
            order.setReceiverName(reqPlaceOrder.getName());
        } else {
            order.setReceiverName(customer.getName());
        }

        if(reqPlaceOrder.getAddress() != null){
            order.setReceiverAddress(reqPlaceOrder.getAddress());
        } else {
            order.setReceiverAddress(customer.getAddress());
        }

        if(reqPlaceOrder.getPhone() != null){
            order.setReceiverPhone(reqPlaceOrder.getPhone());
        } else {
            order.setReceiverPhone(customer.getPhone());
        }
        long ref = System.currentTimeMillis();
        order.setPaymentMethod(reqPlaceOrder.getPaymentMethod());
        order.setVnpTxnRef(String.valueOf(ref));
        order.setType(OrderType.SALE.value());
        order.setTotalPrice(0.0);


        order = orderRepository.save(order);
        String orderCode = "DH" + StringUtils.right("000000" + order.getId(), 6);
        order.setCode(orderCode);
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (product == null) {
                throw new AppException("Sản phẩm không tồn tại");
            }

            if (product.getQuantity() < cartItem.getQuantity()) {
                throw new AppException("Tồn kho không đủ");
            }


            totalPrice += cartItem.getQuantity() * product.getPrice();


            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());
            orderItem.setTotalPrice(cartItem.getQuantity() * product.getPrice());
            orderItem.setCapitalPrice(product.getCapitalPrice());
            orderItem.setTotalCapitalPrice(cartItem.getQuantity() * product.getCapitalPrice());
            orderItem = orderItemRepository.save(orderItem);
            order.getOrderItems().add(orderItem);

            // Tạo InventoryHistory (xuất kho)
            InventoryHistory inventoryHistory = new InventoryHistory();
            inventoryHistory.setProduct(product);
            inventoryHistory.setOrder(order);
            inventoryHistory.setType(InventoryHistoryType.OUT.value());
            inventoryHistory.setActionType(ActionType.SALE.value());
            inventoryHistory.setCode("#BH-" + orderCode);
            inventoryHistory.setQtyStockBefore(product.getQuantity());
            inventoryHistory.setQtyChange((long) cartItem.getQuantity());
            inventoryHistory.setQtyStockAfter(product.getQuantity() - cartItem.getQuantity());
            inventoryHistory.setPrice(product.getPrice());
            inventoryHistory.setTotalPrice(cartItem.getQuantity() * product.getPrice());
            inventoryHistory.setTransactionDate(Instant.now());
            inventoryHistory.setDescription("Xuất kho do khách đặt hàng");
            inventoryHistoryRepository.save(inventoryHistory);

            // Cập nhật tồn kho
            product.setQuantity(product.getQuantity() - cartItem.getQuantity());
            productService.update(product.getId(), product);
        }

        if (reqPlaceOrder.getPromotionId() != null) {
            Promotion promotion = promotionRepository.findById(reqPlaceOrder.getPromotionId())
                    .orElseThrow(() -> new AppException("Promotion not found"));

            // Kiểm tra điều kiện
            if (promotion.getOrderMinValue() != null && totalPrice < promotion.getOrderMinValue()) {
                throw new AppException("Đơn hàng chưa đạt giá trị tối thiểu để sử dụng mã khuyến mãi");
            }
            if ("0".equals(promotion.getStatus())) {
                throw new AppException("Mã khuyến mãi không còn hiệu lực");
            }
            if (promotion.getIsOncePerCustomer()) {
                List<Order> usedOrders = orderRepository.findByCustomerAndPromotion(customer, promotion);
                if (usedOrders != null && !usedOrders.isEmpty()) {
                    throw new AppException("Khách hàng đã sử dụng mã khuyến mãi này");
                }
            }
            if (Instant.now().isBefore(promotion.getStartDate()) || Instant.now().isAfter(promotion.getEndDate())) {
                throw new AppException("Mã khuyến mãi không còn hiệu lực");
            }
            if (promotion.getQtyLimit() <= 0) {
                throw new AppException("Mã khuyến mãi đã hết lượt sử dụng");
            }

            // Giảm lượt dùng & áp dụng
            promotion.setQtyLimit(promotion.getQtyLimit() - 1);
            promotionRepository.save(promotion);
            order.setPromotion(promotion);

            if (PromotionType.PERCENT.value().equals(promotion.getPromotionType())) {
                double discount = totalPrice * (promotion.getPromotionValue() / 100);
                order.setTotalPromotionValue(discount);
                totalPrice -= discount;
            } else {
                double discount = promotion.getPromotionValue();
                order.setTotalPromotionValue(discount);
                totalPrice -= discount;
            }
        }

        order.setTotalPrice(totalPrice);


        ShippingStatus shippingStatus = this.shippingStatusRepository.findByStatus(ShippingStatusType.WAIT_CONFIRM.value());
        OrderShippingEvent orderShippingEvent = new OrderShippingEvent();
        orderShippingEvent.setOrder(order);
        orderShippingEvent.setShippingStatus(shippingStatus);
        orderShippingEvent.setCreatedAt(Instant.now());
        orderShippingEvent = this.orderShippingEventService.createOrderShippingEvent(orderShippingEvent);
        order.getOrderShippingEvents().add(orderShippingEvent);


        for (CartItem cartItem : cartItems) {
            this.cartItemRepository.deleteById(cartItem.getId());
        }
        this.cartRepository.deleteById(cart.getId());

        order = this.orderRepository.save(order);
        ReqNotificationDTO reqNotificationDTO = new ReqNotificationDTO();
        reqNotificationDTO.setCustomerId(customer.getId());
        reqNotificationDTO.setOrderId(order.getId());
        reqNotificationDTO.setTitle("Đơn hàng mới #" + order.getCode());
        reqNotificationDTO.setContent("Bạn có một đơn hàng mới với tổng giá trị " + order.getTotalPrice() + " VND.");
        reqNotificationDTO.setType(NotificationType.CREATE_ORDER.value());
        notificationService.createNotification(reqNotificationDTO);
        ResOrderDTO resOrderDTO = orderMapper.toDto(order);
        if(PaymentMethod.TRANSFER.value().equals(reqPlaceOrder.getPaymentMethod())){
            log.info("[PAYOS] Creating payment link...");
            String description = "Thanh toan don hang";
            String returnUrl = "https://thebookheaven.io.vn/history";
            String cancelUrl = "https://thebookheaven.io.vn";
            PaymentLinkItem item = PaymentLinkItem.builder()
                    .name("Đơn hàng " + order.getCode())
                    .quantity(1)
                    .price((long) reqPlaceOrder.getTotalPrice())
                    .build();
            CreatePaymentLinkRequest request = CreatePaymentLinkRequest.builder()
                    .orderCode(ref)
                    .amount((long) reqPlaceOrder.getTotalPrice())
                    .description(description)
                    .returnUrl(returnUrl)
                    .cancelUrl(cancelUrl)
                    .item(item)
                    .build();
            log.info("[PAYOS] Request: {}", new Gson().toJson(request));

            CreatePaymentLinkResponse response = getPayOS().paymentRequests().create(request);
            log.info("[PAYOS] Response: {}", new Gson().toJson(response));

            resOrderDTO.setCheckoutUrl(response.getCheckoutUrl());
            resOrderDTO.setQrCode(response.getQrCode());
        }
        log.info("===== [PLACE ORDER DONE] orderId={} =====", order.getId());
        return resOrderDTO;
    }




    public ResultPaginationDTO fetchListOrder(Specification<Order> spec, Pageable pageable) {
        Page<Order> pageOrders = this.orderRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();
        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageOrders.getTotalPages());
        meta.setTotal(pageOrders.getTotalElements());
        rs.setMeta(meta);
        List<ResOrderDTO> resOrderDTOS = orderMapper.toDtoList(pageOrders.getContent());
        rs.setResult(resOrderDTOS);
        return rs;
    }

    public List<ResOrderDTO> getHistoryOrder(Long accountId) throws AppException {
        Account account = accountService.getAccountById(accountId);
        if (account == null) {
            throw new AppException("Account not found");
        }

        Customer customer = account.getCustomer();

        return orderMapper.toDtoList(this.orderRepository.findByCustomer(customer));
    }

    public ResOrderDTO updateOrder(ReqOrderUpdate rqOrderUpdate) throws AppException {
        Order order = this.orderRepository.findById(rqOrderUpdate.getId()).orElse(null);
        if (order == null) {
            throw new AppException("Order not found");
        }
        ShippingStatus shippingStatus = new ShippingStatus();
        if (rqOrderUpdate.getStatusId() != null) {
            shippingStatus = this.shippingStatusService.getShippingStatusById(rqOrderUpdate.getStatusId());
        } else if (rqOrderUpdate.getStatusShipping() != null) {
            shippingStatus = this.shippingStatusRepository.findByStatus(rqOrderUpdate.getStatusShipping());
        } else {
            throw new AppException("Shipping status is required");
        }
        OrderShippingEvent orderShippingEvent = new OrderShippingEvent();
        orderShippingEvent.setOrder(order);
        orderShippingEvent.setShippingStatus(shippingStatus);

        if (ShippingStatusType.CANCEL.value().equals(shippingStatus.getStatus())) {
            List<OrderItem> orderItems = order.getOrderItems();
            for (OrderItem orderItem : orderItems) {
                Product product = orderItem.getProduct();
                InventoryHistory inventoryHistory = new InventoryHistory();
                inventoryHistory.setProduct(product);
                inventoryHistory.setOrder(order);
                inventoryHistory.setType(InventoryHistoryType.IN.value());
                inventoryHistory.setActionType(ActionType.CANCEL_SALE.value());
                inventoryHistory.setCode("#HUY-" + order.getCode());
                inventoryHistory.setQtyStockBefore(product.getQuantity());
                inventoryHistory.setQtyChange((long) orderItem.getQuantity());
                inventoryHistory.setQtyStockAfter(product.getQuantity() + orderItem.getQuantity());
                inventoryHistory.setPrice(product.getPrice());
                inventoryHistory.setTotalPrice(orderItem.getQuantity() * product.getPrice());
                inventoryHistory.setTransactionDate(Instant.now());
                inventoryHistory.setDescription("Nhập do huỷ đơn hàng");
                inventoryHistoryRepository.save(inventoryHistory);
                product.setQuantity(product.getQuantity() + orderItem.getQuantity());
                this.productService.update(product.getId(), product);


            }
        }

        if (rqOrderUpdate.getNote() != null) {
            orderShippingEvent.setNote(rqOrderUpdate.getNote());
        }
        orderShippingEvent = this.orderShippingEventService.createOrderShippingEvent(orderShippingEvent);
        order.getOrderShippingEvents().add(orderShippingEvent);

        if (rqOrderUpdate.getStatus() != null) {
            order.setStatus(rqOrderUpdate.getStatus());
        } else {
            if(ShippingStatusType.WAIT_CONFIRM.value().equals(shippingStatus.getStatus())) {
                order.setStatus(ShippingStatusType.WAIT_CONFIRM.value());
            } else if (ShippingStatusType.CANCEL.value().equals(shippingStatus.getStatus())) {
                order.setStatus(ShippingStatusType.CANCEL.value());
            } else if (ShippingStatusType.COMPLETE.value().equals(shippingStatus.getStatus())) {
                order.setStatus(ShippingStatusType.COMPLETE.value());
                List<OrderItem> orderItems = order.getOrderItems();
                for (OrderItem orderItem : orderItems) {
                    Product product = orderItem.getProduct();
                    product.setSold(product.getSold() + orderItem.getQuantity());
                    this.productService.update(product.getId(), product);
                }
            } else {
                order.setStatus(StatusType.PROCESSING.value());
            }
        }
        if (rqOrderUpdate.getPaymentStatus() != null) {
            order.setPaymentStatus(rqOrderUpdate.getPaymentStatus());
        } else {
            if(ShippingStatusType.PAYMENTED.value().equals(shippingStatus.getStatus())){
                order.setPaymentStatus(BussinessValue.YES.value());
            }
        }
        if(ShippingStatusType.CANCEL.value().equals(shippingStatus.getStatus())){
            ReqNotificationDTO reqNotificationDTO = new ReqNotificationDTO();
            reqNotificationDTO.setCustomerId(order.getCustomer().getId());
            reqNotificationDTO.setOrderId(order.getId());
            reqNotificationDTO.setTitle("Hủy đơn hàng #" + order.getCode());
            reqNotificationDTO.setContent("Đơn hàng " +order.getCode() + " đã bị hủy.");
            reqNotificationDTO.setType(NotificationType.CANCEL_ORDER.value());
            notificationService.createNotification(reqNotificationDTO);
        }else {
            ReqNotificationDTO reqNotificationDTO = new ReqNotificationDTO();
            reqNotificationDTO.setCustomerId(order.getCustomer().getId());
            reqNotificationDTO.setOrderId(order.getId());
            reqNotificationDTO.setTitle("Cập nhật đơn hàng #" + order.getCode());
            reqNotificationDTO.setContent("Đơn hàng của bạn đã được cập nhật trạng thái: " + shippingStatus.getLabel() + ".");
            reqNotificationDTO.setType(NotificationType.UPDATE_ORDER.value());
            notificationService.createNotification(reqNotificationDTO);
        }


        return orderMapper.toDto(this.orderRepository.save(order));
    }

    public Order findByTransactionRef(String transactionRef) {
        return orderRepository.findByVnpTxnRef(transactionRef);
    }

    public List<ReqMonthlyRevenue> getMonthlyRevenueByYear(int year) {
        List<ReqMonthlyRevenue> res = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            LocalDateTime start = LocalDateTime.of(year, i, 1, 0, 0);
            LocalDateTime end = LocalDateTime.of(year, i, start.getMonth().length(start.toLocalDate().isLeapYear()), 23, 59);
            Instant startInstant = start.atZone(ZoneId.systemDefault()).toInstant();
            Instant endInstant = end.atZone(ZoneId.systemDefault()).toInstant();
            List<Order> orders = orderRepository.findByCreatedAtBetween(startInstant, endInstant);
            long total = 0;
            for (Order order : orders) {
                total += order.getTotalPrice();
            }
            ReqMonthlyRevenue reqMonthlyRevenue = new ReqMonthlyRevenue();
            reqMonthlyRevenue.setMonth(i);
            reqMonthlyRevenue.setRevenue(total);
            res.add(reqMonthlyRevenue);
        }
        return res;
    }


    @Transactional(rollbackFor = {Exception.class})
    public ResOrderDTO returnOrder(Long id, ReqReturnOrder rqCreateOrder) throws AppException {
        Order order = this.orderRepository.findById(id).orElse(null);
        if (order == null) {
            throw new AppException("Order not found");
        }

        Order returnOrder = new Order();
        returnOrder.setCode(generateRefundCode(order));
        returnOrder.setType(OrderType.RETURN.value());
        returnOrder.setCustomer(order.getCustomer());
        returnOrder.setReceiverEmail(order.getReceiverEmail());
        returnOrder.setReceiverName(order.getReceiverName());
        returnOrder.setReceiverAddress(order.getReceiverAddress());
        returnOrder.setReceiverPhone(order.getReceiverPhone());
        returnOrder.setPaymentMethod(rqCreateOrder.getPaymentMethod());
        returnOrder.setParentOrder(order);
        returnOrder.setTotalPrice(0.0);
        returnOrder = orderRepository.save(returnOrder);

        Double totalPrice = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();
        for(ReqReturnOderItem items : rqCreateOrder.getOrderItems()){
            Optional<Product> productOptional = productRepository.findById(items.getProductId());
            if(productOptional.isEmpty()){
                throw new AppException("Sản phẩm không tồn tại");
            }
            Product product = productOptional.get();
            totalPrice += items.getQuantity() * product.getPrice();

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(returnOrder);
            orderItem.setQuantity(items.getQuantity());
            orderItem.setPrice(product.getPrice());
            orderItem.setTotalPrice(items.getQuantity() * product.getPrice());
            orderItem.setCapitalPrice(items.getQuantity() * product.getCapitalPrice());
            orderItem.setTotalCapitalPrice(items.getQuantity() * product.getCapitalPrice());
            orderItem = this.orderItemRepository.save(orderItem);
            orderItem.setProduct(product);

            orderItemRepository.save(orderItem);
            orderItem.setOrder(returnOrder);
            orderItems.add(orderItem);

            Optional<OrderItem> originOrderItem = orderItemRepository.findById(items.getOrderItemId());
            if(originOrderItem.isPresent()){
                OrderItem originItem = originOrderItem.get();
                if(originItem.getReturnQty() + items.getQuantity() > originItem.getQuantity()){
                    throw new AppException("Return quantity exceeds purchased quantity for product ID: " + originItem.getProduct().getId());
                }
                originItem.setReturnQty(originItem.getReturnQty() + items.getQuantity());
                orderItemRepository.save(originItem);
            }

            InventoryHistory inventoryHistory = new InventoryHistory();
            inventoryHistory.setProduct(product);
            inventoryHistory.setOrder(order);
            inventoryHistory.setType(InventoryHistoryType.IN.value());
            inventoryHistory.setActionType(ActionType.RETURN_SALE.value());
            inventoryHistory.setCode("#TH-" + returnOrder.getCode());
            inventoryHistory.setQtyStockBefore(product.getQuantity());
            inventoryHistory.setQtyChange((long) items.getQuantity());
            inventoryHistory.setQtyStockAfter(product.getQuantity() + items.getQuantity());
            inventoryHistory.setPrice(product.getPrice());
            inventoryHistory.setTotalPrice(items.getQuantity() * product.getPrice());
            inventoryHistory.setTransactionDate(Instant.now());
            inventoryHistory.setDescription("Nhập do trả hàng");
            inventoryHistoryRepository.save(inventoryHistory);

            product.setQuantity(product.getQuantity() + items.getQuantity());
            this.productService.update(product.getId(), product);

        }
        if(rqCreateOrder.getTotalPromotionValue() != null && rqCreateOrder.getPromotionId() != null){
            Promotion promotion = promotionRepository.findById(rqCreateOrder.getPromotionId())
                    .orElseThrow(() -> new AppException("Promotion not found"));
            promotion.setQtyLimit(promotion.getQtyLimit() + 1);
            promotionRepository.save(promotion);
            returnOrder.setPromotion(promotion);
            returnOrder.setTotalPromotionValue(rqCreateOrder.getTotalPromotionValue());
            totalPrice -= rqCreateOrder.getTotalPromotionValue();
        }

        if(rqCreateOrder.getReturnFee() != null){
            if(ValueType.PERCENT.value().equals(rqCreateOrder.getReturnFeeType())) {
                totalPrice -= (totalPrice * (rqCreateOrder.getReturnFee() / 100));
            }
            else {
                totalPrice -= rqCreateOrder.getReturnFee();
            }
        }

        ShippingStatus shippingStatus = shippingStatusRepository.findByStatus(ShippingStatusType.RETURN.value());
        if(shippingStatus == null){
            throw new AppException("Shipping status not found");
        }
        OrderShippingEvent orderShippingEvent = new OrderShippingEvent();
        orderShippingEvent.setOrder(returnOrder);
        orderShippingEvent.setShippingStatus(shippingStatus);
        orderShippingEvent = this.orderShippingEventService.createOrderShippingEvent(orderShippingEvent);
        returnOrder.getOrderShippingEvents().add(orderShippingEvent);
        returnOrder.setStatus(StatusType.RETURN.value());
        returnOrder.setOrderItems(orderItems);
        returnOrder.setTotalPrice(totalPrice);
        return orderMapper.toDto(this.orderRepository.save(returnOrder));
    }

    private String generateRefundCode(Order order) {
        Long parentOrderId = order.getId();
        Order parentOrder = this.orderRepository.findById(parentOrderId).orElse(null);
        List<Order> childOrders = this.orderRepository.findByParentOrder(parentOrder);

        int refundCount = 1;
        if(!childOrders.isEmpty()){
            refundCount = childOrders.size() + 1;
        }
        return order.getCode() + "-TH" + String.format("%02d", refundCount);
    }

    public Order getOrderById(Long id) throws AppException {
        Order order = this.orderRepository.findById(id).orElse(null);
        if (order == null) {
            throw new AppException("Order not found");
        }
        return order;
    }



}


