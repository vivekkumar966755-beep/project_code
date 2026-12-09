# Apex Quiz — Role-Based Assessment Platform

**Apex Quiz** is a role-based quiz and examination platform featuring three distinct user roles (**Admin**, **Creator**, and **Participant**), timed assessments with automatic submission, instant grading, and a light glassmorphic user interface.

The repository includes:
1. **Spring Boot Application (`demo/`)**: Full-stack Java 17 + Spring Boot 3 + Spring Security 6 + Spring Data JPA / JDBC + MySQL + Thymeleaf application for local/production JVM deployment.
2. **Express Preview Server (root `/`)**: Modular TypeScript + Express + EJS mirror designed for lightweight previewing and rapid testing without requiring a local MySQL or JDK installation.

---

## Table of Contents
- [Features by Role](#features-by-role)
- [Requirements & Prerequisites](#requirements--prerequisites)
- [Project Structure](#project-structure)
- [Setup & Installation](#setup--installation)
  - [Option A: Local Spring Boot Setup (Java + MySQL)](#option-a-local-spring-boot-setup-java--mysql)
  - [Option B: Express Preview Setup (Node.js + TypeScript)](#option-b-express-preview-setup-nodejs--typescript)
- [Running Tests & Verification](#running-tests--verification)
- [Default Seed Accounts](#default-seed-accounts)
- [Architecture & Database Schema](#architecture--database-schema)

---

## Features by Role

| Role | Capabilities |
| :--- | :--- |
| **Admin** | View platform metrics (users, pending quizzes, published quizzes, attempts), manage user directory (delete users while protecting the last admin), and approve/reject creator-submitted quizzes. |
| **Creator** | Author new timed quizzes (`PENDING` status), manage a personal quiz library, and build 4-option multiple-choice question banks. |
| **Participant** | Browse published (`APPROVED`) quizzes in the Exam Hall, sit timed exams with an `MM:SS` countdown and auto-submit on expiry, view instant scorecards, and review historical attempt transcripts. |

---

## Requirements & Prerequisites

### Option A: Spring Boot (Java)
- **Java Development Kit (JDK)**: 17 or higher
- **Apache Maven**: 3.9+ (or use the included Maven Wrapper `./mvnw` / `mvnw.cmd`)
- **MySQL Server**: 8.0+ running on `localhost:3306`

### Option B: Express Preview (Node.js)
- **Node.js**: v20.0+ (v22 recommended)
- **npm**: v10.0+

---

## Project Structure

```text
.
├── demo/                                      # Spring Boot (Java 17) Application
│   ├── pom.xml                                # Maven dependencies & build config
│   └── src/
│       ├── main/
│       │   ├── java/com/example/demo/
│       │   │   ├── config/                    # SecurityConfig, AsyncConfig, DataInitializer
│       │   │   ├── controller/                # MVC controllers (Home, Auth, Admin, Creator, Participant)
│       │   │   ├── dao/                       # Native JdbcTemplate statistics DAO
│       │   │   ├── entity/                    # JPA entities (User, Quiz, Question, Result, Role)
│       │   │   ├── exception/                 # ResourceNotFoundException & GlobalExceptionHandler
│       │   │   ├── repository/                # Spring Data JPA repositories
│       │   │   └── service/                   # Transactional business & async analytics services
│       │   └── resources/
│       │       ├── application.properties     # DataSource, JPA, and admin seed settings
│       │       ├── static/                    # CSS (app.css) & client timer JS (app.js)
│       │       └── templates/                 # Thymeleaf HTML views
│       └── test/java/com/example/demo/        # JUnit 5 & Mockito unit tests
│
├── src/                                       # Modular TypeScript Express Server
│   ├── config/env.ts                          # Centralized server & security constants
│   ├── middleware/                            # Session hydration, RBAC guards, error handlers
│   ├── routes/                                # Modular routers (home, auth, admin, creator, participant)
│   ├── services/                              # Domain business logic per role
│   ├── store/dataStore.ts                     # In-memory entity maps & seed initializer
│   ├── types/models.ts                        # Domain interfaces & Express session types
│   └── utils/dateFormatter.ts                 # Timestamp formatting helper
├── public/                                    # Shared CSS & client-side countdown JS
├── views/                                     # EJS templates mirroring Thymeleaf views
├── server.ts                                  # Express server entry point
├── package.json                               # npm scripts & dependencies
├── tsconfig.json                              # TypeScript strict type-checking config
├── tsconfig.build.json                        # Production build config (outputs to dist/)
└── .env.example                               # Sample environment variables
```

---

## Setup & Installation

### Option A: Local Spring Boot Setup (Java + MySQL)

1. **Ensure MySQL is running** on port `3306`. Hibernate is configured with `createDatabaseIfNotExist=true` and `ddl-auto=update`, so the `quiz_app` database and tables are created automatically on first run.
2. **Configure credentials** in `demo/src/main/resources/application.properties` or via environment variables:
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/quiz_app?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC"
   export DB_USERNAME="root"
   export DB_PASSWORD="your_mysql_password"
   ```
   *(Defaults to `root` / `1234` if environment variables are omitted.)*
3. **Run the Spring Boot application**:
   ```bash
   cd demo
   ./mvnw clean spring-boot:run
   ```
   On Windows:
   ```cmd
   cd demo
   mvnw.cmd clean spring-boot:run
   ```
4. **Open in browser**: Navigate to `http://localhost:8080`.

---

### Option B: Express Preview Setup (Node.js + TypeScript)

1. **Install dependencies**:
   ```bash
   npm install
   ```
2. **Configure environment variables** *(optional)*:
   ```bash
   cp .env.example .env
   ```
3. **Build TypeScript sources into `dist/`**:
   ```bash
   npm run build
   ```
4. **Start the server**:
   ```bash
   npm run dev
   ```
5. **Open in browser**: Navigate to `http://localhost:3000`.

---

## Running Tests & Verification

### Spring Boot Unit Tests (JUnit 5 + Mockito)
```bash
cd demo
./mvnw test
```
Includes unit tests for `UserService` (BCrypt encoding, email normalization, last-admin deletion protection, missing user handling) and `QuizService` (creation status, approval flow, creator ownership authorization, exam grading accuracy).

### TypeScript Type-Checking & Build Verification
```bash
npm run lint    # Runs strict tsc --noEmit across server.ts and src/
npm run build   # Compiles modular TypeScript into dist/
```

---

## Default Seed Accounts

Both runtimes automatically seed these ready-to-use accounts on startup:

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@quizplatform.local` | `Admin@123` |
| **Creator** | `creator@quizplatform.local` | `Creator@123` |
| **Participant** | `participant@quizplatform.local` | `Participant@123` |

A published sample quiz (**"Spring Boot Fundamentals"**, 10 minutes, 3 questions) is also seeded automatically.

---

## Architecture & Database Schema

### Layered Architecture
```text
Browser (Thymeleaf / EJS + Light Glassmorphic CSS + Exam Timer JS)
   │
   ▼ HTTP
Security Layer (Spring Security 6 / Express RBAC Middleware + BCrypt)
   │
   ▼
Controller / Router Layer (Home, Auth, Admin, Creator, Participant)
   │
   ├──▶ Service Layer (@Transactional UserService & QuizService)
   │       └──▶ Async Worker Pool (QuizAnalyticsService via CompletableFuture)
   │
   ▼
Data Access Layer (Spring Data JPA + JdbcTemplate DAO / In-Memory Store)
   │
   ▼
MySQL Database (users, quizzes, questions, results)
```

### Entity-Relationship Summary
- **Users (`1`) $\rightarrow$ (`*`) Quizzes**: One creator owns many authored quizzes.
- **Quizzes (`1`) $\rightarrow$ (`*`) Questions**: One quiz contains many multiple-choice questions (`A`–`D`).
- **Users (`1`) $\rightarrow$ (`*`) Results $\leftarrow$ (`1`) Quizzes**: Links participants to their scored quiz attempts and timestamps.
