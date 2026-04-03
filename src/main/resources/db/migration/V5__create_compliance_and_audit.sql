CREATE TABLE compliance_events (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID NOT NULL REFERENCES users(id),
    event_type   TEXT NOT NULL,
    reference_id UUID,
    details      JSONB,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- event_type values: VELOCITY_LIMIT_EXCEEDED, LARGE_TRANSFER_FLAGGED, BLOCKLIST_HIT

CREATE TABLE audit_log (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type TEXT NOT NULL,
    entity_id   UUID NOT NULL,
    action      TEXT NOT NULL,
    actor_id    UUID,
    payload     JSONB,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Audit log is immutable: no updates or deletes should ever be issued against this table.
-- Enforce at application layer.
