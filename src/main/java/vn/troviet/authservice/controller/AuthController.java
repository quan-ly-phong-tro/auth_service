package vn.troviet.authservice.controller;

import java.time.Duration;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import vn.troviet.authservice.dto.request.CreateTenantAccountRequest;
import vn.troviet.authservice.dto.request.LoginRequest;
import vn.troviet.authservice.dto.response.AccountResponse;
import vn.troviet.authservice.dto.response.AdminSummaryResponse;
import vn.troviet.authservice.dto.response.ApiResponse;
import vn.troviet.authservice.dto.response.LoginResponse;
import vn.troviet.authservice.dto.response.TenantAccountResponse;
import vn.troviet.authservice.enums.ErrorCode;
import vn.troviet.authservice.exception.BrowserSessionException;
import vn.troviet.authservice.service.AuthenticationService;
import vn.troviet.authservice.service.BrowserSessionService;
import vn.troviet.authservice.service.TenantAccountService;

@RestController
@Profile("!provision")
public class AuthController {

    private static final String REFRESH_COOKIE = "__Secure-troviet_refresh";
    private static final String FETCH_SITE = "Sec-Fetch-Site";

    private final AuthenticationService authentication;
    private final BrowserSessionService sessions;
    private final TenantAccountService tenantAccounts;

    public AuthController(AuthenticationService authentication, BrowserSessionService sessions,
                          TenantAccountService tenantAccounts) {
        this.authentication = authentication;
        this.sessions = sessions;
        this.tenantAccounts = tenantAccounts;
    }

    @PostMapping("/api/v1/auth/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            @CookieValue(name = REFRESH_COOKIE, required = false) String previousToken,
            @RequestHeader(name = FETCH_SITE, required = false) String fetchSite) {
        checkFetchSite(fetchSite);
        var session = sessions.login(request, previousToken);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, refreshCookie(session.refreshToken(), BrowserSessionService.REFRESH_LIFETIME))
                .body(ApiResponse.success(session.access()));
    }

    @PostMapping("/api/v1/auth/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String token,
            @RequestHeader(name = FETCH_SITE, required = false) String fetchSite) {
        checkFetchSite(fetchSite);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success(sessions.refresh(token)));
    }

    @PostMapping("/api/v1/auth/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String token,
            @RequestHeader(name = FETCH_SITE, required = false) String fetchSite) {
        checkFetchSite(fetchSite);
        sessions.revoke(token);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, refreshCookie("", Duration.ZERO))
                .body(ApiResponse.success(null));
    }

    @GetMapping("/api/v1/auth/me")
    public ResponseEntity<ApiResponse<AccountResponse>> me(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success(authentication.account(UUID.fromString(jwt.getSubject()))));
    }

    @GetMapping("/api/v1/admin/summary")
    public ResponseEntity<ApiResponse<AdminSummaryResponse>> adminSummary() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success(authentication.adminSummary()));
    }

    @GetMapping("/internal/tenant-accounts/{id}")
    public ApiResponse<TenantAccountResponse> tenantAccount(@PathVariable UUID id) {
        return ApiResponse.success(authentication.tenantAccount(id));
    }

    @PostMapping("/internal/tenant-accounts")
    public ApiResponse<TenantAccountResponse> createTenantAccount(
            @Valid @RequestBody CreateTenantAccountRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success(tenantAccounts.create(request, UUID.fromString(jwt.getSubject())));
    }

    private void checkFetchSite(String fetchSite) {
        if (fetchSite != null && !"same-origin".equals(fetchSite) && !"none".equals(fetchSite)) {
            throw new BrowserSessionException(ErrorCode.CROSS_ORIGIN_SESSION_REQUEST);
        }
    }

    private String refreshCookie(String token, Duration maxAge) {
        return ResponseCookie.from(REFRESH_COOKIE, token)
                .path("/api/v1/auth")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .maxAge(maxAge)
                .build()
                .toString();
    }
}
