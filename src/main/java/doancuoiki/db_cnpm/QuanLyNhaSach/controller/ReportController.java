package doancuoiki.db_cnpm.QuanLyNhaSach.controller;


import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResDetailDateOrderReportItem;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResOrderReportItem;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResOrderStatistic;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResReportInventoryDetailItemDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResReportInventoryItemDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResReportProductDetailItemDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResReportProductItemDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.ReportService;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.excel.BaseExport;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@AllArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/reportByOrder")
    public ResponseEntity<ApiResponse<List<ResOrderReportItem>>> reportByOrder(@RequestParam(required = false) String startDate,
                                                                               @RequestParam(required = false) String endDate){
        List<ResOrderReportItem> reportItems = reportService.reportByOrder(startDate, endDate);
        ApiResponse<List<ResOrderReportItem>> apiResponse = new ApiResponse<>();
        apiResponse.setData(reportItems);
        apiResponse.setMessage("Fetch order report successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/reportByOrder/exportExcel")
    public void exportOrderReportToExcel(@RequestParam(required = false) String startDate,
                                         @RequestParam(required = false) String endDate,
                                         HttpServletResponse response) throws IOException, NoSuchFieldException {
        response.setContentType("application/octet-stream");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
        String currentDateTime = dateFormatter.format(new Date());
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=order_report_" + currentDateTime + ".xlsx";
        response.setHeader(headerKey, headerValue);

        List<ResOrderReportItem> reportItems = reportService.reportByOrder(startDate, endDate);

        new BaseExport<>(reportItems)
                .writeHeaderLine(new String[]{"Ngày", "Tổng doanh thu", "Tổng giảm giá", "Doanh thu thực", "Tổng hoàn trả", "Tổng giá vốn", "Lợi nhuận", "Doanh thu ròng", "Số đơn hàng"})
                .writeDataLines(new String[]{"key", "total", "totalDiscount", "totalAmount", "totalReturn", "totalCapitalPrice", "totalProfit", "netRevenue", "totalOrder"}, ResOrderReportItem.class)
                .export(response);
    }

    @GetMapping("/reportDetailDateOrder")
    public ResponseEntity<ApiResponse<List<ResDetailDateOrderReportItem>>> reportDetailDateOrder(@RequestParam String date){
        List<ResDetailDateOrderReportItem> reportItems = reportService.reportDetailDateOrder(date);
        ApiResponse<List<ResDetailDateOrderReportItem>> apiResponse = new ApiResponse<>();
        apiResponse.setData(reportItems);
        apiResponse.setMessage("Fetch order detail report successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/statisticOrder")
    public ResponseEntity<ApiResponse<ResOrderStatistic>> statisticOrder(@RequestParam(required = false) String startDate,
                                                                          @RequestParam(required = false) String endDate){
        ResOrderStatistic statistic = reportService.statisticOrder(startDate, endDate);
        ApiResponse<ResOrderStatistic> apiResponse = new ApiResponse<>();
        apiResponse.setData(statistic);
        apiResponse.setMessage("Lấy thống kê tổng quan đơn hàng thành công");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/reportProduct")
    public ResponseEntity<ApiResponse<List<ResReportProductItemDTO>>> reportProduct(@RequestParam(required = false) String startDate,
                                                                                    @RequestParam(required = false) String endDate){
        List<ResReportProductItemDTO> report = reportService.reportProduct(startDate, endDate);
        ApiResponse<List<ResReportProductItemDTO>> apiResponse = new ApiResponse<>();
        apiResponse.setData(report);
        apiResponse.setMessage("Fetch product report successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/reportProduct/exportExcel")
    public void exportProductReportToExcel(@RequestParam(required = false) String startDate,
                                           @RequestParam(required = false) String endDate,
                                           HttpServletResponse response) throws IOException, NoSuchFieldException {
        response.setContentType("application/octet-stream");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
        String currentDateTime = dateFormatter.format(new Date());
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=product_report_" + currentDateTime + ".xlsx";
        response.setHeader(headerKey, headerValue);

        List<ResReportProductItemDTO> report = reportService.reportProduct(startDate,endDate);

        new BaseExport<>(report)
                .writeHeaderLine(new String[]{"ID Sản phẩm", "Tên sản phẩm", "SL Bán", "Doanh thu", "SL Trả", "Tổng trả", "Doanh thu ròng", "Giá vốn", "Lợi nhuận", "Tỷ lệ lợi nhuận (%)"})
                .writeDataLines(new String[]{"productId", "productName", "qtySale", "totalRevenue", "qtyReturn", "totalReturn", "totalNetRevenue", "totalCapitalPrice", "totalProfit", "rate"}, ResReportProductItemDTO.class)
                .export(response);
    }

    @GetMapping("/reportProductInventory")
    public ResponseEntity<ApiResponse<List<ResReportInventoryItemDTO>>> reportProductInventory(@RequestParam(required = false) String startDate,
                                                                                                @RequestParam(required = false) String endDate){
        List<ResReportInventoryItemDTO> report = reportService.reportProductInventory(startDate, endDate);
        ApiResponse<List<ResReportInventoryItemDTO>> apiResponse = new ApiResponse<>();
        apiResponse.setData(report);
        apiResponse.setMessage("Fetch inventory report successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/reportProductInventory/exportExcel")
    public void exportInventoryReportToExcel(@RequestParam(required = false) String startDate,
                                             @RequestParam(required = false) String endDate,
                                             HttpServletResponse response) throws IOException, NoSuchFieldException {
        response.setContentType("application/octet-stream");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
        String currentDateTime = dateFormatter.format(new Date());
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=inventory_report_" + currentDateTime + ".xlsx";
        response.setHeader(headerKey, headerValue);

        List<ResReportInventoryItemDTO> report = reportService.reportProductInventory(startDate, endDate);

        new BaseExport<>(report)
                .writeHeaderLine(new String[]{"ID Sản phẩm", "Tên sản phẩm", "SL Tồn đầu", "Giá trị tồn đầu", "SL Nhập", "Giá trị nhập", "SL Xuất", "Giá trị xuất", "SL Tồn cuối", "Giá trị tồn cuối"})
                .writeDataLines(new String[]{"productId", "productName", "openingStockQty", "openingStockValue", "importQty", "importValue", "exportQty", "exportValue", "closingStockQty", "closingStockValue"}, ResReportInventoryItemDTO.class)
                .export(response);
    }

    @GetMapping("/reportProductDetail/{productId}")
    public ResponseEntity<ApiResponse<List<ResReportProductDetailItemDTO>>> reportProductDetailById(@PathVariable Long productId,
                                                                                                     @RequestParam(required = false) String startDate,
                                                                                                     @RequestParam(required = false) String endDate){
        List<ResReportProductDetailItemDTO> report = reportService.reportProductDetailById(productId, startDate, endDate);
        ApiResponse<List<ResReportProductDetailItemDTO>> apiResponse = new ApiResponse<>();
        apiResponse.setData(report);
        apiResponse.setMessage("Fetch product detail report successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/reportProductDetail/{productId}/exportExcel")
    public void exportProductDetailReportToExcel(@PathVariable Long productId,
                                                 @RequestParam(required = false) String startDate,
                                                 @RequestParam(required = false) String endDate,
                                                 HttpServletResponse response) throws IOException, NoSuchFieldException {
        response.setContentType("application/octet-stream");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
        String currentDateTime = dateFormatter.format(new Date());
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=product_detail_report_" + productId + "_" + currentDateTime + ".xlsx";
        response.setHeader(headerKey, headerValue);

        List<ResReportProductDetailItemDTO> report = reportService.reportProductDetailById(productId, startDate, endDate);

        new BaseExport<>(report)
                .writeHeaderLine(new String[]{"ID Đơn hàng", "Mã đơn hàng", "Ngày đặt", "Trạng thái", "Số lượng", "Doanh thu", "Giá vốn", "Lợi nhuận"})
                .writeDataLines(new String[]{"orderId", "orderCode", "orderDate", "orderStatus", "qty", "totalRevenue", "totalCapitalPrice", "totalProfit"}, ResReportProductDetailItemDTO.class)
                .export(response);
    }

    @GetMapping("/reportProductInventoryDetail/{productId}")
    public ResponseEntity<ApiResponse<List<ResReportInventoryDetailItemDTO>>> reportProductInventoryDetail(@PathVariable Long productId,
                                                                                                            @RequestParam(required = false) String startDate,
                                                                                                            @RequestParam(required = false) String endDate){
        List<ResReportInventoryDetailItemDTO> report = reportService.reportProductInventoryDetail(productId, startDate, endDate);
        ApiResponse<List<ResReportInventoryDetailItemDTO>> apiResponse = new ApiResponse<>();
        apiResponse.setData(report);
        apiResponse.setMessage("Fetch product inventory detail report successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/reportProductInventoryDetail/{productId}/exportExcel")
    public void exportProductInventoryDetailReportToExcel(@PathVariable Long productId,
                                                          @RequestParam(required = false) String startDate,
                                                          @RequestParam(required = false) String endDate,
                                                          HttpServletResponse response) throws IOException, NoSuchFieldException {
        response.setContentType("application/octet-stream");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
        String currentDateTime = dateFormatter.format(new Date());
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=product_inventory_detail_" + productId + "_" + currentDateTime + ".xlsx";
        response.setHeader(headerKey, headerValue);

        List<ResReportInventoryDetailItemDTO> report = reportService.reportProductInventoryDetail(productId, startDate, endDate);

        new BaseExport<>(report)
                .writeHeaderLine(new String[]{"ID", "Ngày giao dịch", "Loại", "Loại tham chiếu", "Mã tham chiếu", "SL Trước", "SL Thay đổi", "SL Sau", "Đơn giá", "Tổng giá", "Ghi chú"})
                .writeDataLines(new String[]{"id", "transactionDate", "type", "referenceType", "referenceCode", "qtyBefore", "qtyChange", "qtyAfter", "price", "totalPrice", "description"}, ResReportInventoryDetailItemDTO.class)
                .export(response);
    }

}
