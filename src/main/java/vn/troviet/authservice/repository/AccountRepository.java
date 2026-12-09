package vn.troviet.authservice.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import vn.troviet.authservice.entity.Account;
import vn.troviet.authservice.enums.Role;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    Optional<Account> findByEmail(String email);

    Optional<Account> findByPhone(String phone);

    boolean existsByIdAndRole(UUID id, Role role);

    long countByRole(Role role);

    @Transactional
    @Modifying
    @Query("UPDATE Account account SET account.phone = :phone WHERE account.id = :id AND account.phone IS NULL")
    int attachPhone(@Param("id") UUID id, @Param("phone") String phone);

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO accounts (id, email, phone, password_hash, role, created_by_landlord_id)
            VALUES (:id, :email, :phone, :passwordHash, 'TENANT', :landlordId)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int insertTenantIfAvailable(@Param("id") UUID id, @Param("email") String email, @Param("phone") String phone,
                                @Param("passwordHash") String passwordHash, @Param("landlordId") UUID landlordId);
}
