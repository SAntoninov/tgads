-- V1__init_schema.sql
-- Initial database schema for Telegram Ads Platform

-- Users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    telegram_id BIGINT UNIQUE NOT NULL,
    username VARCHAR(255),
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    photo_url VARCHAR(512),
    language_code VARCHAR(10),
    balance DECIMAL(19, 4) DEFAULT 0,
    is_admin BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Campaigns table
CREATE TABLE campaigns (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    total_budget DECIMAL(19, 4) DEFAULT 0,
    status VARCHAR(50) DEFAULT 'draft',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Ads Sets table
CREATE TABLE ads_sets (
    id BIGSERIAL PRIMARY KEY,
    campaign_id BIGINT NOT NULL REFERENCES campaigns(id) ON DELETE CASCADE,
    text VARCHAR(180) NOT NULL,
    image_file_id VARCHAR(512),
    cta_text VARCHAR(64),
    cta_url VARCHAR(512),
    targeting_age_from INT,
    targeting_age_to INT,
    targeting_gender VARCHAR(20) DEFAULT 'all',
    interests TEXT[],
    status VARCHAR(50) DEFAULT 'draft',
    moderator_comment TEXT,
    impressions BIGINT DEFAULT 0,
    clicks BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Tickets table (Support)
CREATE TABLE tickets (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    subject VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(50) DEFAULT 'open',
    admin_reply TEXT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Indexes
CREATE INDEX idx_users_telegram_id ON users(telegram_id);
CREATE INDEX idx_campaigns_user_id ON campaigns(user_id);
CREATE INDEX idx_campaigns_user_status ON campaigns(user_id, status);
CREATE INDEX idx_ads_sets_campaign_id ON ads_sets(campaign_id);
CREATE INDEX idx_ads_sets_status ON ads_sets(status);
CREATE INDEX idx_tickets_user_id ON tickets(user_id);
CREATE INDEX idx_tickets_status ON tickets(status);

-- Comments
COMMENT ON TABLE users IS 'Telegram users registered in the system';
COMMENT ON TABLE campaigns IS 'Advertising campaigns created by users';
COMMENT ON TABLE ads_sets IS 'Ad sets with creative content and targeting settings';
COMMENT ON TABLE tickets IS 'Support tickets from users';

COMMENT ON COLUMN ads_sets.status IS 'Status: draft, on_moderation, approved, rejected, needs_revision';
COMMENT ON COLUMN campaigns.status IS 'Status: draft, active, paused, finished';
COMMENT ON COLUMN tickets.status IS 'Status: open, in_progress, resolved, closed';
