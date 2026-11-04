CREATE DATABASE IF NOT EXISTS TechStoreDB;
USE TechStoreDB;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    image_path VARCHAR(255)
);

CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    total_amount DECIMAL(10, 2) NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT,
    product_id INT,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

INSERT INTO products (name, price, image_path) VALUES
('Laptop', 1499.99, 'laptop.png'),
('Mechanical Keyboard RGB', 89.50, 'keyboard.png'),
('Wireless Ergonomic Mouse', 45.00, 'mouse.png'),
('4K Monitor', 320.00, 'monitor.png'),
('Noise-Canceling Headphones', 199.99, 'headphones.png'),
('1TB NVMe SSD', 110.00, 'SSD.png'),
('16GB DDR4 RAM Kit', 65.00, 'ram.png'),
('USB-C Hub Multiport', 35.00, 'hub.png'),
('Webcam 1080p 60fps', 75.00, 'webcam.png'),
('Condenser Microphone', 120.00, 'mic.png'),
('Dual Monitor Stand', 49.99, 'stand.png'),
('Extended Mouse Pad', 19.99, 'mousepad.png'),
('Smart Home Router', 150.00, 'router.png'),
('External 2TB HDD', 85.00, 'hdd.png'),
('Bluetooth Gaming Controller', 60.00, 'controller.png'),
('Smartphone Gimbal', 99.00, 'gimbal.png'),
('VR Headset Standard', 299.99, 'vr.png'),
('Portable Power Bank 20k mAh', 40.00, 'Powerbank.png'),
('Liquid CPU Cooler', 130.00, 'cooler.png'),
('Graphic Drawing Tablet', 210.00, 'tablet.png');

Select * from orders;
Select * from order_items;

