# Student Management System

A full-stack student administration application. The React dashboard uses a Spring Boot REST API for authenticated student management, and MySQL stores accounts and student records.

## Features

- Admin authentication with Spring Security and JWT bearer tokens.
- Create, view, update, and delete student records.
- Search by first name, filter by department and semester.
- Combined pagination and sorting.
- Server-side field validation and consistent API error responses.
- Responsive dashboard, student directory, and add/edit forms.
- Flyway schema migrations that preserve existing tables and records.
- Railway backend/Docker configuration and Vercel SPA configuration.

## Technology

| Area | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring Security, Spring Data JPA, Hibernate, Flyway |
| Authentication | JWT (`jjwt`), BCrypt |
| Database | MySQL |
| Frontend | React, Vite, React Router, Axios, Bootstrap |
| Deployment | Railway (backend and MySQL), Vercel (frontend) |

## Architecture

```text
Browser
  └── React/Vite SPA (frontend/)
        └── Axios + Authorization: Bearer <JWT>
              └── Spring Boot REST API (backend/)
                    ├── Spring Security / JWT
                    ├── Spring Data JPA / Flyway
                    └── MySQL
```

### Project structure

```text
backend/
  src/main/java/                 Spring Boot API, security, services, entities
  src/main/resources/
    db/migration/                Flyway schema migrations
    application.properties       Environment-based runtime configuration
  Dockerfile                     Multi-stage Java 21 image
  railway.toml                   Railway deployment and health-check settings
frontend/
  src/                           React application and tests
  .env.example                   Frontend API URL template
  vercel.json                    Vite build and SPA route fallback
```

## Screenshots

Screenshots are not included yet. To add them, capture the login page, dashboard, and student directory, save the images under a new `screenshots/` folder, and reference them here, for example:

```markdown
![Dashboard](screenshots/dashboard.png)
```

Do not include real student data, credentials, or tokens in screenshots.

## Prerequisites

- Java 21
- MySQL 8.x
- Node.js compatible with Vite 8 and npm
- Docker (optional, for building/running the backend image)

## Local setup

### 1. Database

Create a MySQL database and a local user with permissions for that database. The application migrations create missing application tables. Existing non-empty schemas are baselined and existing tables are left intact; Hibernate validates the resulting schema in production.

```sql
CREATE DATABASE student_management_system;
```

Do not point local testing at a production database.

### 2. Backend

Copy `backend/.env.example` as a reference, then set the variables in your shell or in the ignored `backend/application-local.properties` file. Spring Boot does not load `.env` files automatically. Keep actual credentials out of Git.

Required values:

| Variable | Purpose |
| --- | --- |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Optional overrides for the JDBC URL and credentials; on Railway, the linked `MYSQL*` variables can be used instead |
| `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD` | Railway MySQL connection values |
| `JWT_SECRET` | Random secret of at least 32 UTF-8 bytes |
| `JWT_EXPIRATION` | Token lifetime in milliseconds (default `86400000`) |
| `JPA_DDL_AUTO` | Use `validate` in production |
| `CORS_ALLOWED_ORIGINS` | Comma-separated exact browser origins allowed by the API |
| `PORT` | HTTP port (defaults to `8080`; Railway supplies this in production) |

For local development, the existing ignored `application-local.properties` can contain:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/student_management_system
spring.datasource.username=<local-mysql-user>
spring.datasource.password=<local-mysql-password>
jwt.secret=<random-secret-at-least-32-bytes>
spring.jpa.hibernate.ddl-auto=update
```

The existing development-only admin setup can be run with the PowerShell helper:

```powershell
Set-Location .\backend
.\run-dev.ps1
```

It prompts securely for a development password and updates/creates the local admin using BCrypt. Do not activate the `dev` profile or configure `DEV_ADMIN_PASSWORD` in production.

Run the API:

```powershell
Set-Location .\backend
.\mvnw.cmd spring-boot:run
```

The public health probe is `GET http://localhost:8080/actuator/health`.

### 3. Frontend

Set `VITE_API_BASE_URL` to the backend base URL before building. For local Vite development, the application defaults to `http://localhost:8080`; production builds require the variable to be explicitly configured.

```powershell
Set-Location .\frontend
npm ci
npm run dev
```

## API and authentication

All student endpoints require `Authorization: Bearer <token>`. `POST /auth/login` is public and accepts:

```json
{
  "username": "admin",
  "password": "<configured-password>"
}
```

The response contains the JWT in the `token` field. The frontend stores the token for authenticated API requests; logout clears it.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/auth/login` | Authenticate and return a JWT |
| `GET` | `/students` | List students |
| `GET` | `/students/{id}` | Get a student |
| `POST` | `/students` | Create a student |
| `PUT` | `/students/{id}` | Update a student |
| `DELETE` | `/students/{id}` | Delete a student |
| `GET` | `/students/page?page=&size=&sortBy=&sortDir=&keyword=&department=&semester=` | Search/filter and return a sorted page |
| `GET` | `/students/search?keyword=` | Search by first name |
| `GET` | `/students/department?department=` | Filter by department |
| `GET` | `/students/semester?semester=` | Filter by semester |
| `GET` | `/actuator/health` | Public deployment health probe |

Student input requires first and last names, a valid email address, phone number, department, and semester from 1 through 8.

## Tests and production builds

Backend tests:

```powershell
Set-Location .\backend
.\mvnw.cmd clean test
```

Frontend tests, lint, and production build:

```powershell
Set-Location .\frontend
npm ci
npm test
npm run lint
npm run build
```

Build the backend container from the `backend/` directory:

```powershell
docker build -t student-management-api .
```

## Deployment

### Railway: MySQL and Spring Boot

1. Create a Railway project and add a MySQL service. Keep the database volume attached; do not reset or recreate it.
2. Add a backend service from this repository and set its **Root Directory** to `/backend`. Railway will use `backend/Dockerfile` and `backend/railway.toml`.
3. Link the MySQL service variables to the backend service. The application reads Railway's `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, and `MYSQLPASSWORD` variables. You can instead provide `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.
4. Provision the production admin account and any existing student records through your approved secure database migration process before opening the service to users. The development-only initializer is not enabled in production, and no production password reset endpoint is exposed.
5. Configure backend service variables:
   - `JWT_SECRET`: generate a unique random value of at least 32 bytes; keep it in Railway's variable store.
   - `JWT_EXPIRATION`: e.g. `86400000`.
   - `JPA_DDL_AUTO`: `validate`.
   - `FRONTEND_URL` and `CORS_ALLOWED_ORIGINS`: the exact deployed Vercel origin, with no wildcard.
   - `PORT`: Railway supplies the service port; do not hardcode a public port.
6. Deploy and verify `https://<railway-domain>/actuator/health` returns an `UP` status.

Flyway baselines an existing non-empty schema at version 1 and applies only the additive version 2 table creation (`CREATE TABLE IF NOT EXISTS`). The migration does not drop tables, truncate records, or replace existing student data. Review/backup any production database before deployment, as with any schema change.

### Vercel: React frontend

1. Import the same repository into Vercel and set the **Root Directory** to `frontend`.
2. Set `VITE_API_BASE_URL` to the Railway backend's public HTTPS origin.
3. Deploy. `frontend/vercel.json` configures the Vite build, `dist` output, and React Router SPA fallback.
4. Set the resulting Vercel origin in Railway's `FRONTEND_URL` and `CORS_ALLOWED_ORIGINS`, then redeploy the backend if needed.
5. Verify login, an authenticated student list request, and the core create/edit/delete flows.

Example PowerShell command to generate a random secret locally (copy it directly into the hosting provider's secret manager; do not commit it):

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

## GitHub

Repository: [Sharath5426/Student-Management-System](https://github.com/Sharath5426/Student-Management-System)

Before publishing changes, check the selected branch and staged files. Never stage `.env` files, `application-local.properties`, student exports, database dumps, build outputs, or local IDE settings. The `.gitignore` excludes local credentials and generated files; `.env.example` files contain placeholders only.

## Troubleshooting and security

- **Database connection failure:** verify the Railway MySQL variables or JDBC URL, user permissions, and that the database service is running.
- **Schema validation failure:** back up the database, compare its table/column definitions to the JPA entities, and apply an explicit additive migration; do not switch production to destructive schema recreation.
- **Browser CORS error:** set `CORS_ALLOWED_ORIGINS` to the exact HTTPS frontend origin and redeploy the backend.
- **401 from student endpoints:** sign in again and confirm the request includes the bearer token; never disable JWT/security to work around an authorization error.
- **JWT startup error:** configure `JWT_SECRET` with at least 32 UTF-8 bytes. Changing the secret invalidates existing tokens.
- Never commit passwords, database credentials, signing secrets, real student records, or access tokens. Use separate secrets for development and production.
- The application has not been deployed by this repository configuration alone. Add the Railway/Vercel project links after deployment has been completed and verified.
