package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.ActionType;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.InventoryHistoryType;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.type.StatusType;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqCreateExportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqCreateExportReceiptItem;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqUpdateExportReceipt;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResExportReceiptDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.ExportReceiptMapper;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ExportReceiptDetailRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ExportReceiptRepository;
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
public class ExportReceiptService {
    private final ExportReceiptRepository exportReceiptRepository;
    private final EmployeeService employeeService;
    private final ExportReceiptDetailRepository exportReceiptDetailRepository;
    private final InventoryHistoryRepository inventoryHistoryRepository;
    private final ExportReceiptMapper exportReceiptMapper;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final AccountService accountService;

    @Transactional(rollbackFor = Exception.class)
    public ExportReceipt createExportReceipt(ReqCreateExportReceipt reqCreateExportReceipt) throws AppException {
        ExportReceipt exportReceipt = new ExportReceipt();
        if(SecurityUtil.getCurrentUserLogin().isEmpty()){
            throw new AppException("Người dùng không xác định");
        }
        Employee employee = accountService.getUserByEmail(SecurityUtil.getCurrentUserLogin().get()).getEmployee();
        if (employee != null) {
            exportReceipt.setEmployee(employee);
        }
        Double totalPrice = 0.0;
        exportReceipt.setStatus(StatusType.PROCESSING.value());
        if(reqCreateExportReceipt.getReason() != null){
            exportReceipt.setReason(reqCreateExportReceipt.getReason());
        }
        exportReceipt.setRecipient(reqCreateExportReceipt.getRecipient());
        exportReceipt = exportReceiptRepository.save(exportReceipt);
        
        for (ReqCreateExportReceiptItem reqCreateExportReceiptItem : reqCreateExportReceipt.getExportReceiptItems()) {
            ExportReceiptDetail exportReceiptItem = new ExportReceiptDetail();
            exportReceiptItem.setExportReceipt(exportReceipt);
            exportReceiptItem.setQuantity(reqCreateExportReceiptItem.getQuantity());
            exportReceiptItem.setNote(reqCreateExportReceiptItem.getNote());
            
            // Get product
            Optional<Product> productOptional = productRepository.findById(reqCreateExportReceiptItem.getProductId());
            if (productOptional.isEmpty()) {
                throw new AppException("Sản phẩm không tồn tại");
            }
            Product product = productOptional.get();
            exportReceiptItem.setProduct(product);
            exportReceiptItem.setPrice(product.getPrice());
            exportReceiptItem.setTotalPrice(reqCreateExportReceiptItem.getQuantity() * product.getPrice());
            totalPrice += exportReceiptItem.getTotalPrice();
            
            exportReceiptDetailRepository.save(exportReceiptItem);
            exportReceipt.getExportReceiptDetails().add(exportReceiptItem);
        }
        
        String exportReceiptCode = "XK" + StringUtils.right("000000" + exportReceipt.getId(), 6);
        exportReceipt.setCode(exportReceiptCode);
        exportReceipt.setTotalAmount(totalPrice);
        return exportReceiptRepository.save(exportReceipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportReceipt completeExportReceipt(Long exportReceiptId) throws AppException {
        ExportReceipt exportReceipt = exportReceiptRepository.findById(exportReceiptId).orElse(null);
        if (exportReceipt == null) {
            throw new AppException("Phiếu xuất kho không tồn tại");
        }
        
        if (StatusType.COMPLETE.value().equals(exportReceipt.getStatus())) {
            throw new AppException("Phiếu xuất kho đã được hoàn thành");
        }
        
        exportReceipt.setStatus(StatusType.COMPLETE.value());
        List<ExportReceiptDetail> exportDetails = exportReceipt.getExportReceiptDetails();
        
        exportDetails.forEach(exportReceiptDetail -> {
            Product product = exportReceiptDetail.getProduct();
            if (product.getQuantity() < exportReceiptDetail.getQuantity()) {
                throw new RuntimeException("Không đủ hàng trong kho cho sản phẩm: " + product.getName() +
                        ". Tồn kho: " + product.getQuantity() + ", Yêu cầu: " + exportReceiptDetail.getQuantity());
            }
            
            // Tạo lịch sử tồn kho
            InventoryHistory inventoryHistory = new InventoryHistory();
            inventoryHistory.setProduct(product);
            inventoryHistory.setExportReceipt(exportReceipt);
            inventoryHistory.setType(InventoryHistoryType.OUT.value());
            inventoryHistory.setActionType(ActionType.EXPORT.value());
            inventoryHistory.setCode("#XK-" + exportReceipt.getCode());
            inventoryHistory.setQtyStockBefore(product.getQuantity());
            inventoryHistory.setQtyChange((long) exportReceiptDetail.getQuantity());
            inventoryHistory.setQtyStockAfter(product.getQuantity() - exportReceiptDetail.getQuantity());
            inventoryHistory.setPrice(product.getPrice());
            inventoryHistory.setTotalPrice(exportReceiptDetail.getQuantity() * product.getPrice());
            inventoryHistory.setTransactionDate(Instant.now());
            inventoryHistory.setDescription("Xuất kho - " +
                                          (exportReceipt.getReason() != null ? " - " + exportReceipt.getReason() : "") +
                                          " - " + exportReceipt.getCode());
            inventoryHistoryRepository.save(inventoryHistory);
            
            // Giảm số lượng tồn kho
            long newQuantity = product.getQuantity() - exportReceiptDetail.getQuantity();
            product.setQuantity(newQuantity);
            productService.update(product.getId(), product);
        });
        
        return exportReceiptRepository.save(exportReceipt);
    }

    public ResultPaginationDTO getExportReceiptAllWithPagination(Specification<ExportReceipt> spec, Pageable pageable) {
        Page<ExportReceipt> pageExportReceipt = this.exportReceiptRepository.findAll(spec, pageable);

        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();
        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageExportReceipt.getTotalPages());
        meta.setTotal(pageExportReceipt.getTotalElements());
        rs.setMeta(meta);
        List<ResExportReceiptDTO> res = exportReceiptMapper.toDtoList(pageExportReceipt.getContent());
        rs.setResult(res);
        return rs;
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportReceipt updateExportReceipt(ReqUpdateExportReceipt reqUpdateExportReceipt) throws AppException {
        ExportReceipt exportReceipt = exportReceiptRepository.findById(reqUpdateExportReceipt.getId()).orElse(null);
        if (exportReceipt == null) {
            throw new AppException("Phiếu xuất kho không tồn tại");
        }
        
        if (StatusType.COMPLETE.value().equals(exportReceipt.getStatus())) {
            throw new AppException("Không thể cập nhật phiếu xuất kho đã hoàn thành");
        }

        if(SecurityUtil.getCurrentUserLogin().isEmpty()){
            throw new AppException("Người dùng không xác định");
        }
        Employee employee = accountService.getUserByEmail(SecurityUtil.getCurrentUserLogin().get()).getEmployee();
        if (employee != null) {
            exportReceipt.setEmployee(employee);
        }
        Double totalPrice = 0.0;
        if(reqUpdateExportReceipt.getReason() != null){
            exportReceipt.setReason(reqUpdateExportReceipt.getReason());
        }
        exportReceipt.setReason(reqUpdateExportReceipt.getReason());
        exportReceipt.setRecipient(reqUpdateExportReceipt.getRecipient());
        exportReceipt = exportReceiptRepository.save(exportReceipt);

        List<ExportReceiptDetail> oldDetails = exportReceipt.getExportReceiptDetails();
        exportReceiptDetailRepository.deleteAll(oldDetails);
        exportReceipt.getExportReceiptDetails().clear();

        for (ReqCreateExportReceiptItem reqCreateExportReceiptItem : reqUpdateExportReceipt.getExportReceiptItems()) {
            ExportReceiptDetail exportReceiptItem = new ExportReceiptDetail();
            exportReceiptItem.setExportReceipt(exportReceipt);
            exportReceiptItem.setQuantity(reqCreateExportReceiptItem.getQuantity());
            exportReceiptItem.setNote(reqCreateExportReceiptItem.getNote());
            
            Optional<Product> productOptional = productRepository.findById(reqCreateExportReceiptItem.getProductId());
            if (productOptional.isEmpty()) {
                throw new AppException("Sản phẩm không tồn tại");
            }
            Product product = productOptional.get();
            exportReceiptItem.setProduct(product);
            exportReceiptItem.setPrice(product.getPrice());
            exportReceiptItem.setTotalPrice(reqCreateExportReceiptItem.getQuantity() * product.getPrice());
            totalPrice += exportReceiptItem.getTotalPrice();
            
            exportReceiptDetailRepository.save(exportReceiptItem);
            exportReceipt.getExportReceiptDetails().add(exportReceiptItem);
        }
        exportReceipt.setTotalAmount(totalPrice);
        
        return exportReceiptRepository.save(exportReceipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public ExportReceipt cancelExportReceipt(Long exportReceiptId) throws AppException {
        ExportReceipt exportReceipt = exportReceiptRepository.findById(exportReceiptId).orElse(null);
        if (exportReceipt == null) {
            throw new AppException("Phiếu xuất kho không tồn tại");
        }
        
        if (StatusType.COMPLETE.value().equals(exportReceipt.getStatus())) {
            throw new AppException("Không thể hủy phiếu xuất kho đã hoàn thành");
        }
        
        exportReceipt.setStatus(StatusType.CANCEL.value());
        return exportReceiptRepository.save(exportReceipt);
    }

    public ExportReceipt getExportReceiptById(Long id) throws AppException {
        return exportReceiptRepository.findById(id)
                .orElseThrow(() -> new AppException("Phiếu xuất kho không tồn tại"));
    }
}

