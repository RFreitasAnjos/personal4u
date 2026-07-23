CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE credentials (
    user_id       UUID                     PRIMARY KEY,
    email         VARCHAR(255)             NOT NULL UNIQUE,
    password_hash VARCHAR(255)             NOT NULL,
    role          VARCHAR(50)              NOT NULL DEFAULT 'USER',
    active        BOOLEAN                  NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_credentials_email ON credentials (email);
