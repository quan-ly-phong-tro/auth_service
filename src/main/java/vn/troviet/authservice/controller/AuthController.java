package vn.troviet.authservice.controller;

import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vn.troviet.authservice.dto.request.LoginRequest;
import vn.troviet.authservice.dto.response.AccountResponse;
import vn.troviet.authservice.dto.response.ApiResponse;
import vn.troviet.authservice.dto.response.LoginResponse;
import vn.troviet.authservice.dto.response.TenantAccountResponse;
import vn.troviet.authservice.service.AuthenticationService;

@RestController
@Profile("!provision")
public class AuthController {

    private final AuthenticationService authentication;

    public AuthController(AuthenticationService authentication) {
        this.authentication = authentication;
    }

    @PostMapping("/api/v1/auth/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success(authentication.login(request)));
    }

    @GetMapping("/api/v1/auth/me")
    public ResponseEntity<ApiResponse<AccountResponse>> me(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success(authentication.account(UUID.fromString(jwt.getSubject()))));
    }

    @GetMapping("/internal/tenant-accounts/{id}")
    public ApiResponse<TenantAccountResponse> tenantAccount(@PathVariable UUID id) {
        return ApiResponse.success(authentication.tenantAccount(id));
    }
}
