Here’s a clean, corrected, and actually usable README. I removed ambiguity, fixed outdated assumptions, and added the missing operational steps you clearly need. This is written for someone who wants the app running without guesswork.

⸻

CBAM Backend API

Spring Boot backend for the CBAM Compliance Application.

⸻

Prerequisites

You must have the following installed:
•	Java 17 (not 21, not 25)
•	Maven 3.6+
•	Docker & Docker Compose
•	MySQL 8.0 (via Docker Compose, recommended)

⸻

Project Structure

cbam-backend/
├── HowToStartApp.md
├── README.md
├── docker-compose.yaml
├── pom.xml
├── run-backend.bat
├── run-backend.sh
├── scripts/
│   ├── run-pre-migrations.sh
│   └── run-post-migrations.sh
├── src/
│   └── main/
│       ├── java/
│       │   ├── com/
│       │   │   └── cbam/
│       │   │       └── backend/
│       │   │           ├── controller/    # REST controllers
│       │   │           ├── service/       # Business logic
│       │   │           ├── repository/    # Data access layer
│       │   │           ├── persistence/   # Entities + persistence layer
│       │   │           ├── security/      # JWT + Spring Security
│       │   │           └── config/        # Configuration classes
│       │   └── web/
│       │       └── dto/                   # Request/response DTOs
│       └── resources/
│           ├── application.yml
│           ├── application-prod.yml
│           └── db/
│               ├── changelog/             # Liquibase changelog pieces (if any)
│               ├── pre-migrations.yaml
│               └── post-migrations.yaml
└── target/                                # Build output (generated)


⸻

Java 17 Setup (CRITICAL)

This project will not work correctly with Java 21 or Java 25.

Verify Java version

java -version
mvn -v

Both must show Java 17.

⸻

IntelliJ IDEA Configuration (MANDATORY)

If IntelliJ uses Java 25, your build will fail.

Set Project SDK
1.	File → Project Structure
2.	Project
•	Project SDK → Java 17
•	Project language level → 17

Set Maven JVM
1.	Settings → Build, Execution, Deployment → Build Tools → Maven
2.	JDK for importer → Java 17

Set Run Configuration
1.	Run → Edit Configurations
2.	Select your Spring Boot config
3.	JRE → Java 17

Rebuild after this:

mvn clean install


⸻

Application Configuration

application.yml is NOT committed.

Required action
•	Download application.yml from shared Google Drive
•	Place it in:

backend/src/main/resources/application.yml

This file contains:
•	Database credentials
•	JWT secret and expiration
•	Spring Security configuration

⸻

Database Setup (Docker Compose)

Start database

From project root:

docker compose up -d

This starts:
•	MySQL 8.0
•	Exposed on port 3306

Reset database completely

If you need a clean DB:

`docker compose down -v`
`docker compose up -d`

-v removes volumes and deletes all data.

⸻

Database Migrations (Liquibase)

Migrations are split into pre and post phases.

Pre-migrations

Used for:
•	Schema setup
•	Reference data
•	Users, roles, permissions

`./scripts/run-pre-migrations.sh`

With custom DB params:

`./scripts/run-pre-migrations.sh \
--db-host 127.0.0.1 \
--db-port 3306 \
--db-user cbamUser \
--db-pass cbamPass`


⸻

Post-migrations

Used for:
•	Content data
•	Seeded entities
•	Final adjustments

`./scripts/run-post-migrations.sh`

Same parameters supported as pre-migrations.

⸻

Build & Run Backend

Build

`mvn clean install`

Run (CLI)

`mvn spring-boot:run`

Run (Scripts)
•	macOS/Linux

`./run-backend.sh`

	•	Windows

`run-backend.bat`


⸻

API Access

Backend runs at:

http://localhost:8080

Authentication:
•	Login via /auth/login
•	Use returned JWT token
•	Pass token as:

Authorization: Bearer <JWT_TOKEN>


⸻

Important Notes (Read This)
•	Java must be 17 everywhere
•	Do not commit application.yml
•	Do not run migrations against prod by accident
•	Use docker compose down -v carefully

⸻

If you want, next logical steps are:
•	Adding Swagger/OpenAPI
•	Environment-based configs (dev/stage/prod)
•	CI workflow hardening for migrations

Say the word and we tighten it properly.