CREATE DATABASE IF NOT EXISTS supplychain_db;
USE supplychain_db;

-- Users (BCrypt hash for 'password123')
INSERT INTO users (email, password, name, role, created_at) VALUES
('admin@supplyanalytics.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Admin', 'ADMIN', NOW()),
('manager@supplyanalytics.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Operations Manager', 'MANAGER', NOW()),
('analyst@supplyanalytics.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Supply Chain Analyst', 'ANALYST', NOW());

-- Suppliers
INSERT INTO suppliers (id, name, contact, email, phone, address, performance_rating, status, created_at) VALUES
(1, 'TechSupply Solutions', 'Alice Morgan', 'alice@techsupply.com', '+1-555-0101', '1200 Tech Park, Austin, TX', 96.25, 'ACTIVE', NOW()),
(2, 'Global Logistics Inc.', 'David Chen', 'dchen@globallogistics.com', '+1-555-0102', '450 Harbor Blvd, Seattle, WA', 92.50, 'ACTIVE', NOW()),
(3, 'Prime Materials Co.', 'Elena Rostova', 'elena@primematerials.com', '+1-555-0103', '88 Industrial Way, Chicago, IL', 88.00, 'ACTIVE', NOW()),
(4, 'QuickShip Logistics', 'Marcus Vance', 'mvance@quickship.io', '+1-555-0104', '310 Express Ave, Newark, NJ', 84.50, 'PENDING', NOW());

-- Inventory
INSERT INTO inventory (id, product_name, sku, category, quantity, unit_price, reorder_level, last_updated) VALUES
(1, 'Wireless Hub Pro', 'WH-001', 'Electronics', 240, 89.99, 50, NOW()),
(2, 'USB-C Industrial Cable', 'USB-003', 'Accessories', 45, 14.50, 60, NOW()),
(3, 'Logistics Scanner X2', 'LS-002', 'Hardware', 110, 249.00, 30, NOW()),
(4, 'Smart Warehouse Sensor', 'SW-008', 'IoT', 25, 129.00, 40, NOW());

-- Orders
INSERT INTO orders (id, order_number, supplier_id, order_date, total_amount, status, delivery_date) VALUES
(1, 'ORD-2024-1001', 1, '2024-12-01', 18500.00, 'DELIVERED', '2024-12-06'),
(2, 'ORD-2024-1002', 2, '2024-12-10', 12400.00, 'IN_TRANSIT', '2024-12-18'),
(3, 'ORD-2024-1003', 3, '2024-12-12', 9600.00, 'PROCESSING', '2024-12-22');

-- Shipments
INSERT INTO shipments (id, order_id, tracking_number, carrier, shipment_date, status, location) VALUES
(1, 1, 'TRK-998811', 'FedEx Freight', '2024-12-02', 'DELIVERED', 'Austin, TX'),
(2, 2, 'TRK-998822', 'DHL Express', '2024-12-11', 'IN_TRANSIT', 'Denver, CO');

-- Deliveries
INSERT INTO deliveries (id, shipment_id, delivery_date, status, delivery_time, notes) VALUES
(1, 1, '2024-12-06', 'DELIVERED', '10:45 AM', 'Signed by warehouse supervisor');

-- Forecasts
INSERT INTO forecasts (id, product_id, forecast_period, predicted_demand, confidence_score, actual_demand) VALUES
(1, 1, 'Dec 2024', 220, 'HIGH', 210),
(2, 2, 'Dec 2024', 500, 'MEDIUM', 460),
(3, 3, 'Dec 2024', 95, 'HIGH', 90),
(4, 4, 'Dec 2024', 80, 'LOW', 68);

-- Supplier Performance
INSERT INTO supplier_performance (id, supplier_id, on_time_delivery, quality_score, cost_score, communication_score, overall_score) VALUES
(1, 1, 98.40, 96.50, 94.00, 96.10, 96.25),
(2, 2, 95.00, 93.00, 90.00, 92.00, 92.50),
(3, 3, 89.00, 88.50, 87.50, 87.00, 88.00),
(4, 4, 85.00, 84.00, 85.00, 84.00, 84.50);

-- KPI Metrics
INSERT INTO kpi_metrics (id, name, value, target, category, updated_at) VALUES
(1, 'On-Time Delivery', 98.40, 95.00, 'Logistics', NOW()),
(2, 'Supplier Quality', 94.70, 92.00, 'Quality', NOW()),
(3, 'Order Accuracy', 96.20, 95.00, 'Fulfillment', NOW()),
(4, 'Inventory Turnover', 6.80, 6.50, 'Inventory', NOW()),
(5, 'Shipping Cost', 12.50, 14.00, 'Cost', NOW()),
(6, 'Forecast Accuracy', 87.30, 90.00, 'Planning', NOW());

-- Cost Analytics
INSERT INTO cost_analytics (id, category, amount, period, description) VALUES
(1, 'Freight & Shipping', 42500.00, 'Dec 2024', 'Domestic and international carrier fees'),
(2, 'Warehousing', 28000.00, 'Dec 2024', 'Storage, handling, and facility operations'),
(3, 'Procurement', 64000.00, 'Dec 2024', 'Direct material and component purchasing'),
(4, 'Customs & Duties', 11200.00, 'Dec 2024', 'Import tariffs and brokerage');

-- Risk Assessments
INSERT INTO risk_assessment (id, supplier_id, risk_category, risk_level, mitigation_plan, created_at) VALUES
(1, 3, 'Lead Time', 'MEDIUM', 'Maintain 15% safety stock buffer for Chicago hub', NOW()),
(2, 4, 'Capacity', 'HIGH', 'Onboard secondary regional carrier as backup', NOW());
