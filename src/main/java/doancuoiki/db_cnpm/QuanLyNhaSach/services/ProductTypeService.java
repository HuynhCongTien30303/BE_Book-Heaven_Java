package doancuoiki.db_cnpm.QuanLyNhaSach.services;


import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Category;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ProductType;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ProductTypeRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ProductTypeService {
    private final ProductTypeRepository productTypeRepository;

    public List<ProductType> getAllProductTypes() {
        return productTypeRepository.findAll();
    }

    @SneakyThrows
    public ProductType createProductType(ProductType productType) {
        ProductType existingProductType = productTypeRepository.findByName(productType.getName());
        if (existingProductType != null) {
            throw new AppException("Product type already exists");
        }
        return productTypeRepository.save(productType);
    }

    @SneakyThrows
    public void deleteProductType(Long id) {
        ProductType productType = productTypeRepository.findById(id).get();
        if(productType == null) {
            throw new AppException("Product type not found with ID: " + id);
        }
        productTypeRepository.deleteById(id);
    }

    @SneakyThrows
    public ProductType updateProductType(Long id, ProductType productType) {
        ProductType existingProductType = productTypeRepository.findById(id).orElse(null);
        if (existingProductType == null) {
          throw new AppException("Product type not found with ID: " + id);
        }
        if(StringUtils.isNotBlank(productType.getName())) {
            existingProductType.setName(productType.getName());
        }
        return productTypeRepository.save(existingProductType);
    }

}
