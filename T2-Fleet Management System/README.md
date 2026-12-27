# FLEETPRO — Fleet Management System

**Internship Task ID:** `JV-LG-003` (Data Alcott Systems)  
**Task Reference:** [Java Full Stack Internship - Fleet Management System (JV-LG-003)](https://www.freeinternships.in/java-full-stack-internship/remote-java-full-stack-internship-fleet-management-system-jv-lg-003.php)

## Overview
FLEETPRO is a production-ready Spring Boot 3 MVC web application for managing commercial vehicle fleets, drivers, assignments, preventive maintenance, fuel efficiency, route optimization, trips, and compliance reports.

## Key Features
- **Authentication & RBAC:** Spring Security 6 with BCrypt password hashing and role-based access (`ADMIN`, `FLEET_MANAGER`, `DRIVER`).
- **Vehicle Management:** Full CRUD, search, and status filtering (`ACTIVE`, `INACTIVE`, `MAINTENANCE`, `OUT_OF_SERVICE`).
- **Driver Management & Assignments:** Driver profiles linked to user accounts, license tracking, and vehicle assignment history.
- **Maintenance & Reminders:** Scheduled maintenance tracking, insurance records, and upcoming reminders.
- **Fuel Tracking:** Fill-up logs, odometer updates, and automatic fuel efficiency (`km/L`) calculation.
- **Route Optimization & Trips:** Shortest-distance / fastest-time route comparison with estimated fuel cost, plus trip logging.
- **Dashboard & Reports:** Interactive Chart.js cost breakdown and CSV/PDF report exports.

## Tech Stack
- Java 17+, Spring Boot 3.2.5, Spring Data JPA / Hibernate, Spring Security 6
- MySQL 8 (`fleet_db`), Thymeleaf, Bootstrap 5, Chart.js, iTextPDF, Maven

## Setup Instructions
1. Ensure **MySQL 8** is running on `localhost:3306`.
2. Load the seed script:
   ```bash
   mysql -u root -p < fleet_db.sql
   ```
3. Configure `DB_USERNAME` and `DB_PASSWORD` environment variables (or update `src/main/resources/application.properties`).
4. Build and run:
   ```bash
   mvn spring-boot:run
   ```
5. Open `http://localhost:8080` in your browser.

## Demo Login Credentials
| Role | Email | Password |
| :--- | :--- | :--- |
| **ADMIN** | `admin@fleetpro.com` | `password123` |
| **FLEET_MANAGER** | `manager@fleetpro.com` | `password123` |
| **DRIVER** | `rajesh@fleetpro.com` | `password123` |
