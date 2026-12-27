# SUPPLYANALYTICS — Supply Chain Analytics Dashboard

**Internship Task ID:** JV-LG-005 (Data Alcott Systems)  
**Task Reference:** https://www.freeinternships.in/java-full-stack-internship/free-internship-java-full-stack-supply-chain-analytics-dashboard-jv-lg-005.php

## Overview
SUPPLYANALYTICS is a production-ready Supply Chain Analytics Dashboard built with **Java 17+**, **Spring Boot 3.x**, **Spring Data JPA / Hibernate**, **Spring Security 6**, **MySQL 8**, **Thymeleaf**, **Bootstrap 5**, **Chart.js**, and **Apache POI**.

## Key Features
- **Role-Based Access Control:** `ADMIN`, `MANAGER`, and `ANALYST` roles with BCrypt password hashing.
- **KPI Dashboard:** Real-time cards (On-Time Delivery, Inventory Value, Supplier Quality, Orders in Transit) and KPI target-vs-current tracking.
- **Interactive Charts:** Chart.js line, bar, and doughnut charts for delivery trends, cost breakdowns, and forecast vs. actual demand.
- **Supplier Management & Scorecards:** CRUD, status badges (`ACTIVE`, `INACTIVE`, `PENDING`), performance tiers, and risk assessments.
- **Demand Forecasting:** Predicted vs. actual demand with automatic accuracy percentage calculation.
- **Inventory & Order Fulfillment:** SKU stock levels, reorder alerts, orders, shipments, and deliveries.
- **Excel Exports (.xlsx):** One-click Apache POI downloads for KPIs, Supplier Performance, Forecasts, and Inventory.

## Setup Instructions
1. Create MySQL database and load seed data:
   ```bash
   mysql -u root -p < supplychain_db.sql
   ```
2. Update `src/main/resources/application.properties` with your MySQL username/password.
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```
4. Open `http://localhost:8080` in your browser.

## Demo Login Credentials
All demo accounts use password: `password123`
- **Admin:** `admin@supplyanalytics.com`
- **Manager:** `manager@supplyanalytics.com`
- **Analyst:** `analyst@supplyanalytics.com`
