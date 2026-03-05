package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ViewDB.SoldProductDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.excel.ProductExcelDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResProductDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.ProductMapper;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ProductRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.SecurityUtil;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.excel.BaseImport;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ProductService {
    private final CategoryService categoryService;
    private final BaseImport<ProductExcelDTO> baseImport;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductMapper productMapper;
    private final ProductTypeRepository productTypeRepository;

    public ResProductDTO create(Product product) {

        if(product.getCategory() != null){
            Category category = categoryService.getCategoryById(product.getCategory().getId());
            product.setCategory(category);
        }

        if(product.getProductType() != null){
            Optional<ProductType> productType = productTypeRepository.findById(product.getProductType().getId());
            productType.ifPresent(product::setProductType);
        }

        Product savedProduct = productRepository.save(product);


        List<String> slider = product.getProductImages().stream().map(image -> image.getUrl()).toList();
        List<ProductImage> productImages = new ArrayList<>();
        for (String image : slider) {
            ProductImage productImage = new ProductImage();
            productImage.setUrl(image);
            productImage.setProduct(product);
            ProductImage bimg = productImageRepository.save(productImage);
            productImages.add(bimg);
        }
        savedProduct.setProductImages(productImages);
        savedProduct = productRepository.save(savedProduct);
        return productMapper.toDto(savedProduct);
    }

    public ResultPaginationDTO getAllProductWithPagination(Specification<Product> spec, Pageable pageable) {
        Specification<Product> finalSpec = spec.and((root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("isDeleted"), 0)
        );
        Page<Product> pageProducts = this.productRepository.findAll(finalSpec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();
        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageProducts.getTotalPages());
        meta.setTotal(pageProducts.getTotalElements());
        rs.setMeta(meta);
        // List<ResAccountDTO> listAccountDTO = pageAccounts.map(account ->
        // convertToResAccountDTO(account)).getContent();
//        List<Product> listProduct = pageProducts.getContent().stream().filter(it -> it.getIsDeleted() == 0).toList();
        rs.setResult(productMapper.toDtoList(pageProducts.getContent()));
        return rs;
    }

    public ResProductDTO update(long id, Product req) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return null;
        }

        // Cập nhật các trường cơ bản
        product.setThumbnail(req.getThumbnail());
        product.setName(req.getName());
        product.setAuthor(req.getAuthor());
        product.setPrice(req.getPrice());
        product.setSold(req.getSold());
        product.setQuantity(req.getQuantity());
        if(StringUtils.isNotBlank(req.getBarcode())){
            product.setBarcode(req.getBarcode());
        }

        // Cập nhật category
        if(req.getCategory() != null){
            Category category = categoryService.getCategoryById(req.getCategory().getId());
            product.setCategory(category);
        } else {
            product.setCategory(null);
        }

        if(req.getProductType() != null){
            Optional<ProductType> productType = productTypeRepository.findById(req.getProductType().getId());
            if(productType.isPresent()){
                product.setProductType(productType.get());
            }
        }

        // Cập nhật book images
        List<ProductImage> existingImages = product.getProductImages();
        productImageRepository.deleteAll(existingImages); // Xóa các hình ảnh cũ

        List<String> slider = req.getProductImages().stream().map(ProductImage::getUrl).toList();
        List<ProductImage> productImages = new ArrayList<>();
        for (String image : slider) {
            ProductImage productImage = new ProductImage();
            productImage.setUrl(image);
            productImage.setProduct(product);
            ProductImage bimg = productImageRepository.save(productImage);
            productImages.add(bimg);
        }
        product.setProductImages(productImages);
        return productMapper.toDto(productRepository.save(product));
    }

    public boolean checkProductExist(Long id) {
        return productRepository.existsById(id);
    }

    public void deleteProduct(Long id) throws AppException {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            throw new AppException("Sách không tồn tại");
        }
        product.setIsDeleted(1);
        product.setDeletedAt(Instant.now());
        String currentUser = SecurityUtil.getCurrentUserLogin().isPresent()
                ? SecurityUtil.getCurrentUserLogin().get()
                : "";
        product.setDeletedBy(currentUser);
        productRepository.save(product);
    }

    public ResProductDTO getProductById(Long id) {
        return productMapper.toDto(productRepository.findById(id).orElse(null));
    }

    public List<ResProductDTO> getAllProduct() {
        return productMapper.toDtoList(productRepository.findAll());
    }

    public long countProduct() {
        return productRepository.countByIsDeleted(0);
    }

    public List<ResProductDTO> importProductsFromExcel(InputStream inputStream) throws Exception {
        // Đọc file Excel
        String[] fields = {"id", "name", "barcode", "price", "capitalPrice", "sold", "quantity", "author", "category", "productType","thumbnail", "imageUrls"};
        List<ProductExcelDTO> productExcelDTOs = baseImport.readExcelFile(inputStream, ProductExcelDTO.class, fields, true);
        
        List<Product> importedProducts = new ArrayList<>();
        
        for (ProductExcelDTO excelDto : productExcelDTOs) {
            // Validate dữ liệu

            Product product = new Product();
            if(excelDto.getId() != null){
                product = productRepository.findById(excelDto.getId()).orElse(new Product());
            }
            if (excelDto.getName() == null || excelDto.getName().trim().isEmpty()) {
                throw new AppException("Tên sản phẩm không được để trống");
            }
            if (excelDto.getPrice() == null || excelDto.getPrice() <= 0) {
                throw new AppException("Giá sản phẩm phải lớn hơn 0");
            }
            if (excelDto.getQuantity() == null || excelDto.getQuantity() < 0) {
                throw new AppException("Số lượng sản phẩm phải >= 0");
            }
//            if (excelDto.getAuthor() == null || excelDto.getAuthor().trim().isEmpty()) {
//                throw new AppException("Tác giả không được để trống");
//            }
            if (StringUtils.isNotBlank(excelDto.getCategory())) {
                Category categories = categoryRepository.findByName(excelDto.getCategory().trim());

                if (Objects.isNull(categories)) {
                    Category newCategory = new Category();
                    newCategory.setName(excelDto.getCategory().trim());
                    categories = categoryRepository.save(newCategory);
                    product.setCategory(categories);
                }
            }

            if(StringUtils.isNotBlank(excelDto.getProductType())){
                ProductType productType = productTypeRepository.findByName(excelDto.getProductType().trim());
                if (Objects.isNull(productType)) {
                    ProductType newProductType = new ProductType();
                    newProductType.setName(excelDto.getProductType().trim());
                    productType = productTypeRepository.save(newProductType);
                    product.setProductType(productType);
                }
            }
            product.setName(excelDto.getName().trim());
            product.setPrice(excelDto.getPrice());
            product.setBarcode(excelDto.getBarcode());
            product.setQuantity(excelDto.getQuantity());
            product.setAuthor(excelDto.getAuthor().trim());
            product.setSold(excelDto.getSold());
            product.setIsDeleted(0);
            product.setCapitalPrice(excelDto.getCapitalPrice());
            product.setThumbnail(excelDto.getThumbnail());

            if (excelDto.getImageUrls() != null && !excelDto.getImageUrls().trim().isEmpty()) {
                String[] imageUrls = excelDto.getImageUrls().split(";");
                List<ProductImage> productImages = new ArrayList<>();

                for (String url : imageUrls) {
                    url = url.trim();
                    if (!url.isEmpty()) {
                        ProductImage productImage = new ProductImage();
                        productImage.setUrl(url);
                        productImage.setProduct(product);
                        productImages.add(productImage);
                    }
                }
                product.setProductImages(productImages);
            }
            
            Product savedProduct = productRepository.save(product);
            if (product.getProductImages() != null && !product.getProductImages().isEmpty()) {
                for (ProductImage productImage : product.getProductImages()) {
                    productImage.setProduct(savedProduct);
                    productImageRepository.save(productImage);
                }
            }
            importedProducts.add(savedProduct);
        }
        
        return productMapper.toDtoList(importedProducts);
    }

    public List<SoldProductDTO> getTop5ProductsSold() {
        List<Product> products = productRepository.findTop5ByOrderBySoldDesc();
        List<SoldProductDTO> soldProductDTOS = new ArrayList<>();
        for (Product product : products) {
            SoldProductDTO soldProductDTO = new SoldProductDTO();
            soldProductDTO.setProductId(product.getId());
            soldProductDTO.setTotalQuantity(product.getQuantity());
            soldProductDTO.setProductName(product.getName());
            soldProductDTO.setSold(product.getSold());
            soldProductDTO.setThumbnail(product.getThumbnail());
            soldProductDTO.setTotalPrice(product.getPrice());
            soldProductDTOS.add(soldProductDTO);
        }
        return soldProductDTOS;
    }



}
