-- Add reference_number column to payments table
ALTER TABLE payments ADD COLUMN reference_number VARCHAR(255) NOT NULL DEFAULT '';

-- Add unique constraint on reference_number in payments table
ALTER TABLE payments ADD CONSTRAINT uk_payments_reference_number UNIQUE (reference_number);

-- Create index for better performance
CREATE INDEX idx_payments_reference_number ON payments(reference_number);