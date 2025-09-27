-- Create users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create roles table
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL
);

-- Create user_roles junction table
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Create merchants table
CREATE TABLE merchants (
    id BIGSERIAL PRIMARY KEY,
    merchant_id VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    settlement_account VARCHAR(255),
    settlement_bank VARCHAR(255),
    callback_url VARCHAR(500),
    webhook_secret VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create charge_settings table
CREATE TABLE charge_settings (
    id BIGSERIAL PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    percentage_fee DECIMAL(5,4),
    fixed_fee DECIMAL(10,2),
    use_fixed_msc BOOLEAN,
    msc_cap DECIMAL(10,2),
    vat_rate DECIMAL(5,4),
    platform_provider_rate DECIMAL(5,4),
    platform_provider_cap DECIMAL(10,2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (merchant_id) REFERENCES merchants(id) ON DELETE CASCADE
);

-- Create payments table
CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    payment_ref VARCHAR(255) UNIQUE NOT NULL,
    merchant_id BIGINT NOT NULL,
    order_id VARCHAR(255) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    channel VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    msc DECIMAL(10,2),
    vat_amount DECIMAL(10,2),
    processor_fee DECIMAL(10,2),
    processor_vat DECIMAL(10,2),
    payable_vat DECIMAL(10,2),
    amount_payable DECIMAL(15,2),
    customer_id VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (merchant_id) REFERENCES merchants(id) ON DELETE CASCADE
);

-- Create settlement_batches table
CREATE TABLE settlement_batches (
    id BIGSERIAL PRIMARY KEY,
    settlement_ref VARCHAR(255) UNIQUE NOT NULL,
    merchant_id BIGINT NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    count INTEGER NOT NULL,
    transaction_amount DECIMAL(15,2),
    msc DECIMAL(10,2),
    vat_amount DECIMAL(10,2),
    processor_fee DECIMAL(10,2),
    processor_vat DECIMAL(10,2),
    income DECIMAL(10,2),
    payable_vat DECIMAL(10,2),
    amount_payable DECIMAL(15,2),
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (merchant_id) REFERENCES merchants(id) ON DELETE CASCADE
);

-- Create settlement_items table
CREATE TABLE settlement_items (
    id BIGSERIAL PRIMARY KEY,
    batch_id BIGINT NOT NULL,
    payment_id BIGINT NOT NULL,
    amount DECIMAL(15,2),
    msc DECIMAL(10,2),
    vat_amount DECIMAL(10,2),
    processor_fee DECIMAL(10,2),
    processor_vat DECIMAL(10,2),
    amount_payable DECIMAL(15,2),
    FOREIGN KEY (batch_id) REFERENCES settlement_batches(id) ON DELETE CASCADE,
    FOREIGN KEY (payment_id) REFERENCES payments(id) ON DELETE CASCADE
);