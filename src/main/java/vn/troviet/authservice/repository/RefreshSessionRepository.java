package vn.troviet.authservice.repository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RefreshSessionRepository {

    private final JdbcClient jdbc;

    public RefreshSessionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(String tokenHash, UUID accountId, OffsetDateTime expiresAt) {
        jdbc.sql("INSERT INTO refresh_sessions (token_hash, account_id, expires_at) VALUES (?, ?, ?)")
                .params(tokenHash, accountId, expiresAt)
                .update();
    }

    public Optional<UUID> findActiveAccountId(String tokenHash) {
        return jdbc.sql("""
                SELECT account_id FROM refresh_sessions
                WHERE token_hash = ? AND expires_at > CURRENT_TIMESTAMP
                """)
                .param(tokenHash)
                .query(UUID.class)
                .optional();
    }

    public void delete(String tokenHash) {
        jdbc.sql("DELETE FROM refresh_sessions WHERE token_hash = ?")
                .param(tokenHash)
                .update();
    }

    public void deleteExpired() {
        jdbc.sql("DELETE FROM refresh_sessions WHERE expires_at <= CURRENT_TIMESTAMP")
                .update();
    }
}
