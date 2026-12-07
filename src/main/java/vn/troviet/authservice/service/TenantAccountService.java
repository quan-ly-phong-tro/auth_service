package vn.troviet.authservice.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.troviet.authservice.dto.request.CreateTenantAccountRequest;
import vn.troviet.authservice.dto.response.TenantAccountResponse;
import vn.troviet.authservice.enums.ErrorCode;
import vn.troviet.authservice.enums.Role;
import vn.troviet.authservice.exception.TenantProvisioningException;
import vn.troviet.authservice.repository.AccountRepository;

@Service
public class TenantAccountService {

    private final AccountRepository accounts;
    private final PasswordEncoder passwords;

    public TenantAccountService(AccountRepository accounts, PasswordEncoder passwords) {
        this.accounts = accounts;
        this.passwords = passwords;
    }

    public TenantAccountResponse create(CreateTenantAccountRequest request, UUID landlordId) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new TenantProvisioningException(ErrorCode.INVALID_TENANT_PASSWORD);
        }

        UUID id = UUID.randomUUID();
        String email = request.email().toLowerCase(Locale.ROOT);
        int inserted = accounts.insertTenantIfEmailAvailable(id, email, passwords.encode(request.password()), landlordId);
        if (inserted == 1) {
            return new TenantAccountResponse(id);
        }

        // Retrying after a lost response can recover only an account this landlord provisioned with the same credentials.
        return accounts.findByEmail(email)
                .filter(account -> account.getRole() == Role.TENANT && landlordId.equals(account.getCreatedByLandlordId()))
                .filter(account -> passwords.matches(request.password(), account.getPasswordHash()))
                .map(account -> new TenantAccountResponse(account.getId()))
                .orElseThrow(() -> new TenantProvisioningException(ErrorCode.TENANT_EMAIL_ALREADY_EXISTS));
    }
}
