-- FULFILLMENT Platform (JV-LG-004, Data Alcott Systems)
-- MySQL 8 Seed Script

CREATE DATABASE IF NOT EXISTS fulfillment_db;
USE fulfillment_db;

-- Users (Password for all demo accounts: password123)
INSERT INTO users (email, password, name, role, phone, created_at) VALUES
('admin@fulfillment.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Admin', 'ADMIN', '555-0100', NOW()),
('warehouse@fulfillment.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Alex Warehouse', 'WAREHOUSE', '555-0101', NOW()),
('shipper@fulfillment.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Sam Shipper', 'SHIPPER', '555-0102', NOW());

-- Carriers
INSERT INTO carriers (name, api_key, tracking_url, is_active) VALUES
('UPS', 'ups-demo-key', 'https://www.ups.com/track?tracknum=', TRUE),
('FedEx', 'fedex-demo-key', 'https://www.fedex.com/fedextrack/?trknbr=', TRUE),
('USPS', 'usps-demo-key', 'https://tools.usps.com/go/TrackConfirmAction?tLabels=', TRUE),
('DHL', 'dhl-demo-key', 'https://www.dhl.com/en/express/tracking.html?AWB=', TRUE);

-- Warehouse Zones
INSERT INTO warehouse_zones (name, description, manager, capacity) VALUES
('Zone A', 'Electronics & High-Value Items', 'Alex Warehouse', 5000),
('Zone B', 'Accessories & General Merchandise', 'Alex Warehouse', 8000);

-- Warehouse Locations
INSERT INTO warehouse_locations (zone, aisle, shelf, bin, product_sku, quantity, max_capacity, last_updated) VALUES
('Zone A', '3', 'B', '12', 'WH-001', 45, 100, NOW()),
('Zone A', '3', 'B', '14', 'USB-003', 120, 200, NOW()),
('Zone B', '1', 'A', '04', 'LS-002', 8, 50, NOW()),
('Zone B', '2', 'C', '09', 'BS-005', 30, 80, NOW()),
('Zone B', '4', 'A', '01', 'SW-008', 6, 40, NOW());

-- Inventory
INSERT INTO inventory (product_sku, product_name, quantity, reorder_level, unit, last_updated) VALUES
('WH-001', 'Wireless Headphones', 45, 15, 'PCS', NOW()),
('USB-003', 'USB-C Fast Charger', 120, 25, 'PCS', NOW()),
('LS-002', 'Laptop Stand Aluminum', 8, 10, 'PCS', NOW()),
('BS-005', 'Bluetooth Speaker', 30, 12, 'PCS', NOW()),
('SW-008', 'Smart Watch Pro', 6, 10, 'PCS', NOW());

-- Sample Orders
INSERT INTO orders (order_number, customer_name, customer_email, customer_phone, shipping_address, order_date, total_amount, status, notes) VALUES
('ORD-2024-001', 'John Doe', 'john.doe@example.com', '555-1001', '123 Main St, Austin, TX 78701', NOW(), 149.98, 'DELIVERED', 'Leave at front porch'),
('ORD-2024-002', 'Jane Smith', 'jane.smith@example.com', '555-1002', '456 Oak Ave, Seattle, WA 98101', NOW(), 79.99, 'IN_TRANSIT', 'Signature required'),
('ORD-2024-003', 'Robert Brown', 'robert.b@example.com', '555-1003', '789 Pine Rd, Denver, CO 80201', NOW(), 199.99, 'PACKED', 'Fragile'),
('ORD-2024-004', 'Emily Davis', 'emily.d@example.com', '555-1004', '321 Elm St, Chicago, IL 60601', NOW(), 59.98, 'PICKING', ''),
('ORD-2024-005', 'Michael Wilson', 'michael.w@example.com', '555-1005', '654 Maple Dr, Miami, FL 33101', NOW(), 129.99, 'PENDING', 'Gift wrap'),
('ORD-2024-006', 'Sarah Johnson', 'sarah.j@example.com', '555-1006', '987 Cedar Ln, Boston, MA 02101', NOW(), 89.99, 'PENDING', '');

-- Order Items
INSERT INTO order_items (order_id, product_name, product_sku, quantity, unit_price, total_price, product_weight) VALUES
(1, 'Wireless Headphones', 'WH-001', 1, 99.99, 99.99, 0.50),
(1, 'USB-C Fast Charger', 'USB-003', 2, 24.99, 49.99, 0.20),
(2, 'Bluetooth Speaker', 'BS-005', 1, 79.99, 79.99, 0.80),
(3, 'Smart Watch Pro', 'SW-008', 1, 199.99, 199.99, 0.30),
(4, 'USB-C Fast Charger', 'USB-003', 2, 29.99, 59.98, 0.20),
(5, 'Laptop Stand Aluminum', 'LS-002', 1, 129.99, 129.99, 1.20),
(6, 'Wireless Headphones', 'WH-001', 1, 89.99, 89.99, 0.50);

-- Picking Lists
INSERT INTO picking_lists (order_id, assigned_to, status, created_at, started_at, completed_at, notes) VALUES
(1, 2, 'COMPLETED', NOW(), NOW(), NOW(), 'Completed on time'),
(4, 2, 'IN_PROGRESS', NOW(), NOW(), NULL, 'In progress');

-- Picking Items
INSERT INTO picking_items (picking_list_id, order_item_id, warehouse_location_id, picked_quantity, status) VALUES
(1, 1, 1, 1, 'COMPLETED'),
(1, 2, 2, 2, 'COMPLETED'),
(2, 5, 2, 1, 'IN_PROGRESS');

-- Packing
INSERT INTO packing (order_id, packed_by, packing_date, package_weight, dimensions_length, dimensions_width, dimensions_height, packing_slip, carrier) VALUES
(1, 2, NOW(), 0.95, 25.0, 20.0, 12.0, 'Packing Slip for ORD-2024-001', 'UPS'),
(2, 2, NOW(), 0.85, 22.0, 18.0, 10.0, 'Packing Slip for ORD-2024-002', 'FedEx'),
(3, 2, NOW(), 0.40, 15.0, 15.0, 8.0, 'Packing Slip for ORD-2024-003', 'UPS');

-- Shipments
INSERT INTO shipments (order_id, packing_id, carrier, tracking_number, shipping_date, estimated_delivery, actual_delivery, status, shipping_cost) VALUES
(1, 1, 'UPS', 'SH-1000000001', NOW(), DATE_ADD(CURDATE(), INTERVAL 2 DAY), NOW(), 'DELIVERED', 12.50),
(2, 2, 'FedEx', 'SH-1000000002', NOW(), DATE_ADD(CURDATE(), INTERVAL 3 DAY), NULL, 'IN_TRANSIT', 14.00);

-- Delivery Tracking
INSERT INTO delivery_tracking (shipment_id, status, location, latitude, longitude, timestamp, description) VALUES
(1, 'LABEL_CREATED', 'Austin Fulfillment Center', 30.2672000, -97.7431000, NOW(), 'Label created'),
(1, 'DELIVERED', 'Austin, TX 78701', 30.2672000, -97.7431000, NOW(), 'Delivered to front porch'),
(2, 'LABEL_CREATED', 'Austin Fulfillment Center', 30.2672000, -97.7431000, NOW(), 'Label created'),
(2, 'IN_TRANSIT', 'Denver Hub, CO', 39.7392000, -104.9903000, NOW(), 'Arrived at regional sorting facility');

-- Returns
INSERT INTO returns (order_id, return_reason, return_date, status, refund_amount, notes) VALUES
(1, 'Changed mind', NOW(), 'APPROVED', 49.99, 'Partial return for charger');
