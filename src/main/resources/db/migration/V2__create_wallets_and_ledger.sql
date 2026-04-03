CREATE TABLE wallets (
    id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id  UUID NOT NULL REFERENCES users(id),
    asset    TEXT NOT NULL,
    address  TEXT UNIQUE NOT NULL,
    UNIQUE (user_id, asset)
);

-- asset values: BTC, ETH, USDC

CREATE TABLE ledger_entries (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    wallet_id     UUID NOT NULL REFERENCES wallets(id),
    amount        NUMERIC(28, 8) NOT NULL,
    balance_after NUMERIC(28, 8) NOT NULL,
    entry_type    TEXT NOT NULL,
    reference_id  UUID NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT non_negative_balance CHECK (balance_after >= 0)
);

-- entry_type values: TRADE, TRANSFER, DEPOSIT, FEE
-- amount: positive = credit, negative = debit
