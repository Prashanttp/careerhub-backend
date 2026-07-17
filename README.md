# CareerHub Backend

CareerHub is an AI-powered career portal designed to help students create resumes, auto-generate/tailor them to job descriptions using an LLM, export to PDF, and find matching jobs.

This repository hosts the backend services of CareerHub built using **Java 21** + **Spring Boot 4.1 (Maven)**.

## 🚀 Features (Phase 1)
- **Stateless JWT-based Authentication**: Secure user registration and login endpoints utilizing JSON Web Tokens (JJWT) and BCrypt password hashing.
- **Role-based Access Control**: Configured with a default `ROLE_USER` role.
- **Flyway Migrations**: Incremental database schema versioning for table layouts.
- **Layered Architecture**: Clean separation of Controller, Service, and Repository layers.
- **Global Exception Handling**: Unified controller advice formatting errors into consistent JSON responses.
- **Robust Testing**: JUnit 5 + Mockito unit tests verifying service logic.

## 🛠️ Tech Stack
- **Language**: Java 21 (LTS)
- **Framework**: Spring Boot 4.1.0
- **Database**: PostgreSQL (Production/Dev), H2 in-memory (Testing)
- **Security**: Spring Security & io.jsonwebtoken (JJWT)
- **Migrations**: Flyway

## ⚙️ Prerequisites & Running
1. Configure database connection parameters in `src/main/resources/application.yml` or export them as environment variables:
   - `SPRING_DATASOURCE_URL`
   - `SPRING_DATASOURCE_USERNAME`
   - `SPRING_DATASOURCE_PASSWORD`
   - `JWT_SECRET` (minimum 256-bit hex encoded)
2. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
3. Run the unit and integration test suite:
   ```bash
   ./mvnw clean test
   ```
