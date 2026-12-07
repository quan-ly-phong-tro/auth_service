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

    boolean existsByIdAndRole(UUID id, Role role);

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO accounts (id, email, password_hash, role, created_by_landlord_id)
            VALUES (:id, :email, :passwordHash, 'TENANT', :landlordId)
            ON CONFLICT (email) DO NOTHING
            """, nativeQuery = true)
    int insertTenantIfEmailAvailable(@Param("id") UUID id, @Param("email") String email,
                                     @Param("passwordHash") String passwordHash, @Param("landlordId") UUID landlordId);
}
