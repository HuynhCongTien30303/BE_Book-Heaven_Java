package doancuoiki.db_cnpm.QuanLyNhaSach.services;


import doancuoiki.db_cnpm.QuanLyNhaSach.domain.InventoryHistory;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Order;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.OrderItem;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Product;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.InventoryHistoryType;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.StatusType;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResDetailDateOrderReportItem;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResOrderReportItem;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResOrderStatistic;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResReportInventoryDetailItemDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResReportInventoryItemDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResReportProductDetailItemDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResReportProductItemDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.InventoryHistoryRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.OrderRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ProductRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.DateUtils;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
@AllArgsConstructor
public class ReportService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final InventoryHistoryRepository inventoryHistoryRepository;

    public List<ResOrderReportItem> reportByOrder(String startDate, String endDate){
        List<Order> orders;
        if(StringUtils.isBlank(startDate) || StringUtils.isBlank(endDate)){
            List<String> statusList = Arrays.asList(StatusType.COMPLETE.value(), StatusType.RETURN.value());
            orders = orderRepository.findByStatusIn(statusList);
        }else {
            orders = orderRepository.getOrdersByDateRangeAndStatus(startDate, endDate);
        }

        Map<String, ResOrderReportItem> reportItemMap = new TreeMap<>();
        for(Order order : orders){
            // Skip if createdAt is null
            if(order.getCreatedAt() == null) {
                continue;
            }
            
            String dateStr = DateUtils.parseDateToStr("dd/MM/yyyy", Date.from(order.getCreatedAt()));
            ResOrderReportItem item = reportItemMap.get(dateStr);
            if(item == null){
                item = ResOrderReportItem.builder()
                        .key(dateStr)
                        .totalReturn(0D)
                        .netRevenue(0D)
                        .totalAmount(0D)
                        .total(0D)
                        .totalDiscount(0D)
                        .totalCapitalPrice(0D)
                        .totalProfit(0D)
                        .totalOrder(0)
                        .build();
                reportItemMap.put(dateStr, item);
            }
            
            // Handle null values safely
            Double discount = order.getTotalPromotionValue() != null ? order.getTotalPromotionValue() : 0.0;
            Double orderTotalPrice = order.getTotalPrice() != null ? order.getTotalPrice() : 0.0;
            Double total = orderTotalPrice + discount;
            
            // Handle null orderItems list
            double totalCapitalPrice = 0.0;
            if(order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
                totalCapitalPrice = order.getOrderItems().stream()
                        .mapToDouble(orderItem -> orderItem.getTotalCapitalPrice() != null ? orderItem.getTotalCapitalPrice() : 0.0)
                        .sum();
            }

            if(StatusType.RETURN.value().equals(order.getStatus())){
                item.setTotal(item.getTotal() + total);
                item.setTotalReturn(item.getTotalReturn() + (total - discount));
                item.setTotalCapitalPrice(item.getTotalCapitalPrice() - totalCapitalPrice);
                item.setTotalDiscount(item.getTotalDiscount() - discount);
            }else {
                double profit = total - discount - totalCapitalPrice;
                item.setTotal( item.getTotal() + total);
                item.setTotalDiscount(item.getTotalDiscount() + discount);
                item.setTotalReturn(item.getTotalReturn() + 0D);
                item.setTotalCapitalPrice(item.getTotalCapitalPrice() + totalCapitalPrice);
                item.setTotalAmount(item.getTotalAmount() + (total-discount));
                item.setTotalProfit(item.getTotalProfit() + profit);
                item.setTotalOrder(item.getTotalOrder() + 1);
            }
            item.setNetRevenue(item.getTotalAmount() - item.getTotalReturn());
            item.setTotalProfit(item.getNetRevenue() - item.getTotalCapitalPrice());
            reportItemMap.put(dateStr, item);
        }
        return new ArrayList<>(reportItemMap.values());
    }

    @SneakyThrows
    public List<ResDetailDateOrderReportItem> reportDetailDateOrder(String date){
        SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date parsedDate = inputFormat.parse(date);
        String formattedDate = outputFormat.format(parsedDate);
        List<Order> orders = orderRepository.getOrdersByDateRangeAndStatus(formattedDate, formattedDate);
        List<ResDetailDateOrderReportItem> listDetailDateOrderReport = new ArrayList<>();
        for(Order order : orders){
            ResDetailDateOrderReportItem item = new ResDetailDateOrderReportItem();
            item.setId(order.getId());
            item.setCode(order.getCode());
            item.setCustomerName(order.getCustomer() != null ? order.getCustomer().getName() : "Khách lẻ");
            if(StatusType.RETURN.value().equals(order.getStatus())) {
                item.setTotal(-order.getTotalPrice());
                item.setTotalDiscount(-order.getTotalPromotionValue());
                item.setTotalAmount(-(order.getTotalPrice() - order.getTotalPromotionValue()));
                double totalCapitalPrice = 0.0;
                if(order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
                    totalCapitalPrice = order.getOrderItems().stream()
                            .mapToDouble(orderItem -> orderItem.getTotalCapitalPrice() != null ? orderItem.getTotalCapitalPrice() : 0.0)
                            .sum();
                }
                item.setTotalCapitalPrice(-totalCapitalPrice);
                item.setTotalProfit(item.getTotalAmount() - item.getTotalCapitalPrice());
            }else {
                item.setTotalDiscount(order.getTotalPromotionValue());
                item.setTotalAmount(order.getTotalPrice() - order.getTotalPromotionValue());
                item.setTotal(order.getTotalPrice());
                double totalCapitalPrice = 0.0;
                if(order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
                    totalCapitalPrice = order.getOrderItems().stream()
                            .mapToDouble(orderItem -> orderItem.getTotalCapitalPrice() != null ? orderItem.getTotalCapitalPrice() : 0.0)
                            .sum();
                }
                item.setTotalCapitalPrice(totalCapitalPrice);
                item.setTotalProfit(item.getTotalAmount() - item.getTotalCapitalPrice());
            }
            listDetailDateOrderReport.add(item);
        }
        return listDetailDateOrderReport;
    }


    public ResOrderStatistic statisticOrder(String startDate, String endDate) {
        List<Order> orders = orderRepository.getOrdersForStatistic(startDate, endDate);

        // Khởi tạo các biến thống kê
        long totalOrder = 0;
        double totalAmountCompleted = 0.0;
        double totalAmountReturn = 0.0;
        double totalAmountCancel = 0.0;
        double totalAmountProcessing = 0.0;
        double totalAmountWaitConfirm = 0.0;
        double totalCapitalPriceCompleted = 0.0;
        double totalCapitalPriceReturn = 0.0;
        Set<Long> uniqueCustomerIds = new HashSet<>();

        for (Order order : orders) {
            if (order == null) continue;

            totalOrder++;

            double orderTotal = order.getTotalPrice() != null ? order.getTotalPrice() : 0.0;
            String status = order.getStatus() != null ? order.getStatus() : "";

            double orderCapitalPrice = 0.0;
            if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
                orderCapitalPrice = order.getOrderItems().stream()
                        .mapToDouble(item -> item.getTotalCapitalPrice() != null ? item.getTotalCapitalPrice() : 0.0)
                        .sum();
            }

            // Thống kê theo trạng thái
            switch (status.toLowerCase()) {
                case "completed":
                    totalAmountCompleted += orderTotal;
                    totalCapitalPriceCompleted += orderCapitalPrice;
                    // Đếm khách hàng unique (chỉ cần check customer != null vì id là primitive long)
                    if (order.getCustomer() != null) {
                        uniqueCustomerIds.add(order.getCustomer().getId());
                    }
                    break;

                case "returned":
                    totalAmountReturn += orderTotal;
                    totalCapitalPriceReturn += orderCapitalPrice;
                    break;

                case "cancelled":
                    totalAmountCancel += orderTotal;
                    break;

                case "processing":
                    totalAmountProcessing += orderTotal;
                    break;

                case "wait_confirm":
                case "waitconfirm":
                    totalAmountWaitConfirm += orderTotal;
                    break;
            }
        }

        double totalAmount = totalAmountCompleted - totalAmountReturn;
        double totalCapitalPrice = totalCapitalPriceCompleted - totalCapitalPriceReturn;
        double totalProfit = totalAmount - totalCapitalPrice;

        return ResOrderStatistic.builder()
                .totalOrder(totalOrder)
                .totalAmount(totalAmount)
                .totalAmountReturn(totalAmountReturn)
                .totalAmountCancel(totalAmountCancel)
                .totalAmountProcessing(totalAmountProcessing)
                .totalAmountWaitConfirm(totalAmountWaitConfirm)
                .totalAmountCompleted(totalAmountCompleted)
                .totalCapitalPrice(totalCapitalPrice)
                .totalProfit(totalProfit)
                .totalCustomer((long) uniqueCustomerIds.size())
                .build();
    }

    public List<ResReportProductItemDTO> reportProduct(String startDate, String endDate) {
        List<Order> orders;
        if(StringUtils.isBlank(startDate) || StringUtils.isBlank(endDate)){
            List<String> statusList = Arrays.asList(StatusType.COMPLETE.value(), StatusType.RETURN.value());
            orders = orderRepository.findByStatusIn(statusList);
        } else {
            orders = orderRepository.getOrdersByDateRangeAndStatus(startDate, endDate);
        }

        if(orders == null || orders.isEmpty()){
            return new ArrayList<>();
        }

        Map<Long, ResReportProductItemDTO> productReportMap = new HashMap<>();

        for(Order order : orders){
            if(order.getOrderItems() == null || order.getOrderItems().isEmpty()) continue;
            
            boolean isReturn = StatusType.RETURN.value().equals(order.getStatus());
            
            for(OrderItem orderItem : order.getOrderItems()){
                if(orderItem.getProduct() == null) continue;
                
                Product product = orderItem.getProduct();
                Long productId = product.getId();
                ResReportProductItemDTO reportItem = productReportMap.get(productId);

                if(reportItem == null){
                    reportItem = new ResReportProductItemDTO();
                    reportItem.setProductId(productId);
                    reportItem.setProductName(product.getName());
                    reportItem.setQtySale(0.0);
                    reportItem.setQtyReturn(0.0);
                    reportItem.setTotalReturn(0.0);
                    reportItem.setTotalRevenue(0.0);
                    reportItem.setTotalCapitalPrice(0.0);
                    productReportMap.put(productId, reportItem);
                }

                double itemTotal = orderItem.getTotalPrice() != null ? orderItem.getTotalPrice() : 0.0;
                double itemCapital = orderItem.getTotalCapitalPrice() != null ? orderItem.getTotalCapitalPrice() : 0.0;

                if(isReturn){
                    reportItem.setQtyReturn(reportItem.getQtyReturn() + orderItem.getQuantity());
                    reportItem.setTotalReturn(reportItem.getTotalReturn() + itemTotal);
                    reportItem.setTotalCapitalPrice(reportItem.getTotalCapitalPrice() - itemCapital);
                } else {
                    reportItem.setQtySale(reportItem.getQtySale() + orderItem.getQuantity());
                    reportItem.setTotalRevenue(reportItem.getTotalRevenue() + itemTotal);
                    reportItem.setTotalCapitalPrice(reportItem.getTotalCapitalPrice() + itemCapital);
                }
            }
        }

        List<ResReportProductItemDTO> result = new ArrayList<>(productReportMap.values());
        
        for(ResReportProductItemDTO item : result){
            item.setTotalNetRevenue(item.getTotalRevenue() - item.getTotalReturn());
            item.setTotalProfit(item.getTotalNetRevenue() - item.getTotalCapitalPrice());
            if(item.getTotalNetRevenue() != 0){
                item.setRate((item.getTotalProfit() / item.getTotalNetRevenue()) * 100);
            } else {
                item.setRate(0.0);
            }
        }
        result.sort((a, b) -> Double.compare(b.getQtySale(), a.getQtySale()));
        return result;
    }

    public List<ResReportInventoryItemDTO> reportProductInventory(String startDate, String endDate) {
        List<Product> products = productRepository.findAll();

        if(products == null || products.isEmpty()){
            return new ArrayList<>();
        }

        Map<Long, ResReportInventoryItemDTO> inventoryReportMap = new HashMap<>();

        for(Product product : products){
            ResReportInventoryItemDTO inventoryItem = new ResReportInventoryItemDTO();
            inventoryItem.setProductId(product.getId());
            inventoryItem.setProductName(product.getName());

            List<InventoryHistory> openingHistory;
            if(StringUtils.isNotBlank(startDate)){
                openingHistory = inventoryHistoryRepository.getInventoryHistoryBeforeDate(startDate);
            } else {
                openingHistory = new ArrayList<>();
            }

            Double openingQty = 0.0;
            Double openingValue = 0.0;

            for(InventoryHistory history : openingHistory){
                if(history.getProduct() == null || history.getProduct().getId() != product.getId()){
                    continue;
                }

                Long qtyChange = history.getQtyChange() != null ? history.getQtyChange() : 0L;
                Double totalPrice = history.getTotalPrice() != null ? history.getTotalPrice() : 0.0;

                if(InventoryHistoryType.IN.value().equals(history.getType())){
                    openingQty += qtyChange;
                    openingValue += totalPrice;
                } else if(InventoryHistoryType.OUT.value().equals(history.getType())){
                    openingQty -= qtyChange;
                    openingValue -= totalPrice;
                }
            }

            inventoryItem.setOpeningStockQty(openingQty);
            inventoryItem.setOpeningStockValue(openingValue);

            List<InventoryHistory> periodHistory;
            if(StringUtils.isNotBlank(startDate) && StringUtils.isNotBlank(endDate)){
                periodHistory = inventoryHistoryRepository.getInventoryHistoriesFilterByDate(startDate, endDate);
            } else {
                periodHistory = inventoryHistoryRepository.findAll();
            }

            Double importQty = 0.0;
            Double importValue = 0.0;
            Double exportQty = 0.0;
            Double exportValue = 0.0;

            for(InventoryHistory history : periodHistory){
                if(history.getProduct() == null || history.getProduct().getId() != product.getId()){
                    continue;
                }

                Long qtyChange = history.getQtyChange() != null ? history.getQtyChange() : 0L;
                Double totalPrice = history.getTotalPrice() != null ? history.getTotalPrice() : 0.0;

                if(InventoryHistoryType.IN.value().equals(history.getType())){
                    importQty += qtyChange;
                    importValue += totalPrice;
                } else if(InventoryHistoryType.OUT.value().equals(history.getType())){
                    exportQty += qtyChange;
                    exportValue += totalPrice;
                }
            }

            inventoryItem.setImportQty(importQty);
            inventoryItem.setImportValue(importValue);
            inventoryItem.setExportQty(exportQty);
            inventoryItem.setExportValue(exportValue);

            Double closingQty = openingQty + importQty - exportQty;
            Double closingValue = openingValue + importValue - exportValue;

            inventoryItem.setClosingStockQty(closingQty);
            inventoryItem.setClosingStockValue(closingValue);

            if(importQty > 0 || exportQty > 0 || openingQty > 0){
                inventoryReportMap.put(product.getId(), inventoryItem);
            }
        }

        List<ResReportInventoryItemDTO> result = new ArrayList<>(inventoryReportMap.values());
        result.sort((a, b) -> Double.compare(b.getOpeningStockQty(), a.getOpeningStockQty()));

        return result;
    }

    public List<ResReportProductDetailItemDTO> reportProductDetailById(Long productId, String startDate, String endDate) {
        List<Order> orders;
        if(StringUtils.isBlank(startDate) || StringUtils.isBlank(endDate)){
            List<String> statusList = Arrays.asList(StatusType.COMPLETE.value(), StatusType.RETURN.value());
            orders = orderRepository.findByStatusIn(statusList);
        } else {
            orders = orderRepository.getOrdersByDateRangeAndStatus(startDate, endDate);
        }

        if(orders == null || orders.isEmpty()){
            return new ArrayList<>();
        }

        Map<Long, ResReportProductDetailItemDTO> detailReportMap = new HashMap<>();

        for(Order order : orders){
            if(order.getOrderItems() == null || order.getOrderItems().isEmpty()) continue;

            boolean isReturn = StatusType.RETURN.value().equals(order.getStatus());

            for(OrderItem orderItem : order.getOrderItems()){
                if(orderItem.getProduct() == null) continue;
                
                if(orderItem.getProduct().getId() != productId) continue;

                Long orderId = order.getId();
                ResReportProductDetailItemDTO detailItem = detailReportMap.get(orderId);

                double itemTotal = orderItem.getTotalPrice() != null ? orderItem.getTotalPrice() : 0.0;
                double itemCapital = orderItem.getTotalCapitalPrice() != null ? orderItem.getTotalCapitalPrice() : 0.0;
                long itemQty = orderItem.getQuantity();

                if(detailItem == null){
                    detailItem = new ResReportProductDetailItemDTO();
                    detailItem.setOrderId(orderId);
                    detailItem.setOrderCode(order.getCode());
                    detailItem.setOrderDate(order.getCreatedAt());
                    detailItem.setOrderStatus(order.getStatus());

                    if(isReturn){
                        detailItem.setQty((double) -itemQty);
                        detailItem.setTotalRevenue(-itemTotal);
                        detailItem.setTotalCapitalPrice(-itemCapital);
                    } else {
                        detailItem.setQty((double) itemQty);
                        detailItem.setTotalRevenue(itemTotal);
                        detailItem.setTotalCapitalPrice(itemCapital);
                    }

                    detailReportMap.put(orderId, detailItem);
                } else {
                    if(isReturn){
                        detailItem.setQty(detailItem.getQty() - itemQty);
                        detailItem.setTotalRevenue(detailItem.getTotalRevenue() - itemTotal);
                        detailItem.setTotalCapitalPrice(detailItem.getTotalCapitalPrice() - itemCapital);
                    } else {
                        detailItem.setQty(detailItem.getQty() + itemQty);
                        detailItem.setTotalRevenue(detailItem.getTotalRevenue() + itemTotal);
                        detailItem.setTotalCapitalPrice(detailItem.getTotalCapitalPrice() + itemCapital);
                    }
                }
            }
        }

        List<ResReportProductDetailItemDTO> result = new ArrayList<>(detailReportMap.values());
        
        for(ResReportProductDetailItemDTO item : result){
            double revenue = item.getTotalRevenue() != null ? item.getTotalRevenue() : 0.0;
            double capital = item.getTotalCapitalPrice() != null ? item.getTotalCapitalPrice() : 0.0;
            item.setTotalProfit(revenue - capital);
        }
        
        result.sort((a, b) -> {
            if(a.getOrderDate() == null && b.getOrderDate() == null) return 0;
            if(a.getOrderDate() == null) return 1;
            if(b.getOrderDate() == null) return -1;
            return a.getOrderDate().compareTo(b.getOrderDate());
        });

        return result;
    }

    public List<ResReportInventoryDetailItemDTO> reportProductInventoryDetail(Long productId, String startDate, String endDate) {
        List<InventoryHistory> inventoryHistories;

        if(StringUtils.isNotBlank(startDate) && StringUtils.isNotBlank(endDate)){
            inventoryHistories = inventoryHistoryRepository.getInventoryHistoriesFilterByDate(startDate, endDate);
        } else {
            inventoryHistories = inventoryHistoryRepository.findAll();
        }

        if(inventoryHistories == null || inventoryHistories.isEmpty()){
            return new ArrayList<>();
        }

        List<ResReportInventoryDetailItemDTO> result = new ArrayList<>();

        for(InventoryHistory history : inventoryHistories){
            if(history.getProduct() == null || history.getProduct().getId() != productId){
                continue;
            }

            ResReportInventoryDetailItemDTO detailItem = new ResReportInventoryDetailItemDTO();
            detailItem.setId(history.getId());
            detailItem.setTransactionDate(history.getTransactionDate());
            detailItem.setType(history.getType());
            detailItem.setQtyBefore(history.getQtyStockBefore());
            detailItem.setQtyChange(history.getQtyChange());
            detailItem.setQtyAfter(history.getQtyStockAfter());
            detailItem.setPrice(history.getPrice());
            detailItem.setTotalPrice(history.getTotalPrice());
            detailItem.setDescription(history.getDescription());

            if(history.getOrder() != null){
                detailItem.setReferenceType("Đơn hàng");
                detailItem.setReferenceCode(history.getOrder().getCode());
            } else if(history.getImportReceipt() != null){
                detailItem.setReferenceType("Phiếu nhập");
                detailItem.setReferenceCode(history.getImportReceipt().getCode());
            } else {
                detailItem.setReferenceType("Khác");
                detailItem.setReferenceCode("");
            }

            result.add(detailItem);
        }

        result.sort((a, b) -> {
            if(a.getTransactionDate() == null && b.getTransactionDate() == null) return 0;
            if(a.getTransactionDate() == null) return 1;
            if(b.getTransactionDate() == null) return -1;
            return a.getTransactionDate().compareTo(b.getTransactionDate());
        });

        return result;
    }
}
