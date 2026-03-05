package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import com.turkraft.springfilter.boot.Filter;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Product;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ProductImage;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.excel.ProductExcelDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResProductDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ProductRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.EmailService;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.ProductService;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.BeanUtils;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.excel.BaseExport;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
public class ProductController {

    private final ProductService productService;
    private final ProductRepository productRepository;
    private final EmailService emailService;

    public ProductController(ProductService productService, ProductRepository productRepository, EmailService emailService) {
        this.productService = productService;
        this.productRepository = productRepository;
        this.emailService = emailService;
    }

    @PostMapping("/product")
    public ResponseEntity<ApiResponse<ResProductDTO>> create(@Valid @RequestBody Product rqProduct) {
        ResProductDTO res = productService.create(rqProduct);
        ApiResponse<ResProductDTO> response = new ApiResponse<>();
        response.setData(res);
        response.setMessage("Thêm sản phẩm thành công");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<ResultPaginationDTO>> getAllProductWithPagination(@Filter Specification<Product> spec,
            Pageable pageable) {
        ResultPaginationDTO res = productService.getAllProductWithPagination(spec, pageable);
        ApiResponse<ResultPaginationDTO> response = new ApiResponse<>();
        response.setData(res);
        response.setMessage("Lấy danh sách sản phẩm thành công");
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/productsNoPagination")
    public ResponseEntity<ApiResponse<List<ResProductDTO>>> getAllProduct() {
        List<ResProductDTO> res = productService.getAllProduct().stream().filter(it -> it.getIsDeleted() == 0).toList();
        ApiResponse<List<ResProductDTO>> response = new ApiResponse<>();
        response.setData(res);
        response.setMessage("Lấy danh sách sản phẩm thành công");
        return ResponseEntity.ok().body(response);
    }

    @PutMapping("/product/{id}")
    public ResponseEntity<ApiResponse<ResProductDTO>> update(@PathVariable("id") Long id, @Valid @RequestBody Product reqProduct) {
        ResProductDTO res = productService.update(id, reqProduct);
        ApiResponse<ResProductDTO> response = new ApiResponse<>();
        response.setData(res);
        response.setMessage("Cập nhật sản phẩm thành công");
        return ResponseEntity.ok().body(response);
    }

    @DeleteMapping("/product/{id}")
    public ResponseEntity<ApiResponse<Product>> deleteProduct(@PathVariable("id") Long id) throws AppException {
        boolean res = productService.checkProductExist(id);
        if (!res) {
            throw new AppException("Sản phẩm không tồn tại");
        }
        productService.deleteProduct(id);
        ApiResponse<Product> response = new ApiResponse<>();
        response.setData(null);
        response.setMessage("Xóa sản phẩm thành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/products/importExcel")
    public ResponseEntity<ApiResponse<List<ResProductDTO>>> importProductsFromExcel(@RequestParam("file") MultipartFile file) throws AppException {
        // validate file
        if (file == null || file.isEmpty()) {
            throw new AppException("File không được để trống");
        }
        
        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.toLowerCase().endsWith(".xlsx") && !fileName.toLowerCase().endsWith(".xls")) {
            throw new AppException("File phải có định dạng Excel (.xlsx hoặc .xls)");
        }

        try {
            List<ResProductDTO> importedProducts = productService.importProductsFromExcel(file.getInputStream());
            
            ApiResponse<List<ResProductDTO>> response = new ApiResponse<>();
            response.setData(importedProducts);
            response.setMessage("Import sách thành công! Đã import " + importedProducts.size() + " cuốn sách.");
            response.setStatus(HttpStatus.OK.value());
            
            return ResponseEntity.ok().body(response);
            
        } catch (Exception e) {
            throw new AppException("Lỗi khi import file Excel: " + e.getMessage());
        }
    }
    @GetMapping("/products/exportExcel")
    public void exportToExcel(HttpServletResponse response) throws IOException, NoSuchFieldException {
        response.setContentType("application/octet-stream");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
        String currentDateTime = dateFormatter.format(new Date());
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=users_" + currentDateTime + ".xlsx";
        response.setHeader(headerKey, headerValue);

        List<Product> listProducts = productRepository.findAll();
        listProducts = listProducts.stream().filter(book -> book.getIsDeleted() == 0).toList();
        List<ProductExcelDTO> productExcelDTOS = new ArrayList<>();
        for (Product product : listProducts) {
            ProductExcelDTO dto = new ProductExcelDTO();
            BeanUtils.copyProperties(product, dto);
            dto.setProductType(product.getProductType() != null ? product.getProductType().getName() : "");
            dto.setCategory(product.getCategory() != null ? product.getCategory().getName() : "");
            if (product.getProductImages() != null && !product.getProductImages().isEmpty()) {
                String imageUrls = product.getProductImages().stream()
                        .map(ProductImage::getUrl)
                        .filter(url -> url != null && !url.trim().isEmpty())
                        .collect(Collectors.joining(";"));
                dto.setImageUrls(imageUrls);
            }
            productExcelDTOS.add(dto);
        }

        new BaseExport<>(productExcelDTOS)
                .writeHeaderLine(new String[]{"Mã sản phẩm", "Tên sản phẩm", "Mã vạch", "Giá bán", "Giá vốn", "Đã bán", "Số lượng tồn", "Tác giả", "Thể loại", "Danh mục","Ảnh chính", "Ảnh phụ"})
                .writeDataLines(new String[]{"id", "name", "barcode", "price", "capitalPrice", "sold", "quantity", "author", "category", "productType","thumbnail", "imageUrls"}, ProductExcelDTO.class)
                .export(response);
    }

    @PostMapping("/products/sendTop5NewProductsEmail")
    public ResponseEntity<ApiResponse<Void>> sendTop5NewProductsEmail() {
        emailService.sendTop5NewProductsEmail();
        ApiResponse<Void> response = new ApiResponse<>();
        response.setData(null);
        response.setMessage("Gửi email top 5 sản phẩm mới thành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ApiResponse<ResProductDTO>> getProductById(@PathVariable("id") Long id) throws AppException {
        boolean checkProductExist = productService.checkProductExist(id);
        if (!checkProductExist) {
            throw new AppException("Sản phẩm không tồn tại");
        }
        ResProductDTO res = productService.getProductById(id);
        ApiResponse<ResProductDTO> response = new ApiResponse<>();
        response.setData(res);
        response.setMessage("Lấy thông tin sản phẩm thành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok().body(response);
    }





}
