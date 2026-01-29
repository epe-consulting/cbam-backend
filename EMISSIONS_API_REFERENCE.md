# Emissions API – Endpoints & Access

All endpoints below require **authenticated** users with role **ADMIN** or **USER**, unless otherwise stated.

---

## Visibility & creation rules (all resources)

- **`created_by_user_id`**
  - **NULL** = created by an admin → **all users** can see it; only **ADMIN** can delete it.
  - **Set to a user** = created by that user → only **that user** and **ADMIN** can see it; only **that user** or **ADMIN** can delete it.

- **ADMIN:** Sees all records; can create (as global, `created_by_user_id` NULL); can delete any.
- **USER:** Sees (1) admin-created records (`created_by_user_id` NULL) and (2) their own creations; can create (as own, `created_by_user_id` = current user); can delete **only** records they created. If a record has no creator (NULL), USER cannot delete it (403).

---

## 1. Denominator  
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

---

## 2. EmissionFactor  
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

## 3. EmissionFactorType  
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

---

## 4. EmissionFactorValue  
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

## 5. Nominator  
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

## Summary: Who can delete what

| Resource | ADMIN | USER |
|----------|--------|------|
| **Denominator** | Delete any | Delete only own; if no creator → 403 |
| **EmissionFactor** | Delete any | Delete only own; if no creator → 403 |
| **EmissionFactorType** | Delete any | Delete only own; if no creator → 403 |
| **EmissionFactorValue** | Delete any | Delete only own; if no creator → 403 |
| **Nominator** | Delete any | Delete only own; if no creator → 403 |

**Read:** ADMIN sees all. USER sees records with `created_by_user_id` NULL (admin-created) plus records they created. Requests for a single id return 404 if the resource exists but the user has no access.

**Create:** ADMIN creates with `created_by_user_id` NULL (visible to all). USER creates with `created_by_user_id` set to their user (visible only to them and ADMIN).
