CREATE TABLE refresh_sessions (
    token_hash VARCHAR(64) PRIMARY KEY,
    account_id UUID NOT NULL REFERENCES accounts (id) ON DELETE CASCADE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX refresh_sessions_expires_at_idx ON refresh_sessions (expires_at);
CREATE INDEX refresh_sessions_account_id_idx ON refresh_sessions (account_id);
