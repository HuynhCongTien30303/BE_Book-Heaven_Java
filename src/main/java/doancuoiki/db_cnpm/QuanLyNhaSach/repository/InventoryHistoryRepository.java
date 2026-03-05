package doancuoiki.db_cnpm.QuanLyNhaSach.repository;


import doancuoiki.db_cnpm.QuanLyNhaSach.domain.InventoryHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface InventoryHistoryRepository extends JpaRepository<InventoryHistory, Long>, JpaSpecificationExecutor<InventoryHistory> {

    // Custom query to get inventory history before a specific date
    @Query(value = "SELECT * FROM inventory_histories ih " +
            "WHERE DATE_FORMAT(ih.transaction_date, '%Y-%m-%d') < :date",
            nativeQuery = true)
    List<InventoryHistory> getInventoryHistoryBeforeDate(String date);

    @Query(value = "SELECT * FROM inventory_histories ih " +
            "WHERE DATE_FORMAT(ih.transaction_date, '%Y-%m-%d') >= :startDate AND DATE_FORMAT(ih.transaction_date, '%Y-%m-%d') <= :endDate",
            nativeQuery = true)
    List<InventoryHistory> getInventoryHistoriesFilterByDate(String startDate, String endDate);
}
