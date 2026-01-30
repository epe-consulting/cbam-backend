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

<<<<<<< HEAD

# Emissions API – Endpoints & Access

All endpoints below require **authenticated** users with role **ADMIN** or **USER**, unless otherwise stated.

---

## Visibility & creation rules (all resources)

- **`created_by_user_id`**
    - **NULL** = created by an admin → **all users** can see it; only **ADMIN** can delete it.
    - **Set to a user** = created by that user → only **that user** and **ADMIN** can see it; only **that user** or **ADMIN** can delete it.
=======
---

Emissions API – Endpoints & Access
----------------------------------

All endpoints below require **authenticated** users with role **ADMIN** or **USER**, unless otherwise stated.

### Visibility & creation rules (all resources)

- **`created_by_user_id`**
  - **NULL** = created by an admin → **all users** can see it; only **ADMIN** can delete it.
  - **Set to a user** = created by that user → only **that user** and **ADMIN** can see it; only **that user** or **ADMIN** can delete it.
>>>>>>> 203529883ece8c36161557c834f231ea7fbf5dfb

- **ADMIN:** Sees all records; can create (as global, `created_by_user_id` NULL); can delete any.
- **USER:** Sees (1) admin-created records (`created_by_user_id` NULL) and (2) their own creations; can create (as own, `created_by_user_id` = current user); can delete **only** records they created. If a record has no creator (NULL), USER cannot delete it (403).

<<<<<<< HEAD
---

## 1. Denominator
=======
### 1. Denominator  
>>>>>>> 203529883ece8c36161557c834f231ea7fbf5dfb
**Base path:** `/denominators`

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/denominators/create` | Create denominator |
| DELETE | `/denominators/{id}` | Delete by id |
| GET | `/denominators/all` | List all (filtered by visibility) |
| GET | `/denominators/{id}` | Get by id |
| GET | `/denominators/name/{denominator}` | Get by name |

**Delete:** ADMIN can delete any. USER can delete only denominators they created; if `created_by_user_id` is NULL, only ADMIN can delete (USER gets 403).

**Read:** ADMIN sees all. USER sees admin-created (NULL) + their own.

<<<<<<< HEAD
---

## 2. EmissionFactor
=======
### 2. EmissionFactor  
>>>>>>> 203529883ece8c36161557c834f231ea7fbf5dfb
**Base path:** `/emission-factors`

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/emission-factors/create` | Create emission factor |
| DELETE | `/emission-factors/{id}` | Delete by id |
| GET | `/emission-factors/all` | List all (filtered by visibility) |
| GET | `/emission-factors/{id}` | Get by id |
| GET | `/emission-factors/sector/{sector}` | Get by sector |
| GET | `/emission-factors/sector/{sector}/subsector/{subsector}` | Get by sector + subsector |
| GET | `/emission-factors/sector/{sector}/subsector/{subsector}/subsubsector/{subsubsector}` | Get by sector + subsector + subsubsector |
| GET | `/emission-factors/name/{emissionFactorName}` | Get by name |

**Delete:** ADMIN can delete any. USER can delete only emission factors they created; if `created_by_user_id` is NULL, only ADMIN can delete (USER gets 403).

**Read:** ADMIN sees all. USER sees admin-created (NULL) + their own.

---

### 3. EmissionFactorType  
**Base path:** `/emission-factor-types`

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/emission-factor-types/create` | Create emission factor type |
| DELETE | `/emission-factor-types/{id}` | Delete by id |
| GET | `/emission-factor-types/all` | List all (filtered by visibility) |
| GET | `/emission-factor-types/{id}` | Get by id |
| GET | `/emission-factor-types/name/{emissionFactorType}` | Get by type name |

**Delete:** ADMIN can delete any. USER can delete only emission factor types they created; if `created_by_user_id` is NULL, only ADMIN can delete (USER gets 403).

**Read:** ADMIN sees all. USER sees admin-created (NULL) + their own.


### 4. EmissionFactorValue  
**Base path:** `/emission-factor-values`

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/emission-factor-values/create` | Create emission factor value |
| DELETE | `/emission-factor-values/{id}` | Delete by id |
| GET | `/emission-factor-values/all` | List all (filtered by visibility) |
| GET | `/emission-factor-values/{id}` | Get by id |
| GET | `/emission-factor-values/year/{year}` | Get by year |
| GET | `/emission-factor-values/source-name/{sourceName}` | Get by source name |
| GET | `/emission-factor-values/location/{location}` | Get by location |

**Delete:** ADMIN can delete any. USER can delete only emission factor values they created; if `created_by_user_id` is NULL, only ADMIN can delete (USER gets 403).

**Read:** ADMIN sees all. USER sees admin-created (NULL) + their own.

---

### 5. Nominator  
**Base path:** `/nominators`

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/nominators/create` | Create nominator |
| DELETE | `/nominators/{id}` | Delete by id |
| GET | `/nominators/all` | List all (filtered by visibility) |
| GET | `/nominators/{id}` | Get by id |
| GET | `/nominators/name/{nominator}` | Get by name |

**Delete:** ADMIN can delete any. USER can delete only nominators they created; if `created_by_user_id` is NULL, only ADMIN can delete (USER gets 403).

**Read:** ADMIN sees all. USER sees admin-created (NULL) + their own.

---

### Summary: Who can delete what

| Resource | ADMIN | USER |
|----------|--------|------|
| **Denominator** | Delete any | Delete only own; if no creator → 403 |
| **EmissionFactor** | Delete any | Delete only own; if no creator → 403 |
| **EmissionFactorType** | Delete any | Delete only own; if no creator → 403 |
| **EmissionFactorValue** | Delete any | Delete only own; if no creator → 403 |
| **Nominator** | Delete any | Delete only own; if no creator → 403 |

**Read:** ADMIN sees all. USER sees records with `created_by_user_id` NULL (admin-created) plus records they created. Requests for a single id return 404 if the resource exists but the user has no access.

**Create:** ADMIN creates with `created_by_user_id` NULL (visible to all). USER creates with `created_by_user_id` set to their user (visible only to them and ADMIN).
