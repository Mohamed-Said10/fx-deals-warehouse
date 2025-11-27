-- FX Deals Data Warehouse Database Initialization Script

-- Create the main fx_deals table
CREATE TABLE IF NOT EXISTS fx_deals (
    id BIGSERIAL PRIMARY KEY,
    deal_unique_id VARCHAR(255) NOT NULL UNIQUE,
    from_currency_iso_code VARCHAR(3) NOT NULL,
    to_currency_iso_code VARCHAR(3) NOT NULL,
    deal_timestamp TIMESTAMP NOT NULL,
    deal_amount DECIMAL(19, 4) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_amount_positive CHECK (deal_amount > 0),
    CONSTRAINT chk_currencies_different CHECK (from_currency_iso_code != to_currency_iso_code)
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_deal_unique_id ON fx_deals(deal_unique_id);
CREATE INDEX IF NOT EXISTS idx_deal_timestamp ON fx_deals(deal_timestamp);
CREATE INDEX IF NOT EXISTS idx_currencies ON fx_deals(from_currency_iso_code, to_currency_iso_code);
CREATE INDEX IF NOT EXISTS idx_created_at ON fx_deals(created_at);

-- Add comments for documentation
COMMENT ON TABLE fx_deals IS 'Stores foreign exchange deal information for Bloomberg data warehouse';
COMMENT ON COLUMN fx_deals.deal_unique_id IS 'Unique identifier for the deal - prevents duplicate imports';
COMMENT ON COLUMN fx_deals.from_currency_iso_code IS 'ISO 4217 currency code for the ordering currency';
COMMENT ON COLUMN fx_deals.to_currency_iso_code IS 'ISO 4217 currency code for the target currency';
COMMENT ON COLUMN fx_deals.deal_timestamp IS 'Timestamp when the deal was executed';
COMMENT ON COLUMN fx_deals.deal_amount IS 'Deal amount in the ordering currency';
COMMENT ON COLUMN fx_deals.created_at IS 'Timestamp when the record was created in the database';

-- Grant permissions (adjust as needed for production)
-- GRANT SELECT, INSERT ON fx_deals TO application_user;
-- GRANT USAGE, SELECT ON SEQUENCE fx_deals_id_seq TO application_user;

-- Optional: Insert sample data for testing
-- INSERT INTO fx_deals (deal_unique_id, from_currency_iso_code, to_currency_iso_code, deal_timestamp, deal_amount)
-- VALUES 
--     ('SAMPLE001', 'USD', 'EUR', '2024-01-15 10:30:00', 1000000.50),
--     ('SAMPLE002', 'GBP', 'JPY', '2024-01-15 11:00:00', 500000.00);

COMMIT;
