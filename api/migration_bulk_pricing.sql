USE snoopkick;

ALTER TABLE products
    ADD COLUMN supports_wholesale BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN bulk_discount_percent DECIMAL(5,2) NOT NULL DEFAULT 10.00;

ALTER TABLE cart
    ADD COLUMN unit ENUM('pcs', 'dozen') NOT NULL DEFAULT 'pcs';

ALTER TABLE cart
    DROP INDEX unique_cart_item,
    ADD UNIQUE KEY unique_cart_item (user_id, product_id, unit);

ALTER TABLE order_items
    ADD COLUMN unit ENUM('pcs', 'dozen') NOT NULL DEFAULT 'pcs';
