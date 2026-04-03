CREATE TABLE idempotency_keys (
    key           TEXT PRIMARY KEY,
    response_body JSONB NOT NULL,
    status_code   INT NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
