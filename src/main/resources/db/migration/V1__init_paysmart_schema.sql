-- PaySmart PostgreSQL / Supabase DDL Schema
-- Run directly in Supabase SQL Editor or automatically via Flyway (V1__init_paysmart_schema.sql)

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 1. Users & PaySmart Wallet
CREATE TABLE IF NOT EXISTS public.users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(80) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    handle VARCHAR(64) NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    wallet_balance_paise BIGINT NOT NULL DEFAULT 0 CHECK (wallet_balance_paise >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. Account Aggregator (Saafe / Setu) Consents
CREATE TABLE IF NOT EXISTS public.aa_consents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
    provider VARCHAR(32) NOT NULL CHECK (provider IN ('SAAFE', 'SETU', 'OTHER')),
    external_consent_id VARCHAR(128) NOT NULL UNIQUE,
    vua VARCHAR(128) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'ACTIVE', 'REJECTED', 'REVOKED', 'EXPIRED')),
    redirect_url TEXT,
    consent_start TIMESTAMPTZ,
    consent_expiry TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_aa_consents_user_id ON public.aa_consents(user_id);

-- 3. Linked Bank Accounts
CREATE TABLE IF NOT EXISTS public.linked_bank_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
    consent_id UUID REFERENCES public.aa_consents(id) ON DELETE SET NULL,
    fip_id VARCHAR(64),
    bank_name VARCHAR(80) NOT NULL,
    short_code VARCHAR(8) NOT NULL DEFAULT 'BK',
    account_last4 VARCHAR(4) NOT NULL,
    ifsc VARCHAR(11) NOT NULL,
    account_type VARCHAR(24) NOT NULL DEFAULT 'Savings',
    link_ref_number VARCHAR(128),
    balance_paise BIGINT NOT NULL DEFAULT 0 CHECK (balance_paise >= 0),
    balance_synced_at TIMESTAMPTZ,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    source VARCHAR(24) NOT NULL DEFAULT 'MANUAL'
        CHECK (source IN ('MANUAL', 'SAAFE_AA', 'SETU_AA')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_linked_banks_user_id ON public.linked_bank_accounts(user_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_linked_banks_primary_per_user
    ON public.linked_bank_accounts(user_id)
    WHERE is_primary = TRUE;

-- 4. Transactions Ledger (Wallet Transfers & Top-ups)
CREATE TABLE IF NOT EXISTS public.transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reference_id VARCHAR(40) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL CHECK (type IN ('TRANSFER', 'TOPUP')),
    sender_id UUID REFERENCES public.users(id) ON DELETE RESTRICT,
    receiver_id UUID NOT NULL REFERENCES public.users(id) ON DELETE RESTRICT,
    source_bank_account_id UUID REFERENCES public.linked_bank_accounts(id) ON DELETE SET NULL,
    payment_method VARCHAR(100) NOT NULL,
    amount_paise BIGINT NOT NULL CHECK (amount_paise > 0),
    note VARCHAR(140) NOT NULL DEFAULT '',
    status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS'
        CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_tx_sender_created ON public.transactions(sender_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_tx_receiver_created ON public.transactions(receiver_id, created_at DESC);

-- 5. Inbound Account Aggregator Webhook Audit Log
CREATE TABLE IF NOT EXISTS public.aa_webhook_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider VARCHAR(32) NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    external_id VARCHAR(128),
    payload JSONB NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_aa_webhooks_external_id ON public.aa_webhook_events(external_id);

-- Automatic updated_at trigger
CREATE OR REPLACE FUNCTION public.set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_users_updated_at ON public.users;
CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON public.users
    FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

DROP TRIGGER IF EXISTS trg_aa_consents_updated_at ON public.aa_consents;
CREATE TRIGGER trg_aa_consents_updated_at
    BEFORE UPDATE ON public.aa_consents
    FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

DROP TRIGGER IF EXISTS trg_linked_banks_updated_at ON public.linked_bank_accounts;
CREATE TRIGGER trg_linked_banks_updated_at
    BEFORE UPDATE ON public.linked_bank_accounts
    FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();
