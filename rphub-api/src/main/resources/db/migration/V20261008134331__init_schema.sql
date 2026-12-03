CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    public_id UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    discord_id VARCHAR(255) NOT NULL UNIQUE,
    role VARCHAR(25) NOT NULL DEFAULT 'PLAYER' CHECK (role IN ('PLAYER', 'MODERATOR', 'ADMIN', 'BOT')),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE characters (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    public_id UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    first_name VARCHAR(20) NOT NULL CHECK (char_length(first_name) >= 2 AND char_length(first_name) <= 20),
    last_name VARCHAR(20) NOT NULL CHECK (char_length(first_name) >= 2 AND char_length(first_name) <= 20),
    date_of_birth DATE NOT NULL CHECK (date_of_birth <= CURRENT_DATE - INTERVAL '18 years' AND date_of_birth >= CURRENT_DATE - INTERVAL '100 years'),
    gender VARCHAR(1) NOT NULL CHECK (gender IN ('M', 'F')),
    height INT NOT NULL CHECK (height >= 140 AND height <= 220),
    status VARCHAR(15) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'DECEASED', 'ARCHIVED')),
    slot_position INT NOT NULL,
    has_staff_tools BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT uk_characters_first_name_last_name UNIQUE (first_name, last_name),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_characters_user ON characters(user_id);

CREATE TABLE accounts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    version BIGINT NOT NULL DEFAULT 0,

    character_id BIGINT NOT NULL REFERENCES characters(id) ON DELETE CASCADE,

    public_id UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    account_number VARCHAR(16) NOT NULL UNIQUE CHECK (account_number ~ '^[A-Z]{2}-[0-9]{6}-[0-9]{6}$'),
    account_balance NUMERIC(15, 2) NOT NULL DEFAULT 0.00 CHECK (account_balance >= 0.00),
    status  VARCHAR(15) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
    type_account VARCHAR(15) NOT NULL CHECK(type_account IN('INDIVIDUAL', 'BUSINESS')),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_accounts_character ON accounts(character_id);

CREATE TABLE transactions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    source_account_id BIGINT REFERENCES accounts(id) ON DELETE CASCADE,
    target_account_id BIGINT REFERENCES accounts(id) ON DELETE CASCADE,

    public_id UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    type_transaction VARCHAR(15) NOT NULL CHECK (type_transaction IN ('PAYMENT', 'WITHDRAWAL', 'DEPOSIT')),
    category_transaction VARCHAR(15) NOT NULL CHECK (category_transaction IN ('SALARY', 'HOUSING', 'HEALTH', 'GROCERIES', 'VEHICLE', 'LEGAL', 'BUSINESS', 'TAX')),
    comment VARCHAR(255) NOT NULL DEFAULT 'No comment.',
    amount NUMERIC(15, 2) NOT NULL CHECK (amount >= 0.00),

    CONSTRAINT chk_transaction_accounts CHECK (
        (type_transaction = 'PAYMENT' AND source_account_id IS NOT NULL AND target_account_id IS NOT NULL) OR
        (type_transaction = 'WITHDRAWAL' AND source_account_id IS NOT NULL AND target_account_id IS NULL) OR
        (type_transaction = 'DEPOSIT' AND source_account_id IS NULL AND target_account_id IS NOT NULL)
    ),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_transactions_source_account ON transactions(source_account_id);
CREATE INDEX idx_transactions_target_account ON transactions(target_account_id);