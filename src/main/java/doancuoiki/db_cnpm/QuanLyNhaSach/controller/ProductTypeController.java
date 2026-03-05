package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Category;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ProductType;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResCategoryDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResProductTypeDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.ProductTypeMapper;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.ProductTypeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/product-types")
public class ProductTypeController {
    private final ProductTypeService productTypeService;
    private final ProductTypeMapper productTypeMapper;

    public ProductTypeController(ProductTypeService productTypeService, ProductTypeMapper productTypeMapper) {
        this.productTypeService = productTypeService;
        this.productTypeMapper = productTypeMapper;
    }

    @GetMapping()
    public ResponseEntity<ApiResponse<List<ResProductTypeDTO>>> getAllProductType() {
        List<ProductType> productTypes = productTypeService.getAllProductTypes();
        List<ResProductTypeDTO> resProductTypeDTOS = productTypeMapper.toDtoList(productTypes);
        ApiResponse<List<ResProductTypeDTO>> response = new ApiResponse<>();
        response.setData(resProductTypeDTOS);
        response.setMessage("Lấy danh mục sản phẩm thành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(response);
    }

    @PostMapping()
    public ResponseEntity<ApiResponse<ResProductTypeDTO>> create(@RequestBody ProductType productType) {
        ProductType createProductType = productTypeService.createProductType(productType);
        ResProductTypeDTO resProductTypeDTO = productTypeMapper.toDto(createProductType);
        ApiResponse<ResProductTypeDTO> response = new ApiResponse<>();
        response.setData(resProductTypeDTO);
        response.setMessage("Tạo danh mục sản phẩm thành công");
        response.setStatus(HttpStatus.CREATED.value());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        productTypeService.deleteProductType(id);
        ApiResponse<Void> response = new ApiResponse<>();
        response.setMessage("Xóa danh mục sản phẩmthành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<ResProductTypeDTO>> update(@PathVariable Long id, @RequestBody ProductType productType) {
        ProductType updatedProductType = productTypeService.updateProductType(id, productType);
        if (updatedProductType == null) {
            ApiResponse<ResProductTypeDTO> response = new ApiResponse<>();
            response.setMessage("Danh mục sản phẩm không tồn tại");
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        ResProductTypeDTO resProductTypeDTO = productTypeMapper.toDto(updatedProductType);
        ApiResponse<ResProductTypeDTO> response = new ApiResponse<>();
        response.setData(resProductTypeDTO);
        response.setMessage("Cập nhật category thành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(response);
    }
}
