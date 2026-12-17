# FlexFit — Intelligent Fitness Management Platform

FlexFit is a full-stack SaaS fitness management platform built with **Java 17**, **Spring Boot 3**, **Spring Security + JWT**, **MySQL 8**, **React.js (Vite)**, **Tailwind CSS**, and **Recharts**.

---

## Features

- **Role-Based Access Control (RBAC)**:
  - **Admin**: Platform-wide dashboard, member & trainer management, user activation/deactivation, membership creation/renewal/expiration, revenue & attendance reporting.
  - **Trainer**: Profile management, workout plan & exercise creation, workout assignment, personalized nutrition plans, assigned member progress & attendance views, feedback.
  - **Member**: Personalized dashboard, BMI & Mifflin-St Jeor daily calorie estimation, workout completion tracking, daily meal/macro logging, weight progress charts, attendance check-in, membership history, trainer feedback.
- **Security**: Stateless JWT authentication, BCrypt password hashing, `@PreAuthorize` method-level security, ownership verification, and centralized exception handling.
- **API Documentation**: Interactive Swagger / OpenAPI UI.

---

## Technology Stack

- **Backend**: Java 17, Spring Boot 3.3.5, Spring Web, Spring Security, Spring Data JPA, Hibernate, MySQL 8, JJWT 0.12.6, Bean Validation, Lombok, SpringDoc OpenAPI.
- **Frontend**: React.js 18+, Vite, Tailwind CSS, React Router DOM, Axios, Recharts, Lucide React.

---

## Architecture

```text
React (Vite + Tailwind)
   │  Axios (Bearer JWT)
   ▼
Spring Boot REST Controllers (/api/**)
   │  @Valid + @PreAuthorize
   ▼
Service Layer (@Transactional + Business Logic)
   │
   ▼
Spring Data JPA Repositories
   │
   ▼
MySQL 8 (flexfit_db)
```

---

## Database Design

Database: `flexfit_db` (12 tables)

- `users` (1:1 `member_profiles`, 1:1 `trainer_profiles`)
- `workout_plans` (N:1 `users` trainer, 1:N `exercises`)
- `member_workouts` (N:1 `users` member, N:1 `workout_plans`)
- `nutrition_plans` (N:1 `users` member, N:1 `users` trainer)
- `nutrition_logs` (N:1 `users` member)
- `attendances` (N:1 `users` member, unique `(member_id, attendance_date)`)
- `memberships` (N:1 `users` member)
- `progress_records` (N:1 `users` member)
- `trainer_feedbacks` (N:1 `users` trainer, N:1 `users` member)

---

## Backend Setup

1. Ensure **MySQL 8** is running on `localhost:3306`.
2. Set environment variables (see `backend/.env.example`):
   ```powershell
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your_mysql_password"
   $env:JWT_SECRET="ZmxleGZpdC1pbnRlbGxpZ2VudC1maXRuZXNzLXBsYXRmb3JtLWRldi1zZWNyZXQta2V5LTIwMjY="
   ```
3. Run the backend:
   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```
- **Backend URL**: `http://localhost:8080`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`

---

## Frontend Setup

1. Install dependencies and start the Vite dev server:
   ```powershell
   cd frontend
   npm install
   npm run dev
   ```
- **Frontend URL**: `http://localhost:5173`

---

## Demo Login Credentials

Seeded automatically on first startup by `DataSeeder` (`@Profile("!test")`):

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@flexfit.com` | `FlexFit@2026` |
| **Trainer** | `trainer@flexfit.com` | `FlexFit@2026` |
| **Member** | `member@flexfit.com` | `FlexFit@2026` |

---

## Testing

Run backend JUnit 5 + Mockito tests:
```powershell
cd backend
.\mvnw.cmd test
```

Build frontend production bundle:
```powershell
cd frontend
npm run build
```

---

## Troubleshooting

- **`Access denied for user 'root'@'localhost'`**: Ensure `$env:DB_PASSWORD` is set in your terminal before running `.\mvnw.cmd spring-boot:run`.
- **CORS errors**: Verify `CORS_ALLOWED_ORIGINS` in `application.properties` includes `http://localhost:5173`.
