CREATE TABLE orders (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL REFERENCES users(id),
    asset           TEXT NOT NULL,
    side            TEXT NOT NULL,
    quantity        NUMERIC(28, 8) NOT NULL,
    price_usd       NUMERIC(18, 2) NOT NULL,
    total_usd       NUMERIC(18, 2) NOT NULL,
    status          TEXT NOT NULL DEFAULT 'PENDING',
    failure_reason  TEXT,
    idempotency_key TEXT UNIQUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    filled_at       TIMESTAMPTZ
);

-- side values: BUY, SELL
-- status values: PENDING, FILLED, FAILED
