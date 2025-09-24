CREATE TABLE dns_records
(
    id              UUID   NOT NULL             DEFAULT gen_random_uuid(),
    created_at      TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW() NOT NULL,
    created_by      TEXT   NOT NULL,
    last_updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW() NOT NULL,
    last_updated_by TEXT   NOT NULL,
    zone            TEXT   NOT NULL,
    type            TEXT   NOT NULL,
    name            TEXT   NOT NULL,
    content         TEXT   NOT NULL,
    ttl             BIGINT NOT NULL,
    priority        INT,
    weight          INT,
    port            INT,
    target          TEXT,
    status          TEXT   NOT NULL             DEFAULT 'CREATED',
    PRIMARY KEY (id)
);

