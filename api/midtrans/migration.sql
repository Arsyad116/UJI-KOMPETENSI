-- SQL Migration for Midtrans Payment Integration
-- Run this in phpMyAdmin or MySQL CLI

-- Add payment-related columns to orders table
ALTER TABLE orders 
ADD COLUMN IF NOT EXISTS payment_status VARCHAR(20) DEFAULT 'pending' AFTER status,
ADD COLUMN IF NOT EXISTS payment_method VARCHAR(50) NULL AFTER payment_status,
ADD COLUMN IF NOT EXISTS snap_token VARCHAR(255) NULL AFTER payment_method,
ADD COLUMN IF NOT EXISTS transaction_id VARCHAR(100) NULL AFTER snap_token;

-- Create payment logs table for debugging
CREATE TABLE IF NOT EXISTS payment_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL,
    notification_body TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_number (order_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Update existing orders to have payment_status
UPDATE orders SET payment_status = 'paid' WHERE status IN ('processing', 'shipped', 'delivered', 'completed');
UPDATE orders SET payment_status = 'pending' WHERE status = 'pending';
UPDATE orders SET payment_status = 'cancelled' WHERE status = 'cancelled';
