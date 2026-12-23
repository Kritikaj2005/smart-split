CREATE TABLE users (
    id               BIGSERIAL PRIMARY KEY,
    name             VARCHAR(100) NOT NULL,
    email            VARCHAR(150) NOT NULL UNIQUE,
    password_hash    VARCHAR(255) NOT NULL,
    default_currency VARCHAR(3)   NOT NULL DEFAULT 'INR',
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE groups (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(120) NOT NULL,
    created_by  BIGINT       NOT NULL REFERENCES users(id),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE group_members (
    group_id  BIGINT      NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    user_id   BIGINT      NOT NULL REFERENCES users(id)  ON DELETE CASCADE,
    role      VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    joined_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (group_id, user_id)
);

CREATE TABLE expenses (
    id                   BIGSERIAL PRIMARY KEY,
    group_id             BIGINT         NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    paid_by_user_id      BIGINT         NOT NULL REFERENCES users(id),
    description          VARCHAR(255)   NOT NULL,
    amount               NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    currency             VARCHAR(3)     NOT NULL DEFAULT 'INR',
    base_currency_amount NUMERIC(12, 2) NOT NULL CHECK (base_currency_amount > 0),
    split_type           VARCHAR(20)    NOT NULL,
    category             VARCHAR(50)    NOT NULL DEFAULT 'GENERAL',
    created_at           TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE expense_splits (
    id          BIGSERIAL PRIMARY KEY,
    expense_id  BIGINT         NOT NULL REFERENCES expenses(id) ON DELETE CASCADE,
    user_id     BIGINT         NOT NULL REFERENCES users(id),
    owed_amount NUMERIC(12, 2) NOT NULL CHECK (owed_amount >= 0),
    UNIQUE (expense_id, user_id)
);

CREATE TABLE settlements (
    id           BIGSERIAL PRIMARY KEY,
    group_id     BIGINT         NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    from_user_id BIGINT         NOT NULL REFERENCES users(id),
    to_user_id   BIGINT         NOT NULL REFERENCES users(id),
    amount       NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    status       VARCHAR(20)    NOT NULL DEFAULT 'COMPLETED',
    settled_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CHECK (from_user_id <> to_user_id)
);

CREATE INDEX idx_expenses_group_id ON expenses(group_id);
CREATE INDEX idx_expense_splits_user_id ON expense_splits(user_id);
CREATE INDEX idx_settlements_group_id ON settlements(group_id);