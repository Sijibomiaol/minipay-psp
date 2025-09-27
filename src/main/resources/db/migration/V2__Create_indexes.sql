-- Indexes for users table
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);

-- Indexes for merchants table
CREATE INDEX idx_merchants_merchant_id ON merchants(merchant_id);
CREATE INDEX idx_merchants_email ON merchants(email);
CREATE INDEX idx_merchants_status ON merchants(status);
CREATE INDEX idx_merchants_created_at ON merchants(created_at);

-- Indexes for charge_settings table
CREATE INDEX idx_charge_settings_merchant_id ON charge_settings(merchant_id);

-- Indexes for payments table
CREATE INDEX idx_payments_payment_ref ON payments(payment_ref);
CREATE INDEX idx_payments_merchant_id ON payments(merchant_id);
CREATE INDEX idx_payments_order_id ON payments(order_id);
CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_payments_channel ON payments(channel);
CREATE INDEX idx_payments_created_at ON payments(created_at);
CREATE INDEX idx_payments_customer_id ON payments(customer_id);

-- Composite indexes for common queries
CREATE INDEX idx_payments_merchant_status ON payments(merchant_id, status);
CREATE INDEX idx_payments_merchant_created ON payments(merchant_id, created_at);

-- Indexes for settlement_batches table
CREATE INDEX idx_settlement_batches_settlement_ref ON settlement_batches(settlement_ref);
CREATE INDEX idx_settlement_batches_merchant_id ON settlement_batches(merchant_id);
CREATE INDEX idx_settlement_batches_period ON settlement_batches(period_start, period_end);
CREATE INDEX idx_settlement_batches_status ON settlement_batches(status);
CREATE INDEX idx_settlement_batches_created_at ON settlement_batches(created_at);

-- Indexes for settlement_items table
CREATE INDEX idx_settlement_items_batch_id ON settlement_items(batch_id);
CREATE INDEX idx_settlement_items_payment_id ON settlement_items(payment_id);