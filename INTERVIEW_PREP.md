# FlexFit — Technical Interview Preparation Guide

## A. 2-Minute Project Explanation
"FlexFit is a full-stack SaaS fitness management platform I built using Java 17, Spring Boot 3, Spring Security with JWT, MySQL 8, and React with Tailwind CSS and Recharts. It solves the problem of fragmented gym operations by unifying three distinct roles—Admins, Trainers, and Members—into one secure, role-based platform. Admins manage members, trainers, memberships, and revenue analytics. Trainers create workout plans, add exercises, assign programs, and design nutrition plans with strict ownership enforcement. Members track their workouts, log daily calories and macros, monitor weight progression, calculate BMI and Mifflin-St Jeor calorie targets, and check in for attendance."

---

## B. Architecture Explanation
`React (Vite) -> Axios (JWT Interceptor) -> Spring Boot Controller (@Valid, @PreAuthorize) -> Service Layer (@Transactional) -> Spring Data JPA Repository -> MySQL 8`

- **Controllers**: Thin HTTP layer handling routing, status codes, and `ApiResponse<T>` formatting.
- **Services**: Business logic, fitness calculations, ownership checks, and transaction boundaries.
- **Repositories**: Spring Data JPA interfaces for clean persistence.
- **DTOs & Mappers**: Decouple API contracts from JPA entities, preventing circular JSON serialization and password exposure.

---

## C. Authentication Flow
1. User submits email/password to `POST /api/auth/login`.
2. `AuthenticationManager` delegates to `CustomUserDetailsService` and verifies the BCrypt hash.
3. `JwtService` generates a signed HS256 JWT containing `sub` (email), `role`, and `userId`.
4. React stores the token and attaches `Authorization: Bearer <token>` via Axios request interceptor.
5. On every request, `JwtAuthenticationFilter` validates the token and populates `SecurityContextHolder`.
6. `@PreAuthorize` enforces role-based access; `401` and `403` are returned as structured JSON.

---

## D. Database Relationships
- `User` has `1:1` relationships with `MemberProfile` and `TrainerProfile`.
- `WorkoutPlan` has `N:1` with `User` (trainer) and `1:N` with `Exercise`.
- `MemberWorkout` links `User` (member) and `WorkoutPlan` (`N:1` each) with status and completion percentage.
- `NutritionPlan`, `NutritionLog`, `Attendance`, `Membership`, `ProgressRecord`, and `TrainerFeedback` all reference `User` via foreign keys.

---

## E. 10 Important Technical Decisions
1. **Stateless JWT over HTTP Sessions**: Enables horizontal scaling and clean SPA integration.
2. **DTOs + Mappers**: Prevents exposing entity internals (like BCrypt passwords) and avoids Hibernate lazy-loading/circular JSON issues.
3. **Centralized `@RestControllerAdvice`**: Guarantees uniform `ApiResponse` error payloads across validation, auth, and domain exceptions.
4. **Method-Level Security (`@PreAuthorize`) + Service Ownership Checks**: Defense-in-depth so trainers cannot modify other trainers' plans.
5. **BCrypt Password Hashing**: Industry-standard adaptive hashing with salt.
6. **Mifflin-St Jeor + BMI Service**: Real server-side fitness calculations with medical disclaimer.
7. **Unique Constraint on `(member_id, attendance_date)`**: Enforces duplicate check-in prevention at both service and database levels.
8. **Environment Variables for Secrets**: No hardcoded production credentials in `application.properties`.
9. **Axios Interceptors**: Centralized token attachment and automatic `401` session-expiry redirect.
10. **Dev-Only Idempotent `DataSeeder`**: `@Profile("!test")` ensures realistic demo data without polluting automated tests.

---

## F. 20 Likely Interviewer Questions & Answers
1. **Why Spring Boot 3 & Java 17?** LTS stability, modern records/switch expressions, Jakarta EE 10, and native Spring Security 6.
2. **How does Spring Security validate JWTs?** `JwtAuthenticationFilter` extends `OncePerRequestFilter`, parses the `Bearer` token, validates signature/expiration, and sets `SecurityContextHolder`.
3. **Why BCrypt?** It includes a built-in salt and configurable work factor, protecting against rainbow tables and brute-force attacks.
4. **How do you prevent circular JSON serialization in JPA?** By never returning entities from controllers—only DTOs.
5. **What is `@Transactional` doing?** Ensures atomicity (e.g., creating a `User` and their `MemberProfile` together) and `readOnly = true` optimizes read queries.
6. **How do you handle validation?** Bean Validation (`@Valid`, `@NotBlank`, `@Email`, `@Min`, `@Max`) on DTOs, caught by `GlobalExceptionHandler`.
7. **How is ownership enforced?** `WorkoutServiceImpl` checks `plan.getTrainer().getId().equals(actor.getId())` and throws `UnauthorizedAccessException` (HTTP 403).
8. **How do you prevent duplicate attendance?** Service check via `findByMemberIdAndAttendanceDate` plus a DB unique constraint.
9. **Why `BigDecimal` for membership amounts?** Exact decimal precision for financial values, avoiding floating-point rounding errors.
10. **How does React handle protected routes?** `ProtectedRoute` checks `AuthContext` user and `allowedRoles`, redirecting unauthorized users.
11. **How does Axios handle expired tokens?** The response interceptor catches `401`, clears storage, and redirects to `/login`.
12. **What is the N+1 query problem?** Fetching a parent list and lazily loading children per item; mitigated by DTOs, pagination (`Pageable`), and targeted queries.
13. **Why pagination on Admin endpoints?** Prevents loading unbounded tables into memory as the platform grows.
14. **How is BMI calculated?** `weightKg / (heightMeters * heightMeters)` with standard WHO classifications.
15. **How is daily calorie target estimated?** Mifflin-St Jeor BMR multiplied by `ActivityLevel` factor and adjusted for `FitnessGoal`.
16. **How do you test services without a database?** JUnit 5 + Mockito (`@ExtendWith(MockitoExtension.class)`) mocking repositories.
17. **Why separate `NutritionPlan` and `NutritionLog`?** `NutritionPlan` stores trainer-prescribed targets; `NutritionLog` stores daily meal entries for comparison.
18. **How does CORS work between Vite and Spring Boot?** `CorsConfig` allows `http://localhost:5173` and `Authorization` headers.
19. **What happens if `DataSeeder` runs twice?** It checks `userRepository.count() > 0` and skips if already seeded.
20. **How would you deploy this?** Dockerize backend + frontend (Nginx) + managed MySQL, passing `DB_PASSWORD` and `JWT_SECRET` via environment variables.

---

## G. 5-Minute Live Demonstration Sequence
1. **Login (`0:00 - 0:30`)**: Open `http://localhost:5173/login`, click **Admin** quick-fill, sign in.
2. **Admin Workflow (`0:30 - 2:00`)**: Show KPI cards & Recharts charts, register a new trainer, toggle a member's active status, create/renew a membership.
3. **Trainer Workflow (`2:00 - 3:30`)**: Logout, sign in as **Trainer**, create a workout plan, add an exercise, assign it to a member, create a nutrition plan.
4. **Member Workflow (`3:30 - 5:00`)**: Logout, sign in as **Member**, show dashboard (BMI, calorie bar, weight chart), mark a workout completed, log a meal, record weight, and check in for attendance.
