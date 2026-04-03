CREATE TABLE transfers (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sender_wallet_id   UUID NOT NULL REFERENCES wallets(id),
    receiver_wallet_id UUID NOT NULL REFERENCES wallets(id),
    asset              TEXT NOT NULL,
    amount             NUMERIC(28, 8) NOT NULL,
    status             TEXT NOT NULL DEFAULT 'PENDING',
    failure_reason     TEXT,
    idempotency_key    TEXT UNIQUE,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- status values: PENDING, COMPLETED, FAILED, FLAGGED
