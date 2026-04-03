CREATE TABLE blocklist (
    address    TEXT PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Seed known bad actors for demo/testing
INSERT INTO blocklist (address) VALUES
    ('0xDEADBEEF0000000000000000000000000000DEAD'),
    ('1BadActorBitcoinAddressForTestingOnly1234'),
    ('0xFRAUD000000000000000000000000000000FRAUD');
