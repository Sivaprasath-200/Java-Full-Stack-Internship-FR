-- FLEETPRO MySQL 8 Seed Script (fleet_db.sql)
CREATE DATABASE IF NOT EXISTS fleet_db;
USE fleet_db;

-- Users (Password for all demo accounts: password123)
INSERT INTO users (email, password, name, role, phone, created_at) VALUES
('admin@fleetpro.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Admin', 'ADMIN', '+91-9800000001', NOW()),
('manager@fleetpro.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Suresh Menon', 'FLEET_MANAGER', '+91-9800000002', NOW()),
('rajesh@fleetpro.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Rajesh Sharma', 'DRIVER', '+91-9876543210', NOW()),
('anita@fleetpro.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Anita Kumar', 'DRIVER', '+91-9876543211', NOW()),
('prakash@fleetpro.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Prakash Verma', 'DRIVER', '+91-9876543212', NOW());

-- Vehicles
INSERT INTO vehicles (registration_number, model, make, year, fuel_type, mileage, status, capacity, purchase_date) VALUES
('KA-01-AB-1234', 'Land Cruiser', 'Toyota', 2022, 'DIESEL', 42500.0, 'ACTIVE', 7, '2022-03-15'),
('KA-02-CD-5678', 'FH16', 'Volvo', 2021, 'DIESEL', 118200.0, 'ACTIVE', 2, '2021-06-10'),
('KA-03-EF-9012', 'Actros', 'Mercedes-Benz', 2023, 'DIESEL', 29400.0, 'MAINTENANCE', 2, '2023-01-20'),
('KA-04-GH-3456', 'R-Series', 'Scania', 2020, 'DIESEL', 164000.0, 'ACTIVE', 2, '2020-11-05'),
('KA-05-IJ-7890', 'TGX', 'MAN', 2022, 'DIESEL', 75300.0, 'INACTIVE', 2, '2022-08-12');

-- Drivers
INSERT INTO drivers (user_id, license_number, experience_years, vehicle_type, status, phone) VALUES
(3, 'KA01-2016-0045123', 8, 'Heavy Truck / SUV', 'ON_DUTY', '+91-9876543210'),
(4, 'KA02-2018-0098765', 6, 'Heavy Truck', 'AVAILABLE', '+91-9876543211'),
(5, 'KA03-2015-0011223', 10, 'Commercial Freight', 'ON_DUTY', '+91-9876543212');

-- Driver Assignments
INSERT INTO driver_assignments (driver_id, vehicle_id, assigned_date, status, notes) VALUES
(1, 1, '2026-12-01', 'ACTIVE', 'Bengaluru - Mysuru executive shuttle'),
(3, 2, '2026-12-10', 'ACTIVE', 'Long-haul freight corridor');

-- Maintenance Records
INSERT INTO maintenance_records (vehicle_id, maintenance_type, description, scheduled_date, completed_date, cost, status) VALUES
(3, 'Engine Service', 'Full 30,000 km engine diagnostics and oil change', '2026-12-20', NULL, 650.00, 'IN_PROGRESS'),
(1, 'Oil Change', 'Routine synthetic oil and filter replacement', '2026-11-15', '2026-11-15', 180.00, 'COMPLETED'),
(2, 'Brake Inspection', 'Air brake pad and rotor check', '2027-01-05', NULL, 420.00, 'SCHEDULED');

-- Fuel Records
INSERT INTO fuel_records (vehicle_id, driver_id, fuel_date, fuel_amount, cost, fuel_type, odometer_reading) VALUES
(1, 1, '2026-12-05', 65.0, 81.25, 'DIESEL', 42000.0),
(1, 1, '2026-12-15', 50.0, 62.50, 'DIESEL', 42500.0),
(2, 3, '2026-12-12', 180.0, 225.00, 'DIESEL', 117500.0),
(2, 3, '2026-12-20', 175.0, 218.75, 'DIESEL', 118200.0);

-- Routes
INSERT INTO routes (name, start_location, end_location, distance, estimated_time) VALUES
('BLR-MYS Express', 'Bengaluru', 'Mysuru', 145.0, 150),
('BLR-CHN Highway', 'Bengaluru', 'Chennai', 346.0, 360),
('BLR-HYD Corridor', 'Bengaluru', 'Hyderabad', 570.0, 540);

-- Trips
INSERT INTO trips (vehicle_id, driver_id, route_id, trip_date, start_time, end_time, distance_traveled, status) VALUES
(1, 1, 1, '2026-12-15', '08:00:00', '10:30:00', 145.0, 'COMPLETED'),
(2, 3, 2, '2026-12-22', '06:00:00', NULL, 346.0, 'IN_PROGRESS');

-- Insurance Records
INSERT INTO insurance_records (vehicle_id, policy_number, provider, start_date, end_date, coverage_amount) VALUES
(1, 'POL-KA01-99881', 'ICICI Lombard', '2026-01-01', '2026-12-31', 50000.00),
(2, 'POL-KA02-77662', 'HDFC ERGO', '2026-03-01', '2027-02-28', 120000.00);

-- Maintenance Reminders
INSERT INTO maintenance_reminders (vehicle_id, reminder_date, reminder_type, is_sent) VALUES
(2, '2027-01-03', 'Brake Inspection Due', FALSE),
(4, '2027-01-10', 'Annual Emission & Safety Check', FALSE);
