# LEARNHUB — Learning Management System

**Internship Task ID:** JV-ED-001 (Data Alcott Systems)  
**Task Reference:** [Java Full Stack Internship - LMS (JV-ED-001)](https://www.freeinternships.in/java-full-stack-internship/free-online-java-full-stack-internship-learning-management-system-jv-ed-001.php)

## Overview
LEARNHUB is a full-stack Learning Management System built with **Java 17**, **Spring Boot 3**, **Spring Data JPA / Hibernate**, **Spring Security 6**, **MySQL 8**, **Thymeleaf**, and **Bootstrap 5**.

## Features
- **Role-Based Access Control:** `STUDENT`, `INSTRUCTOR`, and `ADMIN` roles with BCrypt password hashing.
- **Course & Category Management:** Full CRUD, course statuses (`DRAFT`, `PUBLISHED`, `ARCHIVED`), search and filter by category, level, and keyword.
- **Video Lessons:** Upload video files or link video URLs, lesson ordering, free preview flag, and completion tracking.
- **One-Click Enrollment:** Duplicate-safe enrollment for published courses.
- **Quizzes & Assessments:** Multiple-choice questions, countdown timer, auto-grading, and attempt history.
- **Progress Tracking & PDF Certificates:** Automatic progress calculation and downloadable iTextPDF certificates (`CERT-` prefix) upon 100% lesson completion and quiz pass.
- **Dashboards:** Dedicated Student, Instructor, and Admin dashboards.
- **Reviews & Discussions:** Course ratings/reviews and per-course discussion threads.

## Setup Instructions
1. Ensure **Java 17+**, **Maven**, and **MySQL 8** are installed.
2. Create the database and seed sample data:
   ```bash
   mysql -u root -p < lms_db.sql
   ```
3. Configure database credentials in `src/main/resources/application.properties` (or set `DB_USERNAME` / `DB_PASSWORD` environment variables).
4. Run the application:
   ```bash
   mvn spring-boot:run
   ```
5. Open `http://localhost:8080` in your browser.

## Default Demo Credentials
*(Password for all demo accounts: `password123`)*
- **Admin:** `admin@learnhub.com`
- **Instructor:** `john.instructor@learnhub.com`
- **Student:** `alice.student@learnhub.com`
