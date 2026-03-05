package doancuoiki.db_cnpm.QuanLyNhaSach.repository;


import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    List<Product> findTop5ByOrderBySoldDesc();

    List<Product> findTop5ByOrderByCreatedAtDesc();

    long countByIsDeleted(int isDeleted);

}
