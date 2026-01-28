CBAM Backend API
================

Spring Boot backend for the CBAM Compliance Application.

---

Prerequisites
-------------

You must have the following installed:

- **Java 17** (not 21, not 25)
- **Maven 3.6+**
- **Docker** + **Docker Compose**

Database:

- **PostgreSQL 17** (provided via Docker Compose)

---

Project Structure
-----------------

cbam-backend/
├── HowToStartApp.md
├── README.md
├── docker-compose.yaml
├── Dockerfile
├── pom.xml
├── run-backend.bat
├── run-backend.sh
├── scripts/
│   └── run-migrations.sh
├── src/
│   └── main/
│       ├── java/
│       └── resources/
│           ├── application.yml
│           ├── application-prod.yml
│           └── db/
│               └── db-changelog-migrations.yaml
└── target/                                # Build output (generated)

---

Java 17 Setup (CRITICAL)
------------------------

Verify Java version:
`java -version`
`mvn -v`


Both must show Java 17.

---

IntelliJ IDEA Configuration (MANDATORY)
--------------------------------------

If IntelliJ uses a different Java version, your build may fail.

- File → Project Structure → Project SDK → **Java 17**
- Settings → Build Tools → Maven → JDK for importer → **Java 17**
- Run Configuration → JRE → **Java 17**

Rebuild after this:
`mvn clean install`

---

Docker / Docker Compose (Database + Backend)
--------------------------------------------

This project ships with:

- `Dockerfile` to build the Spring Boot image
- `docker-compose.yaml` to run **Postgres + Backend**

### 1) Build the backend image (Dockerfile)

From the project root (where `Dockerfile` is):
`docker build -t cbam-backend:latest .`


### 2) Run everything together (database + backend)

This will start **both services** defined in `docker-compose.yaml`:
`docker compose up -d --build`


- `--build` forces Docker Compose to build the backend image using the **Dockerfile**
- `-d` runs in detached mode

Follow logs:
`docker compose logs -f backend`


Stop everything (containers only):
`docker compose down`


Stop everything and also delete the database volume (**DESTROYS DB DATA**):
`docker compose down -v`


> `-v` removes the `postgres_cbam_data` volume, meaning your Postgres data is deleted and the DB will be recreated empty next start.

---

Run Services Separately
-----------------------

### Run only the database (Postgres)

Start only Postgres:
`docker compose up -d postgres`


Stop only Postgres:
`docker compose stop postgres`


Remove only Postgres container (keeps volume/data):
`docker compose rm -f postgres`


### Run only the backend

If you want to run the backend container while Postgres is already running:
`docker compose up -d --build backend`


Stop only backend:
`docker compose stop backend`


---

Important: DB host inside Docker Compose
----------------------------------------

When the backend runs **inside Docker Compose**, it must connect to Postgres using the Compose service name (`postgres`), not `localhost`.

Recommended backend DB URL in `docker-compose.yaml`:
`jdbc:postgresql://postgres:5432/cbam`


---

Database Migrations (Liquibase)
-------------------------------

Liquibase is configured to run using the changelog:

- `src/main/resources/db/db-changelog-migrations.yaml`

If you run migrations manually using the script:
`./scripts/run-migrations.sh`


Optional custom DB params:
`./scripts/run-migrations.sh
--db-host 127.0.0.1
--db-port 5432
--db-user cbamUser
--db-pass cbamPass`


---

Build & Run Backend (without Docker)
-----------------------------------

Build:
`mvn clean instal`


Run (CLI):
`mvn spring-boot:run`


Run (Scripts):

- macOS/Linux:
`./run-backend.sh`

- Windows:
`bat run-backend.bat`

---

API Access
----------

Backend runs at:

- http://localhost:8080

Authentication:

- Login via `/auth/login`
- Use returned JWT token
- Send header:
`Authorization: Bearer <JWT_TOKEN>`



---

Important Notes
---------------

- Java must be 17 everywhere
- Use `docker compose down -v` carefully — it **destroys the Postgres volume/data**
- When running inside Docker Compose, DB host must be `postgres` (not `localhost`)