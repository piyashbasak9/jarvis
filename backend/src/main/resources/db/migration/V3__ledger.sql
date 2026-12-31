CREATE TABLE accounts (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    type VARCHAR(24) NOT NULL CHECK (type IN ('BANK','CASH','MOBILE_WALLET','CREDIT_CARD','SAVINGS','OTHER')),
    institution VARCHAR(160),
    account_number_last4 CHAR(4),
    currency CHAR(3) NOT NULL DEFAULT 'BDT',
    opening_balance NUMERIC(19,2) NOT NULL DEFAULT 0,
    current_balance NUMERIC(19,2) NOT NULL DEFAULT 0,
    aliases TEXT[] NOT NULL DEFAULT '{}',
    color VARCHAR(16),
    icon VARCHAR(80),
    is_archived BOOLEAN NOT NULL DEFAULT false,
    sort_order INTEGER NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ
);
CREATE INDEX idx_accounts_user ON accounts(user_id) WHERE deleted_at IS NULL;

CREATE TABLE transactions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(16) NOT NULL CHECK (type IN ('INCOME','EXPENSE','TRANSFER')),
    amount NUMERIC(19,2) NOT NULL CHECK (amount > 0),
    currency CHAR(3) NOT NULL,
    account_id UUID NOT NULL REFERENCES accounts(id),
    to_account_id UUID REFERENCES accounts(id),
    to_amount NUMERIC(19,2),
    fee NUMERIC(19,2),
    category_id UUID REFERENCES categories(id),
    payee VARCHAR(200),
    note TEXT,
    occurred_at TIMESTAMPTZ NOT NULL,
    source VARCHAR(16) NOT NULL DEFAULT 'MANUAL',
    tags TEXT[] NOT NULL DEFAULT '{}',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    CHECK ((type = 'TRANSFER' AND to_account_id IS NOT NULL AND category_id IS NULL) OR (type <> 'TRANSFER' AND to_account_id IS NULL))
);
CREATE INDEX idx_transactions_user_occurred ON transactions(user_id, occurred_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_transactions_account ON transactions(user_id, account_id, occurred_at DESC) WHERE deleted_at IS NULL;
