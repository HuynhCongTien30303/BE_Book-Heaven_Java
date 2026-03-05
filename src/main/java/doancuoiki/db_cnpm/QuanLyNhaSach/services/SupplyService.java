package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Product;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Supplier;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Supply;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqGetSupply;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResultPaginationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ProductRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.SupplyRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class SupplyService {
    private final SupplyRepository supplyRepository;

    private final SupplierService supplierService;
    private final ProductRepository productRepository;


    public Supply getSupplyBySupplierIdAndProductId(ReqGetSupply reqGetSupply) throws AppException {

        Supplier supplier = supplierService.getSupplierById(reqGetSupply.getSupplierId());
        if(supplier==null)
        {
            throw new AppException("Nhà cung cấp không tồn tại");
        }
        Optional<Product> productOptional = productRepository.findById(reqGetSupply.getProductId());
        if(productOptional.isEmpty())
        {
            throw new AppException("Sản phẩm không tồn tại");
        }
        Product product = productOptional.get();
        Supply supply = supplyRepository.findBySupplierAndProduct(supplier, product);
        if(supply==null)
        {
            throw new AppException("Supply not found");
        }
        return supply;
    }

    public Supply getSupplyById(Long id){
        return supplyRepository.findById(id).orElse(null);
    }

    public ResultPaginationDTO getAllSupply(Specification<Supply> spec, Pageable pageable) {
        Page<Supply> pageSupplys = this.supplyRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();
        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageSupplys.getTotalPages());
        meta.setTotal(pageSupplys.getTotalElements());
        rs.setMeta(meta);
        // List<ResAccountDTO> listAccountDTO = pageAccounts.map(account ->
        // convertToResAccountDTO(account)).getContent();
        List<Supply> listBook = pageSupplys.getContent();
        rs.setResult(listBook);
        return rs;
    }

    public Supply createSupply(Supply supply) throws AppException {
        Optional<Product> productOptional = productRepository.findById(supply.getProduct().getId());
        if(productOptional.isEmpty())
        {
            throw new AppException("Sản phẩm không tồn tài");
        }
        Product product = productOptional.get();
        Supplier supplier = supplierService.getSupplierById(supply.getSupplier().getId());
        if(supplier==null)
        {
            throw new AppException("Supplier not found");
        }
        boolean checkExistSupplierAndProduct = supplyRepository.existsBySupplierAndProduct(supplier,product );
        if(checkExistSupplierAndProduct)
        {
            throw new AppException("Supply already exists");
        }
        supply.setProduct(product);
        supply.setSupplier(supplier);
        return supplyRepository.save(supply);
    }

    public Supply deleteSupply(Long id) throws AppException {
        Supply supply = supplyRepository.findById(id).orElse(null);
        if(supply==null)
        {
            throw new AppException("Supply not found");
        }
        supplyRepository.delete(supply);
        return supply;
    }

    public Supply updateSupply(Supply supply) throws AppException {
        Supply supply1 = supplyRepository.findById(supply.getId()).orElse(null);
        if(supply1==null)
        {
            throw new AppException("Supply not found");
        }
        Optional<Product> productOptional = productRepository.findById(supply.getProduct().getId());
        if(productOptional.isEmpty())
        {
            throw new AppException("Sản phẩm không tồn tại");
        }
        Product product = productOptional.get();
        Supplier supplier = supplierService.getSupplierById(supply.getSupplier().getId());
        if(supplier==null)
        {
            throw new AppException("Supplier not found");
        }

        boolean checkExistSupplierAndProduct = supplyRepository.existsBySupplierAndProduct(supplier,product );
        if(checkExistSupplierAndProduct && supply1.getProduct().getId()!=product.getId() && supply1.getSupplier().getId()!=supplier.getId())
        {
            throw new AppException("Supply already exists");
        }
        supply1.setProduct(product);
        supply1.setSupplier(supplier);
        supply1.setSupplyPrice(supply.getSupplyPrice());
        return supplyRepository.save(supply1);
    }


}
