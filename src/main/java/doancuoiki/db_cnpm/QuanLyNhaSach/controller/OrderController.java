package doancuoiki.db_cnpm.QuanLyNhaSach.controller;


import com.turkraft.springfilter.boot.Filter;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Order;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResOrderDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.OrderMapper;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.OrderService;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.OrdersPrintService;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class OrderController {
    private final OrderService orderService;
    private final OrdersPrintService ordersPrintService;
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrdersPrintService ordersPrintService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.ordersPrintService = ordersPrintService;
        this.orderMapper = orderMapper;
    }


    @PostMapping("/order/create")
    public ResponseEntity<ApiResponse<ResOrderDTO>> createOrder(@RequestBody ReqCreateOrder rqCreateOrder) throws AppException
    {
        ResOrderDTO res = orderService.createOrder(rqCreateOrder);
        ApiResponse<ResOrderDTO> response = new ApiResponse<>();
        response.setData(res);
        response.setMessage("Create order successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/order")
    public ResponseEntity<ApiResponse<ResOrderDTO>> placeOrder(@RequestBody ReqPlaceOrder reqPlaceOrder) throws AppException {
        System.out.println(">>>> [CONTROLLER] /api/v1/order called");
        ResOrderDTO order = orderService.placeOrder(reqPlaceOrder);
        ApiResponse<ResOrderDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(order);
        apiResponse.setMessage("Place order successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/order")
    public ResponseEntity<ApiResponse<ResOrderDTO>> updateOrder(@RequestBody ReqOrderUpdate rqOrderUpdate) throws AppException {
        ResOrderDTO res = orderService.updateOrder(rqOrderUpdate);
        ApiResponse<ResOrderDTO> response = new ApiResponse<>();
        response.setData(res);
        response.setMessage("Update order successfully");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }



    @GetMapping("/order")
    public ResponseEntity<ApiResponse<ResultPaginationDTO>> fetchListOrder(@Filter Specification<Order> spec, Pageable pageable) {
        ResultPaginationDTO resultPaginationDTO = orderService.fetchListOrder(spec, pageable);
        ApiResponse<ResultPaginationDTO> apiResponse = new ApiResponse<ResultPaginationDTO>();
        apiResponse.setData(resultPaginationDTO);
        apiResponse.setMessage("Fetch list order successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/order/{id}")
    public ResponseEntity<ApiResponse<ResOrderDTO>> fetchOrderById(@PathVariable("id") Long id) throws AppException {
        Order order = orderService.getOrderById(id);
        ResOrderDTO resOrderDTO = orderMapper.toDto(order);
        ApiResponse<ResOrderDTO> apiResponse = new ApiResponse<ResOrderDTO>();
        apiResponse.setData(resOrderDTO);
        apiResponse.setMessage("GET order detail successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }



    @GetMapping("/order/history/{id}")
    public ResponseEntity<ApiResponse<List<ResOrderDTO>>> getHistoryOrder(@PathVariable("id") Long accountId) throws AppException {
        List<ResOrderDTO> orders = orderService.getHistoryOrder(accountId);
        ApiResponse<List<ResOrderDTO>> apiResponse = new ApiResponse<List<ResOrderDTO>>();
        apiResponse.setData(orders);
        apiResponse.setMessage("Get history order successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/order/return/{id}")
    public ResponseEntity<ApiResponse<ResOrderDTO>> returnOrder(@PathVariable("id") Long id, @RequestBody ReqReturnOrder rqCreateOrder) throws AppException {
        ResOrderDTO res = orderService.returnOrder(id,rqCreateOrder);
        ApiResponse<ResOrderDTO> response = new ApiResponse<>();
        response.setData(res);
        response.setMessage("Return order successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/order/downloadPdf/{id}")
    public ResponseEntity<byte[]> downloadPdf(
            HttpServletRequest request,
            HttpServletResponse response,
            @PathVariable("id") Long id,
            @RequestParam(value = "pageNum", required = false) Integer pageNum,
            @RequestParam(value = "pageType", required = false) String pageType,
            @RequestParam(value= "version", required = false) String version
    )
            throws Exception {
        return ordersPrintService.printOrder(request, response, id, pageNum, pageType, version);
    }









}
