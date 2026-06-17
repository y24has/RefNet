# RefNet

Job referral platform backend built with Spring Boot 3.x, Java 17, PostgreSQL, JWT authentication, and Springdoc OpenAPI.

## Tech Stack

- Java 17
- Spring Boot 3.2.5
- PostgreSQL
- Spring Data JPA
- Spring Security + JWT
- Springdoc OpenAPI (Swagger UI)
- JavaMailSender for OTP verification

## Prerequisites

- JDK 17+
- Maven 3.8+
- PostgreSQL running locally

## Database Setup

```sql
CREATE DATABASE refnet;
```

Update credentials in `src/main/resources/application.properties` if needed.

## Run

```bash
cd RefNet
mvn spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui.html

## API Overview

### Auth (public)
- `POST /api/auth/register` — Register as SEEKER or EMPLOYEE
- `POST /api/auth/login` — Login, receive JWT

### Auth (authenticated)
- `POST /api/auth/send-college-email-otp` — Send OTP to college email (seeker)
- `POST /api/auth/verify-college-email` — Verify college email OTP
- `POST /api/auth/send-work-email-otp` — Send OTP to work email (employee)
- `POST /api/auth/verify-work-email` — Verify work email OTP

### Seeker (`ROLE_SEEKER`)
- `POST /api/seeker/profile`
- `GET /api/seeker/profile`
- `POST /api/seeker/upload-resume`
- `GET /api/seeker/jobs`
- `POST /api/seeker/request/{jobPostId}`
- `GET /api/seeker/requests`

### Employee (`ROLE_EMPLOYEE`)
- `POST /api/employee/profile`
- `GET /api/employee/profile`
- `POST /api/employee/jobs`
- `GET /api/employee/jobs`
- `DELETE /api/employee/jobs/{id}`
- `GET /api/employee/requests`
- `PATCH /api/employee/requests/{id}?status=ACCEPTED|REJECTED`

### Files (authenticated, owner only)
- `GET /api/files/{filename}`

## Authentication

Include the JWT token in requests:

```
Authorization: Bearer <token>
```
