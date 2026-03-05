package doancuoiki.db_cnpm.QuanLyNhaSach.repository;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ChatRoom;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Customer;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    Optional<ChatRoom> findByCustomerAndStatus(Customer customer, String status);

    List<ChatRoom> findByCustomer(Customer customer);

    List<ChatRoom> findByAssignedEmployee(Employee employee);

    @Query("SELECT cr FROM ChatRoom cr WHERE cr.status = :status ORDER BY cr.lastMessageTime DESC")
    List<ChatRoom> findByStatusInOrderByLastMessageTimeDesc(@Param("status") String status);

    @Query("SELECT cr FROM ChatRoom cr WHERE cr.assignedEmployee.id = :employeeId AND cr.status = :status ORDER BY cr.lastMessageTime DESC")
    List<ChatRoom> findByAssignedEmployeeIdAndStatusInOrderByLastMessageTimeDesc(
        @Param("employeeId") Long employeeId,
        @Param("status") String status
    );

    @Query("SELECT COUNT(cr) FROM ChatRoom cr WHERE cr.status = 'OPEN'")
    Long countOpenRooms();
}

