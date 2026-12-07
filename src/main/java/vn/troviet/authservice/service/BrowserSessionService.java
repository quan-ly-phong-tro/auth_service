package vn.troviet.authservice.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.regex.Pattern;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.troviet.authservice.dto.request.LoginRequest;
import vn.troviet.authservice.dto.response.LoginResponse;
import vn.troviet.authservice.exception.BrowserSessionException;
import vn.troviet.authservice.enums.ErrorCode;
import vn.troviet.authservice.repository.RefreshSessionRepository;

@Service
@Profile("!provision")
public class BrowserSessionService {

    public static final Duration REFRESH_LIFETIME = Duration.ofDays(7);
    private static final Pattern REFRESH_TOKEN = Pattern.compile("[A-Za-z0-9_-]{43}");

    private final SecureRandom random = new SecureRandom();
    private final AuthenticationService authentication;
    private final RefreshSessionRepository sessions;

    public BrowserSessionService(AuthenticationService authentication, RefreshSessionRepository sessions) {
        this.authentication = authentication;
        this.sessions = sessions;
    }

    @Transactional
    public SignedIn login(LoginRequest login, String previousToken) {
        var account = authentication.authenticate(login);
        revoke(previousToken);
        sessions.deleteExpired();

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.insert(hash(token), account.getId(), OffsetDateTime.now(ZoneOffset.UTC).plus(REFRESH_LIFETIME));
        return new SignedIn(authentication.issueAccessToken(account), token);
    }

    @Transactional(readOnly = true)
    public LoginResponse refresh(String token) {
        if (isValidToken(token)) {
            return sessions.findActiveAccountId(hash(token))
                    .map(authentication::issueAccessToken)
                    .orElseThrow(() -> new BrowserSessionException(ErrorCode.INVALID_REFRESH_TOKEN));
        }
        throw new BrowserSessionException(ErrorCode.INVALID_REFRESH_TOKEN);
    }

    @Transactional
    public void revoke(String token) {
        if (isValidToken(token)) {
            sessions.delete(hash(token));
        }
    }

    private boolean isValidToken(String token) {
        return token != null && REFRESH_TOKEN.matcher(token).matches();
    }

    private String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    public record SignedIn(LoginResponse access, String refreshToken) {
        @Override
        public String toString() {
            return "SignedIn[credentials=REDACTED]";
        }
    }
}
