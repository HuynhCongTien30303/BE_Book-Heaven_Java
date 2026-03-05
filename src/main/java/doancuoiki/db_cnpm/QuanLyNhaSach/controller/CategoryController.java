package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import java.util.List;

import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResCategoryDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.CategoryMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Category;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.CategoryService;

@RestController
@RequestMapping("/api/v1")
public class CategoryController {
    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    public CategoryController(CategoryService categoryService, CategoryMapper categoryMapper) {
        this.categoryService = categoryService;
        this.categoryMapper = categoryMapper;
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<ResCategoryDTO>>> getAllCategory() {
        List<Category> categories = categoryService.getAllCategory();
        List<ResCategoryDTO> resCategoryDTOS = categoryMapper.toDtoList(categories);
        ApiResponse<List<ResCategoryDTO>> response = new ApiResponse<>();
        response.setData(resCategoryDTOS);
        response.setMessage("Lấy category thành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/categories")
    public ResponseEntity<ApiResponse<ResCategoryDTO>> create(@RequestBody Category category) {
        Category createdCategory = categoryService.createCategory(category);
        ResCategoryDTO resCategoryDTO = categoryMapper.toDto(createdCategory);
        ApiResponse<ResCategoryDTO> response = new ApiResponse<>();
        response.setData(resCategoryDTO);
        response.setMessage("Tạo category thành công");
        response.setStatus(HttpStatus.CREATED.value());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        ApiResponse<Void> response = new ApiResponse<>();
        response.setMessage("Xóa category thành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<ResCategoryDTO>> update(@PathVariable Long id, @RequestBody Category category) {
        Category updatedCategory = categoryService.updateCategory(id, category);
        if (updatedCategory == null) {
            ApiResponse<ResCategoryDTO> response = new ApiResponse<>();
            response.setMessage("Category not found");
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        ResCategoryDTO resCategoryDTO = categoryMapper.toDto(updatedCategory);
        ApiResponse<ResCategoryDTO> response = new ApiResponse<>();
        response.setData(resCategoryDTO);
        response.setMessage("Cập nhật category thành công");
        response.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(response);
    }
}
