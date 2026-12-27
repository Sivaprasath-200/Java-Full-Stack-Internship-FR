# HR Management System (Task ID: JV-EN-001)

A complete, production-ready **HR Management System** built with **Spring Boot 3**, **Hibernate/JPA**, **Spring Security 6**, **MySQL 8**, **Thymeleaf**, **Bootstrap 5**, **Chart.js**, and **iText PDF**.

- **Task Reference:** [Java Full Stack Internship - HR Management System (JV-EN-001)](https://www.freeinternships.in/java-full-stack-internship/free-online-java-full-stack-internship-hr-management-system-jv-en-001.php)

## Features
- **Role-Based Access Control (RBAC):** `ADMIN`, `HR`, `MANAGER`, and `EMPLOYEE` roles with BCrypt password hashing.
- **Employee & Department Management:** Full CRUD with search, status badges, and automatic leave balance initialization.
- **Leave Management Workflow:** Balance validation on submission, manager/HR approval & rejection, automatic balance deduction, and notifications.
- **Attendance Tracking:** Daily check-in / check-out with automatic late detection and overtime calculation.
- **Payroll & PDF Payslips:** Configurable tax rate (default 20%), net salary calculation, and downloadable iText PDF payslips.
- **Performance Reviews:** Manager/HR review submissions and rating analytics.
- **Self-Service & Operations:** Expense claims, training enrollments, document management, and in-app notifications.
- **Dashboard Analytics:** KPI cards and Chart.js department distribution bar chart.

## Tech Stack
- Java 17+, Spring Boot 3.2.5 (Web, Data JPA, Security, Thymeleaf, Validation, Mail)
- MySQL 8 (`hr_db`, `hibernate.ddl-auto=update`)
- iText PDF 8.0.4
- Bootstrap 5.3 & Chart.js 4.4
- JUnit 5 & Mockito

## Setup & Running
1. Ensure MySQL 8 is running on `localhost:3306` (update credentials in `src/main/resources/application.properties` if needed, or run `hr_db.sql`).
2. Build and run:
   ```bash
   mvn spring-boot:run
   ```
3. Open `http://localhost:8080/login` in your browser.

## Demo Accounts
| Role | Email | Password |
| :--- | :--- | :--- |
| ADMIN | `admin@hr.com` | `admin123` |
| HR | `hr@hr.com` | `hr123` |
| MANAGER | `manager@hr.com` | `manager123` |
| EMPLOYEE | `employee@hr.com` | `emp123` |

## Running Tests
```bash
mvn test
```
