CREATE DATABASE IF NOT EXISTS lms_db;
USE lms_db;

-- Password for all demo accounts is: password123 (BCrypt hash)
INSERT INTO users (id, email, password, name, role, bio, created_at) VALUES
(1, 'admin@learnhub.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Admin', 'ADMIN', 'Platform Administrator', NOW()),
(2, 'john.instructor@learnhub.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John Doe', 'INSTRUCTOR', 'Senior Java & Spring Architect', NOW()),
(3, 'jane.instructor@learnhub.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Jane Smith', 'INSTRUCTOR', 'Full Stack & Cloud Engineer', NOW()),
(4, 'alice.student@learnhub.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Alice Johnson', 'STUDENT', 'Computer Science Student', NOW()),
(5, 'bob.student@learnhub.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Bob Williams', 'STUDENT', 'Aspiring Backend Developer', NOW()),
(6, 'charlie.student@learnhub.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Charlie Brown', 'STUDENT', 'Software Engineering Intern', NOW());

INSERT INTO categories (id, name, description, icon) VALUES
(1, 'Java & Spring Boot', 'Enterprise Java backend development', 'bi-cup-hot'),
(2, 'Web Development', 'Frontend and Full Stack web technologies', 'bi-globe'),
(3, 'Database & SQL', 'Relational databases and query optimization', 'bi-database'),
(4, 'Cloud & DevOps', 'Docker, Kubernetes, and cloud deployments', 'bi-cloud'),
(5, 'Data Structures', 'Algorithms and coding interview prep', 'bi-diagram-3');

INSERT INTO courses (id, title, description, instructor_id, category_id, level, price, status, created_at) VALUES
(1, 'Java Spring Boot Masterclass', 'Build production-ready REST APIs and MVC apps with Spring Boot 3, Spring Security 6, and JPA.', 2, 1, 'INTERMEDIATE', 0.00, 'PUBLISHED', NOW()),
(2, 'MySQL 8 Database Design', 'Master relational modeling, indexing, transactions, and query tuning in MySQL 8.', 2, 3, 'BEGINNER', 29.99, 'PUBLISHED', NOW()),
(3, 'Bootstrap 5 & Thymeleaf UI', 'Create responsive server-rendered web interfaces with Thymeleaf and Bootstrap 5.', 3, 2, 'BEGINNER', 0.00, 'PUBLISHED', NOW()),
(4, 'Microservices with Spring Cloud', 'Design resilient distributed systems using Spring Cloud, Eureka, and API Gateway.', 2, 4, 'ADVANCED', 49.99, 'PUBLISHED', NOW()),
(5, 'Algorithms in Java', 'Core data structures and algorithmic problem solving in Java 17.', 3, 5, 'INTERMEDIATE', 19.99, 'DRAFT', NOW());

INSERT INTO lessons (id, course_id, title, description, video_url, duration, lesson_order, is_free) VALUES
(1, 1, 'Introduction to Spring Boot 3', 'Overview of Spring Boot auto-configuration and starter dependencies.', 'https://www.youtube.com/embed/9SGDpanrc8U', '12:00', 1, 1),
(2, 1, 'Spring Data JPA & Hibernate', 'Mapping entities, repositories, and relationships.', 'https://www.youtube.com/embed/8SGI_XS5OPw', '18:30', 2, 0),
(3, 2, 'Relational Database Fundamentals', 'Tables, primary keys, foreign keys, and normalization.', 'https://www.youtube.com/embed/HXV3zeQKqGY', '15:00', 1, 1);

INSERT INTO quizzes (id, course_id, title, description, passing_score, time_limit) VALUES
(1, 1, 'Spring Boot Fundamentals Quiz', 'Test your knowledge of Spring Boot 3 and JPA.', 60, 10);

INSERT INTO quiz_questions (id, quiz_id, question_text, options, correct_answer, points) VALUES
(1, 1, 'Which annotation marks a Spring Boot main application class?', '@SpringBootApplication|@Entity|@RestController|@Repository', '@SpringBootApplication', 1),
(2, 1, 'Which interface provides CRUD methods in Spring Data JPA?', 'JpaRepository|JdbcTemplate|EntityManager|SessionFactory', 'JpaRepository', 1);

INSERT INTO enrollments (id, user_id, course_id, enrolled_at, progress) VALUES
(1, 4, 1, NOW(), 50.0),
(2, 5, 1, NOW(), 0.0);

INSERT INTO reviews (id, user_id, course_id, rating, comment, created_at) VALUES
(1, 4, 1, 5, 'Excellent course with clear explanations!', NOW());

INSERT INTO discussions (id, course_id, user_id, title, content, created_at) VALUES
(1, 1, 4, 'Question about JPA FetchType', 'When should we prefer FetchType.LAZY over EAGER?', NOW());
