CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS user_request_log (
    id BIGSERIAL PRIMARY KEY,
    session_id VARCHAR(255) NOT NULL,
    request_type VARCHAR(50) NOT NULL,
    request_payload TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    embedding vector(1536)
);

CREATE INDEX IF NOT EXISTS idx_user_request_log_session ON user_request_log (session_id);
