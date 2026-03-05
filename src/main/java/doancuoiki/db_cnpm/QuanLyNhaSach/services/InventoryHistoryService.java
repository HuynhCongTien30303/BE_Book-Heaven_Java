package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.InventoryHistoryType;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqUpdateAccountDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.AccountRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.InventoryHistoryRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.BeanUtils;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class InventoryHistoryService {
    private final InventoryHistoryRepository inventoryHistoryRepository;


    public ResultPaginationDTO fetchListInventoryHistory(Specification<InventoryHistory> spec, Pageable pageable) {
        Page<InventoryHistory> inventoryHistoryPage = inventoryHistoryRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();
        meta.setPage(inventoryHistoryPage.getNumber() + 1);
        meta.setPageSize(inventoryHistoryPage.getSize());
        meta.setPages(inventoryHistoryPage.getTotalPages());
        meta.setTotal(inventoryHistoryPage.getTotalElements());
        rs.setMeta(meta);
        List<InventoryHistory> inventoryHistories = inventoryHistoryPage.getContent();
        List<ResInventoryHistoryDTO> resInventoryHistoryDTOs = inventoryHistories.stream().map(inventoryHistory -> {
            return ResInventoryHistoryDTO.builder()
                    .id(inventoryHistory.getId())
                    .code(inventoryHistory.getCode())
                    .actionType(inventoryHistory.getActionType())
                    .productId(inventoryHistory.getProduct() != null ? inventoryHistory.getProduct().getId() : 0)
                    .productName(inventoryHistory.getProduct() != null ? inventoryHistory.getProduct().getName() : "")
                    .orderId(inventoryHistory.getOrder() != null ? inventoryHistory.getOrder().getId() : 0)
                    .importReceiptId(inventoryHistory.getImportReceipt() != null ? inventoryHistory.getImportReceipt().getId() : 0)
                    .type(inventoryHistory.getType())
                    .qtyStockBefore(inventoryHistory.getQtyStockBefore())
                    .qtyChange(inventoryHistory.getQtyChange())
                    .qtyStockAfter(inventoryHistory.getQtyStockAfter())
                    .price(inventoryHistory.getPrice())
                    .totalPrice(inventoryHistory.getTotalPrice())
                    .transactionDate(inventoryHistory.getTransactionDate() != null ? inventoryHistory.getTransactionDate().toString() : "")
                    .build();
        }).toList();
        rs.setResult(resInventoryHistoryDTOs);
        return rs;
    }

    public ResStatisticalInventoryHisDTO getInventoryHistoryStats(String startDate, String endDate) {
        Double openingValue = 0D;
        Long openingQty = 0L;
        if(startDate != null && !startDate.isEmpty()) {
            List<InventoryHistory> beforeList = inventoryHistoryRepository.getInventoryHistoryBeforeDate(startDate);
            for(InventoryHistory history : beforeList) {
                if(InventoryHistoryType.IN.value().equals(history.getType())) {
                    openingQty += history.getQtyChange();
                    openingValue += history.getTotalPrice();
                } else if(InventoryHistoryType.OUT.value().equals(history.getType())) {
                    openingQty -= history.getQtyChange();
                    openingValue -= history.getTotalPrice();
                }
            }
        }

        if(startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
            List<InventoryHistory> filterList = inventoryHistoryRepository.getInventoryHistoriesFilterByDate(startDate, endDate);
            Double importQty = 0D;
            Double importValue = 0D;
            Double exportQty = 0D;
            Double exportValue = 0D;
            for(InventoryHistory history : filterList) {
                if(InventoryHistoryType.IN.value().equals(history.getType())) {
                    importQty += history.getQtyChange();
                    importValue += history.getTotalPrice();
                } else if(InventoryHistoryType.OUT.value().equals(history.getType())) {
                    exportQty += history.getQtyChange();
                    exportValue += history.getTotalPrice();
                }
            }
            return ResStatisticalInventoryHisDTO.builder()
                    .openingQty(openingQty)
                    .openingValue(openingValue)
                    .importQty(importQty.longValue())
                    .importValue(importValue)
                    .exportQty(exportQty.longValue())
                    .exportValue(exportValue)
                    .closingQty(openingQty + importQty.longValue() - exportQty.longValue())
                    .closingValue(openingValue + importValue - exportValue)
                    .build();
        } else {
            List<InventoryHistory> filterList = inventoryHistoryRepository.findAll();
            Double importQty = 0D;
            Double importValue = 0D;
            Double exportQty = 0D;
            Double exportValue = 0D;
            for(InventoryHistory history : filterList) {
                if(InventoryHistoryType.IN.value().equals(history.getType())) {
                    importQty += history.getQtyChange();
                    importValue += history.getTotalPrice();
                } else if(InventoryHistoryType.OUT.value().equals(history.getType())) {
                    exportQty += history.getQtyChange();
                    exportValue += history.getTotalPrice();
                }
            }
            return ResStatisticalInventoryHisDTO.builder()
                    .openingQty(0L)
                    .openingValue(0D)
                    .importQty(importQty.longValue())
                    .importValue(importValue)
                    .exportQty(exportQty.longValue())
                    .exportValue(exportValue)
                    .closingQty(0L + importQty.longValue() - exportQty.longValue())
                    .closingValue(0D + importValue - exportValue)
                    .build();
        }

    }



}
