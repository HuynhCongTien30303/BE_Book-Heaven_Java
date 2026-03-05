package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.ActionType;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.ImportReceiptType;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.InventoryHistoryType;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.StatusType;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResImportReceiptDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.ImportReceiptMapper;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ImportReceiptDetailRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ImportReceiptRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.InventoryHistoryRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ProductRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.SecurityUtil;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ImportReceiptService {
    private final ImportReceiptRepository importReceiptRepository;

    private final EmployeeService employeeService;

    private final SupplyService supplyService;

    private final ImportReceiptDetailRepository importReceiptDetaiRepository;

    private final InventoryHistoryRepository inventoryHistoryRepository;

    private final ImportReceiptMapper importReceiptMapper;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final AccountService accountService;

    @Transactional(rollbackFor = Exception.class)
    public ImportReceipt createImportReceipt(ReqCreateImportReceipt reqCreateImportReceipt) throws AppException {
        ImportReceipt importReceipt = new ImportReceipt();
        Employee employee = employeeService.getEmployeeByEmail(reqCreateImportReceipt.getEmployeeEmail());
        if (employee != null) {
            importReceipt.setEmployee(employee);
        }
        importReceipt.setTotalAmount(reqCreateImportReceipt.getTotalPrice());
        importReceipt.setStatus(StatusType.PROCESSING.value());
        importReceipt.setType(ImportReceiptType.IMPORT.value());
        importReceipt = importReceiptRepository.save(importReceipt);
        String importReceiptCode = "NH" + StringUtils.right("000000" + importReceipt.getId(), 6);
        importReceipt.setCode(importReceiptCode);
        for (ReqCreateImportReceiptItem reqCreateImportReceiptItem : reqCreateImportReceipt.getImportReceiptItems()) {
            ImportReceiptDetail importReceiptItem = new ImportReceiptDetail();
            importReceiptItem.setImportReceipt(importReceipt);
            importReceiptItem.setQuantity(reqCreateImportReceiptItem.getQuantity());
            ReqGetSupply reqGetSupply = new ReqGetSupply();
            reqGetSupply.setProductId(reqCreateImportReceiptItem.getProductId());
            reqGetSupply.setSupplierId(reqCreateImportReceiptItem.getSupplierId());
            Supply supply = supplyService.getSupplyBySupplierIdAndProductId(reqGetSupply);
            if (supply != null) {
                importReceiptItem.setSupply(supply);
                importReceiptItem.setPrice(supply.getSupplyPrice());
                importReceiptItem.setTotalPrice(
                        reqCreateImportReceiptItem.getQuantity() * supply.getSupplyPrice());
            } else {
                throw new AppException("Cung ứng không tồn tại");
            }
            importReceiptDetaiRepository.save(importReceiptItem);
            importReceipt.getImportReceiptDetails().add(importReceiptItem);
        }

        return importReceiptRepository.save(importReceipt);

    }

    @Transactional(rollbackFor = Exception.class)
    public ImportReceipt completeImportReceipt(Long importReceiptId) throws AppException {
        ImportReceipt importReceipt = importReceiptRepository.findById(importReceiptId).orElse(null);
        if (importReceipt == null) {
            throw new AppException("Import receipt not found");
        }
        importReceipt.setStatus(StatusType.COMPLETE.value());
        List<ImportReceiptDetail> ipDetail = importReceipt.getImportReceiptDetails();
        ipDetail.forEach(importReceiptDetail -> {
            Product product = importReceiptDetail.getSupply().getProduct();
            Long oldQuantity = product.getQuantity();
            Double oldCapitalPrice = product.getCapitalPrice();
            Long importQuantity = (long) importReceiptDetail.getQuantity();
            Double importCapitalPrice = importReceiptDetail.getPrice();
            long newQuantity = oldQuantity + importQuantity;
            Double newCapitalPrice = ((oldCapitalPrice * oldQuantity) + (importCapitalPrice * importQuantity))
                    / newQuantity;

            InventoryHistory inventoryHistory = new InventoryHistory();
            inventoryHistory.setProduct(product);
            inventoryHistory.setType(InventoryHistoryType.IN.value());
            inventoryHistory.setActionType(ActionType.IMPORT.value());
            inventoryHistory.setCode("#NH-" + importReceipt.getCode());
            inventoryHistory.setQtyStockBefore(oldQuantity);
            inventoryHistory.setQtyChange(importQuantity);
            inventoryHistory.setQtyStockAfter(newQuantity);
            inventoryHistory.setPrice(importReceiptDetail.getPrice());
            inventoryHistory.setTotalPrice(importReceiptDetail.getTotalPrice());
            inventoryHistory.setDescription("Nhập kho - " + importReceipt.getId());
            inventoryHistory.setTransactionDate(Instant.now());
            inventoryHistory.setImportReceipt(importReceipt);
            inventoryHistoryRepository.save(inventoryHistory);
            product.setCapitalPrice(newCapitalPrice);
            product.setQuantity(newQuantity);
            productService.update(product.getId(), product);
        });
        return importReceiptRepository.save(importReceipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public ImportReceipt cancleImportReceipt(Long importReceiptId) throws AppException {
        ImportReceipt importReceipt = importReceiptRepository.findById(importReceiptId).orElse(null);
        if (importReceipt == null) {
            throw new AppException("Import receipt not found");
        }
        importReceipt.setStatus(StatusType.CANCEL.value());
        return importReceiptRepository.save(importReceipt);
    }



    public ResultPaginationDTO getReceiptAllWithPagination(Specification<ImportReceipt> spec, Pageable pageable) {
        Page<ImportReceipt> pageImportReceipt = this.importReceiptRepository.findAll(spec, pageable);

        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();
        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageImportReceipt.getTotalPages());
        meta.setTotal(pageImportReceipt.getTotalElements());
        rs.setMeta(meta);
        List<ResImportReceiptDTO> res = importReceiptMapper.toDtoList(pageImportReceipt.getContent());
        rs.setResult(res);
        return rs;
    }

    public ImportReceipt updateImportReceipt(ReqUpdateImportReceipt reqUpdateImportReceipt) throws AppException {
        ImportReceipt importReceipt = importReceiptRepository.findById(reqUpdateImportReceipt.getId()).orElse(null);
        if (importReceipt == null) {
            throw new AppException("Import receipt not found");
        }
        Employee employee = employeeService.getEmployeeByEmail(reqUpdateImportReceipt.getEmployeeEmail());
        if (employee != null) {
            importReceipt.setEmployee(employee);
        }
        importReceipt.setTotalAmount(reqUpdateImportReceipt.getTotalPrice());
        importReceipt = importReceiptRepository.save(importReceipt);
        List<ImportReceiptDetail> ipDetail = importReceipt.getImportReceiptDetails();
        for (ImportReceiptDetail importReceiptDetail : ipDetail) {
            importReceiptDetaiRepository.delete(importReceiptDetail);
        }
        importReceipt.getImportReceiptDetails().clear();
        for (ReqCreateImportReceiptItem reqCreateImportReceiptItem : reqUpdateImportReceipt.getImportReceiptItems()) {
            ImportReceiptDetail importReceiptItem = new ImportReceiptDetail();
            importReceiptItem.setImportReceipt(importReceipt);
            importReceiptItem.setQuantity(reqCreateImportReceiptItem.getQuantity());
            ReqGetSupply reqGetSupply = new ReqGetSupply();
            reqGetSupply.setProductId(reqCreateImportReceiptItem.getProductId());
            reqGetSupply.setSupplierId(reqCreateImportReceiptItem.getSupplierId());
            Supply supply = supplyService.getSupplyBySupplierIdAndProductId(reqGetSupply);
            if (supply != null) {
                importReceiptItem.setSupply(supply);
                importReceiptItem.setPrice(supply.getSupplyPrice());
                importReceiptItem.setTotalPrice(
                        reqCreateImportReceiptItem.getQuantity() * supply.getSupplyPrice());
            } else {
                throw new AppException("Supply not found");
            }
            importReceiptDetaiRepository.save(importReceiptItem);
            importReceipt.getImportReceiptDetails().add(importReceiptItem);
        }
        return importReceiptRepository.save(importReceipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public ImportReceipt returnImportReceipt(Long id, ReqReturnImportReceipt reqReturnImportReceipt)
            throws AppException {
        // Tìm phiếu nhập gốc
        ImportReceipt importReceipt = importReceiptRepository.findById(id).orElse(null);
        if (importReceipt == null) {
            throw new AppException("Import receipt not found");
        }

        String currentUserEmail = SecurityUtil.getCurrentUserLogin().orElse(null);
        Account account = accountService.getUserByEmail(currentUserEmail);
        Employee employee = account.getEmployee();
        // Tạo phiếu trả hàng nhập
        ImportReceipt returnReceipt = new ImportReceipt();
        returnReceipt.setCode(generateReturnReceiptNumber(importReceipt));
        returnReceipt.setType(ImportReceiptType.RETURN.value());
        returnReceipt.setStatus(StatusType.RETURN.value());
        returnReceipt.setParentImportReceipt(importReceipt);
        returnReceipt.setEmployee(employee);
        returnReceipt.setTotalAmount(0.0);
        returnReceipt = importReceiptRepository.save(returnReceipt);

        double totalAmount = 0.0;

        if (reqReturnImportReceipt.getImportReceiptItems() != null) {
            for (ReqReturnImportReceiptItem item : reqReturnImportReceipt.getImportReceiptItems()) {
                // Tìm supply
                ReqGetSupply reqGetSupply = new ReqGetSupply();
                reqGetSupply.setProductId(item.getProductId());
                reqGetSupply.setSupplierId(item.getSupplierId());
                Supply supply = supplyService.getSupplyBySupplierIdAndProductId(reqGetSupply);

                if (supply == null) {
                    throw new AppException("Supply not found for product ID: " + item.getProductId());
                }

                Product product = supply.getProduct();
                if (product == null) {
                    throw new AppException("Product not found");
                }

                // Kiểm tra tồn kho trước khi trả
                if (product.getQuantity() < item.getQuantity()) {
                    throw new AppException("Insufficient stock for product: " + product.getName() +
                            ". Available: " + product.getQuantity() + ", Requested: " + item.getQuantity());
                }

                // Tính tổng tiền
                double itemPrice = item.getQuantity() * supply.getSupplyPrice();
                totalAmount += itemPrice;

                // Tạo chi tiết phiếu trả hàng
                ImportReceiptDetail returnDetail = new ImportReceiptDetail();
                returnDetail.setImportReceipt(returnReceipt);
                returnDetail.setSupply(supply);
                returnDetail.setQuantity(item.getQuantity());
                returnDetail.setPrice(supply.getSupplyPrice());
                returnDetail.setTotalPrice(itemPrice);
                returnDetail = importReceiptDetaiRepository.save(returnDetail);
                returnReceipt.getImportReceiptDetails().add(returnDetail);

                // Cập nhật return_qty trong phiếu nhập gốc
                if (item.getImportReceiptDetailId() != null) {
                    ImportReceiptDetail originDetail = importReceiptDetaiRepository
                            .findById(item.getImportReceiptDetailId()).orElse(null);
                    if (originDetail != null) {
                        if ((originDetail.getReturnQty() + item.getQuantity()) > originDetail.getQuantity()) {
                            throw new AppException(
                                    "Return quantity exceeds imported quantity for product ID: " + product.getId());
                        }
                        originDetail.setReturnQty(originDetail.getReturnQty() + item.getQuantity());
                        importReceiptDetaiRepository.save(originDetail);
                    }
                }

                // Tạo lịch sử tồn kho (OUT - vì trả hàng cho nhà cung cấp)
                InventoryHistory inventoryHistory = new InventoryHistory();
                inventoryHistory.setProduct(product);
                inventoryHistory.setImportReceipt(returnReceipt);
                inventoryHistory.setType(InventoryHistoryType.OUT.value());
                inventoryHistory.setActionType(ActionType.RETURN_IMPORT.value());
                inventoryHistory.setCode("#TH-" + returnReceipt.getCode());
                inventoryHistory.setQtyStockBefore(product.getQuantity());
                inventoryHistory.setQtyChange((long) item.getQuantity());
                inventoryHistory.setQtyStockAfter(product.getQuantity() - item.getQuantity());
                inventoryHistory.setPrice(product.getPrice());
                inventoryHistory.setTotalPrice(item.getQuantity() * supply.getSupplyPrice());
                inventoryHistory.setTransactionDate(Instant.now());
                inventoryHistory.setDescription("Xuất kho do trả hàng nhập - " + returnReceipt.getCode());
                inventoryHistoryRepository.save(inventoryHistory);

                // Giảm tồn kho (vì trả hàng cho nhà cung cấp)
                product.setQuantity(product.getQuantity() - item.getQuantity());
                productService.update(product.getId(), product);
            }
        }

        // Xử lý phí trả hàng
        if (reqReturnImportReceipt.getReturnFee() != null && reqReturnImportReceipt.getReturnFee() > 0) {
            if ("percent".equals(reqReturnImportReceipt.getReturnFeeType())) {
                totalAmount -= (totalAmount * (reqReturnImportReceipt.getReturnFee() / 100));
            } else {
                totalAmount -= reqReturnImportReceipt.getReturnFee();
            }
        }

        // Cập nhật tổng tiền
        returnReceipt.setTotalAmount(totalAmount);
        return importReceiptRepository.save(returnReceipt);
    }

    private String generateReturnReceiptNumber(ImportReceipt importReceipt) {
        Long parentReceiptId = importReceipt.getId();
        ImportReceipt parentReceipt = importReceiptRepository.findById(parentReceiptId).orElse(null);
        List<ImportReceipt> childReceipts = importReceiptRepository.findByParentImportReceipt(parentReceipt);

        int returnCount = 1;
        if (!childReceipts.isEmpty()) {
            returnCount = childReceipts.size() + 1;
        }
        return importReceipt.getCode() + "-TH" + String.format("%02d", returnCount);
    }

}
