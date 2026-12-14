-- SnoopKick Database Schema
-- Run this in phpMyAdmin or MySQL CLI

CREATE DATABASE IF NOT EXISTS snoopkick;
USE snoopkick;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    avatar_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Categories table
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    icon_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Products table
CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    brand VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    image_url VARCHAR(500),
    size VARCHAR(20),
    `condition` VARCHAR(50),
    description TEXT,
    is_verified BOOLEAN DEFAULT FALSE,
    year VARCHAR(20),
    has_original_box BOOLEAN DEFAULT TRUE,
    category_id INT,
    stock INT DEFAULT 1,
    supports_wholesale BOOLEAN DEFAULT TRUE,
    bulk_discount_percent DECIMAL(5,2) DEFAULT 10.00,
    is_featured BOOLEAN DEFAULT FALSE,
    is_trending BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- Cart table
CREATE TABLE IF NOT EXISTS cart (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT DEFAULT 1,
    unit ENUM('pcs', 'dozen') DEFAULT 'pcs',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY unique_cart_item (user_id, product_id, unit)
);

-- Orders table
CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(20) NOT NULL UNIQUE,
    user_id INT NOT NULL,
    status ENUM('processing', 'shipped', 'completed', 'cancelled') DEFAULT 'processing',
    payment_status VARCHAR(20) DEFAULT 'pending',
    payment_method VARCHAR(50) NULL,
    snap_token VARCHAR(255) NULL,
    transaction_id VARCHAR(100) NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    shipping DECIMAL(10,2) DEFAULT 0,
    tax DECIMAL(10,2) DEFAULT 0,
    total DECIMAL(10,2) NOT NULL,
    shipping_name VARCHAR(100),
    shipping_address TEXT,
    shipping_city VARCHAR(100),
    shipping_phone VARCHAR(20),
    shipping_postal_code VARCHAR(20),
    shipping_zip VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Order items table
CREATE TABLE IF NOT EXISTS order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    product_name VARCHAR(200),
    product_image VARCHAR(500),
    price DECIMAL(10,2) NOT NULL,
    quantity INT DEFAULT 1,
    unit ENUM('pcs', 'dozen') NOT NULL DEFAULT 'pcs',
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS payment_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL,
    notification_body TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_number (order_number)
);

-- Favorites table
CREATE TABLE IF NOT EXISTS favorites (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY unique_favorite (user_id, product_id)
);

-- Insert sample categories
INSERT INTO categories (name, icon_url) VALUES 
('All', NULL),
('Jordan', NULL),
('Nike', NULL),
('Adidas', NULL),
('New Balance', NULL),
('Luxury', NULL);

-- Insert sample products
INSERT INTO products (name, brand, price, image_url, size, `condition`, description, is_verified, year, has_original_box, category_id, is_featured, is_trending) VALUES 
("Jordan 1 Retro High OG 'Chicago'", 'Jordan Brand', 420000.00, 'https://images.unsplash.com/photo-1556906781-9a412961c28c?w=400', 'US 10.5', '9/10 Excellent', 'Meticulously maintained and professionally stored. This legendary silhouette features the iconic Varsity Red, Black, and White colorway.', TRUE, '2015 Release', TRUE, 2, TRUE, FALSE),
("Balenciaga Triple S 'White'", 'Balenciaga', 920000.00, 'https://images.unsplash.com/photo-1549298916-b41d501d3772?w=400', 'US 9', 'Brand New', 'Brand new Balenciaga Triple S in white colorway. Never worn, comes with original box and all accessories.', TRUE, '2024 Release', TRUE, 6, TRUE, FALSE),
("Nike Air Force 1 Low 'White'", 'Nike', 150000.00, 'https://images.unsplash.com/photo-1600269452121-4f2416e55c28?w=400', 'US 11', '8/10 Good', 'Classic Nike Air Force 1 Low in triple white. Light wear, well maintained.', TRUE, '2023 Release', TRUE, 3, TRUE, TRUE),
("Yeezy Boost 350 V2 'Zebra'", 'Adidas', 380000.00, 'https://images.unsplash.com/photo-1587563871167-1ee9c731aefb?w=400', 'US 10', '9/10 Excellent', 'Adidas Yeezy Boost 350 V2 in the iconic Zebra colorway. Excellent condition with minimal wear.', TRUE, '2022 Release', TRUE, 4, FALSE, TRUE),
("New Balance 550 'White Grey'", 'New Balance', 180000.00, 'https://images.unsplash.com/photo-1539185441755-769473a23570?w=400', 'US 9.5', 'Brand New', 'Brand new New Balance 550 in white and grey colorway. The retro basketball silhouette making a huge comeback.', TRUE, '2024 Release', TRUE, 5, FALSE, TRUE),
("Nike Dunk Low 'Panda'", 'Nike', 220000.00, 'https://images.unsplash.com/photo-1597045566677-8cf032ed6634?w=400', 'US 10', '9/10 Excellent', 'Nike Dunk Low in the popular Panda colorway. Excellent condition with very light wear.', TRUE, '2023 Release', TRUE, 3, FALSE, TRUE);

-- Insert a test user (password: password123)
INSERT INTO users (name, email, password) VALUES 
('John Doe', 'john@example.com', '$2y$10$ffkPAfdTjC0suhlkttisVeyK/CLQiM94kXSarhbeVEMxNi6qUIJK6');
