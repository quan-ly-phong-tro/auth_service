package vn.troviet.authservice.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import vn.troviet.authservice.dto.request.LoginRequest;
import vn.troviet.authservice.dto.response.AccountResponse;
import vn.troviet.authservice.dto.response.AdminSummaryResponse;
import vn.troviet.authservice.dto.response.LoginResponse;
import vn.troviet.authservice.dto.response.TenantAccountResponse;
import vn.troviet.authservice.entity.Account;
import vn.troviet.authservice.enums.Role;
import vn.troviet.authservice.exception.InvalidCredentialsException;
import vn.troviet.authservice.exception.TenantAccountNotFoundException;
import vn.troviet.authservice.mapper.AccountMapper;
import vn.troviet.authservice.repository.AccountRepository;

@Service
@Profile("!provision")
public class AuthenticationService {

    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(15);

    private final AccountRepository repository;
    private final AccountMapper mapper;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final String issuer;
    private final String audience;
    private final String dummyHash;

    public AuthenticationService(AccountRepository repository, AccountMapper mapper, PasswordEncoder passwords,
                                 JwtEncoder encoder, @Value("${troviet.jwt.issuer:urn:troviet:auth}") String issuer,
                                 @Value("${troviet.jwt.audience:troviet-api}") String audience) {
        this.repository = repository;
        this.mapper = mapper;
        this.passwords = passwords;
        this.encoder = encoder;
        this.issuer = issuer;
        this.audience = audience;
        this.dummyHash = passwords.encode(UUID.randomUUID().toString());
    }

    public Account authenticate(LoginRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidCredentialsException();
        }
        String identity = request.identity().strip();
        var account = identity.contains("@")
                ? repository.findByEmail(identity.toLowerCase(Locale.ROOT))
                : Optional.ofNullable(AccountPhone.normalize(identity)).flatMap(repository::findByPhone);
        boolean matches = passwords.matches(request.password(), account.map(Account::getPasswordHash).orElse(dummyHash));
        if (!matches || account.isEmpty()) {
            throw new InvalidCredentialsException();
        }

        return account.orElseThrow();
    }

    public LoginResponse issueAccessToken(UUID accountId) {
        return issueAccessToken(repository.findById(accountId).orElseThrow(InvalidCredentialsException::new));
    }

    public LoginResponse issueAccessToken(Account authenticated) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .id(UUID.randomUUID().toString())
                .subject(authenticated.getId().toString())
                .audience(List.of(audience))
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_LIFETIME))
                .claim("role", authenticated.getRole().name())
                .build();
        var parameters = JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(), claims);
        return new LoginResponse(encoder.encode(parameters).getTokenValue(), "Bearer", TOKEN_LIFETIME.toSeconds(),
                mapper.toResponse(authenticated));
    }

    public AccountResponse account(UUID id) {
        return repository.findById(id).map(mapper::toResponse).orElseThrow(InvalidCredentialsException::new);
    }

    public AdminSummaryResponse adminSummary() {
        return new AdminSummaryResponse(repository.countByRole(Role.ADMIN), repository.countByRole(Role.LANDLORD),
                repository.countByRole(Role.TENANT));
    }

    public TenantAccountResponse tenantAccount(UUID id) {
        if (!repository.existsByIdAndRole(id, Role.TENANT)) {
            throw new TenantAccountNotFoundException();
        }
        return new TenantAccountResponse(id);
    }
}
