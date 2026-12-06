package vn.troviet.authservice.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.troviet.authservice.entity.Account;
import vn.troviet.authservice.enums.Role;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    Optional<Account> findByEmail(String email);

    boolean existsByIdAndRole(UUID id, Role role);
}
