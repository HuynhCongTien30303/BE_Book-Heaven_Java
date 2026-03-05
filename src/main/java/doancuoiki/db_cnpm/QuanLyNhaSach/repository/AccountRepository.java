package doancuoiki.db_cnpm.QuanLyNhaSach.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Account;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long>, JpaSpecificationExecutor<Account> {
    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByGoogleId(String googleId);

    Optional<Account> findByGoogleId(String googleId);

    Account findByEmail(String email);

    List<Account> findAllByRole_Name(String roleName);

    // Account findByRefreshTokenAndEmail(String refreshToken, String email);

}
