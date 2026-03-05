package doancuoiki.db_cnpm.QuanLyNhaSach.repository;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Customer;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Order;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    List<Order> findByCustomer(Customer customer);

    Order findByVnpTxnRef(String vnp_txn_ref);

    List<Order> findByCreatedAtBetween(Instant start, Instant end);

    List<Order> findByCustomerAndPromotion(Customer customer, Promotion promotion);

    List<Order> findByParentOrder(Order parentOrder);

    @Query(value = "SELECT * FROM orders o " +
            "WHERE DATE_FORMAT(o.created_at, '%Y-%m-%d') >= :startDate " +
            "AND DATE_FORMAT(o.created_at, '%Y-%m-%d') <= :endDate " +
            "AND o.status IN ('completed', 'returned')",
            nativeQuery = true)
    List<Order> getOrdersByDateRangeAndStatus(@Param("startDate") String startDate,
                                              @Param("endDate") String endDate);

    @Query(value = "SELECT o.* FROM orders o " +
            "WHERE (:startDate IS NULL OR DATE_FORMAT(o.created_at, '%Y-%m-%d') >= :startDate) " +
            "AND (:endDate IS NULL OR DATE_FORMAT(o.created_at, '%Y-%m-%d') <= :endDate) " +
            "AND o.is_deleted = 0 " +
            "ORDER BY o.created_at ASC",
            nativeQuery = true)
    List<Order> getOrdersForStatistic(@Param("startDate") String startDate,
                                      @Param("endDate") String endDate);

    List<Order> findByStatusIn(List<String> string);

}
